import { Routes, Route, Link, useNavigate, useLocation } from 'react-router-dom';
import Movies from './pages/Movies';
import Login from './pages/Login';
import Seats from './pages/Seats';
import MyBookings from './pages/MyBookings';
import Admin from './pages/Admin';
import { getToken, logout } from './api';

export default function App() {
  const navigate = useNavigate();
  useLocation(); // page badalne par nav dobara draw ho
  const email = localStorage.getItem('email');
  const role = localStorage.getItem('role');
  const loggedIn = !!getToken();

  return (
    <>
      <nav className="nav">
        <div className="nav-left">
          <Link to="/" className="brand">🎟️ SeatSync</Link>
          {loggedIn && <Link to="/bookings">My bookings</Link>}
          {role === 'ADMIN' && <Link to="/admin">Admin</Link>}
        </div>
        <div>
          {loggedIn ? (
            <>
              <span className="muted">{email}</span>{' '}
              <button onClick={() => { logout(); navigate('/login'); }}>Logout</button>
            </>
          ) : (
            <Link to="/login">Login</Link>
          )}
        </div>
      </nav>
      <main className="container">
        <Routes>
          <Route path="/" element={<Movies />} />
          <Route path="/login" element={<Login />} />
          <Route path="/shows/:showId" element={<Seats />} />
          <Route path="/bookings" element={<MyBookings />} />
          <Route path="/admin" element={<Admin />} />
        </Routes>
      </main>
    </>
  );
}