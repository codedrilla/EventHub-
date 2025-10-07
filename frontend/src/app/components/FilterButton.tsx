'use client';

import { useState } from 'react';
import { createPortal } from 'react-dom';

export default function FilterButton() {
  const [open, setOpen] = useState(false);

  return (
    <>
      <button
        aria-label="Open filters"
        title="Filter events"
        onClick={() => setOpen(true)}
        className="absolute right-3 top-1/2 -translate-y-1/2 cursor-pointer"
      >
        <svg
          width="22"
          height="22"
          viewBox="0 0 24 24"
          fill="none"
          stroke="#334155"
          strokeWidth="2"
          strokeLinecap="round"
          aria-hidden="true"
        >
          <path d="M3 5h18M6 12h12M10 19h4" />
        </svg>
      </button>

      {open &&
        createPortal(
          <div
            className="fixed inset-0 z-50 bg-[rgba(15,23,42,0.45)] backdrop-blur-sm flex items-center justify-center"
            onClick={(e) => {
              if (e.target === e.currentTarget) setOpen(false);
            }}
          >
            <div className="w-[92%] max-w-md rounded-2xl bg-white p-6 shadow-2xl">
              <div className="relative mb-5">
                <h2 className="text-center text-2xl font-extrabold text-slate-900">
                  Search an event
                </h2>
                <button
                  aria-label="Close filter"
                  onClick={() => setOpen(false)}
                  className="absolute right-0 top-1/2 -translate-y-1/2 text-xl text-slate-500 hover:text-slate-700"
                >
                  ✕
                </button>
              </div>

              <form className="flex flex-col items-center text-center space-y-5 w-full mx-auto">
                {/* Date */}
                <div className="w-[320px] flex flex-col items-center">
                  <label className="mb-2 text-base font-medium text-slate-900">
                    Date
                  </label>
                  <div className="w-[320px] h-14 rounded-xl bg-[#0f4c4c] shadow-md ring-1 ring-slate-200 flex items-center">
                    <input
                      type="date"
                      className="w-full h-full bg-transparent text-white placeholder-white/70 outline-none px-4 [appearance:none] [-webkit-appearance:none] [-moz-appearance:none]"
                    />
                  </div>
                </div>

                {/* Category */}
                <div className="w-[320px] flex flex-col items-center">
                  <label className="mb-2 text-base font-medium text-slate-900">
                    Category
                  </label>
                  <div className="relative w-[320px] h-14">
                    <div className="w-full h-full rounded-xl bg-[#0f4c4c] shadow-md ring-1 ring-slate-200 flex items-center">
                      <select
                        defaultValue=""
                        className="w-full h-full bg-transparent text-white outline-none pr-10 pl-4
                                   [appearance:none] [-webkit-appearance:none] [-moz-appearance:none]
                                   [&>option]:bg-[#0f4c4c] [&>option]:text-white"
                      >
                        <option value="">Any</option>
                        <option>Technology & Innovation</option>
                        <option>Music & Performing Arts</option>
                        <option>Career & Professional Growth</option>
                        <option>Health & Wellness</option>
                        <option>Food & Drink</option>
                        <option>Sports & Outdoor Activities</option>
                        <option>Arts & Culture</option>
                        <option>Social & Community</option>
                        <option>Education & Learning</option>
                        <option>Travel & Adventure</option>
                      </select>
                    </div>
                    <svg
                      className="pointer-events-none absolute right-4 top-1/2 -translate-y-1/2"
                      width="18"
                      height="18"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="white"
                      strokeWidth="2"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    >
                      <path d="m6 9 6 6 6-6" />
                    </svg>
                  </div>
                </div>

                {/* Keyword */}
                <div className="w-[320px] flex flex-col items-center">
                  <label className="mb-2 text-base font-medium text-slate-900">
                    Keyword
                  </label>
                  <div className="w-[320px] h-14 rounded-xl bg-[#0f4c4c] shadow-md ring-1 ring-slate-200 flex items-center">
                    <input
                      type="text"
                      placeholder="e.g. badminton"
                      className="w-full h-full bg-transparent text-white placeholder-white/70 outline-none px-4"
                    />
                  </div>
                </div>

                <button
                  type="button"
                  className="mt-10 w-[320px] h-14 rounded-lg bg-[#2f8b8b] text-lg font-semibold text-white transition hover:scale-[1.03]"
                >
                  Search
                </button>
              </form>
            </div>
          </div>,
          document.body
        )}
    </>
  );
}


