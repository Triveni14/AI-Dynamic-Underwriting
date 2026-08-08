package com.ledgerline.underwriting.dto;

public class RiskFactorDto {
    private String name;
    private int delta;
    private String note;

    public RiskFactorDto(String name, int delta, String note) {
        this.name = name;
        this.delta = delta;
        this.note = note;
    }

    public String getName() { return name; }
    public int getDelta() { return delta; }
    public String getNote() { return note; }
}
