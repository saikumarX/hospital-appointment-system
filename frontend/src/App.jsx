import { Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom'
import { getUser, logout } from './auth'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import Doctors from './pages/Doctors.jsx'
import BookAppointment from './pages/BookAppointment.jsx'
import MyAppointments from './pages/MyAppointments.jsx'
import AllAppointments from './pages/AllAppointments.jsx'

function ProtectedRoute({ children, adminOnly = false }) {
  const user = getUser()
  if (!user) return <Navigate to="/login" replace />
  if (adminOnly && user.role !== 'ADMIN') return <Navigate to="/doctors" replace />
  return children
}

function Navbar() {
  const user = getUser()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <header className="navbar">
      <div className="brand">
        <span className="brand-mark">+</span> CareConnect
      </div>
      {user && (
        <nav>
          <NavLink to="/doctors">Doctors</NavLink>
          {user.role === 'PATIENT' && <NavLink to="/book">Book</NavLink>}
          {user.role === 'PATIENT' && <NavLink to="/my-appointments">My Appointments</NavLink>}
          {user.role === 'ADMIN' && <NavLink to="/all-appointments">All Appointments</NavLink>}
          <span className="user-chip">
            {user.name} · {user.role}
          </span>
          <button className="btn btn-ghost" onClick={handleLogout}>
            Logout
          </button>
        </nav>
      )}
    </header>
  )
}

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/doctors" element={<ProtectedRoute><Doctors /></ProtectedRoute>} />
          <Route path="/book" element={<ProtectedRoute><BookAppointment /></ProtectedRoute>} />
          <Route path="/my-appointments" element={<ProtectedRoute><MyAppointments /></ProtectedRoute>} />
          <Route
            path="/all-appointments"
            element={<ProtectedRoute adminOnly><AllAppointments /></ProtectedRoute>}
          />
          <Route path="*" element={<Navigate to={getUser() ? '/doctors' : '/login'} replace />} />
        </Routes>
      </main>
    </>
  )
}
