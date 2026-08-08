import { NavLink, useNavigate } from "react-router-dom";
import { useStore } from "../lib/store";

const NAV_ITEMS = [
  { to: "/apply", label: "Apply for a loan" },
  { to: "/status", label: "My applications" },
  { to: "/admin", label: "Admin dashboard" },
];

export default function Layout({ children }) {
  const { user, logout } = useStore();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">Ledgerline</div>
        <div className="sidebar-tag">Underwriting Engine</div>
        <nav className="sidebar-nav">
          {NAV_ITEMS.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => (isActive ? "active" : "")}
            >
              <span className="dot" />
              {item.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          Signed in as<br />
          <strong style={{ color: "#fff" }}>{user?.name || "guest"}</strong>
          <button onClick={handleLogout}>Sign out</button>
        </div>
      </aside>
      <main className="main">{children}</main>
    </div>
  );
}
