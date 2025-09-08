'use client'
import React, { useState } from 'react'
import Image from 'next/image'
export default function page() {

  // highlighters
  const [isLoginOn, setIsLoginOn] = useState(true);
  const [isStudent, setIsStudent] = useState(true);

  // Registration States
  const [accType, setAccType] = useState("")
  const [firstName, setFirstName] = useState("")
  const [lastName, setLastName] = useState("")
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")


  // Password Info
  const [passInfo, setPassInfo] = useState(false)
  const [loginPassOn, setLoginPassOn] = useState(false)
  const [RegPassOn, setRegPassOn] = useState(false)

  // Login States
  const [emailInput, setEmailInput] = useState("")
  const [passInput, setPassInput] = useState("") 


  function handleRegistration() {
    throw new Error('Function not implemented.');
  }

  function handleLogin() {
    throw new Error('Function not implemented.');
  }

  return (
    <div className = "w-screen h-screen bg-white flex">

      {/* BG Image and Introduction Message (LEFT PAGE)*/}
      <div className = "w-[65%] flex flex-col bg-[url(/bgImage.png)] bg-cover bg-no-repeat items-center justify-center gap-5">
          {/* Logo */}
          <Image alt='logo' src= "/bgLogo.png" width={450} height={700} className='flex h-auto'/>
      </div>


      {/* Login / Register Slides (RIGHT PAGE)*/}
      <div className = "w-[35%] flex flex-col items-center">
        
          <Image alt='norLogo' src ="/logo.png" width={190} height={400} className = "flex h-auto"/>

          {/* Navbar */}
          <div className = "flex rounded-xl w-[15vw] h-[4vh] mt-5 border-2 border-[#133336] justify-center">

            {/* Login Bar*/}
            <button onClick ={()=>(setIsLoginOn(true))}  className = {`cursor-pointer text-xl font-bold w-full h-full rounded-l-[10px] ${isLoginOn ? "bg-[#133336] text-white" : "text-[#133336]"}`} >Login</button>
            {/* Sign-Up Bar*/}               
            <button onClick ={()=>(setIsLoginOn(false))} className = {`cursor-pointer text-xl font-bold color w-full h-full rounded-r-[10px] ${!isLoginOn ? "bg-[#133336] text-white" : "text-[#133336]"}`} >Sign up</button>

          </div>

          {/* Form Section */}
          {isLoginOn ? 

            // Login Form
            <div className = "w-full h-full flex flex-col items-center">

              <p className='text-[#808C8A] text-sm text-center mt-5'>Welcome back! <br/> Sign-in to Eventhub</p>
              <Image alt='norLogo' src ="/loginImage.png" width={80} height={200} className = "flex h-auto mt-7"/>

              {/* User Filling Section */}
              <div className='flex flex-col items-center gap-10 mt-12 w-full'>
                  {/* Email */}
                  <input onChange={(e)=>{setEmailInput(e.target.value)}} className = "border-1 px-2 py-1 rounded-xl text-black border-[#133336]" placeholder='Enter Email'></input>
                  
                  {/* Password */}
                  <div className = "flex items-center gap-2 relative">
                    <input onChange={(e)=>{setPassInput(e.target.value)}} type={loginPassOn ? "" : "password"} className = "border-1 px-2 py-1 rounded-xl text-black border-[#133336]" placeholder='Enter Password'></input>
                    <Image onClick={()=>{setLoginPassOn(!loginPassOn)}} alt='norLogo' src ={loginPassOn ? "/passOff.png" : "/passOn.png"} width={25} height={20} className = "absolute cursor-pointer inset-y-2 right-1"/>
                  </div>

                  {/* Login Button */}
                  <button onClick={()=>{handleLogin()}} className='bg-black text-white w-1/3 font-bold text-lg py-1 rounded-xl cursor-pointer'>Login</button>
              </div>

            </div> 
            
            : 
            
            // Register Form
            <div className='w-[80%] h-full flex flex-col items-center gap-8'>

              <p className='text-center text-xs text-[#808C8A] mt-5 mb-2'>New to EventHub? Create an account! <br/> <br/>By signing up, you agree to the terms and acknowledge the privacy notice.</p>

              <div className='w-full flex flex-col items-center gap-2'>
                <h1 className='font-bold text-[#367D8A]'>Select Account Type:</h1>

                {/* Account Type */}
                <div className='flex justify-between gap-2 w-1/2 border-2 rounded-md mb-4'>
                  <button onClick={()=>{setIsStudent(true);setAccType("student")}}className= {`w-full rounded-md font-semibold text-center cursor-pointer ${isStudent ? " text-white bg-[#367D8A]": "text-[#367D8A]"}`}>Student</button>
                  <button onClick={()=>{setIsStudent(false);setAccType("organizer")}}className= {`w-full rounded-md font-semibold text-center cursor-pointer ${!isStudent ? " text-white bg-[#367D8A]": "text-[#367D8A]"}`}>Organizer</button>
                </div>
            
              </div>

              <div className='flex gap-2 w-full justify-between'>
                <input onChange ={(e)=>{setFirstName(e.target.value)}} className = "border-1 px-2 py-1 rounded-xl text-black border-[#133336]" placeholder='First Name'/>
                <input onChange ={(e)=>{setLastName(e.target.value)}} className = "border-1 px-2 py-1 rounded-xl text-black border-[#133336]" placeholder='Last Name'/>
              </div>

              <input onChange={(e)=>{setEmail(e.target.value)}} className = "w-full border-1 px-2 py-1 rounded-xl text-black border-[#133336]" placeholder='Set Email'/>

              <div className='relative w-full'>
                <input onChange ={(e)=>{setPassword(e.target.value)}} type={RegPassOn ? "" : "password"} className = "w-full border-1 px-2 py-1 rounded-xl text-black border-[#133336]" placeholder='Set Password'/>
                <Image onClick={()=>{setRegPassOn(!RegPassOn)}} alt='norLogo' src ={RegPassOn ? "/passOff.png" : "/passOn.png"} width={25} height={20} className = "absolute cursor-pointer inset-y-2 right-1"/>
              </div>

              <button onClick={()=>{handleRegistration()}} className='bg-black text-white w-1/2 font-bold text-lg py-1 rounded-xl cursor-pointer'>Create Account</button>


            </div>

          }

      </div>



    </div>
  )
}
