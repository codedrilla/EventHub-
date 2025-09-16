"use client";

export default function FilterButton() {
  return (
    <button aria-label="Open filters" className="filterBtn">
      <svg width="20" height="20" viewBox="0 0 24 24" aria-hidden="true">
        <path d="M3 5h18l-7 8v6l-4-2v-4L3 5Z" fill="#334155"/>
      </svg>
    </button>
  );
}
