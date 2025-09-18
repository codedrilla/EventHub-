"use client"
import React, { useState } from 'react'
import {events} from "../page";
import EventCard from '../components/EventCard';

export default function page() {
  
  const [openPopUp, setOpenPopUp] = useState(false);
  
  
  return (
    <div className='relative h-full w-full bg-white flex flex-col items-center gap-10 justify-center'>

      
      {/* Create a new event Button  */}
       <div className='absolute w-full justify-start pl-10 top-20'>
        <button onClick = {()=>{setOpenPopUp(true)}} className ="flex justify-center bg-[#4C7C7E] rounded-lg text-white cursor-pointer  py-3 text-xl w-1/7">Create New Event</button>
       </div>
       
       {openPopUp === true &&
       <div className='flex w-screen h-screen justify-center items-center backdrop-blur-sm absolute'>
        <div className= 'flex flex-col w-[50vw] h-[80vh] bg-white rounded-md border-[#133336] border-2 p-2'>
          
          <button onClick = {()=>{setOpenPopUp(false)}} className='bg-[#133336] flex hover:bg-[#0D2224] text-white rounded-full px-3 py-2 cursor-pointer w-fit'>Close</button>
          
          <div className='flex flex-col h-full'></div>
          
          
          
          
          
          
          <button onClick = {()=>{setOpenPopUp(false)}} className='bg-[#133336] font-bold text-white rounded-full px-3 py-2 cursor-pointer w-full'>Confirm</button>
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
                  <button className='flex cursor-pointer text-center bg-red-700 hover:bg-red-800 rounded-full justify-center items-center px-2 font-bold text-white w-2/3 h-8'>Delete</button>
                </div>
              </div>))}
        </div>
    
    
   </div>
  )
}
