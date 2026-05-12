package com.ticketstub.model;

public class Customer extends User {
    private final String email;

    // stores the customer details used on a ticket
    public Customer(int id, String name, String email) {
        super(id, name);
        this.email = email;
    }

    // returns the customer's email address
    public String getEmail() {
        return email;
    }
}
