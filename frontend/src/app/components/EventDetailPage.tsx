import Image from "next/image";
import FilterButton from "./FilterButton";

export default function EventDetailPage() {
  return (
    <>
      {/* Section Header */}
      <div className="sectionHeader">
        <h2>Event Details</h2>
        <FilterButton />
      </div>

      {/* Event Poster / Banner */}
      <div className="eventHero">
        <Image
          src="https://images.unsplash.com/photo-1517649763962-0c623066013b?q=80"
          alt="Badminton Tournament Poster"
          width={1200}
          height={400}
          className="heroImg"
        />
      </div>

      {/* Event Core Information */}
      <div className="eventInfo">
        <h1 className="eventTitle">Badminton Tournament</h1>
        <div className="meta">
          <div className="row">
            <span>29 Aug 2025</span>
          </div>
          <div className="row">
            <span>MSAC Stadium</span>
          </div>
        </div>
      </div>

      {/* Event Description */}
      <section className="eventDescription">
        <h3>About this event</h3>
        <p>
          WE ARE BACK! Our annual badminton tournament is happening soon.
          Join us for a day of fun and competition!
        </p>
        <p>
          It&apos;s going to be exciting — don&apos;t miss out!
        </p>
      </section>

      {/* RSVP and Action Buttons */}
      <section className="eventActions">
        <button className="primaryBtn">RSVP</button>
        <button className="secondaryBtn">Share</button>
      </section>

      {/* Related Events */}
      <section className="relatedEvents">
        <h3>Other events you may like</h3>
        <div className="grid">{/* <EventCard /> list here */}</div>
      </section>
    </>
  );
}
