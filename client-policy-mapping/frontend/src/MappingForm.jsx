import { useEffect, useState } from 'react'
import * as api from './api.js'

const empty = { clientId: '', policyTypeId: '', startDate: '', endDate: '' }

export default function MappingForm({ clients, policyTypes, onCreated }) {
  const [form, setForm] = useState(empty)
  const [errors, setErrors] = useState({})
  const [message, setMessage] = useState('')
  const [bad, setBad] = useState(false)
  const [saving, setSaving] = useState(false)

  // after a failed submit, move focus to the first invalid field
  useEffect(() => {
    document.querySelector('[aria-invalid="true"]')?.focus()
  }, [errors])

  const set = (name) => (e) => setForm({ ...form, [name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setSaving(true)
    setErrors({})
    setMessage('')
    try {
      const saved = await api.createMapping({
        clientId: form.clientId ? Number(form.clientId) : null,
        policyTypeId: form.policyTypeId ? Number(form.policyTypeId) : null,
        startDate: form.startDate,
        endDate: form.endDate,
      })
      setForm(empty)
      setMessage(`Saved as mapping #${saved.mappingId}.`)
      setBad(false)
      onCreated()
    } catch (err) {
      setErrors(err.errors)
      // field errors show beside their field; anything else (like an overlap) shows here
      setMessage(Object.keys(err.errors).length ? '' : err.message)
      setBad(true)
    } finally {
      setSaving(false)
    }
  }

  const field = (name, label, control) => (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      {control}
      <p className="hint" id={`${name}-hint`}>{errors[name] ?? ''}</p>
    </div>
  )
  const aria = (name) => ({
    id: name,
    'aria-invalid': errors[name] ? 'true' : undefined,
    'aria-describedby': `${name}-hint`,
  })

  return (
    <form onSubmit={submit} noValidate>
      {field(
        'clientId',
        'Client',
        <select {...aria('clientId')} value={form.clientId} onChange={set('clientId')}>
          <option value="">Choose a client</option>
          {clients.map((c) => (
            <option key={c.clientId} value={c.clientId}>
              {c.clientId} · {c.fullName}
            </option>
          ))}
        </select>,
      )}
      {field(
        'policyTypeId',
        'Policy type',
        <select {...aria('policyTypeId')} value={form.policyTypeId} onChange={set('policyTypeId')}>
          <option value="">Choose a policy type</option>
          {policyTypes.map((p) => (
            <option key={p.policyTypeId} value={p.policyTypeId}>
              {p.policyTypeId} · {p.name}
            </option>
          ))}
        </select>,
      )}
      <div className="row-2">
        {field('startDate', 'Start date', <input type="date" {...aria('startDate')} value={form.startDate} onChange={set('startDate')} />)}
        {field('endDate', 'End date', <input type="date" {...aria('endDate')} value={form.endDate} onChange={set('endDate')} />)}
      </div>
      <button type="submit" className="btn btn-primary" disabled={saving}>
        {saving ? 'Saving…' : 'Add mapping'}
      </button>
      <p className="form-message" role="status" data-bad={bad || undefined}>{message}</p>
    </form>
  )
}
