"use client";

import { useEffect, useState } from "react";
import axios from "axios";
import EventCard, { Event } from "./components/EventCard";
import FilterButton from "./components/FilterButton";

/* Backend returns DB-style column names */
type RawEvent = {
  Event_ID: number | string;
  Event_Name: string;
  Event_Description?: string | null;
  Event_Location: string | null;
  Event_StartDateTime: number;          // UNIX seconds
  Event_EndDateTime?: number | null;    // optional
};

/* Helpers */
const toDate = (s?: number | null) =>
  typeof s === "number" ? new Date(s * 1000) : null;

const fmt = (d: Date) =>
  d.toLocaleDateString("en-AU", {
    day: "numeric",
    month: "short",
    year: "numeric",
  });

function mapRow(row: RawEvent): Event {
  const start = toDate(row.Event_StartDateTime) ?? new Date();
  return {
    id: String(row.Event_ID),
    title: row.Event_Name,
    date: fmt(start),
    location: row.Event_Location ?? "TBA",
    blurb: row.Event_Description ?? "No description provided.",
    imageUrl: "/placeholder.jpg", // change when backend provides images
    link: `/events/${row.Event_ID}`,
  };
}

export default function Page() {
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);

  useEffect(() => {
    async function load() {
      try {
        const res = await axios.get<RawEvent[]>(
          "http://localhost:8080/api/events/upcoming"
        );
        setEvents(res.data.map(mapRow));
      } catch (e: any) {
        setErr(e?.message ?? "Failed to load events");
      } finally {
        setLoading(false);
      }
    }
    load();
  }, []);

  if (loading) {
    return (
      <div className="sectionHeader">
        <h2>Loading events…</h2>
        <FilterButton />
      </div>
    );
  }

  if (err) {
    return (
      <>
        <div className="sectionHeader">
          <h2>Error loading events</h2>
          <FilterButton />
        </div>
        <p style={{ color: "red" }}>{err}</p>
      </>
    );
  }

  return (
    <>
      <div className="sectionHeader">
        <h2>Recommended for you</h2>
        <FilterButton />
      </div>

      <div className="grid">
        {events.map((e) => (
          <EventCard key={e.id} e={e} />
        ))}
      </div>
    </>
  );
}
