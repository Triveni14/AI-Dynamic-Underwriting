import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import Layout from "../components/Layout";
import { api } from "../lib/api";

export default function Admin() {
  const [applications, setApplications] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    Promise.all([api.adminApplications(), api.adminStats()])
      .then(([apps, s]) => {
        if (cancelled) return;
        setApplications(apps);
        setStats(s);
      })
      .catch((err) => !cancelled && setError(err.message || "Could not load the admin dashboard."))
      .finally(() => !cancelled && setLoading(false));
    return () => { cancelled = true; };
  }, []);

  return (
    <Layout>
      <div className="page-header">
        <div className="eyebrow">Module 5 &middot; Admin Dashboard</div>
        <h1>All loan applications</h1>
      </div>

      {error && <div className="form-error">{error}</div>}
      {loading && <p style={{ color: "var(--ink-soft)", fontSize: 13.5 }}>Loading…</p>}

      {!loading && !error && stats && (
        <div className="stat-row">
          <div className="stat-card">
            <div className="eyebrow">Total applications</div>
            <div className="stat-value">{stats.totalApplications}</div>
          </div>
          <div className="stat-card">
            <div className="eyebrow">Approved</div>
            <div className="stat-value teal">{stats.approved}</div>
          </div>
          <div className="stat-card">
            <div className="eyebrow">Fraud alerts</div>
            <div className="stat-value rust">{stats.fraudAlerts}</div>
          </div>
          <div className="stat-card">
            <div className="eyebrow">Average risk score</div>
            <div className="stat-value amber">{stats.averageRiskScore}</div>
          </div>
        </div>
      )}

      {!loading && !error && (
        <div className="ledger">
          <div className="ledger-header">
            <h3>Applications</h3>
            <p className="section-desc">Click an application to view its full score ledger.</p>
          </div>
          {applications.length === 0 ? (
            <div className="empty-state">
              <h3>No applications yet</h3>
              <p>Submitted applications will appear here.</p>
            </div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Application</th>
                  <th>Applicant</th>
                  <th>Submitted</th>
                  <th>Amount</th>
                  <th>Risk score</th>
                  <th>Decision</th>
                  <th>Fraud</th>
                </tr>
              </thead>
              <tbody>
                {applications.map((app) => (
                  <tr key={app.id}>
                    <td><Link to={`/status/${app.id}`}>{app.id}</Link></td>
                    <td>{app.customerName}</td>
                    <td>{new Date(app.createdAt).toLocaleDateString()}</td>
                    <td className="mono">₹{Number(app.loanAmount).toLocaleString("en-IN")}</td>
                    <td className="score-cell">{app.riskScore}</td>
                    <td><span className={`tag ${app.decision.toLowerCase()}`}>{app.decision.toLowerCase()}</span></td>
                    <td>
                      {app.fraudFlags?.length > 0 ? (
                        <span className="tag flag">{app.fraudFlags.length} flagged</span>
                      ) : (
                        <span style={{ color: "var(--ink-faint)", fontSize: 12.5 }}>Clear</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </Layout>
  );
}
