// import axios from "axios"; // ⛔️ not needed in a Server Component
import EventCard, { Event } from "./components/EventCard";
import FilterButton from "./components/FilterButton";

/* Backend row shape */
type RawEvent = {
  Event_ID: number | string;
  Event_Name: string;
  Event_Description?: string | null;
  Event_Location: string | null;
  Event_StartDateTime: number;
  Event_EndDateTime?: number | null;
};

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
    imageUrl: "/placeholder.jpg",
    link: `/events/${row.Event_ID}`,
  };
}

/* Hardcoded fallback/demo events */
const hardcodedEvents: Event[] = [
  {
    id: "badminton-2025-08-29",
    title: "Badminton Tournament",
    date: "29 Aug 2025",
    location: "MSAC Stadium",
    blurb: "WE ARE BACK! Our annual badminton tournament is happening soon!",
    imageUrl: "/badminton.png",
    link: "/events/badminton-2025-08-29",
  },
  {
    id: "basketball-weekly-2025-09-03",
    title: "Weekly Basketball Tournament",
    date: "3 September 2025",
    location: "MSAC Stadium",
    blurb: "Our weekly basketball tournament is happening as usual!",
    imageUrl: "/basketball.webp",
    link: "/events/weekly-basketball-2025-09-03",
  },
  {
    id: "icecream-social-2025-11-30",
    title: "ICE-CREAM Social event",
    date: "30 November 2025",
    location: "Melbourne City",
    blurb:
      "Join us for an ice-cream Social Event where you can enjoy good food and make friends!",
    imageUrl: "/icecream.png",
    link: "/events/icecream-social-2025-11-30",
  },
];
export const events = hardcodedEvents;

const API_BASE =
  process.env.INTERNAL_API_BASE_URL?.replace(/\/$/, "") || "http://backend:8080";

async function getUpcoming(): Promise<Event[]> {
  const res = await fetch(`${API_BASE}/api/events/upcoming`, {
    cache: "no-store",
  });
  if (!res.ok) throw new Error(`API responded with ${res.status}`);
  const rows = (await res.json()) as RawEvent[];
  const dbEvents = (rows ?? []).map(mapRow);
  return [...hardcodedEvents, ...dbEvents];
}

export default async function Page() {
  try {
    const events = await getUpcoming();

    return (
      <>
        <div className="sectionHeader">
          <h2>Upcoming Events</h2>
          <FilterButton />
        </div>

        {events.length === 0 ? (
          <p>No upcoming events yet.</p>
        ) : (
          <div className="grid">
            {events.map((e) => (
              <EventCard key={e.id} e={e} />
            ))}
          </div>
        )}
      </>
    );
  } catch (err: unknown) {
    const message =
      err instanceof Error ? err.message : "Failed to load events";
    return (
      <>
        <div className="sectionHeader">
          <h2>Error loading events</h2>
          <FilterButton />
        </div>
        <p style={{ color: "red" }}>{message}</p>
      </>
    );
  }
}
