import styles from "../styles/EventDetailPage.module.css";

export default function EventDetailPage() {
  return (
    <>
      {/* FULL-BLEED HERO */}
      <div className={styles.fullBleed}>
        <div className={styles.hero}>
          <img
            src="/badminton.png"
            alt="Badminton Tournament"
            className={styles.heroImg}
          />

          {/* semi-transparent card on the left */}
          <div className={styles.overlay}>
            <div className={styles.row}>
              <span className={styles.icon}>📅</span>29 Aug 2025
            </div>
            <div className={styles.row}>
              <span className={styles.icon}>📍</span>MSAC Stadium
            </div>
            <div className={styles.row}>
              <span className={styles.icon}>💵</span>$25 per pax
            </div>
            <button className={styles.rsvpBtn}>RSVP</button>
          </div>
        </div>
      </div>

      {/* BODY */}
      <div className={styles.body}>
        <div className={styles.titleBar}>
          <h1 className={styles.title}>Badminton Tournament</h1>
          <button className={styles.galleryBtn}>Event Gallery</button>
        </div>

        <p className={styles.blurb}>
          Compete in our Badminton Tournament! Test your skills in a knockout
          format, meet fellow players, and play for prizes. All levels welcome.
        </p>

        <h2 className={styles.h2}>Event details</h2>
        <div className={styles.detailsList}>
          <div><strong>Venue:</strong> MSAC Stadium</div>
          <div><strong>Date:</strong> 29 Aug 2025</div>
          <div><strong>Entry fees:</strong> $25 per pax</div>
        </div>

        <h2 className={styles.h2}>Terms and Condition</h2>
        <p className={styles.para}>
          Entrants must be 16 years or older, and entrants under 18 must have a
          parent's or Legal guardian's consent.
        </p>
        <p className={styles.para}>
          Bring your own equipments as it won’t be provided by the organizer!
        </p>
      </div>
    </>
  );
}
