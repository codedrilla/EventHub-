'use client';

import { useEffect, useState } from 'react';
import axios from "axios";
import EventCard, { Event } from "./components/EventCard";
import FilterButton from "./components/FilterButton";

export const BASE_URL = "http://localhost:8080/api/";

export type RawEvent = {
  Event_ID: number,
  Event_Name: string,
  Event_StartDateTime: number,
  Event_Description: string,
  Event_OrganiserID: number,
  Event_EndDateTime: number,
  Event_Category: string,
  Event_Keywords: string,
  Event_Location: string,
  Event_Capacity: number
};

const toDate = (s?: number | null) =>
  typeof s === "number" ? new Date((s * 1000)+11*60*60*1000) : null;

export const fmt = (d: Date) =>
  d.toLocaleDateString("en-AU", { day: "numeric", month: "short", year: "numeric" });

export function mapRow(row: RawEvent): Event {
  const start = toDate(row.Event_StartDateTime) ?? new Date();
  const end = toDate(row.Event_EndDateTime) ?? new Date();
  return {
    id: row.Event_ID,
    name: row.Event_Name,
    startDate: start.toISOString().split("T")[0],
    startTime: start.toISOString().split("T")[1].substring(0,5),
    endDate: end.toISOString().split("T")[0],
    endTime: end.toISOString().split("T")[1].substring(0,5),
    location: row.Event_Location ?? "TBA",
    category: row.Event_Category,
    capacity: row.Event_Capacity,
    organiserID: row.Event_OrganiserID,
    keywords: row.Event_Keywords.split(","),
    desc: row.Event_Description ?? "No description provided.",
  };
  // workshop,event
}

/**
 *   {
    id: "badminton-2025-08-29",
    title: "Badminton Tournament",
    date: "29 Aug 2025",
    location: "MSAC Stadium",
    blurb: "WE ARE BACK! Our annual badminton tournament is happening soon!",
    imageUrl: "/badminton.png",
    link: "/events/badminton-2025-08-29",
  }
 */


async function getUpcoming(): Promise<Event[]> {
  const res = await axios.get<RawEvent[]>(`${BASE_URL}events/upcoming`, {
    headers: { "Cache-Control": "no-cache" },
  });
  return (res.data ?? []).map(mapRow);
}

export default function Page() {
  const [events, setEvents] = useState<Event[]>([]);
  const [filtered, setFiltered] = useState<Event[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getUpcoming()
      .then((evts) => {
        setEvents(evts);
        setFiltered(evts); // default: show all
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : "Failed to load events");
      });
  }, []);

  const handleFilter = (filters: {
    startDate?: string;
    endDate?: string;
    category?: string;
    keywords?: string[];
  }) => {
    const { startDate, endDate, category, keywords } = filters;

    // if nothing applied -> show all
    if (
      !startDate &&
      !endDate &&
      !category &&
      (!keywords || keywords.length === 0)
    ) {
      setFiltered(events);
      return;
    }

    const filteredList = events.filter((e) => {
    const eventStart = new Date(e.startDate); // parsed from your formatted date

    // start/end range check (based only on event start)
    const matchesStart = startDate ? eventStart >= new Date(startDate) : true;
    const matchesEnd = endDate ? eventStart <= new Date(endDate) : true;
    const matchesDate = matchesStart && matchesEnd;

    const matchesCategory = category ? e.category === category : true;

    const matchesKeyword =
      keywords && keywords.length > 0
        ? e.keywords.some((k) =>
            keywords.some(
              (selected) =>
                k.toLowerCase().includes(selected.toLowerCase()) ||
                selected.toLowerCase().includes(k.toLowerCase())
            )
          )
        : true;

    return matchesDate && matchesCategory && matchesKeyword;
  });

    setFiltered(filteredList);
  };

  if (error) {
    return (
      <>
        <div className="sectionHeader">
          <h2>Error loading events</h2>
        </div>
        <p style={{ color: "red" }}>{error}</p>
      </>
    );
  }

  return (
    <>
      <div className="sectionHeader relative">
        <h2>Upcoming Events</h2>
        <FilterButton onFilter={handleFilter} />
      </div>

      {filtered.length === 0 ? (
        <p>No upcoming events match your filters.</p>
      ) : (
        <div className="grid">
          {filtered.map((e) => (
            <EventCard key={e.id} e={e} />
          ))}
        </div>
      )}
    </>
  );
}
