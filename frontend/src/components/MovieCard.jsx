import { useRef } from 'react';

export default function MovieCard({ movie, canManage, canPlay, isReady, onDelete, onUpload, onPlay }) {
  const fileInput = useRef(null);

  return (
    <div className="movie-card">
      <span className="title">{movie.title}</span>
      <span className="meta">
        {movie.genre} · {movie.releaseYear}
      </span>
      <span className="meta">{isReady ? 'Ready to stream' : 'Not yet available'}</span>

      <div className="row">
        {canPlay && isReady && <button onClick={() => onPlay(movie.id)}>Play</button>}
        {canManage && (
          <>
            <input
              ref={fileInput}
              type="file"
              accept="video/*"
              style={{ display: 'none' }}
              onChange={(e) => {
                if (e.target.files[0]) {
                  onUpload(movie.id, e.target.files[0]);
                  e.target.value = '';
                }
              }}
            />
            <button className="secondary" onClick={() => fileInput.current.click()}>
              Upload video
            </button>
            <button className="danger" onClick={() => onDelete(movie.id)}>
              Delete
            </button>
          </>
        )}
      </div>
    </div>
  );
}
