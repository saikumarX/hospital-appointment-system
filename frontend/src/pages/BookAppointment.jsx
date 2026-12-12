import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { api } from '../api'

function today() {
  const d = new Date()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${month}-${day}`
}

export default function BookAppointment() {
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const [doctors, setDoctors] = useState([])
  const [doctorId, setDoctorId] = useState(params.get('doctorId') || '')
  const [date, setDate] = useState(today())
  const [slots, setSlots] = useState([])
  const [slot, setSlot] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    api('/doctors').then(setDoctors).catch((err) => setError(err.message))
  }, [])

  // Load free slots whenever the doctor or date changes
  useEffect(() => {
    setSlot('')
    setSlots([])
    if (!doctorId || !date) return
    api(`/appointments/available-slots?doctorId=${doctorId}&date=${date}`)
      .then(setSlots)
      .catch((err) => setError(err.message))
  }, [doctorId, date])

  const selectedDoctor = doctors.find((d) => String(d.id) === String(doctorId))

  const book = async (e) => {
    e.preventDefault()
    setError('')
    setSuccess('')
    try {
      const appt = await api('/appointments', {
        method: 'POST',
        body: { doctorId: Number(doctorId), appointmentDate: date, timeSlot: slot },
      })
      setSuccess(`Booked with ${appt.doctorName} on ${appt.appointmentDate} at ${appt.timeSlot}.`)
      setTimeout(() => navigate('/my-appointments'), 1200)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <section className="narrow">
      <div className="page-head">
        <h1>Book an appointment</h1>
        <p className="muted">Pick a doctor, a date and a free slot.</p>
      </div>

      <form className="card" onSubmit={book}>
        <label>
          Doctor
          <select value={doctorId} onChange={(e) => setDoctorId(e.target.value)} required>
            <option value="">Select a doctor</option>
            {doctors.map((d) => (
              <option key={d.id} value={d.id}>
                {d.name} — {d.specialization} (₹{d.fee})
              </option>
            ))}
          </select>
        </label>

        <label>
          Date
          <input type="date" min={today()} value={date} onChange={(e) => setDate(e.target.value)} required />
        </label>

        {doctorId && (
          <div>
            <p className="label-text">Available slots</p>
            {slots.length === 0 ? (
              <p className="muted small">No free slots for this date.</p>
            ) : (
              <div className="slots">
                {slots.map((s) => (
                  <button
                    type="button"
                    key={s}
                    className={`slot ${slot === s ? 'slot-active' : ''}`}
                    onClick={() => setSlot(s)}
                  >
                    {s}
                  </button>
                ))}
              </div>
            )}
          </div>
        )}

        {selectedDoctor && slot && (
          <div className="summary">
            {selectedDoctor.name} · {date} · {slot} · Fee ₹{selectedDoctor.fee}
          </div>
        )}

        {error && <div className="alert alert-error">{error}</div>}
        {success && <div className="alert alert-success">{success}</div>}

        <button className="btn btn-primary full" disabled={!doctorId || !slot}>
          Confirm booking
        </button>
      </form>
    </section>
  )
}
