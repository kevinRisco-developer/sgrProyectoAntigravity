"use client";
import Sidebar from "@/components/Sidebar/Sidebar";
import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

export default function DashboardLayout({ children }) {
  const router = useRouter();
  const [authorized, setAuthorized] = useState(false);

  useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) {
      router.push("/login");
    } else {
      setAuthorized(true);
    }
  }, [router]);

  if (!authorized) return null;

  return (
    <div style={{ display: "flex", minHeight: "100vh" }}>
      <Sidebar />
      <main style={{ 
        flex: 1, 
        marginLeft: "260px", 
        background: "var(--bg-main)",
        minHeight: "100vh"
      }}>
        {children}
      </main>
    </div>
  );
}
