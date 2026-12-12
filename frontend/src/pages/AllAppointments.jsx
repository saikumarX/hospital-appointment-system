import { useEffect, useState } from 'react'
import { api } from '../api'
import AppointmentTable from '../components/AppointmentTable.jsx'

export default function AllAppointments() {
  const [appointments, setAppointments] = useState([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  const load = async () => {
    try {
      setAppointments(await api('/appointments'))
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const cancel = async (id) => {
    if (!window.confirm('Cancel this appointment?')) return
    setError('')
    try {
      await api(`/appointments/${id}/cancel`, { method: 'PUT' })
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  const booked = appointments.filter((a) => a.status === 'BOOKED').length

  return (
    <section>
      <div className="page-head">
        <h1>All appointments</h1>
        <p className="muted">
          {appointments.length} total · {booked} booked · {appointments.length - booked} cancelled
        </p>
      </div>
      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <p className="muted">Loading…</p>
      ) : (
        <AppointmentTable appointments={appointments} onCancel={cancel} showPatient />
      )}
    </section>
  )
}
