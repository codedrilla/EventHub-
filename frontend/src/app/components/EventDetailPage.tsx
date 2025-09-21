'use client'
import {useState, useEffect} from 'react';
import axios from 'axios';
import Image from "next/image";
import FilterButton from "./FilterButton";
import styles from "../styles/EventDetailPage.module.css";

export default function EventDetailPage() {
  const [hasRSVP, setHasRSVP]= useState(false);
  const handleRSVP = (e:React.MouseEvent)=>{
    console.log('handling it');
    const requestBody ={
      userID : 1,
      eventID :1
    }
    console.log(requestBody)
    axios.post("http://localhost:8080/api/rsvp/create", requestBody ).then((response)=>{
        setHasRSVP(true);
    }).catch((error)=>{
      console.log(error.response)
    })
  }

  useEffect(() => {
    const requestBody ={
      userID : 1,
      eventID :1
    }
    axios.post("http://localhost:8080/api/rsvp/check", requestBody ).then((response)=>{
      setHasRSVP(response.data)
    }).catch((error)=>{
      if (error.response.data.error === "ALREADY_RSVPED"){
        setHasRSVP(true);
      }
    })
  
  }, [])
  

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
            {!hasRSVP && <button onClick={handleRSVP} className={styles.rsvpBtn}>RSVP</button>}
            {hasRSVP && <button className={styles.rsvpBtn}>Already Responded</button>}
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
