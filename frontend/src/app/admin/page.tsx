"use client";

import axios from "axios";
import { useEffect, useState } from "react";
import { Event } from "../components/EventCard";
import { BASE_URL } from "../page";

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

  // Fetch events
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

  // 📝 Handle editing
  const handleEdit = (event: Event) => {
    setEditingId(event.id);
    setEditedEvent({ ...event });
  };

  const handleChange = (field: keyof Event, value: any) => {
    setEditedEvent((prev) => ({ ...prev, [field]: value }));
  };

  // 💾 Handle update (PUT request)
  const handleUpdate = async (id: number) => {
    try {
      // Combine date + time into comparable Date objects
      const startDateTime = new Date(
        `${editedEvent.startDate || ""}T${editedEvent.startTime || ""}`
      );
      const endDateTime = new Date(
        `${editedEvent.endDate || ""}T${editedEvent.endTime || ""}`
      );

      // Validation: ensure both are valid dates
      if (!isNaN(startDateTime.getTime()) && !isNaN(endDateTime.getTime())) {
        if (startDateTime > endDateTime) {
          alert("❌ Start date/time cannot be later than the end date/time.");
          return; // Stop update
        }
      }

      const payload = { ...editedEvent, id }; // ensure ID is not changed
      console.log("PUT payload:", payload);

      await axios.put(`${BASE_URL}event/edit/${id}`, payload);
      alert("✅ Event updated successfully!");

      setEvents((prev) =>
        prev.map((ev) => (ev.id === id ? { ...(ev as Event), ...(editedEvent as Event) } : ev))
      );

      setEditingId(null);
      setEditedEvent({});
    } catch (err) {
      console.error("Error updating event:", err);
      alert("Failed to update event.");
    }
  };

  // 🗑️ Handle delete (DELETE request)
  const handleDelete = async (id: number) => {
    if (!confirm("⚠️ Are you sure you want to delete this event?")) return;

    try {
      await axios.delete(`${BASE_URL}event/delete/${id}`);
      alert("🗑️ Event deleted successfully.");

      // Remove the deleted event from the local list
      setEvents((prev) => prev.filter((ev) => ev.id !== id));
    } catch (err) {
      console.error("Error deleting event:", err);
      alert("Failed to delete event.");
    }
  };

  if (loading) return <p>Loading events...</p>;
  if (error) return <p>{error}</p>;

  return (
    <div style={{ padding: "2rem" }}>
      <h1>Admin – Upcoming Events</h1>

      {events.length === 0 ? (
        <p>No events found.</p>
      ) : (
        <div style={{ overflowX: "auto" }}>
          <table style={tableStyle}>
            <thead>
              <tr>
                <th style={{ ...headerStyle, width: "60px" }}>ID</th>
                <th style={{ ...headerStyle, width: "180px" }}>Name</th>
                <th style={{ ...headerStyle, width: "120px" }}>Category</th>
                <th style={{ ...headerStyle, width: "110px" }}>Start Date</th>
                <th style={{ ...headerStyle, width: "100px" }}>Start Time</th>
                <th style={{ ...headerStyle, width: "110px" }}>End Date</th>
                <th style={{ ...headerStyle, width: "100px" }}>End Time</th>
                <th style={{ ...headerStyle, width: "150px" }}>Location</th>
                <th style={{ ...headerStyle, width: "90px" }}>Capacity</th>
                <th style={{ ...headerStyle, width: "90px" }}>Organiser</th>
                <th style={{ ...headerStyle, width: "100px" }}>Update</th>
                <th style={{ ...headerStyle, width: "100px" }}>Delete</th>
              </tr>
            </thead>
            <tbody>
              {events.map((event) => (
                <tr key={event.id}>
                  <td style={cellStyle}>{event.id}</td>

                  {/* Editable Name (truncated when not editing) */}
                  <td style={{ ...cellStyle, width: "180px" }}>
                    {editingId === event.id ? (
                      <input
                        type="text"
                        value={editedEvent.name || ""}
                        onChange={(e) => handleChange("name", e.target.value)}
                        style={inputStyle}
                      />
                    ) : (
                      <span title={event.name}>
                        {event.name.length > 20
                          ? event.name.slice(0, 20) + "..."
                          : event.name}
                      </span>
                    )}
                  </td>

                  <td style={cellStyle}>
                    {editingId === event.id ? (
                      <input
                        type="text"
                        value={editedEvent.category || ""}
                        onChange={(e) => handleChange("category", e.target.value)}
                        style={inputStyle}
                      />
                    ) : (
                      <span title={event.category}>
                        {event.category.length > 15
                          ? event.category.slice(0, 15) + "..."
                          : event.category}
                      </span>
                    )}
                  </td>

                  <td style={cellStyle}>
                    {editingId === event.id ? (
                      <input
                        type="date"
                        value={editedEvent.startDate || ""}
                        onChange={(e) => handleChange("startDate", e.target.value)}
                        style={inputStyle}
                      />
                    ) : (
                      event.startDate
                    )}
                  </td>

                  <td style={cellStyle}>
                    {editingId === event.id ? (
                      <input
                        type="time"
                        value={editedEvent.startTime || ""}
                        onChange={(e) => handleChange("startTime", e.target.value)}
                        style={inputStyle}
                      />
                    ) : (
                      event.startTime
                    )}
                  </td>

                  <td style={cellStyle}>
                    {editingId === event.id ? (
                      <input
                        type="date"
                        value={editedEvent.endDate || ""}
                        onChange={(e) => handleChange("endDate", e.target.value)}
                        style={inputStyle}
                      />
                    ) : (
                      event.endDate
                    )}
                  </td>

                  <td style={cellStyle}>
                    {editingId === event.id ? (
                      <input
                        type="time"
                        value={editedEvent.endTime || ""}
                        onChange={(e) => handleChange("endTime", e.target.value)}
                        style={inputStyle}
                      />
                    ) : (
                      event.endTime
                    )}
                  </td>

                  <td style={cellStyle}>
                    {editingId === event.id ? (
                      <input
                        type="text"
                        value={editedEvent.location || ""}
                        onChange={(e) => handleChange("location", e.target.value)}
                        style={inputStyle}
                      />
                    ) : (
                      <span title={event.location}>
                        {event.location.length > 20
                          ? event.location.slice(0, 20) + "..."
                          : event.location}
                      </span>
                    )}
                  </td>

                  <td style={cellStyle}>
                    {editingId === event.id ? (
                      <input
                        type="number"
                        value={editedEvent.capacity || 0}
                        onChange={(e) => handleChange("capacity", Number(e.target.value))}
                        style={inputStyle}
                      />
                    ) : (
                      event.capacity
                    )}
                  </td>

                  <td style={cellStyle}>{event.organiserID}</td>

                  {/* Update Button */}
                  <td style={cellStyle}>
                    {editingId === event.id ? (
                      <button
                        style={{ ...buttonStyle, backgroundColor: "#2ecc71" }}
                        onClick={() => handleUpdate(event.id)}
                      >
                        Save
                      </button>
                    ) : (
                      <button
                        style={buttonStyle}
                        onClick={() => handleEdit(event)}
                      >
                        Update
                      </button>
                    )}
                  </td>

                  {/* ✅ Delete Button */}
                  <td style={cellStyle}>
                    <button
                      style={{ ...buttonStyle, backgroundColor: "#e74c3c" }}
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

// 🎨 Styles
const tableStyle: React.CSSProperties = {
  width: "100%",
  borderCollapse: "collapse",
  border: "1px solid #ddd",
  fontFamily: "sans-serif",
  fontSize: "14px",
  tableLayout: "fixed", // 👈 prevents layout shift
};

const headerStyle: React.CSSProperties = {
  border: "1px solid #ddd",
  textAlign: "left",
  padding: "10px",
  backgroundColor: "#f5f5f5",
  fontWeight: "bold",
};

const cellStyle: React.CSSProperties = {
  border: "1px solid #ddd",
  textAlign: "left",
  padding: "8px",
  whiteSpace: "nowrap",
  overflow: "hidden",
  textOverflow: "ellipsis",
};

const inputStyle: React.CSSProperties = {
  width: "100%",
  boxSizing: "border-box",
  padding: "4px",
  fontSize: "13px",
};

const buttonStyle: React.CSSProperties = {
  padding: "6px 12px",
  border: "none",
  borderRadius: "4px",
  backgroundColor: "#3498db",
  color: "white",
  cursor: "pointer",
  fontSize: "13px",
};
