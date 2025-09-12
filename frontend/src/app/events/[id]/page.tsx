import { events } from "../../page"; 
import EventDetailPage from "../../components/EventDetailPage";

interface Props {
  params: { id: string };
}

export default function EventDetail({ params }: Props) {
  const event = events.find((e) => e.id === params.id);

  if (!event) {
    return <p>Event not found</p>;
  }

  return <EventDetailPage />;
}
