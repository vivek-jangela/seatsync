import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, logout } from '../api';

export default function Admin() {
  const navigate = useNavigate();
  const [movies, setMovies] = useState([]);
  const [movie, setMovie] = useState({ title: '', language: 'English', durationMinutes: '', posterUrl: '' });
  const [show, setShow] = useState({ movieId: '', startTime: '', screen: 'Screen 1', price: '' });
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const handleError = e => {
    if (e.status === 401) { logout(); navigate('/login'); return; }
    setError(e.message);
  };

  const loadMovies = () => api('/api/movies').then(setMovies).catch(handleError);

  useEffect(() => {
    if (localStorage.getItem('role') !== 'ADMIN') { navigate('/'); return; }
    loadMovies();
  }, []);

  const addMovie = async e => {
    e.preventDefault();
    setMsg(''); setError('');
    try {
      await api('/api/movies', {
        method: 'POST',
        body: { ...movie, durationMinutes: Number(movie.durationMinutes) },
      });
      setMsg(`Movie "${movie.title}" added`);
      setMovie({ title: '', language: 'English', durationMinutes: '', posterUrl: '' });
      loadMovies();
    } catch (err) { handleError(err); }
  };

  const addShow = async e => {
    e.preventDefault();
    setMsg(''); setError('');
    try {
      const start = show.startTime.length === 16 ? show.startTime + ':00' : show.startTime;
      await api('/api/shows', {
        method: 'POST',
        body: { movieId: Number(show.movieId), startTime: start, screen: show.screen, price: Number(show.price) },
      });
      setMsg('Show added with all seats');
      setShow({ ...show, startTime: '', price: '' });
    } catch (err) { handleError(err); }
  };

  const setM = e => setMovie({ ...movie, [e.target.name]: e.target.value });
  const setS = e => setShow({ ...show, [e.target.name]: e.target.value });

  return (
    <div>
      <h2>Admin panel</h2>
      {msg && <p className="ok">{msg}</p>}
      {error && <p className="error">{error}</p>}

      <form className="card form wide" onSubmit={addMovie}>
        <h3>Add movie</h3>
        <input name="title" placeholder="Title" value={movie.title} onChange={setM} required />
        <input name="language" placeholder="Language" value={movie.language} onChange={setM} />
        <input name="durationMinutes" type="number" min="1" placeholder="Duration (minutes)" value={movie.durationMinutes} onChange={setM} required />
        <input name="posterUrl" placeholder="Poster URL (optional)" value={movie.posterUrl} onChange={setM} />
        <button type="submit">Add movie</button>
      </form>

      <form className="card form wide" onSubmit={addShow}>
        <h3>Add show</h3>
        <select name="movieId" value={show.movieId} onChange={setS} required>
          <option value="">Select movie</option>
          {movies.map(m => <option key={m.id} value={m.id}>{m.title}</option>)}
        </select>
        <input name="startTime" type="datetime-local" value={show.startTime} onChange={setS} required />
        <select name="screen" value={show.screen} onChange={setS}>
          <option>Screen 1</option>
          <option>Screen 2</option>
        </select>
        <input name="price" type="number" min="1" placeholder="Ticket price (₹)" value={show.price} onChange={setS} required />
        <button type="submit">Add show</button>
      </form>
    </div>
  );
}