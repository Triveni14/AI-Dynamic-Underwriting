import { useState } from "react";
import { useNavigate } from "react-router-dom";
import Layout from "../components/Layout";
import { api } from "../lib/api";

const EMPTY = {
  customerName: "",
  loanAmount: "",
  monthlyIncome: "",
  employmentStatus: "Salaried",
  education: "Bachelor's",
  workExperience: "",
  creditScore: "",
};

export default function Apply() {
  const navigate = useNavigate();
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  function update(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    if (!form.customerName || !form.loanAmount || !form.monthlyIncome || !form.workExperience) {
      setError("Name, loan amount, monthly income, and work experience are required.");
      return;
    }
    setError("");
    setSubmitting(true);
    try {
      const payload = {
        customerName: form.customerName,
        loanAmount: Number(form.loanAmount),
        monthlyIncome: Number(form.monthlyIncome),
        employmentStatus: form.employmentStatus,
        education: form.education,
        workExperience: Number(form.workExperience),
        creditScore: form.creditScore ? Number(form.creditScore) : null,
      };
      const record = await api.apply(payload);
      navigate(`/status/${record.id}`);
    } catch (err) {
      setError(err.message || "Could not submit the application. Please try again.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Layout>
      <div className="page-header">
        <div className="eyebrow">Module 2 &middot; Loan Application</div>
        <h1>Apply for a loan</h1>
      </div>

      {error && <div className="form-error">{error}</div>}

      <form onSubmit={handleSubmit}>
        <div className="form-section">
          <div className="form-section-num">01</div>
          <h3>Applicant &amp; loan details</h3>
          <p className="section-desc">Basic information about you and what you're requesting.</p>
          <div className="field">
            <label htmlFor="customerName">Full name</label>
            <input id="customerName" value={form.customerName} onChange={(e) => update("customerName", e.target.value)} />
          </div>
          <div className="field-row">
            <div className="field">
              <label htmlFor="loanAmount">Loan amount requested (₹)</label>
              <input id="loanAmount" type="number" min="0" value={form.loanAmount} onChange={(e) => update("loanAmount", e.target.value)} />
            </div>
            <div className="field">
              <label htmlFor="monthlyIncome">Monthly income (₹)</label>
              <input id="monthlyIncome" type="number" min="0" value={form.monthlyIncome} onChange={(e) => update("monthlyIncome", e.target.value)} />
            </div>
          </div>
        </div>

        <div className="form-section">
          <div className="form-section-num">02</div>
          <h3>Alternative data</h3>
          <p className="section-desc">Used to assess applicants with limited or no credit history.</p>
          <div className="field-row">
            <div className="field">
              <label htmlFor="employmentStatus">Employment status</label>
              <select id="employmentStatus" value={form.employmentStatus} onChange={(e) => update("employmentStatus", e.target.value)}>
                <option>Salaried</option>
                <option>Self-Employed</option>
                <option>Business Owner</option>
                <option>Unemployed</option>
                <option>Student</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="education">Education level</label>
              <select id="education" value={form.education} onChange={(e) => update("education", e.target.value)}>
                <option>High School</option>
                <option>Bachelor's</option>
                <option>Master's</option>
                <option>Doctorate</option>
                <option>Other</option>
              </select>
            </div>
          </div>
          <div className="field">
            <label htmlFor="workExperience">Work experience (years)</label>
            <input id="workExperience" type="number" min="0" step="0.5" value={form.workExperience} onChange={(e) => update("workExperience", e.target.value)} />
          </div>
        </div>

        <div className="form-section">
          <div className="form-section-num">03</div>
          <h3>Credit history</h3>
          <p className="section-desc">Optional — applicants with no score are still assessed using alternative data.</p>
          <div className="field">
            <label htmlFor="creditScore">Credit score (leave blank if none)</label>
            <input id="creditScore" type="number" min="0" max="900" value={form.creditScore} onChange={(e) => update("creditScore", e.target.value)} />
            <div className="field-hint">Scale: 300–900. Leave blank for no credit history on file.</div>
          </div>
        </div>

        <button className="btn btn-primary" style={{ width: 220 }} type="submit" disabled={submitting}>
          {submitting ? "Assessing…" : "Submit application"}
        </button>
      </form>
    </Layout>
  );
}
