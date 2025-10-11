"use client";

import axios from "axios";
import { useEffect, useState } from "react";
import { Event } from "../components/EventCard";
import { BASE_URL } from "../page";
import styles from "../styles/AdminEventTable.module.css";

// 🧩 Helper functions
const unixToDate = (val: any): Date | null => {
  if (val == null || val === "") return null;
  let n = Number(val);
  if (Number.isNaN(n)) return null;
  if (n < 1e12) n *= 1000; // seconds → ms
  const d = new Date(n);
  return Number.isNaN(d.getTime()) ? null : d;
};

const formatDate = (d: Date | null) =>
  d
    ? d.toLocaleDateString("en-CA", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
      })
    : "";

const formatTime = (d: Date | null) =>
  d
    ? d.toLocaleTimeString([], {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
      })
    : "";

export default function AdminPage() {
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editedEvent, setEditedEvent] = useState<Partial<Event>>({});

  // 🗂 Category options
  const categories = [
    "Technology",
    "Music",
    "Career",
    "Health & Wellness",
    "Outdoor Activities",
    "Education",
    "Travel",
    "Food",
    "Arts",
  ];

  // 🏷 Keyword options
  const keywordOptions = [
    "Conference",
    "Sports",
    "Workshop",
    "Seminar",
    "Meetup",
    "Networking",
    "Panel Discussion",
    "Fireside Chat",
    "Q&A Session",
    "Exhibition",
    "Fair / Expo",
    "Launch Event",
    "Fundraiser",
    "Party",
    "Celebration",
    "Gala",
    "Award Ceremony",
    "Social Gathering",
    "Retreat",
    "Hackathon",
    "Open Mic",
    "Webinar",
    "Livestream",
    "Pop-up",
    "Festival",
    "Competition",
    "Tournament",
  ];

  useEffect(() => {
    const getEvents = async () => {
      try {
        const res = await axios.get(`${BASE_URL}events/upcoming`);
        const mappedEvents: Event[] = res.data.map((e: any) => {
          const start = unixToDate(e.Event_StartDateTime);
          const end = unixToDate(e.Event_EndDateTime);

          return {
            id: e.Event_ID,
            name: e.Event_Name,
            desc: e.Event_Description || "",
            startDate: formatDate(start),
            endDate: formatDate(end),
            startTime: formatTime(start),
            endTime: formatTime(end),
            location: e.Event_Location || "",
            capacity: e.Event_Capacity || 0,
            category: e.Event_Category || "",
            keywords: e.Event_Keywords?.split(",") || [],
            organiserID: e.Event_OrganiserID || 0,
          };
        });
        setEvents(mappedEvents);
      } catch (err) {
        console.error("Error fetching events:", err);
        setError("Failed to load events.");
      } finally {
        setLoading(false);
      }
    };

    getEvents();
  }, []);

  const handleEdit = (event: Event) => {
    setEditingId(event.id);
    setEditedEvent({ ...event });
  };

  const handleChange = (field: keyof Event, value: any) => {
    setEditedEvent((prev) => ({ ...prev, [field]: value }));
  };

  // ✅ Toggle keyword click
  const toggleKeyword = (keyword: string) => {
    setEditedEvent((prev) => {
      const current = Array.isArray(prev.keywords) ? prev.keywords : [];
      return current.includes(keyword)
        ? { ...prev, keywords: current.filter((kw) => kw !== keyword) }
        : { ...prev, keywords: [...current, keyword] };
    });
  };

  // 💾 Handle update
  const handleUpdate = async (id: number) => {
    try {
      const startDateTime = new Date(
        `${editedEvent.startDate || ""}T${editedEvent.startTime || ""}`
      );
      const endDateTime = new Date(
        `${editedEvent.endDate || ""}T${editedEvent.endTime || ""}`
      );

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
        keywords: Array.isArray(editedEvent.keywords)
          ? editedEvent.keywords
          : [],
        location: editedEvent.location || "",
        capacity: editedEvent.capacity || 0,
      };

      console.log("PUT payload:", payload);

      await axios.put(`${BASE_URL}event/edit/${id}`, payload);
      alert("✅ Event updated successfully!");

      setEvents((prev) =>
        prev.map((ev) =>
          ev.id === id ? { ...(ev as Event), ...(editedEvent as Event) } : ev
        )
      );

      setEditingId(null);
      setEditedEvent({});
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

  if (loading) return <p>Loading events...</p>;
  if (error) return <p>{error}</p>;

  return (
    <div className={styles.container}>
      <h1 className={styles.title}>Admin – Upcoming Events</h1>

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
              {events.map((event) => (
                <tr key={event.id}>
                  <td className={styles.cell}>{event.id}</td>

                  {/* Name */}
                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <input
                        type="text"
                        value={editedEvent.name || ""}
                        onChange={(e) => handleChange("name", e.target.value)}
                        className={styles.input}
                      />
                    ) : (
                      <span title={event.name}>
                        {event.name.length > 20
                          ? event.name.slice(0, 20) + "..."
                          : event.name}
                      </span>
                    )}
                  </td>

                  {/* Category */}
                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <select
                        value={editedEvent.category || ""}
                        onChange={(e) =>
                          handleChange("category", e.target.value)
                        }
                        className={styles.input}
                      >
                        <option value="">Select Category</option>
                        {categories.map((cat) => (
                          <option key={cat} value={cat}>
                            {cat}
                          </option>
                        ))}
                      </select>
                    ) : (
                      <span title={event.category}>{event.category}</span>
                    )}
                  </td>

                  {/* Dates & Times */}
                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <input
                        type="date"
                        value={editedEvent.startDate || ""}
                        onChange={(e) =>
                          handleChange("startDate", e.target.value)
                        }
                        className={styles.input}
                      />
                    ) : (
                      event.startDate
                    )}
                  </td>

                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <input
                        type="time"
                        value={editedEvent.startTime || ""}
                        onChange={(e) =>
                          handleChange("startTime", e.target.value)
                        }
                        className={styles.input}
                      />
                    ) : (
                      event.startTime
                    )}
                  </td>

                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <input
                        type="date"
                        value={editedEvent.endDate || ""}
                        onChange={(e) => handleChange("endDate", e.target.value)}
                        className={styles.input}
                      />
                    ) : (
                      event.endDate
                    )}
                  </td>

                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <input
                        type="time"
                        value={editedEvent.endTime || ""}
                        onChange={(e) => handleChange("endTime", e.target.value)}
                        className={styles.input}
                      />
                    ) : (
                      event.endTime
                    )}
                  </td>

                  {/* Location */}
                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <input
                        type="text"
                        value={editedEvent.location || ""}
                        onChange={(e) =>
                          handleChange("location", e.target.value)
                        }
                        className={styles.input}
                      />
                    ) : (
                      <span title={event.location}>
                        {event.location.length > 20
                          ? event.location.slice(0, 20) + "..."
                          : event.location}
                      </span>
                    )}
                  </td>

                  {/* Capacity */}
                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <input
                        type="number"
                        value={editedEvent.capacity || 0}
                        onChange={(e) =>
                          handleChange("capacity", Number(e.target.value))
                        }
                        className={styles.input}
                      />
                    ) : (
                      event.capacity
                    )}
                  </td>

                  {/* ✅ Keywords toggle buttons */}
                  <td className={styles.cell}>
                    {editingId === event.id ? (
                      <div className={styles.keywordList}>
                        {keywordOptions.map((kw) => {
                          const selected =
                            Array.isArray(editedEvent.keywords) &&
                            editedEvent.keywords.includes(kw);
                          return (
                            <button
                              key={kw}
                              type="button"
                              onClick={() => toggleKeyword(kw)}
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
                      <span title={event.keywords.join(", ")}>
                        {event.keywords.slice(0, 3).join(", ")}
                        {event.keywords.length > 3 ? "..." : ""}
                      </span>
                    )}
                  </td>

                  <td className={styles.cell}>{event.organiserID}</td>

                  {/* Update & Delete */}
                  <td className={styles.cell}>
                    {editingId === event.id ? (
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
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
