"use client";

import axios from "axios";
import { useParams, useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { BASE_URL } from "../page";

export default function FeedbackForm({eventID}:{eventID:number}) {

  const router = useRouter();
  const params = useParams();

  const [rating, setRating] = useState<number | null>(null);
  const [comment, setComment] = useState("");

  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [userID, setUserID] = useState(-1);


  function handlePostFeedback() {

    if (isLoggedIn === true) {
     
      if (userID !== -1) { 
        const formData = {feedbackUser:userID, feedbackRating:rating, feedbackComment:comment, feedbackEvent:eventID}
        console.log(formData);
      axios.post(BASE_URL + "feedback", formData)
      .then((response)=>{
          console.log(response)
        })
      }

    } else {
      router.push("/login")
      console.log("Please Login/Singup")
    }

  }

  // Check is logged in
  useEffect(()=>{
    const storedUser = sessionStorage.getItem("userData");
    if (storedUser != null) {
       const user = JSON.parse(storedUser);
       setIsLoggedIn(true);
       setUserID(user.id);
    } 
  },[])

  return (
    <div className="max-w-lg mx-auto bg-white rounded-xl border border-gray-200 shadow-sm p-8 mt-10">
      <h2 className="text-xl font-semibold text-center mb-4">
        Leave Your Feedback
      </h2>

      {/* Rating Section */}
      <div className="mb-5 text-center">
        <p className="text-gray-700 mb-2">Rate this event</p>
        <div className="flex justify-center gap-2">
          {[1, 2, 3, 4, 5].map((star) => (
            <button
              key={star}
              onClick={() => setRating(star)}
              type="button"
              className={`w-10 h-10 rounded-full border text-lg font-medium ${
                rating && rating >= star
                  ? "bg-yellow-400 text-white"
                  : "bg-gray-100 text-gray-600"
              }`}
            >
              {star}
            </button>
          ))}
        </div>
      </div>

      {/* Comment Box */}
      <div className="mb-5">
        <label className="block text-gray-700 mb-2">Comment</label>
        <textarea
          placeholder="Write your thoughts here..."
          value={comment}
          onChange={(e) => setComment(e.target.value)}
          className="w-full border border-gray-300 rounded-md p-3 resize-none h-28 focus:outline-none focus:ring-2 focus:ring-sky-500"
        ></textarea>
      </div>

      {/* Submit Button */}
      <button
        type="button"
        className="w-full bg-sky-600 text-white py-2 rounded-md hover:bg-sky-700 font-semibold"
        onClick={()=>handlePostFeedback()}
      >
        Submit Feedback
      </button>
    </div>
  );
}