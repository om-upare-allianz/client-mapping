import { useCallback, useEffect, useState } from 'react'
import * as api from './api.js'
import MappingForm from './MappingForm.jsx'
import MappingTable from './MappingTable.jsx'

// The client filter lives in the URL (?client=3) so a reload or shared link keeps it
const readFilter = () => new URLSearchParams(window.location.search).get('client') ?? ''

export default function App() {
  const [clients, setClients] = useState([])
  const [policyTypes, setPolicyTypes] = useState([])
  const [rows, setRows] = useState(null) // null = loading
  const [error, setError] = useState('')
  const [filter, setFilter] = useState(readFilter)

  const load = useCallback(async (clientId) => {
    setRows(null)
    setError('')
    try {
      setRows(await api.getMappings(clientId))
    } catch (e) {
      setError(e.message)
      setRows([])
    }
  }, [])

  useEffect(() => {
    Promise.all([api.getClients(), api.getPolicyTypes()])
      .then(([c, p]) => {
        setClients(c)
        setPolicyTypes(p)
      })
      .catch((e) => setError(e.message))
  }, [])

  useEffect(() => {
    load(filter)
  }, [filter, load])

  useEffect(() => {
    const onPop = () => setFilter(readFilter())
    window.addEventListener('popstate', onPop)
    return () => window.removeEventListener('popstate', onPop)
  }, [])

  const changeFilter = (value) => {
    const url = value ? `?client=${value}` : window.location.pathname
    window.history.pushState(null, '', url)
    setFilter(value)
  }

  return (
    <>
      <header className="bar">
        <div className="container bar-inner">
          <span className="wordmark">Policy ledger</span>
          <span className="bar-note">Client to policy mappings</span>
        </div>
      </header>

      <main className="container layout">
        <section aria-labelledby="add-title" className="panel">
          <h2 id="add-title">Add a mapping</h2>
          <MappingForm clients={clients} policyTypes={policyTypes} onCreated={() => load(filter)} />
        </section>

        <section aria-labelledby="list-title" className="panel panel-wide">
          <div className="list-head">
            <h2 id="list-title">Mappings</h2>
            <label className="inline-field">
              <span>Show client</span>
              <select value={filter} onChange={(e) => changeFilter(e.target.value)}>
                <option value="">All clients</option>
                {clients.map((c) => (
                  <option key={c.clientId} value={c.clientId}>
                    {c.fullName}
                  </option>
                ))}
              </select>
            </label>
          </div>
          {error && (
            <p role="alert" className="notice notice-error">
              {error}
              <button type="button" className="btn" onClick={() => load(filter)}>
                Try again
              </button>
            </p>
          )}
          <MappingTable rows={rows} filtered={Boolean(filter)} onChanged={() => load(filter)} />
        </section>
      </main>
    </>
  )
}
