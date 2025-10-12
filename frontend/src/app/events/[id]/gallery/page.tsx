"use client";
import { useEffect, useState } from "react";
import UploadPhotoModal from "@/app/components/UploadPhotoModal";
import { useParams } from "next/navigation";
import { BASE_URL } from "@/app/page";
import axios from "axios";

export default function EventGalleryPage() {
  const [open, setOpen] = useState(false);
  const [images, setImages] = useState<string[]>([])

  const {id} = useParams();
  const fetchImages = async () => {
      try {
        // Step 1: Get list of image IDs
        const response = await axios.get<number[]>(`${BASE_URL}event/gallery/images/${id}`);

        const imageIds = response.data;
        if (!imageIds){
          return;
        }
        // Step 2: Map IDs to URLs
        const urls = imageIds.map((id) => `${BASE_URL}images/${id}`);
        setImages(urls);

      } catch (err) {
        console.error("Failed to load event images:", err);
      }
  }


  useEffect(()=>{
    
    fetchImages()
  },[open])

  return (
    <div className="min-h-screen bg-white px-8 py-12">
      <div className="max-w-6xl mx-auto">
      <div className="flex items-center justify-center mb-8">
  <h1 className="text-2xl font-bold text-center">Event Gallery</h1>
</div>

          <button
            className="inline-flex items-center rounded-lg bg-sky-600 text-white px-4 py-2 hover:bg-sky-700"
            onClick={() => setOpen(true)}
          >
            + Add Photo
          </button>
        

        
      </div>

      <div className="flex flex-wrap">{images.map((url:string,i:number)=><img
            key={i}
            src={url}
            alt={`Event image ${i + 1}`}
            className="w-100 ml-50 mt-5 gap-5 h-auto object-contain rounded-lg"
          />)}</div>

      <UploadPhotoModal open={open} onClose={() => setOpen(false)} eventID={Number(id)} />
    </div>
  );
}
