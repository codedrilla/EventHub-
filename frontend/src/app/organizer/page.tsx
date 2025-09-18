"use client"
import React, { useEffect, useState } from 'react'
import {events} from "../page";
import EventCard from '../components/EventCard';
import axios from 'axios';
export default function page() {

  //Event Object
  type Event = {
    title:String, 
    description:String, 
    date:String,
    time:String,
    location:String,
    attendees:Array<String>, 
    organiserId:String
  }
  
  const [openPopUp, setOpenPopUp] = useState(false);
  const [deletePopUp, setDeletePopUp] = useState(false);

  //Input Validation Usestates
  const [titleValid, setTitleValid] = useState(true)
  const [descValid, setDescValid] = useState(true);
  const [locationValid, setLocationValid] = useState(true);
  const [dateValid, setDateValid] = useState(true)
  const [timeValid, setTimeValid] = useState(true)

  // Event Creation Form Data
  const [formData, setFormData] = useState<Event>(
    {
      title : '',
      description: '',
      date : new Date().toISOString().split("T")[0].toString(), //from the ISOstring get only date
      time: new Date().toISOString().split("T")[1].substring(0,8).toString(), // from the ISOstring get only the time in HH:MM:SS format
      location:"",
      attendees: [],
      organiserId: '1'
    }
  );

  const handleFormInput = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>)=>{
    if (e.target.id === 'date'){
      console.log(isDateValid(e.target.value));
    }
    
    setFormData(prev => ({
      ...prev,
      [e.target.id]: e.target.value
    }))
  }
  

  const isDateValid = (date:string)=>{
    // ensure that the date entered by the user is not smaller than (a date in the past) today 
    // this function only compares the date part of the date as the two inputs for date and time are separate
    return new Date(date).setHours(0,0,0,0) >= new Date().setHours(0,0,0,0);
  }


  function handleCreateEvent()  {
    // simple input validation
    if (formData.title === ""){
        setTitleValid(false);
    } else {
        setTitleValid(true);
    }
    if (formData.description === "") {
        setDescValid(false);
    } else {
        setDescValid(true);
    }
    if (formData.location === "") {
        setLocationValid(false);
    } else {
        setLocationValid(true);
    }
    if (formData.date === "" || !isDateValid(formData.date.toString())) {

        setDateValid(false);
    } else {
        setDateValid(true);
    }
    if (formData.time === "") {
        setTimeValid(false);
    } else {
        setTimeValid(true);
    }
    
    // axios.post("create_event", formData).then((response)=>{console.log(response);})


  }

  
  
  return (
    <div className='relative h-full w-full bg-white flex flex-col items-center gap-10 justify-center'>

      
      {/* Create a new event Button  */}
       <div className='absolute w-full justify-start pl-10 top-20'>
        <button onClick = {()=>{setOpenPopUp(true)}} className ="flex justify-center bg-[#4C7C7E] rounded-lg text-white cursor-pointer  py-3 text-xl w-1/7">Create New Event</button>
       </div>
       
       {openPopUp === true &&
       <div className='flex w-screen h-screen justify-center items-center backdrop-blur-sm absolute'>
        <div className= 'flex flex-col w-[50vw] h-[80vh] bg-white rounded-md border-[#133336] border-2 p-2'>
          
          {/* Button to close the form */}
          <button onClick = {()=>{setOpenPopUp(false)}} className='bg-black flex text-white rounded-full px-3 py-2 cursor-pointer w-fit'>Close</button>
          
          {/* Create Event Form */}
          <form className='flex flex-col w-full h-full text-lg text-[#1C4A4D] justify-start mt-10 gap-7'>

            {/* Location and Title input Fields */}
            <div className='flex gap-20'>
              <div title="title" className='flex flex-col w-fit gap-2'> 
                  <div className='flex gap-3'>
                    <label className='font-bold'>Title:</label>
                    {titleValid === false && <div className='text-red-800 text-lg font-bold'>Title Cannot Be Empty!</div>}
                </div>
                <input id = "title" onChange={handleFormInput} className='border-2 px-2 rounded-md'/>
              </div>

              <div title="location" className='flex flex-col w-fit gap-2'>
                <div className='flex gap-3'>
                   <label className='font-bold'>Location:</label>
                    {locationValid === false && <div className='text-red-800 text-lg font-bold'>Location Cannot Be Empty!</div>}
                </div>
                <input id = "location" onChange={handleFormInput} className='border-2 px-2 rounded-md'/>
              </div>
            </div>

            {/* Description input field */}
            <div title="description" className='flex flex-col w-full gap-2'>
              <div className='flex gap-3'>
                   <label className='font-bold'>Description:</label>
                   {descValid === false && <div className='text-red-800 text-lg font-bold'>Description Cannot Be Empty!</div>}
              </div>
              <textarea id = "description" onChange={handleFormInput} className='border-2 px-2 rounded-md w-full h-40 resize-none'/>
            </div>
          
          {/* Date and Time input fields */}
            <div title="dateTime" className='flex flex-col w-fit gap-2'>
              <div className='flex gap-3'>
                <label className='font-bold'>Date/Time:</label>
                {dateValid === false && timeValid === true && <div className='text-red-800 text-lg font-bold'>Date is Invalid</div> }
                {timeValid === false && dateValid === true && <div className='text-red-800 text-lg font-bold'>Time Cannot Be Empty!</div> }
                {timeValid === false && dateValid === false && <div className='text-red-800 text-lg font-bold'>Time and Date Cannot Be Empty!</div>}
              </div>
              <div className='flex gap-3'>
                <input  id="time" onChange={handleFormInput} type='time' value={formData.time.toString()} className='border-2 px-2 rounded-md'/>
                 <input id="date" min={new Date().toISOString().split("T")[0]} onChange={handleFormInput} type='date' value={formData.date.toString()} className='border-2 px-2 rounded-md'/>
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
