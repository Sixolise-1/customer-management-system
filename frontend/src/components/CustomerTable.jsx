const STATUS_BADGE = {
  ACTIVE: 'bg-success',
  LEAD: 'bg-warning text-dark',
  INACTIVE: 'bg-secondary',
}

export default function CustomerTable({ customers, loading, onEdit, onDelete, deletingId }) {
  if (loading) {
    return (
      <div className="text-center py-5">
        <div className="spinner-border text-primary" role="status" />
        <p className="mt-2 text-muted">Loading customers...</p>
      </div>
    )
  }

  if (!customers.length) {
    return (
      <div className="text-center py-5 border rounded bg-light">
        <i className="bi bi-people fs-1 text-muted" />
        <p className="mt-2 mb-0 text-muted">No customers found.</p>
      </div>
    )
  }

  return (
    <div className="table-responsive">
      <table className="table table-hover align-middle bg-white shadow-sm rounded">
        <thead className="table-light">
          <tr>
            <th>#</th>
            <th>Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Company</th>
            <th>Status</th>
            <th style={{ width: '150px' }}>Actions</th>
          </tr>
        </thead>
        <tbody>
          {customers.map((c) => (
            <tr key={c.id}>
              <td>{c.id}</td>
              <td className="fw-semibold">
                {c.firstName} {c.lastName}
              </td>
              <td>{c.email}</td>
              <td>{c.phone || '—'}</td>
              <td>{c.company || '—'}</td>
              <td>
                <span className={`badge ${STATUS_BADGE[c.status] || 'bg-dark'}`}>
                  {c.status}
                </span>
              </td>
              <td>
                <button
                  className="btn btn-sm btn-outline-primary me-2"
                  onClick={() => onEdit(c)}
                  disabled={deletingId === c.id}
                >
                  <i className="bi bi-pencil" />
                </button>
                <button
                  className="btn btn-sm btn-outline-danger"
                  onClick={() => onDelete(c)}
                  disabled={deletingId === c.id}
                >
                  {deletingId === c.id ? (
                    <span className="spinner-border spinner-border-sm" />
                  ) : (
                    <i className="bi bi-trash" />
                  )}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}