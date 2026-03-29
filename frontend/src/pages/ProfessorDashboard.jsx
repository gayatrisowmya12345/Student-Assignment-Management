import { useEffect, useState } from 'react';
import { apiRequest } from '../api';
import AssignmentTable from '../components/AssignmentTable';

export default function ProfessorDashboard() {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [data, setData] = useState([]);
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState({ title: '', subject: '', description: '', startDate: '', endDate: '', priority: 'MEDIUM', studentId: '' });

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const [assignments, studentList] = await Promise.all([
        apiRequest('/api/professor/assignments'),
        apiRequest('/api/professor/assignments/students')
      ]);
      setData(assignments);
      setStudents(studentList);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleCreateAssignment = async (event) => {
    event.preventDefault();
    try {
      const isAssignToAll = form.studentId === 'ALL';
      const payload = { 
        ...form, 
        studentId: isAssignToAll ? null : Number(form.studentId),
        assignToAll: isAssignToAll 
      };

      await apiRequest('/api/professor/assignments', {
        method: 'POST',
        body: JSON.stringify(payload)
      });
      setForm({ title: '', subject: '', description: '', startDate: '', endDate: '', priority: 'MEDIUM', studentId: '' });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleReview = async (assignmentId, approved, reviewData) => {
    try {
      await apiRequest(`/api/professor/assignments/${assignmentId}/${approved ? 'approve' : 'reject'}`, {
        method: 'PUT',
        body: JSON.stringify({ 
          remarks: reviewData?.remarks || 'Reviewed via Quick Actions', 
          score: reviewData?.score ? parseInt(reviewData.score) : null 
        })
      });
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDownload = async (assignmentId, fileName) => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`http://localhost:8080/api/professor/assignments/${assignmentId}/download`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!response.ok) throw new Error("Download failed");
      const blob = await response.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = fileName;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch(err) {
      setError(err.message);
    }
  };

  if (loading) return <div className="alert alert-secondary shadow-sm">Loading professor dashboard...</div>;

  return (
    <div className="row g-4 fade-in">
      {error && <div className="col-12"><div className="alert alert-danger">{error}</div></div>}

      <div className="col-lg-4">
        <div className="card shadow-sm h-100 border-top border-primary border-4">
          <div className="card-body p-4">
            <h5 className="mb-4 fw-bold">Create Assignment</h5>
            <form onSubmit={handleCreateAssignment}>
              <div className="mb-3">
                <input className="form-control" placeholder="Assignment Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
              </div>
              <div className="mb-3">
                <input className="form-control" placeholder="Subject / Course" value={form.subject} onChange={(e) => setForm({ ...form, subject: e.target.value })} required />
              </div>
              <div className="mb-3">
                <textarea className="form-control" placeholder="Description & Instructions" rows="3" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
              </div>
              <div className="row g-2 mb-3">
                <div className="col-6">
                  <label className="form-label small text-muted mb-1">Start Date</label>
                  <input type="date" className="form-control" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} required />
                </div>
                <div className="col-6">
                  <label className="form-label small text-muted mb-1">Deadline</label>
                  <input type="date" className="form-control" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} required />
                </div>
              </div>
              <div className="row g-2 mb-4">
                <div className="col-md-6">
                  <select className="form-select" value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })}>
                    <option value="LOW">Low Priority</option>
                    <option value="MEDIUM">Medium Priority</option>
                    <option value="HIGH">High Priority</option>
                  </select>
                </div>
                <div className="col-md-6">
                  <select className="form-select" value={form.studentId} onChange={(e) => setForm({ ...form, studentId: e.target.value })} required>
                    <option value="">Select Student</option>
                    <option value="ALL" className="fw-bold text-primary">All Students (Current Batch)</option>
                    {students.map((student) => <option key={student.id} value={student.id}>{student.fullName}</option>)}
                  </select>
                </div>
              </div>
              <button className="btn btn-primary w-100 rounded-pill fw-bold py-2">Create & Assign</button>
            </form>
          </div>
        </div>
      </div>

      <div className="col-lg-8">
        <AssignmentTable 
          role="PROFESSOR" 
          data={data} 
          onReview={handleReview} 
          onDownload={handleDownload} 
        />
      </div>
    </div>
  );
}
