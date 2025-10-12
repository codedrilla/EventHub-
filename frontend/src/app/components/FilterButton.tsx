'use client';

import { useState } from 'react';
import { createPortal } from 'react-dom';

type FilterButtonProps = {
  onFilter: (filters: {
    startDate?: string;
    endDate?: string;
    category?: string;
    keywords?: string[];
  }) => void;
};

const CATEGORY_OPTIONS = [
  "Technology",
  "Music",
  "Career",
  "Health & Wellness",
  "Outdoor Activities",
  "Education",
  "Travel",
  "Food",
  "Arts",
];

const KEYWORD_OPTIONS = [
  "Conference",
  "Sports",
  "Workshop",
  "Seminar",
  "Meetup",
  "Networking",
  "Panel Discussion",
  "Fireside Chat",
  "Q&A Session",
  "Exhibition",
  "Launch Event",
  "Fundraiser",
  "Party",
  "Festival",
  "Hackathon",
  "Webinar",
  "Competition",
  "Tournament",
];

export default function FilterButton({ onFilter }: FilterButtonProps) {
  const [open, setOpen] = useState(false);
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [category, setCategory] = useState('');
  const [keywords, setKeywords] = useState<string[]>([]);

  const toggleKeyword = (keyword: string) => {
    setKeywords((prev) =>
      prev.includes(keyword)
        ? prev.filter((k) => k !== keyword)
        : [...prev, keyword]
    );
  };

  const handleSubmit = () => {
    onFilter({ startDate, endDate, category, keywords });
    setOpen(false);
  };

  const handleReset = () => {
    setStartDate('');
    setEndDate('');
    setCategory('');
    setKeywords([]);
    onFilter({});
    setOpen(false);
  };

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
            <div className="w-[92%] max-w-md rounded-2xl bg-white p-5 shadow-2xl">
              {/* Header */}
              <div className="relative mb-4">
                <h2 className="text-center text-xl font-bold text-slate-900">
                  Search Events
                </h2>
                <button
                  aria-label="Close filter"
                  onClick={() => setOpen(false)}
                  className="absolute right-0 top-1/2 -translate-y-1/2 text-lg text-slate-500 hover:text-slate-700"
                >
                  ✕
                </button>
              </div>

              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  handleSubmit();
                }}
                className="flex flex-col items-center text-center space-y-4 w-full mx-auto"
              >
                {/* Date Range */}
                <div className="w-full flex flex-col items-center space-y-2">
                  <label className="text-base font-medium text-slate-900">
                    Start Date Range
                  </label>
                  <div className="flex gap-2 w-full justify-center">
                    <input
                      type="date"
                      value={startDate}
                      onChange={(e) => setStartDate(e.target.value)}
                      className="w-1/2 h-12 rounded-lg bg-[#0f4c4c] text-white outline-none px-3"
                      placeholder="Start"
                    />
                    <input
                      type="date"
                      value={endDate}
                      onChange={(e) => setEndDate(e.target.value)}
                      className="w-1/2 h-12 rounded-lg bg-[#0f4c4c] text-white outline-none px-3"
                      placeholder="End"
                    />
                  </div>
                </div>

                {/* Category */}
                <div className="w-full flex flex-col items-center space-y-1">
                  <label className="text-base font-medium text-slate-900">
                    Category
                  </label>
                  <div className="relative w-full">
                    <select
                      value={category}
                      onChange={(e) => setCategory(e.target.value)}
                      className="w-full h-12 rounded-lg bg-[#0f4c4c] text-white outline-none pl-4 pr-8
                                 [appearance:none] [&>option]:bg-[#0f4c4c] [&>option]:text-white"
                    >
                      <option value="">Any</option>
                      {CATEGORY_OPTIONS.map((c) => (
                        <option key={c} value={c}>
                          {c}
                        </option>
                      ))}
                    </select>
                    <svg
                      className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2"
                      width="16"
                      height="16"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="white"
                      strokeWidth="2"
                    >
                      <path d="m6 9 6 6 6-6" />
                    </svg>
                  </div>
                </div>

                {/* Keywords */}
                <div className="w-full flex flex-col items-center space-y-2">
                  <label className="text-base font-medium text-slate-900">
                    Keywords
                  </label>
                  <div className="flex flex-wrap gap-1.5 justify-center max-h-[120px] overflow-y-auto p-1">
                    {KEYWORD_OPTIONS.map((k) => {
                      const isSelected = keywords.includes(k);
                      return (
                        <button
                          key={k}
                          type="button"
                          onClick={() => toggleKeyword(k)}
                          className={`px-2.5 py-1 rounded-full border text-xs font-medium transition
                            ${
                              isSelected
                                ? 'bg-[#2f8b8b] text-white border-[#2f8b8b]'
                                : 'bg-white text-slate-700 border-slate-300 hover:bg-slate-100'
                            }`}
                        >
                          {k}
                        </button>
                      );
                    })}
                  </div>
                </div>

                {/* Buttons */}
                <div className="flex flex-col gap-2 mt-5 w-full">
                  <button
                    type="submit"
                    className="h-12 rounded-lg bg-[#2f8b8b] text-base font-semibold text-white hover:scale-[1.03] transition"
                  >
                    Apply Filters
                  </button>
                  <button
                    type="button"
                    onClick={handleReset}
                    className="h-12 rounded-lg bg-slate-200 text-base font-semibold text-slate-700 hover:bg-slate-300 transition"
                  >
                    Clear Filters
                  </button>
                </div>
              </form>
            </div>
          </div>,
          document.body
        )}
    </>
  );
}
