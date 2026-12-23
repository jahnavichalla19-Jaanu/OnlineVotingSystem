package com.onlinevoting.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "parties")
public class Party {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "party_id")
    private Integer partyId;

    @Column(name = "party_name", nullable = false, length = 150)
    private String partyName;

    @Column(name = "party_symbol", length = 255)
    private String partySymbol;

    @Column(name = "party_president", length = 150)
    private String partyPresident;

    @Column(name = "headquarters", length = 200)
    private String headquarters;

    public Party() {}

    public Integer getPartyId() { return partyId; }
    public void setPartyId(Integer partyId) { this.partyId = partyId; }

    public String getPartyName() { return partyName; }
    public void setPartyName(String partyName) { this.partyName = partyName; }

    public String getPartySymbol() { return partySymbol; }
    public void setPartySymbol(String partySymbol) { this.partySymbol = partySymbol; }

    public String getPartyPresident() { return partyPresident; }
    public void setPartyPresident(String partyPresident) { this.partyPresident = partyPresident; }

    public String getHeadquarters() { return headquarters; }
    public void setHeadquarters(String headquarters) { this.headquarters = headquarters; }
}
