"use client"
import React, { useEffect, useState } from 'react'

import { BASE_URL, mapRow, RawEvent } from "../page";

import EventCard , { Event } from '../components/EventCard';
import axios from 'axios';
import {useRouter} from 'next/navigation';

interface User {
  id: string | number;
  email: string;
  firstName: string;
  lastName: string;
  type: string;
}


const KEYWORD_OPTIONS = [
  "Conference",
  "Sports",
  "Workshop",
  "Seminar",
  "Meetup",
  "Networking",
  "Panel Discussion",
  "Fireside Chat",
  "Q&A Session",
  "Exhibition",
  "Launch Event",
  "Fundraiser",
  "Party",
  "Festival",
  "Hackathon",
  "Webinar",
  "Competition",
  "Tournament",
];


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

  const [inputKeywords, setInputKeywords] = useState<string[]>([]);
  const [isKeyEmpty, setIsKeyEmpty] = useState(false);

  //keyword box
  const toggleKeyword = (keyword: string) => {
      setInputKeywords((prev) =>
        prev.includes(keyword)
          ? prev.filter((k) => k !== keyword)
          : [...prev, keyword]
      );
    };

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
    keywords: inputKeywords,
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
    const newData ={
      ...formData,
      startTime: formData.startTime.substring(0, 5),
      endTime: formData.endTime.substring(0, 5),
      keywords:inputKeywords
    }
    // console.log(newData.keywords);
    // update UI flags
    setTitleValid(titleOk);
    setDescValid(descOk);
    setLocationValid(locOk);
    setTimeValid(timeOk);
    setDateValid(dateOk);
    setCapValid(capOk);
    setIsKeyEmpty(inputKeywords.length === 0);


    // proceed only if all valid
    if (titleOk && descOk && locOk && timeOk && dateOk && capOk && !isKeyEmpty && formData.organiserID !== -1) {
      axios.post(
        `${BASE_URL}events/create`,
        {
          ...formData,
          startTime: formData.startTime.substring(0, 5),
          endTime: formData.endTime.substring(0, 5),
        }
      ).then((response) => {
        // console.log(response);
        getOrganiserEvents(formData.organiserID);
        setFormData(prev=>({...prev, keywords:[]}));
        setInputKeywords([]);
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
    const titleOk = formData.name.trim() !== "";
    const descOk = formData.desc.trim() !== "";
    const locOk = formData.location.trim() !== "";
    const timeOk = formData.startTime !== "" && formData.endTime !== "" && checkStartEndTime();
    const dateOk = formData.startDate !== "" && formData.endDate !== "" && checkStartEndDate();
    const capOk = formData.capacity >= 10 && formData.capacity <= 1000;

    setTitleValid(titleOk);
    setDescValid(descOk);
    setLocationValid(locOk);
    setTimeValid(timeOk);
    setDateValid(dateOk);
    setCapValid(capOk);
    setIsKeyEmpty(inputKeywords.length === 0);
     const newData ={
      ...formData,
      startTime: formData.startTime.substring(0, 5),
      endTime: formData.endTime.substring(0, 5),
      keywords:inputKeywords
    }
    if (titleOk && descOk && locOk && timeOk && dateOk && capOk && !isKeyEmpty && formData.organiserID !== -1) {
      axios.put(BASE_URL + "event/edit/" + editID, newData).then((response)=>{
        getOrganiserEvents(formData.organiserID);
        setFormPopUp(false);
      }).catch((err) => {
          console.error(err);
      });
    }
  }

  function getOrganiserEvents(organiserID:number) {
    axios.get(BASE_URL + "events?organiserID=" + organiserID)
    .then((response)=>{
        // console.log(response.data);
        const dbEvents:Event[] = response.data.map(mapRow);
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

  const exportSingleEventToCSV = async (event: Event) => {
    if (!event?.id) {
      alert("Invalid event selected.");
      return;
    }

    try {
      // Fetch RSVP attendee IDs
      const rsvpRes = await axios.get(`${BASE_URL}rsvp/event/${event.id}`);
      const rsvpData = rsvpRes.data;

      const attendeeIds: number[] = rsvpData?.RSVP_Attendee || [];
      if (attendeeIds.length === 0) {
        alert("No RSVPs found for this event.");
        return;
      }

      // Fetch each user’s data
      const users = await Promise.all(
        attendeeIds.map(async (userId: number) => {
          const userRes = await axios.get(`${BASE_URL}user/${userId}`);
          return userRes.data;
        })
      );

      // Build attendee CSV (no quotes)
      const headers = ["ID", "Email", "First Name", "Last Name", "Type"];
      const rows = users.map((u: User) => [
        u.id,
        u.email,
        u.firstName,
        u.lastName,
        u.type,
      ]);

      const csvContent = [
        headers.join(","),        // Header row
        ...rows.map(r => r.join(",")), // Data rows
      ].join("\n");

      // Trigger download
      const blob = new Blob([csvContent], { type: "text/csv;charset=utf-8;" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = `${event.name.replace(/\s+/g, "_")}.csv`;
      a.click();
      URL.revokeObjectURL(url);

    } catch (err) {
      console.error("Error exporting attendees:", err);
      alert("Error exporting attendee list. Check console for details.");
    }
  };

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
              keywords: [],
              organiserID: organiserID
            });
            setInputKeywords([]);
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

              <div className='flex w-full gap-3 justify-center items-center'>
                {/* Category */}
                <div className='flex items-center justify-center h-fit w-fit gap-2'>
                  <label className='flex font-bold'>Category:</label>
                  <select id="category" onChange={handleFormInput} value={formData.category} className='flex border-2 rounded-md'>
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
                </div>

                 {/* Keywords */}
                <div className="w-full flex flex-col items-center space-y-2">
                  <label className="text-base font-semibold text-[#1C4A4D] flex gap-2 items-center">
                    Keywords: {isKeyEmpty === true && <h1 className='text-red-800 text-sm font-bold'>Must Choose at least one Keyword!</h1>}
                  </label>
                  <div className="flex flex-wrap gap-1.5 justify-center max-h-[120px] overflow-y-auto p-1">
                    {KEYWORD_OPTIONS.map((k) => {
                      const isSelected = inputKeywords.includes(k);
                      return (
                        <button
                          key={k}
                          type="button"
                          onClick={() => toggleKeyword(k)}
                          className={`px-2.5 py-1 rounded-full border text-xs font-medium transition
                            ${
                              isSelected
                                ? 'bg-[#2f8b8b] text-white border-[#2f8b8b]'
                                : 'bg-white text-slate-700 border-slate-300 hover:bg-slate-100'
                            }`}
                        >
                          {k}
                        </button>
                      );
                    })}
                  </div>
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
          {organiserEvents !== undefined && organiserEvents.map((e: Event, i: number) => (
            <div key={i} className='flex flex-col w-[45%] h-fit shrink-0 grow-0 items-center justify-center gap-2'>
              
              {/* EventCard */}
              <div className='flex flex-col w-full h-full'>
                <EventCard e={e} />
              </div>

              {/* Buttons container */}
              <div className="flex flex-col w-full h-fit gap-1 items-center">
                {/* Edit */}
                <button 
                  onClick={() => { setEditOn(true); setEditID(e.id); setInputKeywords(e.keywords); setFormData(e); setFormPopUp(true) }} 
                  className='cursor-pointer bg-[#133336] hover:bg-[#4C7C7E] rounded-full text-white w-full text-center py-1 font-bold pb-2'
                >
                  Edit
                </button>

                {/* Export as CSV */}
                <button
                  onClick={() => exportSingleEventToCSV(e)}
                  className='cursor-pointer bg-[#007B83] hover:bg-[#4C7C7E] rounded-full text-white w-full text-center py-1 font-bold pb-2'
                >
                  Export as CSV
                </button>

                {/* Delete */}
                <button
                  onClick={() => { setDeletePopUp(true); setDeleteID(e.id) }}
                  className='flex cursor-pointer text-center bg-red-700 hover:bg-red-800 rounded-full justify-center items-center px-2 font-bold text-white w-2/3 h-8'
                >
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
              <button onClick={handleDeleteEvent} className='bg-red-900 px-5 py-2 rounded-full cursor-pointer'>Yes</button>
              <button onClick={() => { setDeletePopUp(false) }} className='bg-[#133336] px-5 py-2 rounded-full cursor-pointer'>No</button>
            </div>
          </div>
        </div>
      )}

    </div>
  )
}
