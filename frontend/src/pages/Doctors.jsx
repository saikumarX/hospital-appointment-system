import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'
import { isAdmin } from '../auth'

const emptyForm = { name: '', specialization: '', fee: '', experienceYears: '' }

export default function Doctors() {
  const [doctors, setDoctors] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()
  const admin = isAdmin()

  const loadDoctors = async () => {
    try {
      setDoctors(await api('/doctors'))
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadDoctors()
  }, [])

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  const addDoctor = async (e) => {
    e.preventDefault()
    setError('')
    setMessage('')
    try {
      await api('/doctors', {
        method: 'POST',
        body: { ...form, fee: Number(form.fee), experienceYears: Number(form.experienceYears) },
      })
      setForm(emptyForm)
      setMessage('Doctor added.')
      loadDoctors()
    } catch (err) {
      setError(err.message)
    }
  }

  const deleteDoctor = async (id) => {
    if (!window.confirm('Delete this doctor?')) return
    setError('')
    setMessage('')
    try {
      await api(`/doctors/${id}`, { method: 'DELETE' })
      setMessage('Doctor deleted.')
      loadDoctors()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <section>
      <div className="page-head">
        <h1>Our doctors</h1>
        <p className="muted">
          {admin ? 'Add or remove doctors from the hospital list.' : 'Choose a doctor and book a 30-minute slot.'}
        </p>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      {admin && (
        <form className="card inline-form" onSubmit={addDoctor}>
          <h2>Add a doctor</h2>
          <div className="grid-4">
            <input placeholder="Name" value={form.name} onChange={update('name')} required />
            <input placeholder="Specialization" value={form.specialization} onChange={update('specialization')} required />
            <input placeholder="Fee (₹)" type="number" min="1" value={form.fee} onChange={update('fee')} required />
            <input placeholder="Experience (years)" type="number" min="0" value={form.experienceYears} onChange={update('experienceYears')} required />
          </div>
          <button className="btn btn-primary">Add doctor</button>
        </form>
      )}

      {loading ? (
        <p className="muted">Loading doctors…</p>
      ) : doctors.length === 0 ? (
        <p className="muted">No doctors yet.</p>
      ) : (
        <div className="doctor-grid">
          {doctors.map((d) => (
            <article key={d.id} className="card doctor-card">
              <div className="avatar">{d.name.replace('Dr. ', '').charAt(0)}</div>
              <h3>{d.name}</h3>
              <p className="tag">{d.specialization}</p>
              <p className="muted small">{d.experienceYears} years experience</p>
              <p className="fee">₹{d.fee}</p>
              {admin ? (
                <button className="btn btn-danger" onClick={() => deleteDoctor(d.id)}>
                  Delete
                </button>
              ) : (
                <button className="btn btn-primary" onClick={() => navigate(`/book?doctorId=${d.id}`)}>
                  Book appointment
                </button>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
