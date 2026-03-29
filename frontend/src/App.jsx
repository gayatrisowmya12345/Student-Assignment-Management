import { useEffect, useState } from 'react';
import { apiRequest } from './api';
import LoginForm from './components/LoginForm';
import RegisterForm from './components/RegisterForm';
import Dashboard from './pages/Dashboard';

export default function App() {
  const [view, setView] = useState('login');
  const [session, setSession] = useState(() => ({
    token: localStorage.getItem('token'),
    role: localStorage.getItem('role'),
    approvalStatus: localStorage.getItem('approvalStatus')
  }));
  const [message, setMessage] = useState('');

  useEffect(() => {
    if (session.token) {
      setView('dashboard');
    }
  }, [session.token]);

  const handleLogin = async (payload) => {
    const data = await apiRequest('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify(payload)
    });

    localStorage.setItem('token', data.token);
    localStorage.setItem('role', data.role);
    localStorage.setItem('approvalStatus', data.approvalStatus);

    setSession({ token: data.token, role: data.role, approvalStatus: data.approvalStatus });
    setMessage(data.message);
  };

  const handleRegister = async (payload) => {
    const data = await apiRequest('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload)
    });
    setMessage(data.message);
    setView('login');
  };

  const handleLogout = () => {
    localStorage.clear();
    setSession({ token: null, role: null, approvalStatus: null });
    setView('login');
    setMessage('Logged out successfully.');
  };

  return (
    <div className="container py-5">
      <div className="mx-auto" style={{ maxWidth: '1100px' }}>
        <div className="d-flex justify-content-between align-items-center mb-4">
          <div>
            <h2 className="fw-bold mb-1">Student Assignment Management</h2>
            <p className="text-muted mb-0">Clean role-based demo for Admin, Professor, and Student.</p>
          </div>
          {session.token && <button className="btn btn-outline-danger" onClick={handleLogout}>Logout</button>}
        </div>

        {message && <div className="alert alert-info">{message}</div>}

        {!session.token ? (
          <div className="row g-4">
            <div className="col-md-6">
              <LoginForm onSubmit={handleLogin} switchToRegister={() => setView('register')} hidden={view !== 'login'} />
            </div>
            <div className="col-md-6">
              <RegisterForm onSubmit={handleRegister} switchToLogin={() => setView('login')} hidden={view !== 'register'} />
            </div>
          </div>
        ) : (
          <Dashboard role={session.role} approvalStatus={session.approvalStatus} />
        )}
      </div>
    </div>
  );
}
