"use client"
import Image from "next/image";
import styles from "../styles/Navbar.module.css";
import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { BASE_URL, RawEvent } from "../page";
import axios from "axios";

export default function Navbar() {
  const router = useRouter();

  const [open, setOpen] = useState(false);

  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [logOutDD, setLogOutDD] = useState(false);
  const [logOutSuccess, setLogoutSuccess] = useState(false);
  const [userID, setUserID] = useState<number| null>(null);

  const [eventID, setEventID] = useState<number[]>([]);
  const [events, setEvents] = useState<RawEvent>();
  const [hasRSVP, setHasRSVP] = useState(false);

  
  function handleLogOut() {
      sessionStorage.clear();
      setLogoutSuccess(true);
      setTimeout(() => {
          setLogoutSuccess(false);
          setLogOutDD(false);
          router.push("/login")
        }, 2000)   
  }

  async function handleGetMyRSVP() {
    if (userID != null) {
      try {
        // Grab Event IDs
        const eventIDRes = await axios.get(`${BASE_URL}rsvp/user/${userID}`);
        const eventids: number[] = eventIDRes.data.RSVP_Event;
        setEventID(eventids);

        // console.log("These are the event ids: " + eventids);

        if (eventids && eventids.length > 0) {
          // Grab Event Details Given Event IDs
          setHasRSVP(true);
          axios.get(`http://localhost:8080/api/event?id=${eventids.at(0)}`).then((response)=>{
            console.log(response)
            setEvents(response.data)
           });

        } else {
            setHasRSVP(false);
        }

      } catch (err) {
        console.error("Error:", err)
      }
    }
  }

  useEffect(()=>{
    const storedUser = sessionStorage.getItem("userData");
    if (storedUser != null) {
       const user = JSON.parse(storedUser);
       setIsLoggedIn(true);
       setUserID(user.id);
    } 
  },[])
  

  return (
    <header className={styles.header}>

     {/* Registration is Successful Message Display */}
      {logOutSuccess === true && 
        <div className="fixed inset-0 flex items-center justify-center backdrop-blur-sm p-4 z-50">
              <div className="bg-red-800/90 px-6 py-4 rounded-xl text-white text-2xl font-semibold text-center shadow-md">
                  Logging Out
              </div>
      </div>}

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
            onClick={()=>{setOpen(!open); handleGetMyRSVP()}}
          >
            <svg width="26" height="26" viewBox="0 0 24 24" aria-hidden="true">
              <path
                d="M12 22a2.5 2.5 0 0 0 2.45-2h-4.9A2.5 2.5 0 0 0 12 22Zm7-6V11a7 7 0 1 0-14 0v5l-2 2v1h18v-1Z"
                fill="#1f2937"
              />
            </svg>
          </button>


      {/* Profile Button */}
       <div className="flex flex-col items-center justify-center relative">
        <button aria-label="Profile" className={styles.iconBtn} onClick={()=>{
          const storedUser = sessionStorage.getItem("userData");
          setIsLoggedIn(!!storedUser);
          setLogOutDD(!logOutDD);
          }}>
          <svg width="30" height="30" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M12 12a5 5 0 1 0-5-5 5 5 0 0 0 5 5Zm0 2c-5 0-8 2.5-8 5v1h16v-1c0-2.5-3-5-8-5Z" fill="#1f2937"/>
          </svg>
        </button>

        {/* Profile Button PopUp */}
        {logOutDD === true && <div className="absolute bg-[#285F6B] w-[10vw] h-[12vh] flex flex-col items-center justify-center gap-2 mt-30 mr-20 rounded-md">
          {isLoggedIn ? 
            <div className="flex flex-col gap-2">
            <button className="bg-white rounded-full px-3 font-semibold py-1 cursor-pointer">Profile</button>
            <button onClick={()=>{handleLogOut()}} className="bg-white rounded-full px-3 font-semibold py-1 cursor-pointer">Logout</button> 
            </div> 
            :
            <button onClick={()=>{setLogOutDD(false); router.push("/login")}} className="bg-white rounded-full px-3 font-semibold py-1 cursor-pointer">Login/Signup</button> 
          }       
        </div>}
        </div> 


        {/*Notification Dropdown*/}
        {open && (
            <div className={styles.notifPanel}>
              <h4 className={styles.panelTitle}>My RSVPs</h4>
              <ul className={styles.simpleList}>
                <li className={styles.emptyHint}>
                  {isLoggedIn ? 
                    <div>
                      {hasRSVP ? <div>{events?.Event_Name}, {events?.Event_Location}</div> : <div>You Have not RSVP'd to an Event</div>}
                        
                    </div> 
                    : 
                    <div>Please Login First</div>}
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
