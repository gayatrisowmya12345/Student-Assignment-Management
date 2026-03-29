import { useState } from 'react';

export default function AssignmentTable({ role, data, onComplete, onReview, onDownload }) {
  const [files, setFiles] = useState({});
  const [reviewingId, setReviewingId] = useState(null);
  const [reviewData, setReviewData] = useState({ score: '', remarks: '' });

  const handleFileChange = (e, id) => {
    setFiles({ ...files, [id]: e.target.files[0] });
  };

  return (
    <div className="card shadow-sm h-100">
      <div className="card-body">
        <h5 className="mb-3">Assignments</h5>
        {data.length === 0 ? <p className="text-muted">No assignments found.</p> : (
          <div className="table-responsive">
            <table className="table table-striped align-middle">
              <thead>
                <tr>
                  <th>Title</th>
                  <th>Subject</th>
                  <th>Dates</th>
                  <th>Status</th>
                  <th>Score</th>
                  <th>Priority</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {data.map((item) => (
                  <tr key={item.id}>
                    <td>{item.title}<div className="small text-muted">{item.studentName || item.professorName}</div></td>
                    <td>{item.subject}</td>
                    <td>{item.startDate} → {item.endDate}</td>
                    <td>
                      <span className={`badge ${
                        item.status === 'COMPLETED' ? 'bg-success' : 
                        item.status === 'CLOSED' ? 'bg-secondary' : 'bg-primary'
                      }`}>
                        {item.status}
                      </span>
                    </td>
                    <td>
                      {item.score !== undefined && item.score !== null ? (
                        <span className="fw-bold fs-6 text-dark">{item.score}<span className="text-muted small">/100</span></span>
                      ) : <span className="text-muted small">—</span>}
                    </td>
                    <td>
                      <span className={`badge ${
                        item.priority === 'HIGH' ? 'bg-danger' : 
                        item.priority === 'MEDIUM' ? 'bg-warning text-dark' : 'bg-info'
                      }`}>
                        {item.priority}
                      </span>
                    </td>
                    <td>
                      {role === 'STUDENT' && item.status !== 'CLOSED' && item.status !== 'COMPLETED' && (
                        <div className="d-flex flex-column gap-2">
                          {new Date().toISOString().split('T')[0] > item.endDate ? (
                             <span className="badge bg-danger text-wrap p-2">Submission Disabled: Deadline Passed</span>
                          ) : (
                            <>
                              <input type="file" className="form-control form-control-sm" onChange={(e) => handleFileChange(e, item.id)} />
                              <button className="btn btn-sm btn-success fw-bold" onClick={() => onComplete(item.id, files[item.id])}>
                                {files[item.id] ? "Upload & Complete" : "Mark Complete"}
                              </button>
                            </>
                          )}
                        </div>
                      )}
                      {role === 'PROFESSOR' && item.status === 'COMPLETED' && (
                        <div className="d-flex flex-column gap-2">
                          {item.submittedFileName && (
                            <button className="btn btn-sm btn-info text-white" onClick={() => onDownload(item.id, item.submittedFileName)}>
                              Download File
                            </button>
                          )}
                          {reviewingId === item.id ? (
                            <div className="d-flex flex-column gap-2 mt-1 fade-in bg-light p-2 rounded border">
                              <input type="number" min="0" max="100" placeholder="Score (0-100)" className="form-control form-control-sm" value={reviewData.score} onChange={e => setReviewData({...reviewData, score: e.target.value})} />
                              <textarea placeholder="Feedback remarks..." className="form-control form-control-sm" rows="2" value={reviewData.remarks} onChange={e => setReviewData({...reviewData, remarks: e.target.value})}></textarea>
                              <div className="d-flex gap-2">
                                <button className="btn btn-sm btn-success flex-grow-1 fw-bold" onClick={() => { onReview(item.id, true, reviewData); setReviewingId(null); }}>Approve</button>
                                <button className="btn btn-sm btn-danger flex-grow-1 fw-bold" onClick={() => { onReview(item.id, false, reviewData); setReviewingId(null); }}>Reject</button>
                              </div>
                              <button className="btn btn-sm btn-outline-secondary w-100" onClick={() => setReviewingId(null)}>Cancel Drop</button>
                            </div>
                          ) : (
                            <button className="btn btn-sm btn-primary w-100 fw-bold" onClick={() => { setReviewingId(item.id); setReviewData({ score: '', remarks: '' }); }}>Evaluate</button>
                          )}
                        </div>
                      )}
                      {!(role === 'STUDENT' && item.status !== 'CLOSED' && item.status !== 'COMPLETED') && !(role === 'PROFESSOR' && item.status === 'COMPLETED') && (
                        <div className="d-flex flex-column gap-2">
                          {item.submittedFileName && (
                            <button className="btn btn-sm btn-outline-info w-100" onClick={() => onDownload(item.id, item.submittedFileName)}>
                              View Submission
                            </button>
                          )}
                          {!item.submittedFileName && <span className="text-muted d-block text-center small">—</span>}
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
