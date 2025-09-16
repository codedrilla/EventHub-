import Image from "next/image";
import styles from "../styles/EventCard.module.css";

export type Event = {
  id: string;
  title: string;
  date: string;
  location: string;
  blurb: string;
  imageUrl: string;
  link?: string;
};

export default function EventCard({ e }: { e: Event }) {
  return (
    <article className={styles.card}>
      <div className={styles.mediaWrap}>
        <Image
          src={e.imageUrl}
          alt={e.title}
          width={640}   
          height={360} 
          className={styles.media}
        />
      </div>

      <div className={styles.body}>
        <a href={e.link ?? "#"} className={styles.title}>
          {e.title}
        </a>

        <div className={styles.meta}>
          <div className={styles.row}>
            <svg width="16" height="16" viewBox="0 0 24 24" aria-hidden="true">
              <path
                d="M7 2v3M17 2v3M4 8h16M5 5h14a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1Z"
                stroke="#334155"
                strokeWidth="1.8"
                fill="none"
                strokeLinecap="round"
              />
            </svg>
            <span>{e.date}</span>
          </div>

          <div className={styles.row}>
            <svg width="16" height="16" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M12 21s7-4.35 7-10a7 7 0 1 0-14 0c0 5.65 7 10 7 10Z" fill="#334155" />
              <circle cx="12" cy="11" r="3" fill="#fff" />
            </svg>
            <span>{e.location}</span>
          </div>
        </div>

        <p className={styles.blurb}>{e.blurb}</p>
      </div>
    </article>
  );
}
