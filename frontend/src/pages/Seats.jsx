import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Client } from '@stomp/stompjs';
import { api, getToken, logout } from '../api';

const MAX_SEATS = 6;
const WS_URL = 'ws://localhost:8080/ws';

export default function Seats() {
  const { showId } = useParams();
  const navigate = useNavigate();

  const [seats, setSeats] = useState([]);                       // server se aayi seats
  const [selected, setSelected] = useState([]);                 // chuni hui (abhi lock nahi)
  const [mine, setMine] = useState({ ids: [], expiry: null });  // meri locked seats
  const [now, setNow] = useState(Date.now());
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [booking, setBooking] = useState(null);
  const [show, setShow] = useState(null);                       // movie ka naam, time, price

  const handleError = e => {
    if (e.status === 401) { logout(); navigate('/login'); return; }
    setError(e.message);
  };

  const load = () =>
    api(`/api/shows/${showId}/seats`).then(setSeats).catch(handleError);

  // 1. Page khulte hi seat map aur show details laao
  useEffect(() => {
    if (!getToken()) { navigate('/login'); return; }
    load();
    api(`/api/shows/${showId}`).then(setShow).catch(handleError);
  }, [showId]);

  // 2. Live updates (WebSocket)
  useEffect(() => {
    if (!getToken()) return;
    const client = new Client({ brokerURL: WS_URL, reconnectDelay: 3000 });

    client.onConnect = () => {
      client.subscribe(`/topic/shows/${showId}/seats`, msg => {
        const u = JSON.parse(msg.body);
        setSeats(prev => prev.map(s =>
          u.showSeatIds.includes(s.showSeatId) ? { ...s, status: u.status } : s));
        if (u.status !== 'AVAILABLE') {
          setSelected(prev => prev.filter(id => !u.showSeatIds.includes(id)));
        }
        if (u.status !== 'LOCKED') {
          setMine(prev => ({ ...prev, ids: prev.ids.filter(id => !u.showSeatIds.includes(id)) }));
        }
      });
      load(); // reconnect par koi update chhoota na rahe
    };

    client.activate();
    return () => { client.deactivate(); };
  }, [showId]);

  // 3. Countdown
  useEffect(() => {
    if (mine.ids.length === 0) return;
    const t = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(t);
  }, [mine.ids.length]);

  const remaining = mine.ids.length > 0 && mine.expiry
    ? Math.max(0, Math.floor((new Date(mine.expiry.slice(0, 23)).getTime() - now) / 1000))
    : 0;

  useEffect(() => {
    if (mine.ids.length > 0 && remaining === 0) {
      setMine({ ids: [], expiry: null });
      setError('Your seat lock expired. Please select seats again.');
    }
  }, [remaining, mine.ids.length]);

  // Seats ko row (A, B, C...) ke hisaab se jodo
  const rows = useMemo(() => {
    const map = {};
    seats.forEach(s => { (map[s.seatNumber[0]] ||= []).push(s); });
    Object.values(map).forEach(list =>
      list.sort((a, b) => parseInt(a.seatNumber.slice(1)) - parseInt(b.seatNumber.slice(1))));
    return Object.entries(map).sort(([a], [b]) => a.localeCompare(b));
  }, [seats]);

  const seatClass = s => {
    if (mine.ids.includes(s.showSeatId)) return 'seat mine';
    if (selected.includes(s.showSeatId)) return 'seat selected';
    return 'seat ' + s.status.toLowerCase();
  };

  const toggle = s => {
    if (s.status !== 'AVAILABLE' || mine.ids.length > 0) return;
    setError('');
    setSelected(prev =>
      prev.includes(s.showSeatId) ? prev.filter(id => id !== s.showSeatId)
      : prev.length >= MAX_SEATS ? prev
      : [...prev, s.showSeatId]);
  };

  const lockSeats = async () => {
    setError(''); setMessage('');
    try {
      const res = await api(`/api/shows/${showId}/seats/lock`, {
        method: 'POST', body: { showSeatIds: selected },
      });
      setMine({ ids: res.showSeatIds, expiry: res.lockExpiry });
      setNow(Date.now());
      setSelected([]);
      setMessage('Seats locked! Complete the payment before the timer ends.');
    } catch (e) {
      handleError(e);
      setSelected([]);
      load();
    }
  };

  const pay = async () => {
    setError(''); setMessage('');
    try {
      const b = await api('/api/bookings', {
        method: 'POST', body: { showId: Number(showId), showSeatIds: mine.ids },
      });
      setMine({ ids: [], expiry: null });
      setBooking(b);
    } catch (e) {
      handleError(e);
      load();
    }
  };

const release = async () => {
    setError(''); setMessage('');
    try {
      await api(`/api/shows/${showId}/seats/release`, {
        method: 'POST', body: { showSeatIds: mine.ids },
      });
    } catch (e) {
      // Server 204 (khaali body) deta hai. Agar api() use JSON padhne ki koshish mein
      // toot jaye to wo status ke bina error hota hai, use success maano.
      if (e.status) { handleError(e); load(); return; }
    }
    setMine({ ids: [], expiry: null });
    setMessage('Seats released. You can pick again.');
  };

  const names = ids => seats.filter(s => ids.includes(s.showSeatId)).map(s => s.seatNumber).join(', ');
  const mm = String(Math.floor(remaining / 60)).padStart(2, '0');
  const ss = String(remaining % 60).padStart(2, '0');

  if (booking) {
    return (
      <div className="card">
        <h2>Booking confirmed 🎉</h2>
        <p><b>{booking.movieTitle}</b> · {booking.screen}</p>
        <p>{new Date(booking.startTime).toLocaleString()}</p>
        <p>Seats: {booking.seats.join(', ')}</p>
        <p>Total: ₹{booking.totalAmount}</p>
        <Link to="/">Back to movies</Link>
      </div>
    );
  }

  return (
    <div>
      {/* <h2>Select your seats</h2> */}
            <h2>Select your seats</h2>
      {show && (
        <div className="card show-info">
          <h3>{show.movieTitle}</h3>
          <p className="muted">
            {show.screen} · {new Date(show.startTime).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })} · ₹{show.price} per seat
          </p>
        </div>
      )}
      <div className="screen-bar">SCREEN</div>

      {rows.map(([letter, list]) => (
        <div className="seat-row" key={letter}>
          <span className="row-label">{letter}</span>
          {list.map(s => (
            <button
              key={s.showSeatId}
              className={seatClass(s)}
              disabled={s.status !== 'AVAILABLE' || mine.ids.length > 0}
              onClick={() => toggle(s)}
              title={`${s.seatNumber} · ${s.status}`}
            >
              {s.seatNumber.slice(1)}
            </button>
          ))}
        </div>
      ))}

      <div className="legend">
        <span><i style={{ background: '#2f8f5b55' }} />Available</span>
        <span><i style={{ background: '#4f7cff' }} />Selected</span>
        <span><i style={{ background: '#a855f7' }} />Your lock</span>
        <span><i style={{ background: '#d98e04' }} />Locked by others</span>
        <span><i style={{ background: '#4a4f5e' }} />Booked</span>
      </div>

      {error && <p className="error center">{error}</p>}
      {message && <p className="ok center">{message}</p>}

      {/* <div className="actions">
        {mine.ids.length === 0 ? (
          <>
            <span className="muted">
              {selected.length ? `Selected: ${names(selected)}` : `Pick up to ${MAX_SEATS} seats`}
            </span>
            <button onClick={lockSeats} disabled={selected.length === 0}>
              Lock {selected.length || ''} seat{selected.length === 1 ? '' : 's'}
            </button>
          </>
        ) : (
          <>
            <span>Locked: <b>{names(mine.ids)}</b> · time left <b>{mm}:{ss}</b></span>
            <button onClick={pay}>Pay now</button>
          </>
        )}
      </div> */}
      <div className="actions">
        {mine.ids.length === 0 ? (
          <>
            <span className="muted">
              {selected.length
                ? `Selected: ${names(selected)}${show ? ` · ₹${selected.length * show.price}` : ''}`
                : `Pick up to ${MAX_SEATS} seats`}
            </span>
            <button onClick={lockSeats} disabled={selected.length === 0}>
              Lock {selected.length || ''} seat{selected.length === 1 ? '' : 's'}
            </button>
          </>
        ) : (
          <>
            <span>Locked: <b>{names(mine.ids)}</b> · time left <b>{mm}:{ss}</b></span>
            <button onClick={pay}>Pay now</button>
            <button className="secondary" onClick={release}>Release seats</button>
          </>
        )}
      </div>
    </div>
  );
}