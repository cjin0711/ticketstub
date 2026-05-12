package com.ticketstub.app;

import com.ticketstub.repository.TicketRepository;
import com.ticketstub.service.DataSeeder;
import com.ticketstub.service.ReportService;
import com.ticketstub.service.TicketManager;
import com.ticketstub.service.ValidationService;

public class Main {
    // boots the app and wires together the pieces the CLI needs
    public static void main(String[] args) {
        TicketRepository ticketRepository = new TicketRepository();
        ValidationService validationService = new ValidationService();
        TicketManager ticketManager = new TicketManager(ticketRepository, validationService);
        DataSeeder dataSeeder = new DataSeeder();
        ReportService reportService = new ReportService();

        // Starting with a few tickets makes the CLI easier to demo right away.
        dataSeeder.seedSampleData(ticketManager);

        TicketConsoleApp consoleApp = new TicketConsoleApp(ticketManager, reportService);
        consoleApp.run();
    }
}
