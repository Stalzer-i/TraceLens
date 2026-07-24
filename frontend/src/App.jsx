import { useState } from 'react'
import { apiGet } from './api'

function App() {
  const [ip, setIp] = useState('')
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')

  async function lookup(e) {
    e.preventDefault()
    setError('')
    setResult(null)
    try {
      const data = await apiGet('/api/osint/ip?ip=' + encodeURIComponent(ip))
      setResult(data)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="container">
      <h1>TraceLens</h1>

      <div className="card">
        <h2>IP lookup</h2>
        <form onSubmit={lookup}>
          <input value={ip} onChange={(e) => setIp(e.target.value)} placeholder="8.8.8.8" />
          <button type="submit">Look up</button>
        </form>
        {error && <p className="error">{error}</p>}
        {result && <pre>{JSON.stringify(result, null, 2)}</pre>}
      </div>
    </div>
  )
}

export default App
