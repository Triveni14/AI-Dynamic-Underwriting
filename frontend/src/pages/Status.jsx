import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import Layout from "../components/Layout";
import RiskLedger from "../components/RiskLedger";
import { api } from "../lib/api";

function StatusList({ applications }) {
  if (applications.length === 0) {
    return (
      <div className="empty-state card">
        <h3>No applications yet</h3>
        <p>Once you apply for a loan, its status and score will show up here.</p>
      </div>
    );
  }
  return (
    <div className="ledger">
      <table>
        <thead>
          <tr>
            <th>Application</th>
            <th>Submitted</th>
            <th>Amount</th>
            <th>Risk score</th>
            <th>Decision</th>
          </tr>
        </thead>
        <tbody>
          {applications.map((app) => (
            <tr key={app.id}>
              <td><Link to={`/status/${app.id}`}>{app.id}</Link></td>
              <td>{new Date(app.createdAt).toLocaleDateString()}</td>
              <td className="mono">₹{Number(app.loanAmount).toLocaleString("en-IN")}</td>
              <td className="score-cell">{app.riskScore}</td>
              <td><span className={`tag ${app.decision.toLowerCase()}`}>{app.decision.toLowerCase()}</span></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default function Status() {
  const { id } = useParams();
  const [applications, setApplications] = useState([]);
  const [application, setApplication] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError("");

    const task = id ? api.getApplication(id) : api.myApplications();

    task
      .then((data) => {
        if (cancelled) return;
        if (id) setApplication(data);
        else setApplications(data);
      })
      .catch((err) => !cancelled && setError(err.message || "Could not load applications."))
      .finally(() => !cancelled && setLoading(false));

    return () => { cancelled = true; };
  }, [id]);

  return (
    <Layout>
      <div className="page-header">
        <div className="eyebrow">Module 2 &middot; Loan Status</div>
        <h1>{id ? (application?.id || id) : "My applications"}</h1>
      </div>

      {error && <div className="form-error">{error}</div>}
      {loading && <p style={{ color: "var(--ink-soft)", fontSize: 13.5 }}>Loading…</p>}

      {!loading && !error && id && application && (
        <>
          <Link to="/status" style={{ fontSize: 13, color: "var(--ink-soft)" }}>&larr; All applications</Link>
          <div style={{ height: 20 }} />
          <RiskLedger application={application} />
        </>
      )}

      {!loading && !error && !id && <StatusList applications={applications} />}
    </Layout>
  );
}
