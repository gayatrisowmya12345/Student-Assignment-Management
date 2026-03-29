import AdminDashboard from './AdminDashboard';
import ProfessorDashboard from './ProfessorDashboard';
import StudentDashboard from './StudentDashboard';

export default function Dashboard({ role, approvalStatus }) {
  // A clean wrapper component that determines what dashboard to mount
  // based on the logged in user's role. This delegates all data-fetching
  // to the specific role dashboard component, cleanly separating concerns.

  const renderDashboard = () => {
    switch (role) {
      case 'ADMIN':
        return <AdminDashboard />;
      case 'PROFESSOR':
        return <ProfessorDashboard />;
      case 'STUDENT':
        return <StudentDashboard />;
      default:
        return (
          <div className="alert alert-warning text-center p-4 shadow-sm">
            <h5 className="fw-bold text-dark">Unknown Role</h5>
            <p className="mb-0 text-muted">Please contact system administration.</p>
          </div>
        );
    }
  };

  return (
    <div className="dashboard-wrapper">
      <div className="card shadow-sm mb-4 border-0">
        <div className="card-body bg-light rounded px-4 py-3 d-flex justify-content-between align-items-center">
          <div>
            <h4 className="mb-1 text-dark fw-bold">{role} Portal</h4>
            <p className="text-muted mb-0 small text-uppercase tracking-wide">
              Approval Status: <span className={`badge ${approvalStatus === 'APPROVED' ? 'bg-success' : 'bg-warning text-dark'}`}>{approvalStatus}</span>
            </p>
          </div>
        </div>
      </div>

      {renderDashboard()}
    </div>
  );
}
