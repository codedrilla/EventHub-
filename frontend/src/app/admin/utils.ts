import { Event } from "../components/EventCard";

/** Type describing an event object returned by the backend API */
export interface ApiEvent {
  Event_ID: number;
  Event_Name: string;
  Event_Description?: string;
  Event_StartDateTime: number | string;
  Event_EndDateTime: number | string;
  Event_Location?: string;
  Event_Capacity?: number;
  Event_Category?: string;
  Event_Keywords?: string;
  Event_OrganiserID?: number;
}

/** 🗓 Convert Unix timestamp (or date string) to a Date object */
export const unixToDate = (val: number | string | null | undefined): Date | null => {
  if (val == null || val === "") return null;

  let n = Number(val);
  if (Number.isNaN(n)) return null;

  // Convert seconds → milliseconds if needed
  if (n < 1e12) n *= 1000;

  const d = new Date(n);
  return Number.isNaN(d.getTime()) ? null : d;
};

/** 📅 Format Date for display (YYYY-MM-DD) */
export const formatDate = (d: Date | null): string =>
  d
    ? d.toLocaleDateString("en-CA", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
      })
    : "";

/** ⏰ Format Time for display (HH:mm) */
export const formatTime = (d: Date | null): string =>
  d
    ? d.toLocaleTimeString([], {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
      })
    : "";

/** 🔄 Map API event shape → internal `Event` shape used by the frontend */
export const mapApiEventToEvent = (e: ApiEvent): Event => {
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
    capacity: e.Event_Capacity ?? 0,
    category: e.Event_Category || "",
    keywords: e.Event_Keywords ? e.Event_Keywords.split(",") : [],
    organiserID: e.Event_OrganiserID ?? 0,
  };
};

/** 🗂 Categories */
export const categories = [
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

/** 🏷 Keyword options */
export const keywordOptions = [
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
