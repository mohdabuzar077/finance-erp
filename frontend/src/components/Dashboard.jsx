import { useRef, useState } from 'react';
import { uploadFile } from '../api.js';
import DataView from './DataView.jsx';

const ACCEPT = '.txt,.csv,.log,.xlsx,.xls';

export default function Dashboard({ session, onLogout }) {
  const inputRef = useRef(null);
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const onSelect = async (e) => {
    const file = e.target.files?.[0];
    e.target.value = ''; // allow re-selecting the same file
    if (!file) return;

    setError('');
    setLoading(true);
    try {
      setData(await uploadFile(file, session.token));
    } catch (err) {
      if (err.status === 401 || err.status === 403) {
        onLogout(); // token expired
        return;
      }
      setData(null);
      setError(err.message === 'Failed to fetch' ? 'Cannot reach the server.' : err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page">
      <header className="topbar">
        <strong>File Reader</strong>
        <div className="right">
          <span className="muted">Signed in as {session.username}</span>
          <button onClick={onLogout}>Log out</button>
        </div>
      </header>

      <main className="content">
        <section className="card upload">
          <div>
            <h2>Upload a file</h2>
            <p className="muted">Supports text (.txt, .csv, .log) and Excel (.xlsx, .xls), up to 10 MB.</p>
          </div>
          <input ref={inputRef} type="file" accept={ACCEPT} onChange={onSelect} hidden />
          <button className="primary" onClick={() => inputRef.current?.click()} disabled={loading}>
            {loading ? 'Reading file…' : 'Choose file'}
          </button>
        </section>

        {error && <div className="error" role="alert">{error}</div>}
        {data && <DataView data={data} />}
        {!data && !error && !loading && <p className="muted empty">No file uploaded yet.</p>}
      </main>
    </div>
  );
}
