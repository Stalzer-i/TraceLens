import ToolCard from './components/ToolCard'

const q = encodeURIComponent

function App() {
  return (
    <div className="container">
      <h1>TraceLens</h1>

      <ToolCard
        title="IP lookup"
        fields={[{ name: 'ip', placeholder: '8.8.8.8' }]}
        makePath={(v) => '/api/osint/ip?ip=' + q(v.ip || '')}
      />

      <ToolCard
        title="Links and subdomains"
        fields={[{ name: 'url', placeholder: 'https://example.com' }]}
        makePath={(v) => '/api/osint/links?url=' + q(v.url || '')}
      />

      <ToolCard
        title="Username search"
        fields={[{ name: 'name', placeholder: 'torvalds' }]}
        makePath={(v) => '/api/osint/username?name=' + q(v.name || '')}
        renderResult={(r) => (
          <>
            <table>
              <tbody>
                {r.results.map((row) => (
                  <tr key={row.site}>
                    <td>{row.site}</td>
                    <td className={row.status === 'found' ? 'found' : ''}>{row.status}</td>
                    <td><a href={row.url} target="_blank" rel="noreferrer">{row.url}</a></td>
                  </tr>
                ))}
              </tbody>
            </table>
            <p className="muted">Checked in {r.tookMs} ms</p>
          </>
        )}
      />
    </div>
  )
}

export default App
