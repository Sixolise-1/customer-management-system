import { useEffect, useState } from 'react'
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Legend,
  CartesianGrid,
} from 'recharts'
import { customerApi, extractApiError } from '../api/customerApi'

const STATUS_COLORS = {
  ACTIVE: '#198754',
  LEAD: '#ffc107',
  INACTIVE: '#6c757d',
}

export default function InsightsDashboard() {
  const [insights, setInsights] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = async () => {
    setLoading(true)
    setError('')
    try {
      const data = await customerApi.getInsights()
      setInsights(data)
    } catch (err) {
      setError(extractApiError(err).message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  if (loading) {
    return (
      <div className="text-center py-5">
        <div className="spinner-border text-primary" role="status" />
        <p className="mt-2 text-muted">Loading insights...</p>
      </div>
    )
  }

  if (error) {
    return (
      <div className="alert alert-danger d-flex justify-content-between align-items-center">
        <span>{error}</span>
        <button className="btn btn-sm btn-outline-danger" onClick={load}>
          Retry
        </button>
      </div>
    )
  }

  const statusData = Object.entries(insights.byStatus || {}).map(([name, value]) => ({
    name,
    value,
  }))

  const companyData = insights.topCompanies || []

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h4 className="mb-0">Customer Insights</h4>
        <button className="btn btn-sm btn-outline-secondary" onClick={load}>
          <i className="bi bi-arrow-clockwise me-1" /> Refresh
        </button>
      </div>

      <div className="row g-3 mb-4">
        <div className="col-md-4">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-body">
              <div className="text-muted small text-uppercase">Total Customers</div>
              <div className="display-6 fw-bold">{insights.totalCustomers}</div>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-body">
              <div className="text-muted small text-uppercase">New (Last 30 Days)</div>
              <div className="display-6 fw-bold text-primary">
                {insights.newCustomersLast30Days}
              </div>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-body">
              <div className="text-muted small text-uppercase">Top Company</div>
              <div className="fs-4 fw-bold text-truncate">
                {companyData[0]?.company || '—'}
              </div>
              <div className="small text-muted">
                {companyData[0] ? `${companyData[0].count} customer(s)` : 'No data'}
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="row g-3">
        <div className="col-lg-5">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-header bg-white fw-semibold">Customers by Status</div>
            <div className="card-body" style={{ height: 300 }}>
              {statusData.length === 0 ? (
                <p className="text-muted text-center mt-5">No status data</p>
              ) : (
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie
                      data={statusData}
                      dataKey="value"
                      nameKey="name"
                      cx="50%"
                      cy="50%"
                      outerRadius={90}
                      label={({ name, value }) => `${name}: ${value}`}
                    >
                      {statusData.map((entry) => (
                        <Cell key={entry.name} fill={STATUS_COLORS[entry.name] || '#0d6efd'} />
                      ))}
                    </Pie>
                    <Tooltip />
                    <Legend />
                  </PieChart>
                </ResponsiveContainer>
              )}
            </div>
          </div>
        </div>

        <div className="col-lg-7">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-header bg-white fw-semibold">Top Companies by Customers</div>
            <div className="card-body" style={{ height: 300 }}>
              {companyData.length === 0 ? (
                <p className="text-muted text-center mt-5">No company data</p>
              ) : (
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart
                    data={companyData}
                    layout="vertical"
                    margin={{ top: 5, right: 30, left: 20, bottom: 5 }}
                  >
                    <CartesianGrid strokeDasharray="3 3" />
                    <XAxis type="number" allowDecimals={false} />
                    <YAxis type="category" dataKey="company" width={130} />
                    <Tooltip />
                    <Bar dataKey="count" fill="#0d6efd" radius={[0, 4, 4, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}