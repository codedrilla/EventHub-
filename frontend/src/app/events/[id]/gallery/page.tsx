"use client";
import { useState } from "react";
import UploadPhotoModal from "@/app/components/UploadPhotoModal";

export default function EventGalleryPage() {
  const [open, setOpen] = useState(false);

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

      <UploadPhotoModal open={open} onClose={() => setOpen(false)} />
    </div>
  );
}
