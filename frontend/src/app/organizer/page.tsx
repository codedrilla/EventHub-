import React from 'react'
import {events} from "../page";
import EventCard from '../components/EventCard';

export default function page() {
  
  
  
  return (
    <div className='relative h-full w-full bg-white flex flex-col items-center gap-10'>
      
      {/* Create a new event Button  */}
       <div className='absolute w-full justify-start pl-10 mt-25'>
        <button className ="flex justify-center bg-[#4C7C7E] rounded-lg text-white cursor-pointer  py-3 text-xl w-1/7">Create New Event</button>
       </div>


      <div className='font-bold text-4xl text-[#285F6B] w-full flex items-center justify-center pt-25'>Your Events</div>
       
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
