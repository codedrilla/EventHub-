export const metadata = { title: "EventHub" };

import "./globals.css";
import Navbar from "./components/Navbar";

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      {/* allow scroll + let the page grow */}
      <body className="flex flex-col min-h-screen">
        <Navbar />
        {/* make the main area grow and enable scroll if content overflows */}
        <main className="container flex-1">{children}</main>
      </body>
    </html>
  );
}

