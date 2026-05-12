package com.ticketstub.service;

import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Severity;
import com.ticketstub.model.SupportAgent;
import com.ticketstub.model.Ticket;

import java.util.ArrayList;
import java.util.List;

public class DataSeeder {
    // loads a few starter tickets so the app has something to show on launch
    public List<Ticket> seedSampleData(TicketManager ticketManager) {
        // Only seed once so the demo data does not keep growing every time the app starts.
        if (!ticketManager.getAllTickets().isEmpty()) {
            return ticketManager.getAllTickets();
        }

        List<Ticket> seededTickets = new ArrayList<>();

        Customer customerOne = new Customer(1001, "Jordan Miles", "jordan@example.com");
        Customer customerTwo = new Customer(1002, "Priya Shah", "priya@example.com");
        Customer customerThree = new Customer(1003, "Marcus Reed", "marcus@example.com");

        SupportAgent tierOneAgent = new SupportAgent(501, "Avery Chen", "Tier 1");
        SupportAgent tierTwoAgent = new SupportAgent(502, "Sam Rivera", "Tier 2");

        Ticket vpnTicket = ticketManager.createTicket(
            "VPN access is failing",
            "Customer cannot connect to the corporate VPN after a password reset.",
            customerOne,
            Severity.MEDIUM,
            Category.NETWORK
        );
        ticketManager.assignTicket(vpnTicket.getId(), tierOneAgent);
        seededTickets.add(ticketManager.getTicketById(vpnTicket.getId()));

        Ticket billingTicket = ticketManager.createTicket(
            "Unexpected billing charge",
            "Customer was charged twice for the same monthly subscription.",
            customerTwo,
            Severity.HIGH,
            Category.BILLING
        );
        ticketManager.assignTicket(billingTicket.getId(), tierTwoAgent);
        ticketManager.resolveTicket(billingTicket.getId());
        seededTickets.add(ticketManager.getTicketById(billingTicket.getId()));

        Ticket softwareTicket = ticketManager.createTicket(
            "Desktop app crashes on launch",
            "The application closes immediately when the customer starts it.",
            customerThree,
            Severity.HIGH,
            Category.SOFTWARE
        );
        ticketManager.escalateTicket(softwareTicket.getId());
        seededTickets.add(ticketManager.getTicketById(softwareTicket.getId()));

        return seededTickets;
    }
}
