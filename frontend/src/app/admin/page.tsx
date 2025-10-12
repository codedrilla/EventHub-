"use client";

import axios from "axios";
import { useEffect, useState } from "react";
import { Event } from "../components/EventCard";
import { BASE_URL } from "../page";
import styles from "../styles/AdminEventTable.module.css";
import {
  unixToDate,
  formatDate,
  formatTime,
  categories,
  keywordOptions,
  mapApiEventToEvent,
} from "./utils";

interface User {
  id: number;
  firstname: string;
  lastname: string;
  email: string;
  type: number;
}


export default function AdminPage() {
  const [events, setEvents] = useState<Event[]>([]);
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editedEvents, setEditedEvents] = useState<{ [id: number]: Partial<Event> }>({});
  const [showEventTable, setShowEventTable] = useState(true);
  const [showUserTable, setShowUserTable] = useState(true);

  useEffect(() => {
    const getEvents = async () => {
      try {
        const res = await axios.get(`${BASE_URL}events/upcoming`);
        const mappedEvents = res.data.map(mapApiEventToEvent);
        setEvents(mappedEvents);
      } catch (err) {
        console.error("Error fetching events:", err);
        setError("Failed to load events.");
      } finally {
        setLoading(false);
      }
    };

    const getUsers = async () => {
      try {
        const res = await axios.get(`${BASE_URL}users`);
        setUsers(res.data);
      } catch (err) {
        console.error("Error fetching users:", err);
      }
    };

    getEvents();
    getUsers();
  }, []);

  const handleEdit = (event: Event) => {
    setEditingId(event.id);
    setEditedEvents((prev) => ({ ...prev, [event.id]: { ...event } }));
  };

  const handleChange = (id: number, field: keyof Event, value: string | number | string[]) => {
    setEditedEvents((prev) => ({
      ...prev,
      [id]: { ...prev[id], [field]: value },
    }));
  };

  const toggleKeyword = (id: number, keyword: string) => {
    setEditedEvents((prev) => {
      const current = Array.isArray(prev[id]?.keywords) ? prev[id]!.keywords! : [];
      const updatedKeywords = current.includes(keyword)
        ? current.filter((kw) => kw !== keyword)
        : [...current, keyword];
      return { ...prev, [id]: { ...prev[id], keywords: updatedKeywords } };
    });
  };

  const handleUpdate = async (id: number) => {
    const editedEvent = editedEvents[id];
    if (!editedEvent) return;

    try {
      const startDateTime = new Date(`${editedEvent.startDate || ""}T${editedEvent.startTime || ""}`);
      const endDateTime = new Date(`${editedEvent.endDate || ""}T${editedEvent.endTime || ""}`);

      if (!isNaN(startDateTime.getTime()) && !isNaN(endDateTime.getTime())) {
        if (startDateTime > endDateTime) {
          alert("❌ Start date/time cannot be later than the end date/time.");
          return;
        }
      }

      const payload = {
        id,
        name: editedEvent.name || "",
        startDate: editedEvent.startDate || "",
        startTime: editedEvent.startTime || "",
        endDate: editedEvent.endDate || "",
        endTime: editedEvent.endTime || "",
        desc: editedEvent.desc || "",
        organiserID: editedEvent.organiserID || 0,
        category: editedEvent.category || "",
        keywords: Array.isArray(editedEvent.keywords) ? editedEvent.keywords : [],
        location: editedEvent.location || "",
        capacity: editedEvent.capacity || 0,
      };

      await axios.put(`${BASE_URL}event/edit/${id}`, payload);
      alert("✅ Event updated successfully!");

      setEvents((prev) =>
        prev.map((ev) => (ev.id === id ? { ...ev, ...editedEvent } : ev))
      );

      setEditingId(null);
      setEditedEvents((prev) => {
        const { [id]: _, ...rest } = prev;
        return rest;
      });
    } catch (err) {
      console.error("Error updating event:", err);
      alert("Failed to update event.");
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm("⚠️ Are you sure you want to delete this event?")) return;
    try {
      await axios.delete(`${BASE_URL}event/delete/${id}`);
      alert("🗑️ Event deleted successfully.");
      setEvents((prev) => prev.filter((ev) => ev.id !== id));
    } catch (err) {
      console.error("Error deleting event:", err);
      alert("Failed to delete event.");
    }
  };

  const handleDeleteUser = async (id: number) => {
    if (!confirm("⚠️ Are you sure you want to delete this user?")) return;
    try {
      await axios.delete(`${BASE_URL}user/delete/${id}`);
      alert("🗑️ User deleted successfully.");
      setUsers((prev) => prev.filter((u) => u.id !== id));
    } catch (err) {
      console.error("Error deleting user:", err);
      alert("Failed to delete user.");
    }
  };

  const handleBanUser = async (id: number) => {
    if (!confirm("🚫 Are you sure you want to ban this user?")) return;
    try {
      await axios.delete(`${BASE_URL}user/ban/${id}`);
      alert("🚫 User has been banned successfully.");
      setUsers((prev) => prev.filter((u) => u.id !== id));
    } catch (err) {
      console.error("Error banning user:", err);
      alert("Failed to ban user.");
    }
  };

  const renderEditableCell = (
    field: keyof Event,
    type: "text" | "number" | "date" | "time" | "select",
    event: Event,
    options?: string[]
  ) => {
    const isEditing = editingId === event.id;
    const value = isEditing
      ? editedEvents[event.id]?.[field] ?? event[field]
      : event[field];

    if (!isEditing) {
      return (
        <span title={String(value)}>
          {String(value).length > 20 ? String(value).slice(0, 20) + "..." : value}
        </span>
      );
    }

    if (type === "select" && options) {
      return (
        <select
          value={String(value)}
          onChange={(e) => handleChange(event.id, field, e.target.value)}
          className={styles.input}
        >
          <option value="">Select</option>
          {options.map((opt) => (
            <option key={opt} value={opt}>
              {opt}
            </option>
          ))}
        </select>
      );
    }

    return (
      <input
        type={type}
        value={String(value)}
        onChange={(e) =>
          handleChange(
            event.id,
            field,
            type === "number" ? Number(e.target.value) : e.target.value
          )
        }
        className={styles.input}
      />
    );
  };

  if (loading) return <p>Loading data...</p>;
  if (error) return <p>{error}</p>;

  return (
    <div className={styles.container}>
      {/* === EVENTS HEADER === */}
      <div className={styles.headerRow}>
        <h1 className={styles.title}>Admin – Upcoming Events</h1>
        <button
          className={styles.toggleButton}
          onClick={() => setShowEventTable((prev) => !prev)}
        >
          {showEventTable ? "Hide Table ▲" : "Show Table ▼"}
        </button>
      </div>

      {/* === EVENTS TABLE === */}
      {showEventTable && (
        <>
          {events.length === 0 ? (
            <p>No events found.</p>
          ) : (
            <div className={styles.tableWrapper}>
              <table className={styles.table}>
                <thead>
                  <tr>
                    <th className={styles.header}>ID</th>
                    <th className={styles.header}>Name</th>
                    <th className={styles.header}>Category</th>
                    <th className={styles.header}>Start Date</th>
                    <th className={styles.header}>Start Time</th>
                    <th className={styles.header}>End Date</th>
                    <th className={styles.header}>End Time</th>
                    <th className={styles.header}>Location</th>
                    <th className={styles.header}>Capacity</th>
                    <th className={styles.header}>Keywords</th>
                    <th className={styles.header}>Organiser</th>
                    <th className={styles.header}>Update</th>
                    <th className={styles.header}>Delete</th>
                  </tr>
                </thead>
                <tbody>
                  {events.map((event) => {
                    const isEditing = editingId === event.id;
                    const currentKeywords = isEditing
                      ? editedEvents[event.id]?.keywords || []
                      : event.keywords;

                    return (
                      <tr key={event.id}>
                        <td className={styles.cell}>{event.id}</td>
                        <td className={styles.cell}>
                          {renderEditableCell("name", "text", event)}
                        </td>
                        <td className={styles.cell}>
                          {renderEditableCell("category", "select", event, categories)}
                        </td>
                        <td className={styles.cell}>
                          {renderEditableCell("startDate", "date", event)}
                        </td>
                        <td className={styles.cell}>
                          {renderEditableCell("startTime", "time", event)}
                        </td>
                        <td className={styles.cell}>
                          {renderEditableCell("endDate", "date", event)}
                        </td>
                        <td className={styles.cell}>
                          {renderEditableCell("endTime", "time", event)}
                        </td>
                        <td className={styles.cell}>
                          {renderEditableCell("location", "text", event)}
                        </td>
                        <td className={styles.cell}>
                          {renderEditableCell("capacity", "number", event)}
                        </td>
                        <td className={styles.cell}>
                          {isEditing ? (
                            <div className={styles.keywordList}>
                              {keywordOptions.map((kw) => {
                                const selected = currentKeywords.includes(kw);
                                return (
                                  <button
                                    key={kw}
                                    type="button"
                                    onClick={() => toggleKeyword(event.id, kw)}
                                    className={`${styles.keywordButton} ${
                                      selected ? styles.keywordSelected : ""
                                    }`}
                                  >
                                    {kw}
                                  </button>
                                );
                              })}
                            </div>
                          ) : (
                            <span title={currentKeywords.join(", ")}>
                              {currentKeywords.slice(0, 3).join(", ")}
                              {currentKeywords.length > 3 ? "..." : ""}
                            </span>
                          )}
                        </td>
                        <td className={styles.cell}>{event.organiserID}</td>
                        <td className={styles.cell}>
                          {isEditing ? (
                            <button
                              className={`${styles.button} ${styles.buttonSave}`}
                              onClick={() => handleUpdate(event.id)}
                            >
                              Save
                            </button>
                          ) : (
                            <button
                              className={styles.button}
                              onClick={() => handleEdit(event)}
                            >
                              Update
                            </button>
                          )}
                        </td>
                        <td className={styles.cell}>
                          <button
                            className={`${styles.button} ${styles.buttonDelete}`}
                            onClick={() => handleDelete(event.id)}
                          >
                            Delete
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}

      {/* === USERS HEADER === */}
      <div className={styles.headerRow}>
        <h2 className={styles.title}>Admin – Registered Users</h2>
        <button
          className={styles.toggleButton}
          onClick={() => setShowUserTable((prev) => !prev)}
        >
          {showUserTable ? "Hide Table ▲" : "Show Table ▼"}
        </button>
      </div>

      {/* === USERS TABLE === */}
      {showUserTable && (
        <>
          {users.length === 0 ? (
            <p>No users found.</p>
          ) : (
            <div className={styles.tableWrapper}>
              <table className={styles.table}>
                <thead>
                  <tr>
                    <th className={styles.header}>ID</th>
                    <th className={styles.header}>First Name</th>
                    <th className={styles.header}>Last Name</th>
                    <th className={styles.header}>Email</th>
                    <th className={styles.header}>Type</th>
                    <th className={styles.header}>Ban</th>
                    <th className={styles.header}>Delete</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((user) => (
                    <tr key={user.id}>
                      <td className={styles.cell}>{user.id}</td>
                      <td className={styles.cell}>{user.firstname}</td>
                      <td className={styles.cell}>{user.lastname}</td>
                      <td className={styles.cell}>{user.email}</td>
                      <td className={styles.cell}>{user.type}</td>
                      <td className={styles.cell}>
                        <button
                          className={`${styles.button} ${styles.buttonBan}`}
                          onClick={() => handleBanUser(user.id)}
                        >
                          Ban
                        </button>
                      </td>
                      <td className={styles.cell}>
                        <button
                          className={`${styles.button} ${styles.buttonDelete}`}
                          onClick={() => handleDeleteUser(user.id)}
                        >
                          Delete
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </div>
  );
}
