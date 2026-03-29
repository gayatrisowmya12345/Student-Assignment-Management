import { useEffect, useState } from 'react';
import { apiRequest } from '../api';
import AssignmentTable from '../components/AssignmentTable';

export default function StudentDashboard() {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [data, setData] = useState([]);

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const assignments = await apiRequest('/api/student/assignments');
      setData(assignments);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleComplete = async (assignmentId, file) => {
    try {
      if (file) {
        const formData = new FormData();
        formData.append('file', file);
        await apiRequest(`/api/student/assignments/${assignmentId}/upload`, { 
          method: 'POST',
          body: formData
        });
      } else {
        await apiRequest(`/api/student/assignments/${assignmentId}/complete`, { method: 'PUT' });
      }
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDownload = async (assignmentId, fileName) => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`http://localhost:8080/api/student/assignments/${assignmentId}/download`, {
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

  if (loading) return <div className="alert alert-secondary shadow-sm">Loading student dashboard...</div>;

  return (
    <div className="row g-4 fade-in">
      {error && <div className="col-12"><div className="alert alert-danger">{error}</div></div>}

      <div className="col-12">
        <AssignmentTable 
          role="STUDENT" 
          data={data} 
          onComplete={handleComplete} 
          onDownload={handleDownload} 
        />
      </div>
    </div>
  );
}
