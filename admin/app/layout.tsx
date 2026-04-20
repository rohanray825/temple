import "./globals.css";
import type { Metadata } from "next";

export const metadata: Metadata = {
  title: "Sri Gokul Dham Admin",
  description: "Temple content management dashboard"
};

export default function RootLayout({
  children
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="admin-body">{children}</body>
    </html>
  );
}
