const LABELS = {
  APPROVE: "Approved",
  REVIEW: "Manual review",
  REJECT: "Declined",
};

export default function RiskLedger({ application }) {
  const {
    id, riskScore, decision, riskFactors, baseScore, fraudFlags, decisionSummary,
  } = application;

  const decisionClass = decision.toLowerCase() === "approve" ? "approve"
    : decision.toLowerCase() === "reject" ? "reject" : "review";

  return (
    <div>
      <div className={`decision-banner ${decisionClass}`}>
        <div>
          <div className="decision-label">{id} &middot; {decision === "REVIEW" ? "Needs review" : "Decision"}</div>
          <div className="decision-headline">{LABELS[decision] || decision}</div>
          <p style={{ marginTop: 8, fontSize: 13.5, color: "var(--ink-soft)", maxWidth: 380 }}>
            {decisionSummary}
          </p>
          {fraudFlags?.length > 0 && (
            <div className="fraud-flag">⚑ {fraudFlags.length} fraud signal{fraudFlags.length > 1 ? "s" : ""} detected</div>
          )}
        </div>
        <div className="decision-score">
          {riskScore}<span className="score-max"> /900</span>
        </div>
      </div>

      <div className="ledger">
        <div className="ledger-header">
          <h3>Score ledger</h3>
          <p className="section-desc">Every factor that moved the score, and by how much.</p>
        </div>

        <div className="ledger-row">
          <div>
            <div className="factor-name">Base score</div>
            <div className="factor-detail">Starting point before alternative data is applied</div>
          </div>
          <div className="factor-delta zero mono">{baseScore}</div>
        </div>

        {riskFactors.map((f) => (
          <div className="ledger-row" key={f.name}>
            <div>
              <div className="factor-name">{f.name}</div>
              <div className="factor-detail">{f.note}</div>
            </div>
            <div className={`factor-delta mono ${f.delta > 0 ? "pos" : f.delta < 0 ? "neg" : "zero"}`}>
              {f.delta > 0 ? "+" : ""}{f.delta}
            </div>
          </div>
        ))}

        <div className="ledger-total">
          <span className="label">Final risk score</span>
          <span className="value">{riskScore} / 900</span>
        </div>
      </div>

      {fraudFlags?.length > 0 && (
        <div className="ledger" style={{ marginTop: 20 }}>
          <div className="ledger-header">
            <h3>Fraud signals</h3>
            <p className="section-desc">Inconsistencies flagged for underwriter attention.</p>
          </div>
          {fraudFlags.map((flag, i) => (
            <div className="ledger-row" key={i}>
              <div className="factor-name">{flag}</div>
              <span className="tag flag">Flagged</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
