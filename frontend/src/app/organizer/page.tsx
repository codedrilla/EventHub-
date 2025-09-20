"use client"
import React, { useEffect, useState } from 'react'
import {BASE_URL, events} from "../page";
import EventCard from '../components/EventCard';
import axios from 'axios';
export default function OrganiserPage() {

  //Event Object
  type Event = {
    name:string, 
    desc:string, 
    startDate:string,
    endDate:string,
    startTime:string,
    endTime:string,
    location:string,
    capacity:number,
    category:string,
    keywords:Array<string>,
    organiserID:string
  }
  
  const [openPopUp, setOpenPopUp] = useState(false);
  const [deletePopUp, setDeletePopUp] = useState(false);

  //Input Validation Usestates
  const [titleValid, setTitleValid] = useState(true)
  const [descValid, setDescValid] = useState(true);
  const [locationValid, setLocationValid] = useState(true);
  const [dateValid, setDateValid] = useState(true)
  const [timeValid, setTimeValid] = useState(true)
  const [capValid, setCapValid] = useState(true);

  // Event Creation Form Data

  const stringToTime = (time:string) =>{
    time.split(':').reduce((accumulator, stringPart) => accumulator * 60 + Number(stringPart), 0)};


  const [formData, setFormData] = useState<Event>(
    {
      name : '',
      desc: '',
      startDate : new Date().toISOString().split("T")[0],
      endDate : new Date().toISOString().split("T")[0], //from the ISOstring get only date
      startTime: new Date().toISOString().split("T")[1].substring(0,8), // from the ISOstring get only the time in HH:MM:SS format
      endTime: new Date().toISOString().split("T")[1].substring(0,8),
      location:"",
      capacity:10,
      category:"Technology",
      keywords:["Conference"],
      organiserID: '1'
    }
  );

  const handleFormInput = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>)=>{
    setFormData(prev => ({
      ...prev,
      [e.target.id]: e.target.id ==="keywords"?[e.target.value]: e.target.value
    }))
  }
  

  const checkStartEndDate = ()=>{
    const start = new Date(formData.startDate + "T" + formData.startTime);
    const end = new Date(formData.endDate + "T"+formData.endTime);
    const today  = new Date().setHours(0,0,0,0); //12:00:00 am
    return start.getTime() >= today && end > start; 
  }

  const checkStartEndTime = ()=>{
    const start = new Date(formData.startDate + "T" + formData.startTime);
    const end = new Date(formData.endDate + "T"+formData.endTime);
    const today = new Date();
    return start>=today && start.getTime() < end.getTime();
  }


  function handleCreateEvent()  {
    // simple input validation

    setTitleValid(formData.name !== "");
    setDescValid(formData.desc !== "");
    setLocationValid(formData.location !== "");
    setTimeValid(formData.startTime !== "" && formData.endTime !=="" && checkStartEndTime())
    setDateValid(formData.startDate !== "" && formData.endDate!=="" && checkStartEndDate());
    
    const val = Number(formData.capacity);
    setCapValid(val <= 1000  && val>=10 );

    if(!([titleValid, descValid, locationValid, timeValid, dateValid, capValid].some(x=>x===false))){
      
    axios.post(BASE_URL + "events/create", {...formData, startTime: formData.startTime.substring(0,5), endTime:formData.endTime.substring(0,5)
      }).then(
        (response)=>{
          console.log(response);
        })
    }
    

  }


  
  return (
    <div className='relative h-full w-full bg-white flex flex-col items-center gap-10 justify-center'>

      
      {/* Create a new event Button  */}
       <div className='absolute w-full justify-start pl-10 top-20'>
        <button onClick = {()=>{setOpenPopUp(true)}} className ="flex justify-center bg-[#4C7C7E] rounded-lg text-white cursor-pointer  py-3 text-xl w-1/7">Create New Event</button>
       </div>
       
       {openPopUp === true &&
       <div className='flex w-screen h-screen justify-center items-center backdrop-blur-sm absolute'>
        <div className= 'flex flex-col w-[80vw] h-[80vh] bg-white rounded-md border-[#133336] border-2 p-2'>
          
          {/* Button to close the form */}
          <button onClick = {()=>{setOpenPopUp(false)}} className='bg-black flex text-white rounded-full px-3 py-2 cursor-pointer w-fit'>Close</button>
          
          {/* Create Event Form */}
          <form className='flex flex-col w-full h-full text-[#1C4A4D] justify-start mt-10 gap-7'>

            {/* Location and Title input Fields */}
            <div className='flex gap-20 w-full items-center'>

              <div className='flex flex-col w-fit gap-1'> 
                  <div className='flex gap-3 items-center'>
                    <label className='font-bold'>Title:</label>
                    {titleValid === false && <div className='text-red-800 text-sm font-bold'>Title Cannot Be Empty!</div>}
                </div>
                <input id = "name" onChange={handleFormInput} className='border-2 px-2 w-fit rounded-md'/>
              </div>

              <div className='flex flex-col w-fit gap-2'>
                <div className='flex gap-3 items-center'>
                   <label className='font-bold'>Location:</label>
                    {locationValid === false && <div className='text-red-800 text-sm font-bold'>Location Cannot Be Empty!</div>}
                </div>
                <input id = "location" onChange={handleFormInput} className='border-2 w-fit px-2 rounded-md'/>
              </div>

              <div className='flex flex-col w-fit gap-2'>
                  <div className='flex gap-3 items-center'>
                    <label className='font-bold'>Max Capacity:</label>
                    {capValid === false && <div className='text-red-800 text-sm font-bold'>Invalid capacity: must be between 10 and 1000.</div>}
                  </div>
                  <input id='capacity' max={100} onChange={handleFormInput} type="number" min="10" className='border-2 w-30 text-center rounded-md' value={formData.capacity}/>
              </div>
              
            </div>

            {/* Description input field */}
            <div className='flex flex-col w-full gap-2'>
              <div className='flex gap-3'>
                   <label className='font-bold items-center'>Description:</label>
                   {descValid === false && <div className='text-red-800 text-md font-bold'>Description Cannot Be Empty!</div>}
              </div>
              <textarea maxLength={450} id = "desc" onChange={handleFormInput} className='border-2 px-2 rounded-md w-full h-35 resize-none'/>
            </div>

         
            <div className='flex w-full gap-3'> 
                {/* Category */}
                <label className='font-bold'>Category:</label>
                <select id="category" onChange ={handleFormInput} value={formData.category} className='border-2 rounded-md'>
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
                <div className = "ml-20 flex w-full gap-2">
                    <div className='flex gap-3 items-center'>
                        <label className='font-bold'>Event Keyword:</label>
                    </div>
                    <select id="keywords" onChange={handleFormInput} value={formData.keywords.at(0)} className = "border-2 rounded-md">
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
                {dateValid === false && timeValid === true && <div className='text-red-800 text-sm font-bold'>Date is Invalid</div> }
                {timeValid === false && dateValid === true && <div className='text-red-800 text-sm font-bold'>Time is Invalid</div> }
                {timeValid === false && dateValid === false && <div className='text-red-800 text-sm font-bold'>Time and Date is Invalid</div>}
              </div>
              <div className='flex justify-start w-full h-fit items-center gap-10 '>
                  <div className='flex flex-col gap-2'>
                   <label className='font-bold'>Start Date &amp; Time</label>
                   <input id="startDate" min={new Date().toISOString().split("T")[0]} onChange={handleFormInput} type='date' value={formData.startDate.toString()} className='border-2 px-2 rounded-md'/> 
                   <input id="startTime" onChange={handleFormInput} type='time' step={60} value={formData.startTime.toString().substring(0,5)} className='border-2 px-2 rounded-md'/>
                  </div>
                  <p className='flex font-bold text-4xl h-full items-center mt-4'>:</p>
                  <div className='flex flex-col gap-2'>
                    <label className='font-bold'>End Date &amp; Time</label>
                    <input id="endDate" min={new Date().toISOString().split("T")[0]} onChange={handleFormInput} type='date' value={formData.endDate.toString()} className='border-2 px-2 rounded-md'/>
                    <input  id="endTime" onChange={handleFormInput} type='time' step={60} value={formData.endTime.toString().substring(0,5)} className='border-2 px-2 rounded-md'/>
                  </div>
              </div>
            </div>

          </form>
        
          <button onClick = {()=>{handleCreateEvent()}} className='bg-[#133336] flex justify-center hover:bg-[#0D2224] font-bold text-white rounded-full px-3 py-2 cursor-pointer w-full'>Confirm</button>
         </div>  
        </div>
       }

      
      
      <div className='font-bold text-4xl text-[#285F6B] w-full flex items-center justify-center'>Your Events</div> 
      {/* Organizers Events  Display */}
      <div className='w-[60%] h-[60%] flex gap-10'>
            {events.map((e) => (
              <div key={e.id} className=' flex flex-col w-1/2 h-full items-center justify-center gap-2'>
                  
                {/* EventCard  */}
                <div className='flex flex-col w-full h-full'>
                  <EventCard e={e} />
                </div>
                
                {/* buttons container */}
                <div className="flex flex-col w-full h-fit gap-1 items-center">
                  <button className='cursor-pointer bg-[#133336] hover:bg-[#4C7C7E] rounded-full text-white w-full text-center py-1 font-bold pb-2'>Edit</button>
                  <button onClick = {()=>(setDeletePopUp(true))} className='flex cursor-pointer text-center bg-red-700 hover:bg-red-800 rounded-full justify-center items-center px-2 font-bold text-white w-2/3 h-8'>Delete</button>
                </div>
              </div>))}
      </div>

      {/* Display confirmation message when deleting event  */}
      {deletePopUp === true && <div className='flex absolute h-screen w-screen justify-center items-center backdrop-blur-md'>
        
          <div className='bg-white rounded-md border-2 border-[#133336] flex flex-col gap-7 p-2 w-[25vw] h-[25vh] items-center justify-center'>

              <p className='text-lg font-bold text-[#133336] text-center'>Are You Sure You Want To Delete This Event?</p>
              
              <div className='flex gap-10 text-white'>
                <button className='bg-red-900 px-5 py-2 rounded-full cursor-pointer'>Yes</button>
                <button onClick = {()=>{setDeletePopUp(false)}} className='bg-[#133336] px-5 py-2 rounded-full cursor-pointer'>No</button>
              </div>

          </div>
      </div>}    
              
    
   </div>
  )
}
