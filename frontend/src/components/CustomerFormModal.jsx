import { useEffect, useState } from 'react'

const EMPTY = {
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  company: '',
  status: 'LEAD',
}

export default function CustomerFormModal({
  show,
  editingCustomer,
  onClose,
  onSubmit,
  saving,
  serverErrors,
}) {
  const [form, setForm] = useState(EMPTY)

  useEffect(() => {
    if (editingCustomer) {
      setForm({
        firstName: editingCustomer.firstName || '',
        lastName: editingCustomer.lastName || '',
        email: editingCustomer.email || '',
        phone: editingCustomer.phone || '',
        company: editingCustomer.company || '',
        status: editingCustomer.status || 'LEAD',
      })
    } else {
      setForm(EMPTY)
    }
  }, [editingCustomer, show])

  if (!show) return null

  const handleChange = (e) => {
    const { name, value } = e.target
    setForm((prev) => ({ ...prev, [name]: value }))
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    onSubmit(form)
  }

  const fieldError = (name) => serverErrors?.fieldErrors?.[name]

  return (
    <div className="modal d-block" tabIndex="-1" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
      <div className="modal-dialog modal-dialog-centered">
        <div className="modal-content">
          <div className="modal-header">
            <h5 className="modal-title">
              {editingCustomer ? `Edit Customer #${editingCustomer.id}` : 'New Customer'}
            </h5>
            <button type="button" className="btn-close" onClick={onClose} disabled={saving} />
          </div>

          <form onSubmit={handleSubmit}>
            <div className="modal-body">
              {serverErrors?.message && (
                <div className="alert alert-danger py-2">{serverErrors.message}</div>
              )}

              <div className="row g-3">
                <div className="col-md-6">
                  <label className="form-label">First name *</label>
                  <input
                    className={`form-control ${fieldError('firstName') ? 'is-invalid' : ''}`}
                    name="firstName"
                    value={form.firstName}
                    onChange={handleChange}
                  />
                  {fieldError('firstName') && (
                    <div className="invalid-feedback">{fieldError('firstName')}</div>
                  )}
                </div>

                <div className="col-md-6">
                  <label className="form-label">Last name *</label>
                  <input
                    className={`form-control ${fieldError('lastName') ? 'is-invalid' : ''}`}
                    name="lastName"
                    value={form.lastName}
                    onChange={handleChange}
                  />
                  {fieldError('lastName') && (
                    <div className="invalid-feedback">{fieldError('lastName')}</div>
                  )}
                </div>

                <div className="col-md-6">
                  <label className="form-label">Email *</label>
                  <input
                    type="email"
                    className={`form-control ${fieldError('email') ? 'is-invalid' : ''}`}
                    name="email"
                    value={form.email}
                    onChange={handleChange}
                  />
                  {fieldError('email') && (
                    <div className="invalid-feedback">{fieldError('email')}</div>
                  )}
                </div>

                <div className="col-md-6">
                  <label className="form-label">Phone</label>
                  <input
                    className={`form-control ${fieldError('phone') ? 'is-invalid' : ''}`}
                    name="phone"
                    value={form.phone}
                    onChange={handleChange}
                  />
                  {fieldError('phone') && (
                    <div className="invalid-feedback">{fieldError('phone')}</div>
                  )}
                </div>

                <div className="col-md-6">
                  <label className="form-label">Company</label>
                  <input
                    className={`form-control ${fieldError('company') ? 'is-invalid' : ''}`}
                    name="company"
                    value={form.company}
                    onChange={handleChange}
                  />
                  {fieldError('company') && (
                    <div className="invalid-feedback">{fieldError('company')}</div>
                  )}
                </div>

                <div className="col-md-6">
                  <label className="form-label">Status *</label>
                  <select
                    className={`form-select ${fieldError('status') ? 'is-invalid' : ''}`}
                    name="status"
                    value={form.status}
                    onChange={handleChange}
                  >
                    <option value="ACTIVE">ACTIVE</option>
                    <option value="LEAD">LEAD</option>
                    <option value="INACTIVE">INACTIVE</option>
                  </select>
                  {fieldError('status') && (
                    <div className="invalid-feedback">{fieldError('status')}</div>
                  )}
                </div>
              </div>
            </div>

            <div className="modal-footer">
              <button type="button" className="btn btn-secondary" onClick={onClose} disabled={saving}>
                Cancel
              </button>
              <button type="submit" className="btn btn-primary" disabled={saving}>
                {saving ? 'Saving...' : editingCustomer ? 'Update Customer' : 'Create Customer'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  )
}