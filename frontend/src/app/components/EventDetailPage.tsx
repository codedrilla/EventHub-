'use client';

import { useState, useEffect } from 'react';
import axios from 'axios';
import Image from 'next/image';
import styles from '../styles/EventDetailPage.module.css';
import { useRouter } from 'next/navigation';
import FeedbackForm from './FeedbackForm';


export type EventDetailProps = {
  id: string;
  title: string;
  date: string;
  location: string;
  description: string;
  imageUrl: string; 
  organiserID: number;
};

export default function EventDetailPage({
  id,
  title,
  date,
  location,
  description,
  imageUrl,
  organiserID}: EventDetailProps) {
  const router = useRouter();
  const [hasRSVP, setHasRSVP] = useState(false);
  const [isOwnEvent, setIsOwnEvent] = useState(false);
  
  // Atendee List states
  const [alPopUp, setALPopUp] = useState(false);


  useEffect(()=>{
    const storedUser = sessionStorage.getItem('userData');
    setIsOwnEvent(storedUser ? JSON.parse(storedUser).id === organiserID: false);

  },[])


  // --- RSVP logic ---
  const handleRSVP = () => {
    // Get user data from sessionStorage
    const storedUser = sessionStorage.getItem('userData');
    const userData = storedUser ? JSON.parse(storedUser) : null; 
    if (userData === null) {
      console.log('No userData found in sessionStorage.');
      router.push('/login');
      return; // stop if user isn’t logged in
    }

    const requestBody = {
      userID: userData.id,
      eventID: id,
    };
    // At this point we know all checks have been clear so for immediate UI update set has rsvp to be true
    setHasRSVP(true)
    axios
      .post('http://localhost:8080/api/rsvp/create', requestBody)
      .then(() =>{setHasRSVP(true)})
      .catch((error) => console.log(error?.response));
  };

  useEffect(() => {
    const storedUser = sessionStorage.getItem('userData');
    const userData = storedUser ? JSON.parse(storedUser) : null;

    if (userData === null) {
      console.log('No userData found in sessionStorage.');
      return;
    }

    const requestBody = { userID: userData.id, eventID: id };
    axios
      .post('http://localhost:8080/api/rsvp/check', requestBody)
      .then((response) => setHasRSVP(response.data))
      .catch((error) => {
        if (error?.response?.data?.error === 'ALREADY_RSVPED') {
          setHasRSVP(true);
        }
      });
  }, [id]);
  // --- end RSVP logic ---

  return (
    <>
      {/* Hero section */}
      <section className={styles.fullBleed+ "relative"}>
        <div className={styles.hero}>
          {imageUrl ? (
            <Image
              src={imageUrl}
              alt={title}
              width={1600}
              height={700}
              className={styles.heroImg}
              priority
            />
          ) : (
            <div className={styles.heroPlaceholder} aria-hidden="true" />
          )}

          <div className={styles.overlay}>
            <div className={styles.row}>
              <span className={styles.icon}>📅</span>
              <span>{date}</span>
            </div>
            <div className={styles.row}>
              <span className={styles.icon}>📍</span>
              <span>{location}</span>
            </div>


            {(!isOwnEvent) ?
              <button onClick={handleRSVP} className={styles.rsvpBtn} disabled={hasRSVP}>
                {hasRSVP? "Already Responded": "RSVP"}
              </button> :
              <button onClick={()=>{setALPopUp(true)}} className={styles.rsvpBtn}>View Attendee list</button>
            }

            {alPopUp === true && <div className='absolute w-[20vw] h-[20vh] items-center justify-center flex flex-col'>
              
              
              
              
              
              
            </div>}

          </div>
        </div>
      </section>

      {/* Body */}
      <section className={styles.body}>
        <div className={styles.titleBar}>
          <h1 className={styles.title}>{title}</h1>
          <button className={styles.galleryBtn}>Open Gallery</button>
        </div>

        <p className={styles.blurb}>{description}</p>

        <h2 className={styles.h2}>About this event</h2>
        <p className={styles.para}>
          {description || 'Details will be available soon.'}
        </p>

        <div className={styles.actions}>
        <button
  className={styles.secondaryBtn}
  onClick={() => {
    const url = typeof window !== 'undefined' ? window.location.href : '';
    navigator.clipboard.writeText(url).then(
      () => alert('Link copied'),
      () => alert(`Copy this link:\n${url}`)
    );
  }}
>
  Share
</button>

        </div>
      </section>
      <FeedbackForm />

    </>
  );
}
