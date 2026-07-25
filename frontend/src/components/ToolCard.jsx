import { useState } from 'react'
import { apiGet } from '../api'

// One box on the page: a few inputs, a button, and the result.
// fields: [{ name, placeholder }]
// makePath: turns the input values into the API path to call
function ToolCard({ title, fields, makePath, renderResult }) {
  const [values, setValues] = useState({})
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function run(e) {
    e.preventDefault()
    setError('')
    setResult(null)
    setLoading(true)
    try {
      const data = await apiGet(makePath(values))
      setResult(data)
    } catch (err) {
      setError(err.message)
    }
    setLoading(false)
  }

  return (
    <div className="card">
      <h2>{title}</h2>
      <form onSubmit={run}>
        {fields.map((f) => (
          <input
            key={f.name}
            placeholder={f.placeholder}
            value={values[f.name] || ''}
            onChange={(e) => setValues({ ...values, [f.name]: e.target.value })}
          />
        ))}
        <button type="submit" disabled={loading}>
          {loading ? 'Running...' : 'Run'}
        </button>
      </form>

      {error && <p className="error">{error}</p>}
      {result && (renderResult ? renderResult(result) : <pre>{JSON.stringify(result, null, 2)}</pre>)}
    </div>
  )
}

export default ToolCard
