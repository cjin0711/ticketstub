package com.ticketstub.model;

public class User {
    private final int id;
    private final String name;

    // stores the basic fields shared by customers and agents
    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // returns the saved user id
    public int getId() {
        return id;
    }

    // returns the user's display name
    public String getName() {
        return name;
    }
}
