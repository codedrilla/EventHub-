import Image from "next/image";
import FilterButton from "./FilterButton";
import styles from "../styles/EventDetailPage.module.css";

export default function EventDetailPage() {
  return (
    <>
      
      {/* Full-bleed hero using your module classes */}
      <section className={styles.fullBleed}>
        <div className={styles.hero}>
          <Image
            src="/badminton.png"
            alt="Badminton Tournament Poster"
            width={1600}
            height={700}
            className={styles.heroImg}
          />
          <div className={styles.overlay}>
            <div className={styles.row}><span className={styles.icon}>📅</span><span>29 Aug 2025</span></div>
            <div className={styles.row}><span className={styles.icon}>📍</span><span>MSAC Stadium</span></div>
            <button className={styles.rsvpBtn}>RSVP</button>
          </div>
        </div>
      </section>

      <section className={styles.body}>
        <div className={styles.titleBar}>
          <h1 className={styles.title}>Badminton Tournament</h1>
          <button className={styles.galleryBtn}>Open Gallery</button>
        </div>

        <p className={styles.blurb}>
          WE ARE BACK! Our annual badminton tournament is happening soon.
          Join us for a day of fun and competition! It&apos;s going to be exciting — don&apos;t miss out!
        </p>

        <h2 className={styles.h2}>About this event</h2>
        <p className={styles.para}>This is placeholder copy for the wireframe.</p>

        <div className={styles.actions}>
         
          <button className={styles.secondaryBtn}>Share</button>
        </div>
      </section>
    </>
  );
}
