export const metadata = { title: "EventHub" };

import "./globals.css";
import Navbar from "./components/Navbar";

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body className="flex flex-col w-screen h-screen overflow-hidden">
        <Navbar />
        <main className="flex flex-col w-full h-full">{children}</main>
      </body>
    </html>
  );
}
