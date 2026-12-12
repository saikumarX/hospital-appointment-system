// Shared table for "My Appointments" (patient) and "All Appointments" (admin)
export default function AppointmentTable({ appointments, onCancel, showPatient = false }) {
  if (appointments.length === 0) {
    return <p className="muted">No appointments yet.</p>
  }

  return (
    <div className="card table-wrap">
      <table>
        <thead>
          <tr>
            <th>Date</th>
            <th>Time</th>
            <th>Doctor</th>
            {showPatient && <th>Patient</th>}
            <th>Fee</th>
            <th>Status</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {appointments.map((a) => (
            <tr key={a.id}>
              <td>{a.appointmentDate}</td>
              <td>{a.timeSlot}</td>
              <td>
                {a.doctorName}
                <div className="muted small">{a.specialization}</div>
              </td>
              {showPatient && <td>{a.patientName}</td>}
              <td>₹{a.fee}</td>
              <td>
                <span className={`status status-${a.status.toLowerCase()}`}>{a.status}</span>
              </td>
              <td>
                {a.status === 'BOOKED' && (
                  <button className="btn btn-danger btn-small" onClick={() => onCancel(a.id)}>
                    Cancel
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
