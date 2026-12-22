import { useState } from 'react';

function SheetTable({ sheet }) {
  if (!sheet.headers.length) return <p className="muted">This sheet is empty.</p>;
  return (
    <>
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th className="idx">#</th>
            {sheet.headers.map((h, i) => <th key={i}>{h || `Column ${i + 1}`}</th>)}
          </tr>
        </thead>
        <tbody>
          {sheet.rows.map((row, r) => (
            <tr key={r}>
              <td className="idx">{r + 1}</td>
              {row.map((cell, c) => <td key={c}>{cell}</td>)}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
    <p className="muted small">{sheet.rows.length} row(s), {sheet.headers.length} column(s)</p>
    </>
  );
}

export default function DataView({ data }) {
  const [active, setActive] = useState(0);

  return (
    <section className="card">
      <h2>{data.fileName}</h2>

      {data.type === 'text' && (
        <>
          <pre className="text-view">{data.lines.join('\n') || '(empty file)'}</pre>
          <p className="muted small">{data.lines.length} line(s)</p>
        </>
      )}

      {data.type === 'excel' && (
        <>
          <div className="tabs" role="tablist">
            {data.sheets.map((s, i) => (
              <button key={i} role="tab" aria-selected={i === active}
                      className={i === active ? 'tab active' : 'tab'} onClick={() => setActive(i)}>
                {s.name}
              </button>
            ))}
          </div>
          {data.sheets[active] && <SheetTable sheet={data.sheets[active]} />}
        </>
      )}
    </section>
  );
}
