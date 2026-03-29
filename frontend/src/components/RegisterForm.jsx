import { useState } from 'react';

export default function RegisterForm({ onSubmit, switchToLogin, hidden }) {
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    phoneNumber: '',
    role: 'STUDENT'
  });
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
        <h4 className="card-title mb-3">Register</h4>
        {error && <div className="alert alert-danger">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label className="form-label">Full name</label>
            <input className="form-control" name="fullName" value={form.fullName} onChange={handleChange} required />
          </div>
          <div className="mb-3">
            <label className="form-label">Email</label>
            <input className="form-control" name="email" type="email" value={form.email} onChange={handleChange} required />
          </div>
          <div className="mb-3">
            <label className="form-label">Password</label>
            <input className="form-control" name="password" type="password" value={form.password} onChange={handleChange} required />
          </div>
          <div className="mb-3">
            <label className="form-label">Phone number</label>
            <input className="form-control" name="phoneNumber" value={form.phoneNumber} onChange={handleChange} required />
          </div>
          <div className="mb-3">
            <label className="form-label">Role</label>
            <select className="form-select" name="role" value={form.role} onChange={handleChange}>
              <option value="STUDENT">Student</option>
              <option value="PROFESSOR">Professor</option>
            </select>
          </div>
          <button className="btn btn-success w-100 mb-3">Register</button>
        </form>
        <button className="btn btn-link px-0" onClick={switchToLogin}>Already have an account? Login here</button>
      </div>
    </div>
  );
}
