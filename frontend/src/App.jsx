import { HashRouter, Routes, Route, Navigate } from "react-router-dom";
import { StoreProvider } from "./lib/store";
import RequireAuth from "./components/RequireAuth";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Apply from "./pages/Apply";
import Status from "./pages/Status";
import Admin from "./pages/Admin";

export default function App() {
  return (
    <StoreProvider>
      <HashRouter>
        <Routes>
          <Route path="/" element={<Navigate to="/login" replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/apply" element={<RequireAuth><Apply /></RequireAuth>} />
          <Route path="/status" element={<RequireAuth><Status /></RequireAuth>} />
          <Route path="/status/:id" element={<RequireAuth><Status /></RequireAuth>} />
          <Route path="/admin" element={<RequireAuth><Admin /></RequireAuth>} />
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </HashRouter>
    </StoreProvider>
  );
}
