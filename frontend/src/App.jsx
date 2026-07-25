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
    </div>
  )
}

export default App
