import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, getToken, logout } from '../api';

export default function MyBookings() {
  const navigate = useNavigate();
  const [bookings, setBookings] = useState(null);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  const handleError = e => {
    if (e.status === 401) { logout(); navigate('/login'); return; }
    setError(e.message);
  };

  const load = () => api('/api/bookings/my').then(setBookings).catch(handleError);

  useEffect(() => {
    if (!getToken()) { navigate('/login'); return; }
    load();
  }, []);

  const cancel = async id => {
    if (!window.confirm('Cancel this booking?')) return;
    setBusyId(id);
    setError('');
    try {
      await api(`/api/bookings/${id}/cancel`, { method: 'POST' });
      await load();
    } catch (e) {
      handleError(e);
    } finally {
      setBusyId(null);
    }
  };

  if (bookings === null) return error ? <p className="error">{error}</p> : <p className="muted">Loading...</p>;

  return (
    <div>
      <h2>My bookings</h2>
      {error && <p className="error">{error}</p>}
      {bookings.length === 0 && (
        <p className="muted">No bookings yet. <Link to="/">Book a movie</Link></p>
      )}
      {bookings.map(b => {
        const upcoming = new Date(b.startTime) > new Date();
        return (
          <div className="card" key={b.bookingId}>
            <div className="row-between">
              <h3>{b.movieTitle}</h3>
              <span className={`badge ${b.status.toLowerCase()}`}>{b.status}</span>
            </div>
            <p className="muted">
              {b.screen} · {new Date(b.startTime).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })}
            </p>
            <p>Seats: <b>{b.seats.join(', ')}</b> · Total: <b>₹{b.totalAmount}</b></p>
            {b.status === 'CONFIRMED' && upcoming && (
              <button className="danger" disabled={busyId === b.bookingId} onClick={() => cancel(b.bookingId)}>
                {busyId === b.bookingId ? 'Cancelling...' : 'Cancel booking'}
              </button>
            )}
          </div>
        );
      })}
    </div>
  );
}