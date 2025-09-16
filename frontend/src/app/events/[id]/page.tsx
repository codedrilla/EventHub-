// src/app/events/[id]/page.tsx
import { events } from "../../page";
import EventDetailPage from "../../components/EventDetailPage"; // your component

type Params = { id: string };
interface Props { params: Promise<Params> }

export default async function EventDetail({ params }: Props) {
  const { id } = await params;
  const event = events.find((e) => e.id === id);

  if (!event) return <p>Event not found</p>;

  
  return <EventDetailPage /* e={event} */ />;
}
