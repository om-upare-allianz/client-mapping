import { Fragment, useState } from 'react'
import * as api from './api.js'

export default function MappingTable({ rows, filtered, onChanged }) {
  const [editing, setEditing] = useState(null) // { id, startDate, endDate }
  const [confirming, setConfirming] = useState(null) // mappingId
  const [rowError, setRowError] = useState({}) // mappingId -> message
  const [busy, setBusy] = useState(false)

  const run = async (id, action, done) => {
    setBusy(true)
    setRowError({})
    try {
      await action()
      done()
      onChanged()
    } catch (err) {
      setRowError({ [id]: err.errors?.startDate ?? err.errors?.endDate ?? err.message })
    } finally {
      setBusy(false)
    }
  }

  if (rows === null) {
    return (
      <div className="skeleton" aria-busy="true" aria-label="Loading mappings">
        {[0, 1, 2, 3].map((i) => <div key={i} className="skeleton-row" />)}
      </div>
    )
  }

  if (rows.length === 0) {
    return (
      <div className="empty">
        <h3>{filtered ? 'This client has no policies yet' : 'No mappings yet'}</h3>
        <p>Each mapping ties a client to a policy type for a date range. Add the first one with the form.</p>
      </div>
    )
  }

  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th scope="col">ID</th>
            <th scope="col">Client</th>
            <th scope="col">Policy type</th>
            <th scope="col">Start</th>
            <th scope="col">End</th>
            <th scope="col"><span className="visually-hidden">Actions</span></th>
          </tr>
        </thead>
        <tbody>
          {rows.map((r) => {
            const isEditing = editing?.id === r.mappingId
            const isConfirming = confirming === r.mappingId
            return (
              <Fragment key={r.mappingId}>
              <tr>
                <td className="num">{r.mappingId}</td>
                <td>{r.clientName} <span className="muted num">#{r.clientId}</span></td>
                <td>{r.policyTypeName}</td>
                {isEditing ? (
                  <>
                    <td>
                      <input type="date" aria-label="Start date" value={editing.startDate}
                        onChange={(e) => setEditing({ ...editing, startDate: e.target.value })} />
                    </td>
                    <td>
                      <input type="date" aria-label="End date" value={editing.endDate}
                        onChange={(e) => setEditing({ ...editing, endDate: e.target.value })} />
                    </td>
                    <td className="actions">
                      <button type="button" className="btn btn-primary" disabled={busy}
                        onClick={() => run(r.mappingId,
                          () => api.updateMapping(r.mappingId, { startDate: editing.startDate, endDate: editing.endDate }),
                          () => setEditing(null))}>Save</button>
                      <button type="button" className="btn" disabled={busy} onClick={() => setEditing(null)}>Cancel</button>
                    </td>
                  </>
                ) : (
                  <>
                    <td className="num">{r.startDate}</td>
                    <td className="num">{r.endDate}</td>
                    <td className="actions">
                      {isConfirming ? (
                        <>
                          <span className="confirm-text">Remove mapping #{r.mappingId}?</span>
                          <button type="button" className="btn btn-danger" disabled={busy}
                            onClick={() => run(r.mappingId, () => api.deleteMapping(r.mappingId), () => setConfirming(null))}>
                            Yes, remove
                          </button>
                          <button type="button" className="btn" disabled={busy} onClick={() => setConfirming(null)}>Keep</button>
                        </>
                      ) : (
                        <>
                          <button type="button" className="btn"
                            onClick={() => { setRowError({}); setEditing({ id: r.mappingId, startDate: r.startDate, endDate: r.endDate }) }}>
                            Edit dates
                          </button>
                          <button type="button" className="btn"
                            onClick={() => { setRowError({}); setConfirming(r.mappingId) }}>
                            Remove
                          </button>
                        </>
                      )}
                    </td>
                  </>
                )}
              </tr>
              {rowError[r.mappingId] && (
                <tr><td colSpan={6} className="row-error" role="alert">{rowError[r.mappingId]}</td></tr>
              )}
              </Fragment>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}
