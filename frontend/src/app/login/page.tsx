// frontend/src/app/login/page.tsx
'use client'
import React, { useState } from 'react'
import Image from 'next/image'

export default function Page() {
  // highlighters
  const [isLoginOn, setIsLoginOn] = useState(false);
  const [isStudent, setIsStudent] = useState(true);

  // Validating Email (prefixed _ to avoid unused-var lint if not used yet)
  // const _emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;

  // Registration States
  type User = {
    acctType: string,
    firstName: string,
    lastName: string,
    email: string, 
    password: string
  }
  const [registrationDetails, setRegistrationDetails] = useState<User>({
    acctType:"", firstName:"", lastName:"", email:"", password:""
  });

  const handleInputs = (e: React.ChangeEvent<HTMLInputElement>)=>{
    setRegistrationDetails(prev => ({
      ...prev,
      [e.target.id]: e.target.value
    }))
  }

  // Password toggles
  const [loginPassOn, setLoginPassOn] = useState(false)
  const [RegPassOn, setRegPassOn] = useState(false)

  // Login States
  const [emailInput, setEmailInput] = useState("")
  const [passInput, setPassInput] = useState("") 

  function handleRegistration() {
    console.log(registrationDetails);
    throw new Error('Function not implemented.');
  }

  function handleLogin() {
    console.log(emailInput, passInput);
    throw new Error('Function not implemented.');
  }

  return (
    <div className="w-screen h-screen bg-white flex">
      {/* LEFT: BG Image + Logo */}
      <div className="w-[65%] flex flex-col bg-[url(/bgImage.png)] bg-cover bg-no-repeat items-center justify-center gap-5">
        <Image alt="logo" src="/bgLogo.png" width={450} height={700} className="flex h-auto" />
      </div>

      {/* RIGHT: Login / Register */}
      <div className="w-[35%] flex flex-col items-center">
        <Image alt="norLogo" src="/logo.png" width={190} height={400} className="flex h-auto" />

        {/* Toggle Nav */}
        <div className="flex rounded-xl w-[15vw] h-[4vh] mt-5 border-2 border-[#133336] justify-center">
          <button
            onClick={() => setIsLoginOn(true)}
            className={`cursor-pointer text-xl font-bold w-full h-full rounded-l-[10px] ${isLoginOn ? "bg-[#133336] text-white" : "text-[#133336]"}`}
          >
            Login
          </button>
          <button
            onClick={() => setIsLoginOn(false)}
            className={`cursor-pointer text-xl font-bold w-full h-full rounded-r-[10px] ${!isLoginOn ? "bg-[#133336] text-white" : "text-[#133336]"}`}
          >
            Sign up
          </button>
        </div>

        {/* Forms */}
        {isLoginOn ? (
          // Login Form
          <div className="w-full h-full flex flex-col items-center">
            <p className="text-[#808C8A] text-sm text-center mt-5">
              Welcome back! <br/> Sign-in to Eventhub
            </p>
            <Image alt="login art" src="/loginImage.png" width={80} height={200} className="flex h-auto mt-7" />

            <div className="flex flex-col items-center gap-10 mt-12 w-full">
              {/* Email */}
              <input
                onChange={(e)=> setEmailInput(e.target.value)}
                className="w-3/4 border outline-none px-2 py-1 rounded-xl text-black border-[#133336] h-10"
                placeholder="Enter Email"
              />
              {/* Password */}
              <div className="flex w-3/4 items-center gap-2 h-10 border border-[#133336] px-2 rounded-xl">
                <input
                  maxLength={20}
                  onChange={(e)=> setPassInput(e.target.value)}
                  type={loginPassOn ? "text" : "password"}
                  className="flex h-full w-full rounded-xl text-black outline-none"
                  placeholder="Enter Password"
                />
                <Image
                  onClick={()=> setLoginPassOn(!loginPassOn)}
                  alt="toggle password"
                  src={loginPassOn ? "/passOff.svg" : "/passOn.svg"}
                  width={28} height={28}
                  className="flex h-[3.5vh] cursor-pointer"
                />
              </div>

              <button
                onClick={()=> handleLogin()}
                className="bg-black text-white w-1/3 font-bold text-lg py-1 rounded-xl cursor-pointer"
              >
                Login
              </button>
            </div>
          </div>
        ) : (
          // Register Form
          <div className="w-[80%] h-full flex flex-col items-center gap-8">
            <p className="text-center text-xs text-[#808C8A] mt-5 mb-2">
              New to EventHub? Create an account! <br/><br/>
              By signing up, you agree to the terms and acknowledge the privacy notice.
            </p>

            <div className="w-full flex flex-col items-center gap-2">
              <h1 className="font-bold text-[#367D8A]">Select Account Type:</h1>

              {/* Account Type */}
              <div className="flex justify-between gap-2 w-1/2 border-2 rounded-md mb-4">
                <button
                  onClick={()=>{
                    setIsStudent(true);
                    setRegistrationDetails(prev => ({...prev, acctType:"student"}))
                  }}
                  className={`w-full rounded-md font-semibold text-center cursor-pointer ${isStudent ? "text-white bg-[#367D8A]" : "text-[#367D8A]"}`}
                >
                  Student
                </button>
                <button
                  onClick={()=>{
                    setIsStudent(false);
                    setRegistrationDetails(prev => ({...prev, acctType:"organiser"}))
                  }}
                  className={`w-full rounded-md font-semibold text-center cursor-pointer ${!isStudent ? "text-white bg-[#367D8A]" : "text-[#367D8A]"}`}
                >
                  Organizer
                </button>
              </div>
            </div>

            <div className="flex gap-2 w-full justify-between h-10">
              <input id="firstName" maxLength={20} onChange={handleInputs} className="border px-2 py-1 outline-none rounded-xl text-black border-[#133336]" placeholder="First Name" />
              <input id="lastName" maxLength={20} onChange={handleInputs} className="border px-2 py-1 outline-none rounded-xl text-black border-[#133336]" placeholder="Last Name" />
            </div>

            <input id="email" onChange={handleInputs} className="w-full outline-none border px-2 py-1 rounded-xl text-black border-[#133336] h-10" placeholder="Set Email" />

            <div className="w-full flex items-center relative">
              <div className="flex w-full border border-[#133336] rounded-xl items-center px-2 py-1">
                <input
                  id="password"
                  maxLength={20}
                  onChange={handleInputs}
                  type={RegPassOn ? "text" : "password"}
                  className="flex w-full outline-none text-black"
                  placeholder="Set Password"
                />
                <Image
                  onClick={()=> setRegPassOn(!RegPassOn)}
                  alt="toggle password"
                  src={RegPassOn ? "/passOff.svg" : "/passOn.svg"}
                  width={28} height={28}
                  className="cursor-pointer flex h-[3.5vh]"
                />
              </div>
              <Image
                alt="info"
                src="/info.png"
                width={16} height={16}
                className="absolute cursor-pointer flex h-[2vh] -right-6"
              />
            </div>

            <button
              onClick={()=> handleRegistration()}
              className="bg-black text-white w-1/2 font-bold text-lg py-1 rounded-xl cursor-pointer"
            >
              Create Account
            </button>
          </div>
        )}
      </div>
    </div>
  )
}
