import { useCallback, useEffect, useState } from 'react'
import { customerApi, extractApiError } from './api/customerApi'
import CustomerTable from './components/CustomerTable'
import CustomerFormModal from './components/CustomerFormModal'
import InsightsDashboard from './components/InsightsDashboard'

export default function App() {
  const [tab, setTab] = useState('customers')

  const [pageData, setPageData] = useState({
    content: [],
    page: 0,
    size: 5,
    totalElements: 0,
    totalPages: 0,
    last: true,
  })
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(5)
  const [sort, setSort] = useState('id,asc')
  const [searchInput, setSearchInput] = useState('')
  const [activeSearch, setActiveSearch] = useState('')

  const [loading, setLoading] = useState(false)
  const [banner, setBanner] = useState(null)

  const [showModal, setShowModal] = useState(false)
  const [editingCustomer, setEditingCustomer] = useState(null)
  const [saving, setSaving] = useState(false)
  const [serverErrors, setServerErrors] = useState(null)
  const [deletingId, setDeletingId] = useState(null)

  const loadCustomers = useCallback(async () => {
    setLoading(true)
    try {
      const params = { page, size, sort }
      if (activeSearch.trim()) params.lastName = activeSearch.trim()
      const data = await customerApi.getAll(params)
      setPageData(data)
    } catch (err) {
      const e = extractApiError(err)
      setBanner({ type: 'danger', text: e.message })
    } finally {
      setLoading(false)
    }
  }, [page, size, sort, activeSearch])

  useEffect(() => {
    if (tab === 'customers') loadCustomers()
  }, [tab, loadCustomers])

  const handleSearchSubmit = (e) => {
    e.preventDefault()
    setPage(0)
    setActiveSearch(searchInput)
  }

  const clearSearch = () => {
    setSearchInput('')
    setActiveSearch('')
    setPage(0)
  }

  const openCreate = () => {
    setEditingCustomer(null)
    setServerErrors(null)
    setShowModal(true)
  }

  const openEdit = (customer) => {
    setEditingCustomer(customer)
    setServerErrors(null)
    setShowModal(true)
  }

  const handleSave = async (payload) => {
    setSaving(true)
    setServerErrors(null)
    try {
      if (editingCustomer) {
        await customerApi.update(editingCustomer.id, payload)
        setBanner({ type: 'success', text: `Updated ${payload.firstName} ${payload.lastName}.` })
      } else {
        await customerApi.create(payload)
        setBanner({ type: 'success', text: `Created ${payload.firstName} ${payload.lastName}.` })
        setPage(0)
      }
      setShowModal(false)
      await loadCustomers()
    } catch (err) {
      setServerErrors(extractApiError(err))
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (customer) => {
    const ok = window.confirm(
      `Delete ${customer.firstName} ${customer.lastName} (${customer.email})?`
    )
    if (!ok) return
    setDeletingId(customer.id)
    try {
      await customerApi.remove(customer.id)
      setBanner({ type: 'success', text: `Deleted customer #${customer.id}.` })
      if (pageData.content.length === 1 && page > 0) {
        setPage((p) => p - 1)
      } else {
        await loadCustomers()
      }
    } catch (err) {
      setBanner({ type: 'danger', text: extractApiError(err).message })
    } finally {
      setDeletingId(null)
    }
  }

  return (
    <div className="min-vh-100 bg-light">
      <nav className="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
        <div className="container">
          <span className="navbar-brand fw-bold">
            <i className="bi bi-people-fill me-2" />
            Customer Management System
          </span>
          <div className="navbar-nav">
            <button
              className={`btn btn-sm me-2 ${tab === 'customers' ? 'btn-light' : 'btn-outline-light'}`}
              onClick={() => setTab('customers')}
            >
              <i className="bi bi-table me-1" /> Customers
            </button>
            <button
              className={`btn btn-sm ${tab === 'insights' ? 'btn-light' : 'btn-outline-light'}`}
              onClick={() => setTab('insights')}
            >
              <i className="bi bi-bar-chart-fill me-1" /> Insights
            </button>
          </div>
        </div>
      </nav>

      <main className="container py-4">
        {banner && (
          <div className={`alert alert-${banner.type} alert-dismissible fade show`} role="alert">
            {banner.text}
            <button type="button" className="btn-close" onClick={() => setBanner(null)} />
          </div>
        )}

        {tab === 'customers' && (
          <>
            <div className="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
              <form className="d-flex gap-2" onSubmit={handleSearchSubmit}>
                <input
                  className="form-control"
                  placeholder="Search by last name..."
                  value={searchInput}
                  onChange={(e) => setSearchInput(e.target.value)}
                  style={{ minWidth: 220 }}
                />
                <button className="btn btn-outline-primary" type="submit">
                  <i className="bi bi-search" />
                </button>
                {activeSearch && (
                  <button className="btn btn-outline-secondary" type="button" onClick={clearSearch}>
                    Clear
                  </button>
                )}
              </form>

              <div className="d-flex gap-2 align-items-center">
                <select
                  className="form-select"
                  value={sort}
                  onChange={(e) => {
                    setSort(e.target.value)
                    setPage(0)
                  }}
                  style={{ width: 'auto' }}
                >
                  <option value="id,asc">ID ↑</option>
                  <option value="id,desc">ID ↓</option>
                  <option value="lastName,asc">Last Name ↑</option>
                  <option value="lastName,desc">Last Name ↓</option>
                  <option value="createdAt,desc">Newest first</option>
                </select>

                <button className="btn btn-primary" onClick={openCreate}>
                  <i className="bi bi-plus-lg me-1" /> New Customer
                </button>
              </div>
            </div>

            <CustomerTable
              customers={pageData.content}
              loading={loading}
              onEdit={openEdit}
              onDelete={handleDelete}
              deletingId={deletingId}
            />

            <div className="d-flex flex-wrap justify-content-between align-items-center mt-3">
              <div className="text-muted small">
                Showing {pageData.content.length} of {pageData.totalElements} customers
                {activeSearch && ` matching "${activeSearch}"`}
              </div>

              <div className="d-flex align-items-center gap-2">
                <select
                  className="form-select form-select-sm"
                  value={size}
                  onChange={(e) => {
                    setSize(Number(e.target.value))
                    setPage(0)
                  }}
                  style={{ width: 'auto' }}
                >
                  <option value={2}>2 / page</option>
                  <option value={5}>5 / page</option>
                  <option value={10}>10 / page</option>
                  <option value={20}>20 / page</option>
                </select>

                <button
                  className="btn btn-sm btn-outline-secondary"
                  disabled={page === 0 || loading}
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                >
                  Prev
                </button>
                <span className="small">
                  Page {pageData.totalPages === 0 ? 0 : pageData.page + 1} of{' '}
                  {pageData.totalPages}
                </span>
                <button
                  className="btn btn-sm btn-outline-secondary"
                  disabled={pageData.last || loading}
                  onClick={() => setPage((p) => p + 1)}
                >
                  Next
                </button>
              </div>
            </div>
          </>
        )}

        {tab === 'insights' && <InsightsDashboard />}
      </main>

      <CustomerFormModal
        show={showModal}
        editingCustomer={editingCustomer}
        onClose={() => setShowModal(false)}
        onSubmit={handleSave}
        saving={saving}
        serverErrors={serverErrors}
      />
    </div>
  )
}