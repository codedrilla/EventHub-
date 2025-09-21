// app/events/[id]/page.tsx
import EventDetailPage from "../../components/EventDetailPage";

export default async function EventDetailRoute(
  { params }: { params: Promise<{ id: string }> } 
) {
  const { id } = await params;                   

  if (id === "badminton-2025-08-29") {
    return <EventDetailPage />;                     
  }

  return (
    <div style={{ padding: 40, textAlign: "center" }}>
      <h1>Event details coming soon</h1>
      <p>We don’t have a detail page for this event yet.</p>
    </div>
  );
}
