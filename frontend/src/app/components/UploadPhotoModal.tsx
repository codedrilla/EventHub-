"use client";

import axios from "axios";
import { useRouter } from "next/navigation";
import { useEffect, useRef, useState } from "react";
import { BASE_URL } from "../page";

type Props = {
  open: boolean;
  onClose: () => void;
  eventID:number
};

export default function UploadPhotoModal({ open, onClose, eventID }: Props) {

  const router = useRouter();

  const [files, setFiles] = useState<File[]>([]);
  const [previews, setPreviews] = useState<string[]>([]);
  const inputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    const urls = files.map((f) => URL.createObjectURL(f));
    setPreviews(urls);
    return () => urls.forEach((u) => URL.revokeObjectURL(u));
  }, [files]);

  if (!open) return null;

  const openPicker = () => inputRef.current?.click();

  const takeFiles = (list: FileList | null) => {
    if (!list) return;
    const imgs = Array.from(list).filter((f) => f.type.startsWith("image/"));
    setFiles(imgs); 
  };

  const handleDrop: React.DragEventHandler<HTMLDivElement> = (e) => {
    e.preventDefault();
    takeFiles(e.dataTransfer.files);
  };
  
  
  
  const handleGalleryUpload = ()=>{
    const sessionUser = sessionStorage.getItem("userData");
    if (sessionUser !== null){
      // const user = JSON.parse(sessionUser);
      // console.log(eventID);
      if (files.length > 0){
        console.log(
          {'Event_ID':eventID,  "Event_Image":files[0].size}
        )
        axios.post(BASE_URL+"event/gallery/upload",
          {'Event_ID':eventID, 
            "Event_Image":files[0]
          },
          {
            headers: {
              "Content-Type": "multipart/form-data"
            }
        })
        .then((response)=>{
          console.log(response)
        })
      }else{
        console.log("Please choose at least 1 file");
      }
    } else {
      console.log("Login first")
      router.push("/login")
    } 
  }

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm p-4"
      role="dialog"
      aria-modal="true"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="w-full max-w-xl rounded-2xl bg-white shadow-xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b px-5 py-4">
          <h3 className="text-lg font-semibold">Add Photos</h3>
          <button
            aria-label="Close"
            onClick={onClose}
            className="rounded-full p-2 hover:bg-gray-100"
          >
            ✕
          </button>
        </div>

        <div
          className="relative h-56 cursor-pointer overflow-hidden rounded-xl border-2 border-dashed border-sky-400 bg-gray-50 text-gray-700"
          onClick={openPicker}
          onDragOver={(e) => e.preventDefault()}
          onDrop={handleDrop}
        >
          {previews.length === 0 && (
            <div className="absolute inset-0 flex items-center justify-center px-6 text-center">
              <p>
                <span className="font-medium">Choose a file</span> or drag it here
              </p>
            </div>
          )}

          {previews.length === 1 && (
            <img
              src={previews[0]}
              alt="Preview"
              className="absolute inset-0 h-full w-full object-contain"
            />
          )}

          {previews.length > 1 && (
            <div className="absolute inset-0 overflow-auto p-3">
              <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
                {previews.map((src, i) => (
                  <div key={i} className="overflow-hidden rounded-lg border">
                    <img src={src} alt={`Preview ${i + 1}`} className="h-28 w-full object-cover" />
                  </div>
                ))}
              </div>
            </div>
          )}

          <input
            ref={inputRef}
            type="file"
            accept="image/*"
            multiple
            hidden
            onChange={(e) => takeFiles(e.target.files)}
          />
        </div>

        {/* Footer */}
        <div className="flex items-center justify-end gap-3 border-t px-5 py-4">
          <button className="rounded-lg border px-4 py-2 hover:bg-gray-50" onClick={onClose}>
            Cancel
          </button>
          <button onClick={()=>{handleGalleryUpload()}} className="rounded-lg bg-sky-600 px-4 py-2 text-white cursor-pointer hover:bg-sky-700">
            Submit
          </button>
        </div>
      </div>
    </div>
  );
}
