"use client"
import React, { useEffect, useState } from 'react'

import { BASE_URL, RawEvent } from "../page";
import EventCard , { Event } from '../components/EventCard';
import axios from 'axios';
import {useRouter} from 'next/navigation';

export default function OrganiserPage() {

  // Holds the organiser events
  const [organiserEvents, setOrganiserEvents] = useState<Event[]>();
  const router = useRouter();
  const [formPopUp, setFormPopUp] = useState(false);

  // organiser ID
  const [organiserID, setOrganiserID] = useState<number>(-1);

  // Editing and deleting Popups
  const [deletePopUp, setDeletePopUp] = useState(false);
  const [editPopUp, setEditPopUp] = useState(false);

  //ID for deleting and editing
  const [deleteID, setDeleteID] = useState<number>();
  const [editID, setEditID] = useState<number>();
  const [editOn, setEditOn] = useState(false); 

  // Input Validation Usestates
  const [titleValid, setTitleValid] = useState(true);
  const [descValid, setDescValid] = useState(true);
  const [locationValid, setLocationValid] = useState(true);
  const [dateValid, setDateValid] = useState(true);
  const [timeValid, setTimeValid] = useState(true);
  const [capValid, setCapValid] = useState(true);

  // Event Creation Form Data
  const stringToTime = (time: string) =>
    time.split(':').reduce((acc, part) => acc * 60 + Number(part), 0);

  const nowISO = new Date().toISOString();
  const [formData, setFormData] = useState<Event>({
    id: 0,
    name: '',
    desc: '',
    startDate: nowISO.split("T")[0],
    endDate: nowISO.split("T")[0],
    startTime: nowISO.split("T")[1].substring(0, 8),
    endTime: nowISO.split("T")[1].substring(0, 8),
    location: "",
    capacity: 10,
    category: "Technology",
    keywords: ["Conference"],
    organiserID: -1
  });

  const handleFormInput = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>
  ) => {
    const { id, value } = e.target;
    // console.log(id, value);
    setFormData(prev => ({
      ...prev,
      [id]:
        id === "keywords" ? [value] : value
    }));
  };

  const checkStartEndDate = () => {
    const start = new Date(formData.startDate + "T" + formData.startTime);
    const end = new Date(formData.endDate + "T" + formData.endTime);
    const today = new Date().setHours(0, 0, 0, 0); // midnight
    return start.getTime() >= today && end > start;
  };

  const checkStartEndTime = () => {
    const start = new Date(formData.startDate + "T" + formData.startTime);
    const end = new Date(formData.endDate + "T" + formData.endTime);
    const now = new Date();
    return start >= now && start.getTime() < end.getTime();
  };

  function handleCreateEvent() {
    // compute booleans first (avoid async state read issues)
    const titleOk = formData.name.trim() !== "";
    const descOk = formData.desc.trim() !== "";
    const locOk = formData.location.trim() !== "";
    const timeOk = formData.startTime !== "" && formData.endTime !== "" && checkStartEndTime();
    const dateOk = formData.startDate !== "" && formData.endDate !== "" && checkStartEndDate();
    const capOk = formData.capacity >= 10 && formData.capacity <= 1000;

    // update UI flags
    setTitleValid(titleOk);
    setDescValid(descOk);
    setLocationValid(locOk);
    setTimeValid(timeOk);
    setDateValid(dateOk);
    setCapValid(capOk);


    // proceed only if all valid
    if (titleOk && descOk && locOk && timeOk && dateOk && capOk && formData.organiserID !== -1) {
      axios.post(
        "http://localhost:8080/api/events/create",
        {
          ...formData,
          startTime: formData.startTime.substring(0, 5),
          endTime: formData.endTime.substring(0, 5),
        }
      ).then((response) => {
        // console.log(response);
        getOrganiserEvents(formData.organiserID);
        setFormPopUp(false);
      }).catch((err) => {
        console.error(err);
      });
    }
  }


  function handleDeleteEvent() {

    if (deleteID) {
      axios.delete(BASE_URL + "event/delete/"+deleteID).then((response)=>{
        // console.log(response);
        // getOrganiserEvents(formData.organiserID);
        // optimised solution
        setOrganiserEvents(prev=>prev ? prev.filter(event=>event.id !== deleteID) : []);
        setDeletePopUp(false);
      }).catch((err) => {
        console.error(err);
      });
    }

  }

  function handleEditEvent() {

    // console.log(formData);

    axios.put(BASE_URL + "event/edit/" + editID, {...formData, keywords:formData.keywords}).then((response)=>{
      // console.log(response);
      getOrganiserEvents(formData.organiserID);
      setFormPopUp(false);
    }).catch((err) => {
        console.error(err);
    });

  }

  function getOrganiserEvents(organiserID:number) {
    axios.get(BASE_URL + "events?organiserID=" + organiserID)
    .then((response)=>{
        // console.log(response.data);
        const dbEvents:Event[] = response.data.map((raw_event:RawEvent):Event=>(
          {
            id:raw_event.Event_ID,
            name:raw_event.Event_Name,
            startDate:new Date(raw_event.Event_StartDateTime*1000).toISOString().split("T")[0],
            startTime: new Date(raw_event.Event_StartDateTime*1000).toISOString().split("T")[1].substring(0, 5),
            desc:raw_event.Event_Description,
            organiserID:raw_event.Event_OrganiserID,
            endDate:new Date(raw_event.Event_EndDateTime*1000).toISOString().split("T")[0],
            endTime: new Date(raw_event.Event_EndDateTime*1000).toISOString().split("T")[1].substring(0, 5),
            category:raw_event.Event_Category,
            keywords:[raw_event.Event_Keywords],
            location:raw_event.Event_Location,
            capacity:raw_event.Event_Capacity
          }));

        setOrganiserEvents(dbEvents);
    })
  }

  // Lock body scroll while any modal is open
  useEffect(() => {
    const anyOpen = formPopUp || deletePopUp;
    document.body.style.overflow = anyOpen ? 'hidden' : '';
    return () => { document.body.style.overflow = ''; };
  }, [formPopUp, deletePopUp]);


  useEffect(()=>{
    const organiserStr = sessionStorage.getItem('userData');
    if (organiserStr != null) {
        const organiser = JSON.parse(organiserStr);
        if (organiser.type === 1) {
          setOrganiserID(organiser.id)
          setFormData(prev=>({...prev, organiserID: organiser.id}));    
          getOrganiserEvents(organiser.id);
        } else {
          console.log("Register as an Organiser");
          router.push("/login")
        }
    }else{
      console.log("Not Logged in");
      router.push("/login")
    }

  },[])

  return (
    <div className='relative h-full w-full bg-white flex flex-col items-center gap-10 justify-center'>
      
      {/* Create a new event Button */}
      <div className='absolute w-full justify-start pl-10 top-20'>
        <button
          onClick={() => { 
            setFormPopUp(true);
            setFormData({
              id: 0,
              name: '',
              desc: '',
              startDate: nowISO.split("T")[0],
              endDate: nowISO.split("T")[0],
              startTime: nowISO.split("T")[1].substring(0, 8),
              endTime: nowISO.split("T")[1].substring(0, 8),
              location: "",
              capacity: 10,
              category: "Technology",
              keywords: ["Conference"],
              organiserID: organiserID
            });
            setEditOn(false);
          }}
          className="flex justify-center bg-[#4C7C7E] rounded-lg text-white cursor-pointer py-3 text-xl w-1/7">
          Create New Event
        </button>
      </div>

      {/* Create Event Modal */} 
      {formPopUp === true && (
        <div
          role="dialog"
          aria-modal="true"
          className='fixed inset-0 z-[9999] flex w-screen h-screen justify-center items-center bg-black/30 backdrop-blur-sm'>
          <div className='relative flex flex-col w-[80vw] h-[80vh] bg-white rounded-md border-[#133336] border-2 p-2 shadow-xl'>
            {/* Button to close the form */}
            <button
              onClick={() => { setFormPopUp(false) }}
              className='absolute right-3 top-3 bg-black flex text-white rounded-full px-3 py-2 cursor-pointer w-fit'>
              Close
            </button>

            {/* Create Event Form */}
            <form className='flex flex-col w-full h-full text-[#1C4A4D] justify-start mt-10 gap-7'>
              {/* Location and Title input Fields */}
              <div className='flex gap-20 w-full items-center'>
                <div className='flex flex-col w-fit gap-1'>
                  <div className='flex gap-3 items-center'>
                    <label className='font-bold'>Title:</label>
                    {titleValid === false && <div className='text-red-800 text-sm font-bold'>Title Cannot Be Empty!</div>}
                  </div>
                  <input id="name" value={formData.name} onChange={handleFormInput} className='border-2 px-2 w-fit rounded-md' />
                </div>

                <div className='flex flex-col w-fit gap-2'>
                  <div className='flex gap-3 items-center'>
                    <label className='font-bold'>Location:</label>
                    {locationValid === false && <div className='text-red-800 text-sm font-bold'>Location Cannot Be Empty!</div>}
                  </div>
                  <input id="location" value={formData.location} onChange={handleFormInput} className='border-2 w-fit px-2 rounded-md' />
                </div>

                <div className='flex flex-col w-fit gap-2'>
                  <div className='flex gap-3 items-center'>
                    <label className='font-bold'>Max Capacity:</label>
                    {capValid === false && <div className='text-red-800 text-sm font-bold'>Invalid capacity: must be between 10 and 1000.</div>}
                  </div>
                  <input
                    id='capacity'
                    max={1000}
                    min={10}
                    onChange={handleFormInput}
                    type="number"
                    className='border-2 w-30 text-center rounded-md'
                    value={formData.capacity}/>
                </div>
              </div>

              {/* Description input field */}
              <div className='flex flex-col w-full gap-2'>
                <div className='flex gap-3'>
                  <label className='font-bold items-center'>Description:</label>
                  {descValid === false && <div className='text-red-800 text-md font-bold'>Description Cannot Be Empty!</div>}
                </div>
                <textarea value={formData.desc} maxLength={450} id="desc" onChange={handleFormInput} className='border-2 px-2 rounded-md w-full h-35 resize-none' />
              </div>

              <div className='flex w-full gap-3'>
                {/* Category */}
                <label className='font-bold'>Category:</label>
                <select id="category" onChange={handleFormInput} value={formData.category} className='border-2 rounded-md'>
                  <option>Technology</option>
                  <option>Music</option>
                  <option>Career</option>
                  <option>Health & Wellness</option>
                  <option>Outdoor Activities</option>
                  <option>Education</option>
                  <option>Travel</option>
                  <option>Food</option>
                  <option>Arts</option>
                </select>

                {/* Keyword */}
                <div className="ml-20 flex w-full gap-2">
                  <div className='flex gap-3 items-center'>
                    <label className='font-bold'>Event Keyword:</label>
                  </div>
                  <select id="keywords" onChange={handleFormInput} value={formData.keywords.at(0)} className="border-2 rounded-md">
                    <option>Conference</option>
                    <option>Sports</option>
                    <option>Workshop</option>
                    <option>Seminar</option>
                    <option>Meetup</option>
                    <option>Networking</option>
                    <option>Panel Discussion</option>
                    <option>Fireside Chat</option>
                    <option>Q&amp;A Session</option>
                    <option>Exhibition</option>
                    <option>Fair / Expo</option>
                    <option>Launch Event</option>
                    <option>Fundraiser</option>
                    <option>Party</option>
                    <option>Celebration</option>
                    <option>Gala</option>
                    <option>Award Ceremony</option>
                    <option>Social Gathering</option>
                    <option>Retreat</option>
                    <option>Hackathon</option>
                    <option>Open Mic</option>
                    <option>Webinar</option>
                    <option>Livestream</option>
                    <option>Pop-up</option>
                    <option>Festival</option>
                    <option>Competition</option>
                    <option>Tournament</option>
                  </select>
                </div>
              </div>

              {/* Date and Time input fields */}
              <div className='flex flex-col w-full gap-2'>
                <div className='flex gap-3'>
                  {dateValid === false && timeValid === true && <div className='text-red-800 text-sm font-bold'>Date is Invalid</div>}
                  {timeValid === false && dateValid === true && <div className='text-red-800 text-sm font-bold'>Time is Invalid</div>}
                  {timeValid === false && dateValid === false && <div className='text-red-800 text-sm font-bold'>Time and Date is Invalid</div>}
                </div>
                <div className='flex justify-start w-full h-fit items-center gap-10 '>
                  <div className='flex flex-col gap-2'>
                    <label className='font-bold'>Start Date &amp; Time</label>
                    <input
                      id="startDate"
                      min={new Date().toISOString().split("T")[0]}
                      onChange={handleFormInput}
                      type='date'
                      value={formData.startDate.toString()}
                      className='border-2 px-2 rounded-md'
                    />
                    <input
                      id="startTime"
                      onChange={handleFormInput}
                      type='time'
                      step={60}
                      value={formData.startTime.toString().substring(0, 5)}
                      className='border-2 px-2 rounded-md'
                    />
                  </div>
                  <p className='flex font-bold text-4xl h-full items-center mt-4'>:</p>
                  <div className='flex flex-col gap-2'>
                    <label className='font-bold'>End Date &amp; Time</label>
                    <input
                      id="endDate"
                      min={new Date().toISOString().split("T")[0]}
                      onChange={handleFormInput}
                      type='date'
                      value={formData.endDate.toString()}
                      className='border-2 px-2 rounded-md'
                    />
                    <input
                      id="endTime"
                      onChange={handleFormInput}
                      type='time'
                      step={60}
                      value={formData.endTime.toString().substring(0, 5)}
                      className='border-2 px-2 rounded-md'
                    />
                  </div>
                </div>
              </div>
            </form>

            <button
              onClick={editOn ? handleEditEvent : handleCreateEvent}
              className='bg-[#133336] flex justify-center hover:bg-[#0D2224] font-bold text-white rounded-full px-3 py-2 cursor-pointer w-full'>
              Confirm
            </button>
          </div>
        </div>
      )}

      <div className='font-bold text-4xl text-[#285F6B] w-full flex items-center pt-4 justify-center'>Your Events</div>

      {/* Organizers Events Display */}
      <div className='flex flex-col w-1/2 h-full'>
        <div className='w-full h-full flex flex-wrap p-2 items-center gap-10 overflow-y-auto'>
          {organiserEvents !== undefined && organiserEvents.map((e:Event,i:number) => (
            <div key={i} className='flex flex-col w-[45%] h-fit shrink-0 grow-0 items-center justify-center gap-2'>
              {/* EventCard */}
              <div className='flex flex-col w-full h-full'>
                <EventCard e={e} />
              </div>

              {/* buttons container */}
              <div className="flex flex-col w-full h-fit gap-1 items-center">
                <button onClick ={()=>{setEditOn(true); setEditID(e.id); setFormData(e); setFormPopUp(true)}} className='cursor-pointer bg-[#133336] hover:bg-[#4C7C7E] rounded-full text-white w-full text-center py-1 font-bold pb-2'>Edit</button>
                <button
                  onClick={() => {setDeletePopUp(true); setDeleteID(e.id)}}
                  className='flex cursor-pointer text-center bg-red-700 hover:bg-red-800 rounded-full justify-center items-center px-2 font-bold text-white w-2/3 h-8'>
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Delete confirmation dialog */}
      {deletePopUp === true && (
        <div
          role="dialog"
          aria-modal="true"
          className='fixed inset-0 z-[9999] flex h-screen w-screen justify-center items-center backdrop-blur-md bg-black/30'>
          <div className='bg-white rounded-md border-2 border-[#133336] flex flex-col gap-7 p-2 w-[25vw] h-[25vh] items-center justify-center shadow-xl'>
            <p className='text-lg font-bold text-[#133336] text-center'>
              Are You Sure You Want To Delete This Event?
            </p>

            <div className='flex gap-10 text-white'>
              <button onClick = {handleDeleteEvent}className='bg-red-900 px-5 py-2 rounded-full cursor-pointer'>Yes</button>
              <button onClick={() => { setDeletePopUp(false) }} className='bg-[#133336] px-5 py-2 rounded-full cursor-pointer'>No</button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
