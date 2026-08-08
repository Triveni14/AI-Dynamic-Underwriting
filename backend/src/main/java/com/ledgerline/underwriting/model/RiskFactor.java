package com.ledgerline.underwriting.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class RiskFactor {

    private String name;
    private int delta;
    private String note;

    public RiskFactor() {}

    public RiskFactor(String name, int delta, String note) {
        this.name = name;
        this.delta = delta;
        this.note = note;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getDelta() { return delta; }
    public void setDelta(int delta) { this.delta = delta; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
