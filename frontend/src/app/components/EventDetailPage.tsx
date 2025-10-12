'use client';

import { useState, useEffect } from 'react';
import axios from 'axios';
import Image from 'next/image';
import styles from '../styles/EventDetailPage.module.css';
import { useRouter, useParams } from 'next/navigation';
import { BASE_URL } from '../page';
import FeedbackForm from './FeedbackForm';

import { useRouter, useParams } from 'next/navigation';
import { BASE_URL } from '../page';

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

  type User = {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    type: number;
  };

  const params = useParams();
  const router = useRouter();

  const [hasRSVP, setHasRSVP] = useState(false);
  const [isOwnEvent, setIsOwnEvent] = useState<boolean| null>(null);
  
  // Atendee List states
  const [alPopUp, setALPopUp] = useState(false);
  const [hasNoAttendees, setHasNoAttendees] = useState(false);

  const [eventID, setEventID] = useState<number>();
  const [attendeeIDList, setAttendeeIDList] = useState<number[]>([]);
  const [attendees, setAttendees] = useState<User[]>([]);
  const [feedback, setFeedback] =useState<Feedback[]>([]);

  type Feedback = {
    feedbackComment:String,
    feedbackRating:number, 
    feedbackEvent:number, 
    feedbackUser:number
  }

  
  // Diffreniating between organisers and users
  useEffect(()=>{
    const storedUser = sessionStorage.getItem('userData');
    if (storedUser) {
      const user = JSON.parse(storedUser);
      setIsOwnEvent(user.id === organiserID);
    } else {
      setIsOwnEvent(false);
    }
  },[organiserID])

  // Grab the event id from the url
  useEffect(()=>{
    setEventID(Number(id));
    axios.get(BASE_URL+"event/feedback/"+id).then((response)=>{
      console.log(response.data)
      setFeedback(response.data);
    });
  },[id])

  // Grab all the attendee ids given event id
  useEffect(()=>{
    if (id) {
      axios.get(BASE_URL + "rsvp/event/"+id).then((response)=>{
        console.log(response.data)
        setAttendeeIDList(response.data.RSVP_Attendee);
      })
    }
  },[])


  // Send attendee ids to recieve user details on each attendee
  function handleViewAL() {
    if (attendeeIDList.length > 0) {
      axios.get(BASE_URL + "user/list", {params:{ids: attendeeIDList}}).then((response)=>{
      console.log(response)
      setALPopUp(true)
      setAttendees(response.data)
    })
    } else {
      setHasNoAttendees(true);
      setALPopUp(true)
    }
  }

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

  if (isOwnEvent === null) {
  return null; 
  }

  return (
    <>

     {alPopUp === true && <div className='absolute w-[40%] h-3/4 rounded-2xl ml-120 mt-10 bg-[#133336] flex flex-col items-center jutify-center z-10'>
        <button onClick={()=>{setALPopUp(false)}} className='bg-black w-full text-lg px-1 py-1 font-bold text-white cursor-pointer'>Close</button>
        {hasNoAttendees ? <div className='text-white font-bold text-center w-full h-full flex items-center justify-center text-lg'> No Attendees At the Moment.</div>:
          <div className='bg-white w-[95%] h-[90%] flex flex-col gap-2 px-1 overflow-y-auto'>
              {attendees.map((a:User, i:number)=>(
                  <div key={i} className='hover:bg-gray-100 font-semibold hover:px-2 cursor-pointer w-full justify-between flex'><h1>{a.firstName} {a.lastName}</h1><h2 className='font-normal'>{a.email}</h2></div>
              ))}
          </div>
        }
     </div>}

      {/* Hero section */}
      <section className={styles.fullBleed}>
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
              <button onClick={()=>{handleViewAL()}} className={styles.rsvpBtn}>View Attendee list</button>
            }
            

          </div>
        </div>
      </section>

      {/* Body */}
      <section className={styles.body}>
        <div className={styles.titleBar}>
          <h1 className={styles.title}>{title}</h1>
          <button className={styles.galleryBtn} onClick={() => router.push(`/events/${id}/gallery`)}>
          Open Gallery
          </button>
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
        
        
         <div className='flex flex-col gap-2 overflow-y-auto'>
          <h1 className='flex text-2xl font-semibold text-[#133336]'>Event Feedback</h1>
          {feedback.map((feedback:Feedback, i:number)=>
            <div className="flex  flex-col w-1/3 h-fit p-2 border-2 rounded-lg border-[#133336] gap-2" key={i}>
              <div className='flex w-fit'>  Comment: {feedback.feedbackComment}</div>
              <div className='flex w-fit'>Rating: {feedback.feedbackRating}</div>
            </div> 
          )}


          </div>
    </section>
    <FeedbackForm eventID={Number(id)} />

  </>
  );
}
