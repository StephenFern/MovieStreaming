import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';
import MovieCard from '../components/MovieCard';

export default function MoviesPage() {
  const { user } = useAuth();
  const [movies, setMovies] = useState([]);
  const [readyMovieIds, setReadyMovieIds] = useState(new Set());
  const [search, setSearch] = useState('');
  const [error, setError] = useState(null);
  const [status, setStatus] = useState(null);
  const [newMovie, setNewMovie] = useState({ title: '', genre: '', releaseYear: '' });

  async function loadMovies(title) {
    try {
      const path = title ? `/movies/search?title=${encodeURIComponent(title)}` : '/movies';
      const loaded = await api.get(path);
      setMovies(loaded);
      setError(null);

      const readyChecks = await Promise.all(
        loaded.map((m) => api.get(`/streaming/variants/${m.id}`).then((v) => (v.length > 0 ? m.id : null))),
      );
      setReadyMovieIds(new Set(readyChecks.filter((id) => id !== null)));
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadMovies('');
  }, []);

  function handleSearch(e) {
    e.preventDefault();
    loadMovies(search);
  }

  async function handleDelete(id) {
    try {
      await api.del(`/movies/${id}`);
      setMovies((current) => current.filter((m) => m.id !== id));
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleAdd(e) {
    e.preventDefault();
    try {
      await api.post('/movies', {
        title: newMovie.title,
        genre: newMovie.genre,
        releaseYear: Number(newMovie.releaseYear),
      });
      setNewMovie({ title: '', genre: '', releaseYear: '' });
      loadMovies(search);
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleUpload(movieId, file) {
    setStatus(`Uploading ${file.name}...`);
    try {
      await api.upload(`/admin/movies/${movieId}/upload`, file);
      setStatus(`Uploaded - transcoding started for movie ${movieId}. Check back shortly.`);
    } catch (err) {
      setError(err.message);
      setStatus(null);
    }
  }

  async function handlePlay(movieId) {
    try {
      const response = await api.post(`/streaming/play/${movieId}`);
      window.open(response.manifestUrl, '_blank');
    } catch (err) {
      setError(err.message);
    }
  }

  const isAdmin = user?.role === 'ADMIN';

  return (
    <div>
      <h1>Browse</h1>
      <p className="subtitle">{movies.length} title(s)</p>

      <form className="toolbar" onSubmit={handleSearch}>
        <input placeholder="Search by title" value={search} onChange={(e) => setSearch(e.target.value)} />
        <button type="submit">Search</button>
        {search && (
          <button
            type="button"
            className="secondary"
            onClick={() => {
              setSearch('');
              loadMovies('');
            }}
          >
            Clear
          </button>
        )}
      </form>

      {error && <p className="error">{error}</p>}
      {status && <p className="subtitle">{status}</p>}

      <div className="movie-grid">
        {movies.map((movie) => (
          <MovieCard
            key={movie.id}
            movie={movie}
            canManage={isAdmin}
            canPlay={!!user}
            isReady={readyMovieIds.has(movie.id)}
            onDelete={handleDelete}
            onUpload={handleUpload}
            onPlay={handlePlay}
          />
        ))}
      </div>

      {isAdmin && (
        <div style={{ marginTop: 40 }}>
          <h1>Add a movie</h1>
          <form className="toolbar" onSubmit={handleAdd}>
            <input
              placeholder="Title"
              value={newMovie.title}
              onChange={(e) => setNewMovie({ ...newMovie, title: e.target.value })}
              required
            />
            <input
              placeholder="Genre"
              value={newMovie.genre}
              onChange={(e) => setNewMovie({ ...newMovie, genre: e.target.value })}
            />
            <input
              placeholder="Year"
              value={newMovie.releaseYear}
              onChange={(e) => setNewMovie({ ...newMovie, releaseYear: e.target.value })}
              style={{ maxWidth: 90 }}
            />
            <button type="submit">Add</button>
          </form>
        </div>
      )}
    </div>
  );
}
