"use client";
import { useState } from "react";
import Image from "next/image";
import styles from "../styles/Navbar.module.css";

export default function Navbar() {
const [open, setOpen] = useState(false);

  return (
    <header className={styles.header}>
      <div className={styles.inner}>
        <button aria-label="Menu" className={styles.iconBtn}>
          <svg width="26" height="26" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M3 6h18M3 12h18M3 18h18" stroke="#1f2937" strokeWidth="2" strokeLinecap="round"/>
          </svg>
        </button>

        <div className={styles.brand}>
          <Image
            src="/logo.png"         
            alt="EventHub logo"
            width={240} height={80}   
            className={styles.logoImg}
            priority
          />
        </div>

        <div className={styles.rightIcons}>
          {/*Notification Bell*/}
          <button
            aria-label="Notifications"
            className={styles.iconBtn}
            onClick={() => setOpen(!open)}
          >
            <svg width="26" height="26" viewBox="0 0 24 24" aria-hidden="true">
              <path
                d="M12 22a2.5 2.5 0 0 0 2.45-2h-4.9A2.5 2.5 0 0 0 12 22Zm7-6V11a7 7 0 1 0-14 0v5l-2 2v1h18v-1Z"
                fill="#1f2937"
              />
            </svg>
          </button>

        <button aria-label="Profile" className={styles.iconBtn}>
          <svg width="26" height="26" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M12 12a5 5 0 1 0-5-5 5 5 0 0 0 5 5Zm0 2c-5 0-8 2.5-8 5v1h16v-1c0-2.5-3-5-8-5Z" fill="#1f2937"/>
          </svg>
        </button>


        {/*Notification Dropdown*/}
        {open && (
            <div className={styles.notifPanel}>
              <h4 className={styles.panelTitle}>My RSVPs</h4>
              <ul className={styles.simpleList}>
                <li className={styles.emptyHint}>
                  Your upcoming RSVPs will appear here.
                </li>
              </ul>

              <div className={styles.panelDivider}></div>

              <h4 className={styles.panelTitle}>My Recommendations</h4>
              <ul className={styles.simpleList}>
                <li className={styles.emptyHint}>
                </li>
              </ul>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}
