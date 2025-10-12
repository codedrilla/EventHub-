// app/events/[id]/page.tsx
import EventDetailPage, { EventDetailProps } from "../../components/EventDetailPage";
import { BASE_URL } from "@/app/page";

type RawEvent = {
  Event_ID: number;
  Event_Name: string;
  Event_StartDateTime: number | string;
  Event_EndDateTime?: number | string | null;
  Event_Description?: string | null;
  Event_Location?: string | null;
  Event_OrganiserID: number;
};

export default async function EventDetailRoute({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;

  const DEMO: Record<string, EventDetailProps> = {
    "badminton-2025-08-29": {
      id: "1",
      title: "Badminton Tournament",
      date: "29 Aug 2025",
      location: "MSAC Stadium",
      description:
        "WE ARE BACK! Our annual badminton tournament is happening soon. Join us for a day of fun and competition!",
      imageUrl: "/badminton.png",
      organiserID: -1
    },
    "weekly-basketball-2025-09-03": {
      id: "2",
      title: "Weekly Basketball Tournament",
      date: "3 September 2025",
      location: "MSAC Stadium",
      description: "Our weekly basketball tournament is happening as usual!",
      imageUrl: "/basketball.webp",
      organiserID: -1
    },
    "icecream-social-2025-11-30": {
      id: "3",
      title: "ICE-CREAM Social event",
      date: "30 November 2025",
      location: "Melbourne City",
      description:
        "Join us for an ice-cream Social Event where you can enjoy good food and make friends!",
      imageUrl: "/icecream.png",
      organiserID: -1
    },
  };

  if (DEMO[id]) {
    return <EventDetailPage {...DEMO[id]} />;
  }

  // --- 2) Numeric IDs: fetch from backend ---
  if (/^\d+$/.test(id)) {
    const res = await fetch(
      `${BASE_URL}event?id=${encodeURIComponent(id)}`,
      { next: { revalidate: 60 } }
    );

    if (res.status === 404) {
      return (
        <div style={{ padding: 40, textAlign: "center" }}>
          <h1>Event not found.</h1>
        </div>
      );
    }
    if (!res.ok) {
      throw new Error(`Failed to load event ${id}: ${res.status}`);
    }

    const row: RawEvent = await res.json();

    const toDate = (v: number | string | null | undefined) =>
      v == null ? null : new Date(Number(v) * 1000);

    const fmt = (d: Date | null) =>
      d
        ? d.toLocaleDateString("en-AU", {
            day: "numeric",
            month: "short",
            year: "numeric",
          })
        : "TBA";

    const start = toDate(row.Event_StartDateTime);
    const end = toDate(row.Event_EndDateTime ?? null);

    const props: EventDetailProps = {
      id: String(row.Event_ID),
      title: row.Event_Name,
      date: start && end ? `${fmt(start)} — ${fmt(end)}` : fmt(start),
      location: row.Event_Location ?? "Location TBA",
      description: row.Event_Description ?? "No description provided.",
      imageUrl: "",
      organiserID: row.Event_OrganiserID
    };

    return <EventDetailPage {...props} />;
  }

  return (
    <div style={{ padding: 40, textAlign: "center" }}>
      <h1>Event not found.</h1>
    </div>
  );
}
