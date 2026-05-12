package com.ticketstub.model;

public class SupportAgent extends User {
    private final String team;

    // stores the agent details used during assignment
    public SupportAgent(int id, String name, String team) {
        super(id, name);
        this.team = team;
    }

    // returns the support team this agent belongs to
    public String getTeam() {
        return team;
    }
}
