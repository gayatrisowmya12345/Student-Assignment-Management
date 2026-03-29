import { useEffect, useState } from 'react';
import { apiRequest } from '../api';

export default function AdminDashboard() {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [dashboardMetrics, setDashboardMetrics] = useState(null);
  const [students, setStudents] = useState([]);
  const [professors, setProfessors] = useState([]);
  const [pendingProfessors, setPendingProfessors] = useState([]);

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const [pending, studentList, profList, metrics] = await Promise.all([
        apiRequest('/api/admin/pending-professors'),
        apiRequest('/api/admin/students'),
        apiRequest('/api/admin/professors'),
        apiRequest('/api/admin/dashboard')
      ]);
      setPendingProfessors(pending);
      setStudents(studentList);
      setProfessors(profList);
      setDashboardMetrics(metrics);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleApproval = async (userId, approved) => {
    try {
      await apiRequest(`/api/admin/professors/${userId}/approval?approved=${approved}`, { method: 'PUT' });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleRemoveUser = async (userId) => {
    const remarks = prompt("Enter remarks for removing this user (will be emailed to them):");
    if (remarks) {
      if (window.confirm("Are you sure you want to completely remove this user?")) {
        try {
          await apiRequest(`/api/admin/users/${userId}?remarks=${encodeURIComponent(remarks)}`, { method: 'DELETE' });
          await loadData();
        } catch (err) {
          setError(err.message);
        }
      }
    }
  };

  if (loading) return <div className="alert alert-secondary shadow-sm">Loading admin dashboard...</div>;

  return (
    <div className="row g-4 fade-in">
      {error && <div className="col-12"><div className="alert alert-danger">{error}</div></div>}

      <div className="col-12">
        <h4 className="fw-bold mb-3 text-primary">System Analytics</h4>
        <div className="row g-3">
          <div className="col-md-3">
            <div className="card shadow-sm bg-primary text-white h-100">
              <div className="card-body text-center d-flex flex-column justify-content-center">
                <h2 className="display-5 fw-bold mb-0">{dashboardMetrics?.students || 0}</h2>
                <span className="text-white-50 text-uppercase tracking-wide small">Total Students</span>
              </div>
            </div>
          </div>
          <div className="col-md-3">
            <div className="card shadow-sm bg-success text-white h-100">
              <div className="card-body text-center d-flex flex-column justify-content-center">
                <h2 className="display-5 fw-bold mb-0">{dashboardMetrics?.professors || 0}</h2>
                <span className="text-white-50 text-uppercase tracking-wide small">Total Instructors</span>
              </div>
            </div>
          </div>
          <div className="col-md-3">
            <div className="card shadow-sm bg-warning text-dark h-100">
              <div className="card-body text-center d-flex flex-column justify-content-center">
                <h2 className="display-5 fw-bold mb-0">{dashboardMetrics?.pendingProfessors || 0}</h2>
                <span className="text-dark-50 text-uppercase tracking-wide small">Pending Approvals</span>
              </div>
            </div>
          </div>
          <div className="col-md-3">
            <div className="card shadow-sm bg-info text-dark h-100">
              <div className="card-body text-center d-flex flex-column justify-content-center">
                <h2 className="display-5 fw-bold mb-0">{dashboardMetrics?.totalAssignments || 0}</h2>
                <span className="text-dark-50 text-uppercase tracking-wide small">Assignments Created</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="col-12 mt-5">
        <h4 className="fw-bold mb-3 text-dark">User Management & Approvals</h4>
        <div className="row g-4">
          <div className="col-lg-6">
            <div className="card shadow-sm h-100">
              <div className="card-body">
                <h5 className="mb-3">Pending Professor Approvals</h5>
                {pendingProfessors.length === 0 ? <p className="text-muted">No pending approvals.</p> : (
                  <div className="table-responsive">
                    <table className="table table-hover align-middle">
                      <thead className="table-light"><tr><th>Name</th><th>Email</th><th>Action</th></tr></thead>
                      <tbody>
                        {pendingProfessors.map((prof) => (
                          <tr key={prof.id}>
                            <td>{prof.fullName}</td>
                            <td>{prof.email}</td>
                            <td>
                              <button className="btn btn-sm btn-success me-2 rounded-pill px-3" onClick={() => handleApproval(prof.id, true)}>Approve</button>
                              <button className="btn btn-sm btn-outline-danger rounded-pill px-3" onClick={() => handleApproval(prof.id, false)}>Reject</button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          </div>
          
          <div className="col-lg-6">
            <div className="card shadow-sm h-100">
              <div className="card-body">
                <h5 className="mb-3">All Professors</h5>
                {professors.length === 0 ? <p className="text-muted">No professors registered yet.</p> : (
                  <div className="table-responsive">
                    <table className="table table-hover align-middle">
                      <thead className="table-light"><tr><th>Name</th><th>Status</th><th>Action</th></tr></thead>
                      <tbody>
                        {professors.map((prof) => (
                          <tr key={prof.id}>
                            <td>{prof.fullName}<div className="small text-muted">{prof.email}</div></td>
                            <td>
                              <span className={`badge ${
                                prof.approvalStatus === 'APPROVED' ? 'bg-success' : 
                                prof.approvalStatus === 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark'
                              }`}>
                                {prof.approvalStatus}
                              </span>
                            </td>
                            <td><button className="btn btn-sm btn-outline-danger rounded-pill" onClick={() => handleRemoveUser(prof.id)}>Remove</button></td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          </div>

          <div className="col-12">
            <div className="card shadow-sm">
              <div className="card-body">
                <h5 className="mb-3">Enrolled Students</h5>
                {students.length === 0 ? <p className="text-muted">No students registered yet.</p> : (
                  <div className="table-responsive">
                    <table className="table table-hover align-middle">
                      <thead className="table-light"><tr><th>Name</th><th>Email</th><th>Phone</th><th>Status</th><th>Action</th></tr></thead>
                      <tbody>
                        {students.map((student) => (
                          <tr key={student.id}>
                            <td>{student.fullName}</td>
                            <td>{student.email}</td>
                            <td>{student.phoneNumber || 'N/A'}</td>
                            <td><span className={`badge ${student.approvalStatus === 'APPROVED' ? 'bg-success' : 'bg-warning text-dark'}`}>{student.approvalStatus}</span></td>
                            <td><button className="btn btn-sm btn-outline-danger rounded-pill px-3" onClick={() => handleRemoveUser(student.id)}>Remove</button></td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
