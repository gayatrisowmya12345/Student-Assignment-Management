import { useState } from 'react';

export default function LoginForm({ onSubmit, switchToRegister, hidden }) {
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');

  if (hidden) return null;

  const handleChange = (event) => {
    setForm({ ...form, [event.target.name]: event.target.value });
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    try {
      await onSubmit(form);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="card shadow-sm h-100">
      <div className="card-body">
        <h4 className="card-title mb-3">Login</h4>
        {error && <div className="alert alert-danger">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label className="form-label">Email</label>
            <input className="form-control" name="email" value={form.email} onChange={handleChange} required />
          </div>
          <div className="mb-3">
            <label className="form-label">Password</label>
            <input type="password" className="form-control" name="password" value={form.password} onChange={handleChange} required />
          </div>
          <button className="btn btn-primary w-100 mb-3">Login</button>
        </form>
        <button className="btn btn-link px-0" onClick={switchToRegister}>Need an account? Register here</button>
        <div className="small text-muted mt-3">
          Demo accounts:<br />
          Admin: admin@studenttracker.com / Admin@123<br />
          Professor: professor@studenttracker.com / Professor@123<br />
          Student: student@studenttracker.com / Student@123
        </div>
      </div>
    </div>
  );
}
