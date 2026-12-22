import { useState } from 'react';
import Login from './components/Login.jsx';
import Dashboard from './components/Dashboard.jsx';

function readSession() {
  try {
    const raw = sessionStorage.getItem('session');
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export default function App() {
  const [session, setSession] = useState(readSession);

  const handleLogin = (s) => {
    try { sessionStorage.setItem('session', JSON.stringify(s)); } catch { /* ignore */ }
    setSession(s);
  };

  const handleLogout = () => {
    try { sessionStorage.removeItem('session'); } catch { /* ignore */ }
    setSession(null);
  };

  return session
    ? <Dashboard session={session} onLogout={handleLogout} />
    : <Login onLogin={handleLogin} />;
}
