import { Event } from "../components/EventCard";

// utils/eventUtils.ts

// 🗓 Convert Unix timestamp to Date
export const unixToDate = (val: any): Date | null => {
  if (val == null || val === "") return null;
  let n = Number(val);
  if (Number.isNaN(n)) return null;
  if (n < 1e12) n *= 1000;
  const d = new Date(n);
  return Number.isNaN(d.getTime()) ? null : d;
};

// 📅 Format Date
export const formatDate = (d: Date | null) =>
  d
    ? d.toLocaleDateString("en-CA", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
      })
    : "";

// ⏰ Format Time
export const formatTime = (d: Date | null) =>
  d
    ? d.toLocaleTimeString([], {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
      })
    : "";

export const mapApiEventToEvent = (e: any): Event => {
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
};

// 🗂 Categories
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

// 🏷 Keyword options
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
