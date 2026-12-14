import React, { useEffect, useRef, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';
const samples = [
    ['Duplicate payment', 'I have been charged twice for my subscription. Please refund the duplicate payment.'],
    ['Password reset', 'I forgot my password and need help logging in.'],
    ['Application outage', 'Our entire company cannot access the application. Service down for all users.']
];
const statusList = ['ALL', 'OPEN', 'ASSIGNED', 'AWAITING_APPROVAL', 'APPROVED', 'REJECTED', 'RESOLVED'];
const label = value => value == null || value === '' ? '—' : String(value).replaceAll('_', ' ').toLowerCase().replace(/^./, c => c.toUpperCase());
const date = value => { const d = new Date(value); return value && !Number.isNaN(d.getTime()) ? d.toLocaleString(undefined, { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }) : '—'; };
const glyphs = {
    logo: <><path d="M4 7h9a4 4 0 0 1 0 8H8m0 0v5M4 7v13M8 11h5"/><path d="m18 3 1 3 3 1-3 1-1 3-1-3-3-1 3-1z"/></>,
    grid: <><rect x="3" y="3" width="7" height="7" rx="1.4"/><rect x="14" y="3" width="7" height="7" rx="1.4"/><rect x="3" y="14" width="7" height="7" rx="1.4"/><rect x="14" y="14" width="7" height="7" rx="1.4"/></>,
    inbox: <><path d="M4 4h16l2 10v5a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2v-5z"/><path d="M2 14h6l2 3h4l2-3h6"/></>,
    shield: <><path d="m12 22 6-4a7 7 0 0 0 3-6V5l-9-3-9 3v7a7 7 0 0 0 3 6z"/><path d="m9 12 2 2 4-4"/></>,
    check: <><circle cx="12" cy="12" r="9"/><path d="m8 12 3 3 5-6"/></>,
    clock: <><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></>,
    spark: <><path d="m12 2 2.6 7.4L22 12l-7.4 2.6L12 22l-2.6-7.4L2 12l7.4-2.6z"/><path d="m20 2 0 4m-2-2h4"/></>,
    refresh: <><path d="M20 7a9 9 0 1 0 1 9M20 3v5h-5"/></>,
    plus: <path d="M12 5v14M5 12h14"/>,
    search: <><circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 5 5"/></>,
    arrow: <path d="m9 18 6-6-6-6"/>,
    file: <><path d="M13 3H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V10z"/><path d="M13 3v7h7M8 14h8M8 17h6"/></>,
    x: <path d="m6 6 12 12M18 6 6 18"/>,
    info: <><circle cx="12" cy="12" r="9"/><path d="M12 11v5M12 7v.1"/></>,
    bolt: <path d="m13 2-9 12h7l-1 8 10-12h-7z"/>,
    layers: <><path d="m12 3 9 5-9 5-9-5zM3 12l9 5 9-5M3 16l9 5 9-5"/></>
};
function Icon({ name, size = 18 }) { return <svg aria-hidden="true" width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round">{glyphs[name]}</svg>; }
function Status({ value }) { return <span className={'badge ' + String(value || '').toLowerCase()}><i />{label(value)}</span>; }
async function api(path, body) {
    const r = await fetch('/api' + path, body === undefined ? {} : { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
    if (!r.ok) {
        const error = await r.json().catch(() => ({}));
        throw new Error(error.message || `Request failed (${r.status})`);
    }
    return r.json();
}
function TicketQueue({ visible, tickets, selected, setSelected, query, setQuery, filter, setFilter, busy, showCreate }) {
    return (<section className="panel inbox">
      <div className="panel-heading">
        <div className="panel-title"><Icon name="inbox"/><h2>Ticket queue</h2></div>
        <button className="icon-btn" title="Create ticket" aria-label="Create ticket" disabled={busy} onClick={showCreate}><Icon name="plus"/></button>
      </div>
      <div className="filters">
        <div className="search-field"><Icon name="search" size={17}/><input aria-label="Search tickets" placeholder="Search requests…" value={query} onChange={e => setQuery(e.target.value)}/></div>
        <select aria-label="Filter status" value={filter} onChange={e => setFilter(e.target.value)}>
          {statusList.map(s => (<option key={s} value={s}>{s === 'ALL' ? 'All statuses' : label(s)}</option>))}
        </select>
      </div>
      <div className="list-label"><span>REQUEST / CATEGORY</span><span>STATUS</span></div>
      <div className="tickets">
        {visible.length === 0 ? (<div className="empty-queue">
            <span className="empty-icon"><Icon name="inbox" size={25}/></span>
            <strong>No matching tickets</strong>
            <p>{tickets.length ? 'Try a different filter or search.' : 'Create your first support request to get started.'}</p>
            {tickets.length === 0 && (<button className="secondary" onClick={showCreate} disabled={busy}><Icon name="plus" size={16}/> Create ticket</button>)}
          </div>) : (visible.map(t => (<button aria-pressed={t.id === selected} className={'ticket ' + (t.id === selected ? 'active' : '')} key={t.id} onClick={() => setSelected(t.id)}>
              <div className="ticket-icon"><Icon name={t.category === 'BILLING' ? 'file' : t.category === 'TECHNICAL' ? 'bolt' : t.category === 'ACCOUNT' ? 'shield' : 'inbox'} size={18}/></div>
              <div className="ticket-text"><strong>{t.title}</strong><small>#{t.id} · {label(t.category)}{t.createdAt ? ' · ' + date(t.createdAt) : ''}</small></div>
              <Status value={t.status}/><Icon name="arrow" size={14}/>
            </button>)))}
      </div>
      <div className="queue-footer">{visible.length} of {tickets.length} tickets <span>Latest first</span></div>
    </section>);
}
function TicketInspector({ current, busy, showCreate, act }) {
    return (<section className="panel detail"><div className="panel-heading"><div className="panel-title"><Icon name="layers"/><h2>Workflow inspector</h2></div>{current ? <span className="ticket-reference">Ticket #{current.id}</span> : <span className="ticket-reference">No selection</span>}</div>
        {!current ? (<div className="empty"><div className="empty-illustration"><Icon name="file" size={38}/><span><Icon name="spark" size={19}/></span></div><h2>Select a support ticket</h2><p>Choose a request from the queue to review its triage, policy evidence, approvals and execution history.</p><button className="secondary" disabled={busy} onClick={showCreate}><Icon name="plus" size={16}/> New support ticket</button></div>) : (<div className="detail-body"><div className="ticket-meta"><span className="meta-id">REQUEST #{current.id}</span><Status value={current.status}/></div><h2 className="subject">{current.title}</h2><p className="description">{current.description}</p><div className="fields">{[['Category', current.category], ['Priority', current.priority], ['Department', current.department], ['Processing mode', current.processingMode], ['Latency', current.latencyMs == null ? null : current.latencyMs + ' ms']].map(([k, v]) => <div key={k}><small>{k}</small><strong className={k === 'Priority' ? 'priority ' + String(v || '').toLowerCase() : ''}>{label(v)}</strong></div>)}</div>
        <section className="actions"><div className="section-title"><h3><Icon name="bolt" size={16}/> Workflow actions</h3></div>{current.status === 'OPEN' && <><p className="muted">Classify the request and retrieve supporting policies.</p><button disabled={busy} className="primary" onClick={() => act('process')}><Icon name="spark" size={17}/>{busy ? 'Processing…' : 'Run intelligent triage'}</button></>}{current.status === 'AWAITING_APPROVAL' && <><p className="warning"><Icon name="shield" size={16}/> Human review required. Approval records a local decision only.</p><div className="action-row"><button className="primary" disabled={busy} onClick={() => act('decision', { approved: true })}><Icon name="check" size={16}/> Approve</button><button className="danger" disabled={busy} onClick={() => act('decision', { approved: false })}><Icon name="x" size={16}/> Reject</button></div></>}{['ASSIGNED', 'APPROVED'].includes(current.status) && <button className="primary" disabled={busy} onClick={() => act('resolve')}><Icon name="check" size={17}/> Mark resolved</button>}{['RESOLVED', 'REJECTED'].includes(current.status) && <p className="muted">No further actions available for this status.</p>}</section>
        {current.policy && <section className="policy"><div className="section-title"><h3><Icon name="shield" size={17}/> Mandatory routing policy</h3><span className="source-id">{current.policyId}</span></div><p>{current.policy}</p><small>RECOMMENDED ACTION</small><p>{current.recommendation}</p></section>}
        {current.retrievalMode && <section className="evidence"><div className="section-title"><h3><Icon name="layers" size={17}/> Policy evidence</h3><span className="mode-tag">{label(current.retrievalMode)}</span></div><p className="muted">Top matching fictional policy sections. Similarity scores are not confidence estimates.</p>{(current.evidence || []).length === 0 ? <p className="warning">No relevant policy found; human review required.</p> : (current.evidence || []).map((source, i) => <article className="source" key={source.sourceId + '-' + i}><div className="source-top"><span className="source-id"><Icon name="file" size={13}/> {source.sourceId}</span><span className="similarity">Similarity {Number(source.similarity).toFixed(3)}</span></div><strong>{source.title}</strong><p>{source.excerpt}</p></article>)}<div className="advisory"><h3><Icon name="spark" size={16}/> Evidence-based advisory draft</h3><small>{label(current.draftMode)} · not an authorization</small><p className="draft">{current.evidenceDraft}</p>{current.draftMode === 'LLM_DRAFT' && <p className="warning">AI-generated draft. Verify claims against sources before use.</p>}</div></section>}
        <section className="audit-section"><div className="section-title"><h3><Icon name="clock" size={16}/> Execution audit</h3><span>{(current.audit || []).length} events</span></div><ol className="audit">{(current.audit || []).map((event, i) => { const [stamp, ...rest] = event.split(' | '); return <li key={i}><i /><div><strong>{rest.length ? rest.join(' | ') : event}</strong>{rest.length > 0 && <small>{date(stamp)}</small>}</div></li>; })}</ol></section></div>)}
    </section>);
}
function App() {
    const [tickets, setTickets] = useState([]), [selected, setSelected] = useState(null), [title, setTitle] = useState(''), [description, setDescription] = useState(''), [query, setQuery] = useState(''), [filter, setFilter] = useState('ALL'), [busy, setBusy] = useState(false), [error, setError] = useState(''), [mode, setMode] = useState(null), [connected, setConnected] = useState(false), [creating, setCreating] = useState(false);
    const dialog = useRef(null), opener = useRef(null);
    async function load() {
        try {
            const [data, health] = await Promise.all([api('/tickets'), api('/health')]);
            setTickets(data);
            setMode(health.aiEnabled);
            setConnected(true);
        }
        catch (e) {
            setConnected(false);
            setMode(null);
            setError('Cannot connect to backend: ' + e.message);
        }
    }
    useEffect(() => { load(); }, []);
    useEffect(() => { if (creating && !dialog.current.open)
        dialog.current.showModal();
    else if (!creating && dialog.current.open)
        dialog.current.close(); }, [creating]);
    const current = tickets.find(t => t.id === selected);
    const visible = tickets.filter(t => (filter === 'ALL' || t.status === filter) && [t.title, t.description, t.category, t.department, String(t.id)].some(x => String(x || '').toLowerCase().includes(query.trim().toLowerCase()))).sort((a, b) => b.id - a.id);
    async function run(fn) { setBusy(true); setError(''); try {
        await fn();
    }
    catch (e) {
        setError(e.message);
    }
    finally {
        setBusy(false);
    } }
    function update(t) { setTickets(old => [t, ...old.filter(x => x.id !== t.id)].sort((a, b) => b.id - a.id)); setSelected(t.id); }
    const act = (path, body = {}) => run(async () => update(await api(`/tickets/${selected}/${path}`, body)));
    function showCreate() { opener.current = document.activeElement; setCreating(true); }
    function closeCreate() { setCreating(false); requestAnimationFrame(() => opener.current?.focus()); }
    const count = s => tickets.filter(t => t.status === s).length;
    const processed = tickets.filter(t => t.processingMode).length;
    const stats = [{ name: 'Total tickets', value: tickets.length, icon: 'inbox', note: 'All support requests', color: 'indigo' }, { name: 'AI / rule triaged', value: processed, icon: 'spark', note: 'Classification completed', color: 'violet' }, { name: 'Awaiting approval', value: count('AWAITING_APPROVAL'), icon: 'shield', note: 'Requires human review', color: 'amber' }, { name: 'Resolved', value: count('RESOLVED'), icon: 'check', note: 'Completed requests', color: 'green' }];
    const nav = [['ALL', 'grid', 'All tickets'], ['OPEN', 'inbox', 'Open tickets'], ['AWAITING_APPROVAL', 'shield', 'Approval queue'], ['RESOLVED', 'check', 'Resolved']];
    return <div className="app-shell">
    <aside className="sidebar">
      <div className="brand"><span className="logo"><Icon name="logo" size={27}/></span><div><strong>FlowAssist<span> AI</span></strong><small>ENTERPRISE SERVICE DESK</small></div></div>
      <div className="workspace-label">WORKSPACE <span>V2.0</span></div>
      <nav aria-label="Ticket views">{nav.map(([id, icon, name]) => <button key={id} className={'nav-item ' + (filter === id ? 'active' : '')} onClick={() => { setFilter(id); setQuery(''); }}><Icon name={icon}/><span>{name}</span><small>{id === 'ALL' ? tickets.length : count(id)}</small></button>)}</nav>
      <div className="sidebar-bottom"><div className="safety-card"><div className="safety-icon"><Icon name="shield" size={21}/></div><strong>Human oversight</strong><p>Policy-backed decisions. Sensitive actions require approval.</p><span><i /> Local prototype</span></div><div className="version"><span className="avatar">FA</span><div><strong>Support workspace</strong><small>Fictional company data</small></div></div></div>
    </aside>
    <div className="workspace"><header className="topbar"><div className="breadcrumb">Workspace <Icon name="arrow" size={14}/> <strong>Support operations</strong></div><div className="connection"><span className={'connection-dot ' + (connected ? 'online' : '')}/>{!connected ? 'Backend offline' : mode ? 'LLM enabled' : 'Rules mode'}<span className="connection-divider"/><span className="environment">Local environment</span></div></header>
    <main>
      <div className="hero"><div><div className="eyebrow"><Icon name="spark" size={14}/> INTELLIGENT SUPPORT WORKSPACE</div><h1>Support operations</h1><p>Manage requests, retrieve policy evidence and make accountable decisions.</p></div><div className="hero-actions"><button className="secondary" disabled={busy} onClick={() => run(load)}><Icon name="refresh" size={16}/> Refresh</button><button className="primary" disabled={busy} onClick={showCreate}><Icon name="plus" size={19}/> New ticket</button></div></div>
      <section className="stats" aria-label="Ticket metrics">{stats.map(s => <article className="stat" key={s.name}><div className="stat-top"><span>{s.name}</span><span className={'stat-icon ' + s.color}><Icon name={s.icon} size={19}/></span></div><strong>{s.value}</strong><small>{s.note}</small></article>)}</section>
      {error && <div role="alert" className="error"><Icon name="info"/><span>{error}</span><button className="icon-btn" aria-label="Dismiss error" onClick={() => setError('')}><Icon name="x"/></button></div>}
      <div className="workspace-heading"><div><h2>Ticket workspace</h2><p>Review the queue and inspect each ticket's workflow.</p></div><span className="record-count"><span className="mini-dot"/>{visible.length} {visible.length === 1 ? 'record' : 'records'}</span></div>
      <div className="layout">
        <TicketQueue visible={visible} tickets={tickets} selected={selected} setSelected={setSelected} query={query} setQuery={setQuery} filter={filter} setFilter={setFilter} busy={busy} showCreate={showCreate}/>
        <TicketInspector current={current} busy={busy} showCreate={showCreate} act={act}/>
      </div>
      <footer><Icon name="shield" size={14}/> Local prototype · Fictional company policies · No real refunds or external actions · Synthetic data only</footer>
    </main></div>
    <dialog ref={dialog} className="create-dialog" aria-labelledby="create-title" onCancel={e => { e.preventDefault(); if (!busy)
        closeCreate(); }} onClick={e => { if (e.target === dialog.current && !busy)
        closeCreate(); }}><div className="dialog-content"><div className="dialog-header"><div><div className="eyebrow">SUPPORT REQUEST</div><h2 id="create-title">Create a new ticket</h2><p>Describe the issue to begin intelligent triage.</p></div><button className="icon-btn" aria-label="Close" disabled={busy} onClick={closeCreate}><Icon name="x"/></button></div><form onSubmit={e => { e.preventDefault(); run(async () => { update(await api('/tickets', { title, description })); setTitle(''); setDescription(''); setFilter('ALL'); setQuery(''); closeCreate(); }); }}><div className="sample-label">TRY A SAMPLE</div><div className="samples">{samples.map(([t, d]) => <button key={t} type="button" className="chip" disabled={busy} onClick={() => { setTitle(t); setDescription(d); }}><Icon name="file" size={14}/>{t}</button>)}</div><label>Subject<input required maxLength="150" value={title} onChange={e => setTitle(e.target.value)} placeholder="e.g. Duplicate payment" autoFocus/></label><label>Description<textarea required maxLength="2000" rows="5" value={description} onChange={e => setDescription(e.target.value)} placeholder="Describe the support issue…"/></label><div className="char-count">{description.length}/2000</div>{error && <p role="alert" className="warning">{error}</p>}<div className="dialog-actions"><button type="button" className="secondary" disabled={busy} onClick={closeCreate}>Cancel</button><button className="primary" disabled={busy}><Icon name="plus" size={17}/>{busy ? 'Creating…' : 'Create ticket'}</button></div></form></div></dialog>
  </div>;
}
createRoot(document.getElementById('root')).render(<App />);
