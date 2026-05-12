package com.ticketstub.app;

import com.ticketstub.exception.IllegalTicketStateException;
import com.ticketstub.exception.InvalidTicketException;
import com.ticketstub.exception.TicketNotFoundException;
import com.ticketstub.model.Category;
import com.ticketstub.model.Customer;
import com.ticketstub.model.Priority;
import com.ticketstub.model.Severity;
import com.ticketstub.model.SupportAgent;
import com.ticketstub.model.Ticket;
import com.ticketstub.service.ReportService;
import com.ticketstub.service.TicketManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class TicketConsoleApp {
    private final TicketManager ticketManager;
    private final ReportService reportService;
    private final Scanner scanner;
    private int nextCustomerId = 1;
    private int nextAgentId = 100;

    // sets up the CLI with the services it needs
    public TicketConsoleApp(TicketManager ticketManager, ReportService reportService) {
        this.ticketManager = ticketManager;
        this.reportService = reportService;
        this.scanner = new Scanner(System.in);
    }

    // runs the main menu loop until the user chooses to exit
    public void run() {
        boolean running = true;

        System.out.println("TicketStub CLI");
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1 -> createTicket();
                    case 2 -> viewAllTickets();
                    case 3 -> viewTicketById();
                    case 4 -> assignTicket();
                    case 5 -> escalateTicket();
                    case 6 -> resolveTicket();
                    case 7 -> closeTicket();
                    case 8 -> deleteTicket();
                    case 9 -> viewSummaryReport();
                    case 10 -> recalculatePriority();
                    case 11 -> running = false;
                    default -> System.out.println("Invalid option. Please choose a number from the menu.");
                }
            } catch (InvalidTicketException | TicketNotFoundException | IllegalTicketStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }

            System.out.println();
        }

        System.out.println("Exiting TicketStub CLI.");
    }

    // prints the list of actions the user can choose from
    private void printMenu() {
        System.out.println("1. Create ticket");
        System.out.println("2. View all tickets");
        System.out.println("3. View ticket by ID");
        System.out.println("4. Assign ticket");
        System.out.println("5. Escalate ticket");
        System.out.println("6. Resolve ticket");
        System.out.println("7. Close ticket");
        System.out.println("8. Delete ticket");
        System.out.println("9. View summary report");
        System.out.println("10. Recalculate ticket priority");
        System.out.println("11. Exit");
    }

    // prompts for the fields needed to create a new ticket
    private void createTicket() {
        System.out.println("Create Ticket");
        String title = readLine("Title: ");
        String description = readLine("Description: ");
        String customerName = readLine("Customer name: ");
        String customerEmail = readLine("Customer email: ");
        Severity severity = readEnum("Severity", Severity.values());
        Category category = readEnum("Category", Category.values());

        Customer customer = new Customer(nextCustomerId++, customerName, customerEmail);
        Ticket ticket = ticketManager.createTicket(title, description, customer, severity, category);

        System.out.println("Created ticket #" + ticket.getId());
        printTicket(ticket);
    }

    // shows every ticket in id order
    private void viewAllTickets() {
        List<Ticket> tickets = new ArrayList<>(ticketManager.getAllTickets());
        tickets.sort(Comparator.comparingInt(Ticket::getId));

        if (tickets.isEmpty()) {
            System.out.println("No tickets found.");
            return;
        }

        for (Ticket ticket : tickets) {
            printTicket(ticket);
        }
    }

    // loads and prints one ticket by id
    private void viewTicketById() {
        int ticketId = readInt("Ticket ID: ");
        Ticket ticket = ticketManager.getTicketById(ticketId);
        printTicket(ticket);
    }

    // prompts for agent info and assigns the ticket
    private void assignTicket() {
        int ticketId = readInt("Ticket ID: ");
        String agentName = readLine("Agent name: ");
        String team = readLine("Agent team: ");

        SupportAgent agent = new SupportAgent(nextAgentId++, agentName, team);
        Ticket ticket = ticketManager.assignTicket(ticketId, agent);

        System.out.println("Ticket assigned.");
        printTicket(ticket);
    }

    // escalates a ticket and shows the updated result
    private void escalateTicket() {
        int ticketId = readInt("Ticket ID: ");
        Ticket ticket = ticketManager.escalateTicket(ticketId);
        System.out.println("Ticket escalated.");
        printTicket(ticket);
    }

    // marks a ticket as resolved and prints it
    private void resolveTicket() {
        int ticketId = readInt("Ticket ID: ");
        Ticket ticket = ticketManager.resolveTicket(ticketId);
        System.out.println("Ticket resolved.");
        printTicket(ticket);
    }

    // closes a ticket and prints the final state
    private void closeTicket() {
        int ticketId = readInt("Ticket ID: ");
        Ticket ticket = ticketManager.closeTicket(ticketId);
        System.out.println("Ticket closed.");
        printTicket(ticket);
    }

    // deletes a ticket by id
    private void deleteTicket() {
        int ticketId = readInt("Ticket ID: ");
        ticketManager.deleteTicket(ticketId);
        System.out.println("Ticket deleted.");
    }

    // prints the current summary report
    private void viewSummaryReport() {
        List<Ticket> tickets = ticketManager.getAllTickets();
        System.out.println(reportService.generateSummaryReport(tickets));
    }

    // recomputes priority for one ticket and prints the new value
    private void recalculatePriority() {
        int ticketId = readInt("Ticket ID: ");
        Priority updatedPriority = ticketManager.recalculatePriority(ticketId);
        System.out.println("Updated priority: " + updatedPriority);
        printTicket(ticketManager.getTicketById(ticketId));
    }

    // formats one ticket into a compact line for the console
    private void printTicket(Ticket ticket) {
        String assignedAgent = ticket.getAssignedAgent() == null ? "Unassigned" : ticket.getAssignedAgent().getName();

        System.out.println(
            "[" + ticket.getId() + "] "
                + ticket.getTitle()
                + " | Status: " + ticket.getStatus()
                + " | Severity: " + ticket.getSeverity()
                + " | Priority: " + ticket.getPriority()
                + " | Category: " + ticket.getCategory()
                + " | Customer: " + ticket.getCustomer().getName()
                + " | Agent: " + assignedAgent
        );
    }

    // keeps asking until the user enters a whole number
    private int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // prompts once and returns the trimmed line of input
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // lets the user choose one enum value from a numbered list
    private <T extends Enum<T>> T readEnum(String label, T[] values) {
        while (true) {
            System.out.println(label + " options:");
            for (int i = 0; i < values.length; i++) {
                System.out.println((i + 1) + ". " + values[i].name());
            }

            int selection = readInt("Select " + label.toLowerCase() + ": ");
            if (selection >= 1 && selection <= values.length) {
                return values[selection - 1];
            }

            System.out.println("Please choose a valid " + label.toLowerCase() + " option.");
        }
    }
}
