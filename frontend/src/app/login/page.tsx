'use client'
import React, { useEffect, useState } from 'react'
import Image from 'next/image'
import axios, { AxiosError } from 'axios';
import { BASE_URL } from './../page';
import { useRouter } from 'next/navigation';
export default function Page() {

  const router = useRouter();

  // highlighters
  const [isLoginOn, setIsLoginOn] = useState(true);
  const [isStudent, setIsStudent] = useState(true);

  // Regex for input validation
  const email_regex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
  const password_regex = /^(?=.{10,}$)(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).+$/;

  // Boolean states
  const [emailValid, setEmailValid] = useState(true);
  const [passValid, setPassValid] = useState(true);
  const [firstnameValid, setFNvalid] = useState(true);
  const [lastnameValid, setLNvalid] = useState(true);

  // AccountTye , false = student and true = organiser
  const [accountType, setAccountType] = useState(false);

  
  // Registration States
  type User = {
    firstname:string,
    lastname:string,
    email:string, 
    password:string
  }
  
  const [registrationDetails, setRegistrationDetails] = useState<User>({firstname:"",lastname:"", email:"", password:""});
  
  const handleInputs = (e:React.ChangeEvent<HTMLInputElement>)=>{
    if (e.target.id === "firstname" || e.target.id === "lastname") {
        // All non-alphabetical characters should be replaced with '' (doesnt add it at all).
        e.target.value = e.target.value.replace(/[^A-Za-z]/g, '');
    }

    setRegistrationDetails(
        prev=>
        ({
          ...prev,
          [e.target.id]: e.target.value
        })
      )
  }
  

  // Password Info
  const [loginPassOn, setLoginPassOn] = useState(false)
  const [RegPassOn, setRegPassOn] = useState(false)
  
  // Login and Registration Success
  const [inHandleLogin, setIHL] = useState(false);
  const [isLoginSuccess, setIsLoginSuccess] = useState(true);
  const [isRegSucess, setIsRegSuccess] = useState(true);

  // Login / Registration Sucess Messages
  const [RegSuccessPopUp, setRSPU] = useState(false);
  const [loginSuccessPopUp, setLSPU] = useState(false);
  
  // Login States
  const [emailInput, setEmailInput] = useState("")
  const [passInput, setPassInput] = useState("") 
  
  function handleRegistration(e:React.FormEvent) {
    e.preventDefault();

    const isFNValid = registrationDetails.firstname!=="";
    const isLNValid = registrationDetails.lastname!=="";
    const isPassValid = password_regex.test(registrationDetails.password);
    const isEmailValid = email_regex.test(registrationDetails.email);

    setFNvalid(registrationDetails.firstname!=="")
    setLNvalid(registrationDetails.lastname !=="")
    setEmailValid(email_regex.test(registrationDetails.email));
    setPassValid(password_regex.test(registrationDetails.password));

    if (!([isFNValid, isLNValid, isPassValid, isEmailValid].some((x)=>(x === false)))) {
      // Decide whether an organiser or user account is being made
      const registerUrl = accountType?"register/organiser":"register/user";
      axios.post(BASE_URL + registerUrl, registrationDetails)
      .then((response)=>{
        console.log(response)
        sessionStorage.setItem("userData", JSON.stringify(response.data));
        // If all good show success message
        setRSPU(true);
        setTimeout(() => {
          setRSPU(false);
          accountType ? router.push("/organiser") : router.push("/");
        }, 2000)
      })
      .catch((error)=>{
        // if 409 display account already exists
        if (axios.isAxiosError(error) && error.response && error.response.status === 409) {
            setIsRegSuccess(false);
        } 
      });
    }
  }

  async function handleLogin(e: React.FormEvent) {
    e.preventDefault()
    try {
      const response = await axios.post(BASE_URL + 'login', {
        email: emailInput,
        password: passInput
      })
      console.log('Login success:', response.data)
      sessionStorage.setItem('userData', JSON.stringify(response.data));
      setIsLoginSuccess(true)
      setIHL(true);
      setTimeout(() => {
          setIsLoginSuccess(false);
          (response.data.type===1) ? router.push("/organiser") : router.push("/");
        }, 2000)
    } catch (error) {
      console.error('Login failed:', error)
      setIsLoginSuccess(false)
    }
  }

  return (
    <div className = "absolute top-0 left-0 z-50 w-screen h-screen bg-white flex">

      {/* Registration is Successful Message Display */}
      {RegSuccessPopUp === true && 
        <div className="fixed inset-0 flex items-center justify-center backdrop-blur-sm p-4 z-50">
              <div className="bg-green-600/90 px-6 py-4 rounded-xl text-white text-2xl font-semibold text-center shadow-md">
                  Registration Successful!
              </div>
      </div>}

      {/* Registration is Successful Message Display */}
      {isLoginSuccess === true && inHandleLogin === true && 
        <div className="fixed inset-0 flex items-center justify-center backdrop-blur-sm p-4 z-50">
              <div className="bg-green-600/90 px-6 py-4 rounded-xl text-white text-2xl font-semibold text-center shadow-md">
                  Login Successful!
              </div>
      </div>}

      {/* BG Image and Introduction Message (LEFT PAGE)*/}
      <div className = "w-[65%] flex flex-col bg-[url(/bgImage.png)] bg-cover bg-no-repeat items-center justify-center gap-5">
          {/* Logo */}
          <Image alt='logo' src= "/bgLogo.png" width={450} height={700} className='flex h-auto'/>
      </div>


      {/* Login / Register Slides (RIGHT PAGE)*/}
      <div className = "w-[35%] flex flex-col items-center">
        
          <Image alt='norLogo' src ="/logo.png" width={190} height={400} className = "flex h-auto"/>

          {/* Navbar */}
          <div className = "flex rounded-xl w-[15vw] h-[4vh] mt-5 border-2 border-[#133336] justify-center shadow-lg">

            {/* Login Bar*/}
            <button onClick ={()=>(setIsLoginOn(true))}  className = {`cursor-pointer text-xl font-bold w-full h-full rounded-l-[10px] ${isLoginOn ? "bg-[#133336] text-white" : "text-[#133336]"}`} >Login</button>
            {/* Sign-Up Bar*/}               
            <button onClick ={()=>(setIsLoginOn(false))} className = {`cursor-pointer text-xl font-bold color w-full h-full rounded-r-[10px]  ${!isLoginOn ? "bg-[#133336] text-white" : "text-[#133336]"}`} >Sign up</button>

          </div>

          {/* Form Section */}
          {isLoginOn ? 

            // Login Form
            <form onSubmit={handleLogin} className = "w-full h-full flex flex-col items-center">

              <p className='text-[#808C8A] text-sm text-center mt-5'>Welcome back! <br/> Sign-in to Eventhub</p>
              <Image alt='norLogo' src ="/loginImage.png" width={80} height={200} className = "flex h-auto mt-7"/>

              {/* User Filling Section */}
              <div className='flex flex-col items-center gap-10 mt-12 w-full'>
                  {/* Email */}
                  <input onChange={(e)=>{setEmailInput(e.target.value)}} className = "w-3/4 border-1 outline-none px-2 py-1 rounded-xl text-black border-[#133336] shadow-lg h-10" placeholder='Enter Email' />
                  
                  {/* Password */}
                  <div className = "flex w-3/4 items-center gap-2 h-10 border-1 border-[#133336] px-2 rounded-xl shadow-lg">
                    <input maxLength={20} onChange={(e)=>{setPassInput(e.target.value)}} type={loginPassOn ? "" : "password"} className = "flex h-full w-full rounded-xl text-black outline-none" placeholder='Enter Password' />
                    <Image onClick={()=>{setLoginPassOn(!loginPassOn)}} alt='norLogo' src ={loginPassOn ? "/passOff.svg" : "/passOn.svg"} width={25} height={20} className = "flex h-[3.5vh] cursor-pointer"/>
                  </div>

                  {/* Login Button */}
                  <button type='submit' className='bg-black text-white w-1/3 font-bold text-lg py-1 rounded-xl cursor-pointer'>Login</button>
                  {isLoginSuccess === false && <div className='mt-5 bg-red-800 text-white rounded-md px-10 py-1 text-lg font-bold flex justify-center'>Login Has Failed!</div>}
              </div>

            </form> 
            
            : 
            
            // Register Form
            <form onSubmit={handleRegistration} className='w-[80%] h-full flex flex-col items-start gap-4 relative'>
              
              <p className='text-center text-xs text-[#808C8A] mt-5 mb-2'>New to EventHub? Create an account! <br/> <br/>By signing up, you agree to the terms and acknowledge the privacy notice.</p>

              <div className='w-full flex flex-col items-center gap-2'>
                <h1 className='font-bold text-[#367D8A]'>Select Account Type:</h1>
                {/* Account Type */}
                <div className='flex justify-between gap-2 w-1/2 border-2 border-[#C8E0E5] rounded-md mb-4'>
                  <button type="button" onClick={()=>{setIsStudent(true); setAccountType(false)}} className= {`w-full rounded-md font-semibold text-center cursor-pointer ${isStudent ? " text-white bg-[#367D8A]": "text-[#367D8A]"}`}>Student</button>
                  <button type="button" onClick={()=>{setIsStudent(false); setAccountType(true)}}  className= {`w-full rounded-md font-semibold text-center cursor-pointer ${!isStudent ? " text-white bg-[#367D8A]": "text-[#367D8A]"}`}>Organizer</button>
                </div>
              </div>

              <div className='flex gap-2 w-full justify-between items-center'>
                {/* First name input */}
                <div className='flex flex-col h-full justify-center'>
                  {firstnameValid === false && <div className='text-sm text-red-800 font-semibold'>Cannot be Empty!</div>}
                  <input type="text" id="firstname" maxLength={20} onChange ={handleInputs}  value={registrationDetails.firstname} className = "border-1 shadow-lg px-2 py-1 h-10 outline-none  rounded-xl text-black border-[#133336]" placeholder='First Name'/>
                </div>
                {/* Last name input */}
                <div className='flex flex-col h-full justify-center'>
                  {lastnameValid === false && <div className='text-sm text-red-800 font-semibold'>Cannot be Empty!</div>}
                  <input type="text" id="lastname"  maxLength={20} onChange ={handleInputs}  value={registrationDetails.lastname} className = "border-1 shadow-lg px-2 py-1 h-10 outline-none rounded-xl text-black border-[#133336]" placeholder='Last Name'/>
                </div>
              </div>
              
              {/* Email Input */}
              <div className='flex flex-col w-full h-20 relative gap-1 justify-center'>
                {emailValid === false &&<h1 className='font-bold text-red-800 rounded-full text-sm top-0'>Incorrect Email!</h1>}
                <input id='email' onChange={handleInputs} className = "w-full outline-none border-1 px-2 py-1 rounded-xl text-black border-[#133336] h-10 shadow-lg" placeholder='Set Email'/>
              </div>

              <div className='w-full flex flex-col gap-1 h-20 items-center relative'>
                {passValid === false && <h1 className='font-bold text-red-800 rounded-full text-sm top-0 flex items-center w-full'>Incorrect Password!</h1>}
                  
                  <div className='flex flex-row w-[105%] gap-1 items-center -left-2 relative'>
                    <img src ={passValid?"/info.png":"/redInfo.png"} className = "cursor-pointer flex h-[2vh] peer" />
                    <div className='text-center absolute top-12 flex invisible font-semibold text-[#285F6B] bg-white p-1 border-2 border-[#285F6B] rounded-lg peer-hover:visible'> The password must contain at least 10 characters, one capital letter, one number and one special character.</div>
                    <div className='flex w-full border-1 border-[#133336] rounded-xl items-center px-2 py-1 h-10 shadow-lg focus-within:border-[#285F6B]'>
                        {/* Password Input */}
                        <input id="password" minLength={10} maxLength={40} onChange ={handleInputs} type={RegPassOn ? "" : "password"} className = "flex w-full outline-none shadow-2xl text-black " placeholder='Set Password'/>
                        {/* Password visibillity */}
                        <img onClick={()=>{setRegPassOn(!RegPassOn)}} src ={RegPassOn ? "/passOff.svg" : "/passOn.svg"} className = "cursor-pointer flex h-[3.5vh]" ></img>
                    </div>
                  </div>
                
              </div>

              {/* Create Account Button */}
              <div className='flex flex-col w-full items-center'>
                <button type='submit' className='bg-black text-white w-1/2 font-bold text-lg py-2 mt-10 rounded-xl cursor-pointer'>Create Account</button>
                {isRegSucess === false && <div className='text-red-800 mt-5 font-semibold'>Account Already Exists! Please Login.</div>}
              </div>
              
            </form>

          }

      </div>



    </div>
  )
}