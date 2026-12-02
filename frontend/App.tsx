import { useEffect, useState } from 'react';

const API = (import.meta as any).env.VITE_API_BASE_URL || 'http://localhost:8080';

type Finding = { type: string; severity: string; location: string; message: string };
type Report = { id: number; projectName: string; compatibilityScore: number; status: string; findings: Finding[]; summary: string; createdAt?: string };

const sampleOld = {
  openapi: "3.0.3", info: { title: "Users API", version: "1.0.0" },
  paths: { "/users": { get: { summary: "List users", responses: { "200": { description: "OK" } } } } },
  components: { schemas: { User: { type: "object", properties: {
    id: { type: "integer" }, name: { type: "string" }, email: { type: "string" }
  }, required: ["id", "name"] } } }
};
const sampleNew = {
  openapi: "3.0.3", info: { title: "Users API", version: "2.0.0" },
  paths: { "/users": { get: { summary: "List users", responses: { "200": { description: "OK" } } } } },
  components: { schemas: { User: { type: "object", properties: {
    id: { type: "string" }, name: { type: "string" }
  }, required: ["id", "name", "email"] } } }
};

export default function App() {
  const [projectName, setProjectName] = useState('Users API');
  const [oldText, setOldText] = useState(JSON.stringify(sampleOld, null, 2));
  const [newText, setNewText] = useState(JSON.stringify(sampleNew, null, 2));
  const [report, setReport] = useState<Report | null>(null);
  const [history, setHistory] = useState<Report[]>([]);
  const [ai, setAi] = useState<any>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function loadHistory() {
    try {
      const r = await fetch(`${API}/api/v1/reports`);
      if (r.ok) setHistory(await r.json());
    } catch { /* API may still be starting */ }
  }
  useEffect(() => { loadHistory(); }, []);

  async function analyze() {
    setError(''); setAi(null); setBusy(true);
    try {
      const oldSpec = JSON.parse(oldText);
      const newSpec = JSON.parse(newText);
      const response = await fetch(`${API}/api/v1/analyze`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ projectName, oldSpec, newSpec })
      });
      const data = await response.json();
      if (!response.ok) throw new Error(data.detail || data.message || 'Analysis failed');
      setReport(data); await loadHistory();
    } catch (e: any) { setError(e.message || 'Could not analyze contracts'); }
    finally { setBusy(false); }
  }

  async function explain() {
    if (!report) return;
    setBusy(true); setError('');
    try {
      const r = await fetch(`${API}/api/v1/ai/explain`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(report)
      });
      if (!r.ok) throw new Error('AI explanation request failed');
      setAi(await r.json());
    } catch (e: any) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function loadReport(id: number) {
    const r = await fetch(`${API}/api/v1/reports/${id}`);
    if (r.ok) { setReport(await r.json()); setAi(null); }
  }

  async function loadFile(file: File | undefined, setter: (v: string) => void) {
    if (!file) return;
    setter(await file.text());
  }

  return <div className="shell">
    <header className="topbar">
      <div className="brand"><div className="brandIcon">C</div><div><strong>ContractIQ <span>AI</span></strong><small>API EVOLUTION INTELLIGENCE</small></div></div>
      <div className="topRight"><span className="liveDot"></span> Local workspace <span className="version">MVP · v1.0</span></div>
    </header>
    <main>
      <section className="hero">
        <div><div className="eyebrow">PRE-DEPLOYMENT COMPATIBILITY</div><h1>Ship API changes<br/><em>without breaking clients.</em></h1>
          <p>Compare OpenAPI contracts, detect risky changes and generate a clear migration path before your next release.</p></div>
        <div className="heroMark"><div className="orbit orbit1"></div><div className="orbit orbit2"></div><div className="core">API<br/>IQ</div></div>
      </section>
      <section className="workspace">
        <div className="sectionHead"><div><div className="eyebrow">01 / CONTRACT INPUT</div><h2>Compare API versions</h2></div><div className="pill">OpenAPI JSON</div></div>
        <label className="projectLabel">PROJECT NAME<input value={projectName} onChange={e=>setProjectName(e.target.value)} /></label>
        <div className="editors">
          <div className="editor"><div className="editorHead"><span><i className="dot old"></i>Previous contract</span><label className="upload">Upload JSON<input type="file" accept=".json,application/json" onChange={e=>loadFile(e.target.files?.[0],setOldText)}/></label></div><textarea spellCheck={false} value={oldText} onChange={e=>setOldText(e.target.value)}/></div>
          <div className="editor"><div className="editorHead"><span><i className="dot fresh"></i>Proposed contract</span><label className="upload">Upload JSON<input type="file" accept=".json,application/json" onChange={e=>loadFile(e.target.files?.[0],setNewText)}/></label></div><textarea spellCheck={false} value={newText} onChange={e=>setNewText(e.target.value)}/></div>
        </div>
        <div className="actions"><span className="hint">The analyzer checks paths, operations and component schemas.</span><button className="primary" onClick={analyze} disabled={busy}>{busy?'Working…':'Run compatibility analysis'} <b>→</b></button></div>
        {error && <div className="error">{error}</div>}
      </section>

      {report && <section className="results">
        <div className="sectionHead"><div><div className="eyebrow">02 / ANALYSIS RESULT · REPORT #{report.id}</div><h2>{report.projectName}</h2></div><span className={`status ${report.status==='COMPATIBLE'?'good':'bad'}`}>{report.status.replaceAll('_',' ')}</span></div>
        <div className="metrics">
          <div className="metric"><small>COMPATIBILITY SCORE</small><strong>{report.compatibilityScore}<small>/100</small></strong><div className="meter"><i style={{width:`${report.compatibilityScore}%`}}/></div></div>
          <div className="metric"><small>FINDINGS</small><strong>{report.findings?.length || 0}</strong><span>Potential issues detected</span></div>
          <div className="metric"><small>RECOMMENDATION</small><strong className="recommend">{report.status==='COMPATIBLE'?'Review & ship':'Review before release'}</strong><span>Based on configured rules</span></div>
        </div>
        <p className="summary">{report.summary}</p>
        <div className="findingList">{(report.findings || []).map((f,i)=><div className="finding" key={i}><span className={`severity ${f.severity.toLowerCase()}`}>{f.severity}</span><div><strong>{f.type.replaceAll('_',' ')}</strong><code>{f.location}</code><p>{f.message}</p></div></div>)}
          {!report.findings?.length && <div className="empty">No breaking changes detected by the current rule set.</div>}
        </div>
        <div className="aiPanel"><div><div className="eyebrow">03 / AI ENGINE</div><h3>Understand the impact</h3><p>Get an explanation and actionable migration steps. Uses Ollama when configured, with a deterministic fallback.</p></div><button className="secondary" onClick={explain} disabled={busy}>Generate AI analysis ↗</button></div>
        {ai && <div className="aiOutput"><div className="aiMode">MODE: {ai.mode || 'AI'}</div><h4>Impact explanation</h4><p>{ai.explanation}</p><h4>Suggested migration plan</h4><ol>{(Array.isArray(ai.migrationPlan)?ai.migrationPlan:[ai.migrationPlan]).filter(Boolean).map((s:string,i:number)=><li key={i}>{s}</li>)}</ol></div>}
      </section>}

      <section className="history">
        <div className="sectionHead"><div><div className="eyebrow">04 / AUDIT TRAIL</div><h2>Recent analyses</h2></div><button className="textButton" onClick={loadHistory}>Refresh ↻</button></div>
        {history.length ? <div className="historyTable"><div className="tableHead"><span>PROJECT</span><span>STATUS</span><span>SCORE</span><span>REPORT</span></div>{history.map(r=><button className="tableRow" key={r.id} onClick={()=>loadReport(r.id)}><strong>{r.projectName}</strong><span className={`miniStatus ${r.status==='COMPATIBLE'?'green':'red'}`}>{r.status.replaceAll('_',' ')}</span><span>{r.compatibilityScore}/100</span><span>View #{r.id} →</span></button>)}</div>:<div className="empty">Your saved reports will appear here after the first analysis.</div>}
      </section>
    </main>
    <footer><span>CONTRACTIQ AI</span><span>Deterministic contract checks · AI-assisted explanations</span></footer>
  </div>;
}
