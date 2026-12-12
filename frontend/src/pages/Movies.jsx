import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';

export default function Movies() {
  const [movies, setMovies] = useState([]);
  const [shows, setShows] = useState({});
  const [error, setError] = useState('');

  useEffect(() => {
    api('/api/movies')
      .then(async list => {
        setMovies(list);
        const entries = await Promise.all(
          list.map(async m => [m.id, await api(`/api/movies/${m.id}/shows`)])
        );
        setShows(Object.fromEntries(entries));
      })
      .catch(e => setError(e.message));
  }, []);

  if (error) return <p className="error">{error}</p>;

  return (
    <div>
      <h2>Now showing</h2>
      {movies.length === 0 && <p className="muted">No movies yet.</p>}
      {movies.map(m => (
        <div className="card" key={m.id}>
          <h3>{m.title}</h3>
          <p className="muted">{m.language} · {m.durationMinutes} min</p>
          <div className="shows">
            {(shows[m.id] || []).map(s => (
              <Link className="show-btn" key={s.id} to={`/shows/${s.id}`}>
                {new Date(s.startTime).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })}
                <small> · {s.screen} · ₹{s.price}</small>
              </Link>
            ))}
            {(shows[m.id] || []).length === 0 && <span className="muted">No shows</span>}
          </div>
        </div>
      ))}
    </div>
  );
}