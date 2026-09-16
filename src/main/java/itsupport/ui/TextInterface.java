package itsupport.ui;

import itsupport.model.Priority;
import itsupport.model.Ticket;
import itsupport.model.TicketStatus;
import itsupport.service.SearchingAlgorithms;
import itsupport.service.SortingAlgorithms;
import itsupport.service.TicketManager;
import itsupport.storage.FileManager;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Provides the console-based interface for the ticket system.
 */
public class TextInterface {

    private final TicketManager ticketManager;
    private final Scanner scanner;

    /**
     * Creates a text interface backed by the supplied ticket manager.
     */
    public TextInterface(TicketManager ticketManager) {
        this.ticketManager = ticketManager;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Runs the main menu loop until the user chooses to exit.
     */
    public void start() {
        boolean running = true;

        while (running) {
            displayMenu();
            String choice = readLine("Enter your choice: ");

            try {
                switch (choice) {
                    case "1":
                        addTicket();
                        break;
                    case "2":
                        viewAllTickets();
                        break;
                    case "3":
                        updateTicket();
                        break;
                    case "4":
                        deleteTicket();
                        break;
                    case "5":
                        searchTicketById();
                        break;
                    case "6":
                        searchTicketsByKeyword();
                        break;
                    case "7":
                        sortTickets();
                        break;
                    case "8":
                        saveTicketsToFile();
                        break;
                    case "9":
                        loadTicketsFromFile();
                        break;
                    case "0":
                        running = false;
                        System.out.println("Exiting the IT Support Ticket System.");
                        break;
                    default:
                        System.out.println("Invalid menu choice. Please select a listed option.");
                        break;
                }
            } catch (IllegalArgumentException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    /**
     * Prints the main menu options.
     */
    private void displayMenu() {
        System.out.println();
        System.out.println("===== IT Support Ticket System =====");
        System.out.println("1. Add Ticket");
        System.out.println("2. View All Tickets");
        System.out.println("3. Update Ticket");
        System.out.println("4. Delete Ticket");
        System.out.println("5. Search Ticket by ID");
        System.out.println("6. Search Tickets by Keyword");
        System.out.println("7. Sort Tickets");
        System.out.println("8. Save Tickets");
        System.out.println("9. Load Tickets");
        System.out.println("0. Exit");
    }

    /**
     * Collects the details of a new ticket and adds it to the system.
     */
    private void addTicket() {
        System.out.println();
        System.out.println("--- Add Ticket ---");

        int ticketId = readTicketId("Enter ticket ID: ");
        String requesterName = readLine("Enter requester name: ");
        String issueTitle = readLine("Enter issue title: ");
        String category = readLine("Enter category: ");
        Priority priority = readPriority();
        TicketStatus status = readStatus();
        String description = readLine("Enter description: ");

        Ticket ticket = new Ticket(
                ticketId,
                requesterName,
                issueTitle,
                category,
                priority,
                status,
                LocalDate.now(),
                description
        );

        ticketManager.addTicket(ticket);
        System.out.println("Ticket added successfully.");
    }

    /**
     * Displays every ticket currently stored in the system.
     */
    private void viewAllTickets() {
        System.out.println();
        System.out.println("--- All Tickets ---");

        List<Ticket> tickets = ticketManager.getAllTickets();

        if (tickets.isEmpty()) {
            System.out.println("There are no tickets in the system yet.");
            return;
        }

        for (Ticket ticket : tickets) {
            System.out.println(ticket);
        }
    }

    /**
     * Updates an existing ticket, keeping the ID and created date fixed
     * and allowing blank input to keep the current value for other fields.
     */
    private void updateTicket() {
        System.out.println();
        System.out.println("--- Update Ticket ---");

        int ticketId = readTicketId("Enter the ID of the ticket to update: ");
        Ticket existingTicket = ticketManager.findTicketById(ticketId);

        if (existingTicket == null) {
            System.out.println("No ticket was found with ID " + ticketId + ".");
            return;
        }

        System.out.println("Press Enter to keep the current value shown in brackets.");

        String requesterName = readOptionalLine(
                "Requester name [" + existingTicket.getRequesterName() + "]: ",
                existingTicket.getRequesterName()
        );

        String issueTitle = readOptionalLine(
                "Issue title [" + existingTicket.getIssueTitle() + "]: ",
                existingTicket.getIssueTitle()
        );

        String category = readOptionalLine(
                "Category [" + existingTicket.getCategory() + "]: ",
                existingTicket.getCategory()
        );

        Priority priority = readPriorityOrKeep(existingTicket.getPriority());
        TicketStatus status = readStatusOrKeep(existingTicket.getStatus());

        String description = readOptionalLine(
                "Description [" + existingTicket.getDescription() + "]: ",
                existingTicket.getDescription()
        );

        Ticket updatedTicket = new Ticket(
                existingTicket.getTicketId(),
                requesterName,
                issueTitle,
                category,
                priority,
                status,
                existingTicket.getCreatedDate(),
                description
        );

        boolean wasUpdated = ticketManager.updateTicket(updatedTicket);

        if (wasUpdated) {
            System.out.println("Ticket updated successfully.");
        } else {
            System.out.println("The ticket could not be updated.");
        }
    }

    /**
     * Deletes a ticket after asking the user to confirm the action.
     */
    private void deleteTicket() {
        System.out.println();
        System.out.println("--- Delete Ticket ---");

        int ticketId = readTicketId("Enter the ID of the ticket to delete: ");
        Ticket existingTicket = ticketManager.findTicketById(ticketId);

        if (existingTicket == null) {
            System.out.println("No ticket was found with ID " + ticketId + ".");
            return;
        }

        System.out.println(existingTicket);
        String confirmation = readLine("Are you sure you want to delete this ticket? (Y/N): ");

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Delete cancelled.");
            return;
        }

        boolean wasDeleted = ticketManager.deleteTicket(ticketId);

        if (wasDeleted) {
            System.out.println("Ticket deleted successfully.");
        } else {
            System.out.println("The ticket could not be deleted.");
        }
    }

    /**
     * Sorts a copy of the tickets by ID, then uses binary search to
     * locate the requested ticket.
     */
    private void searchTicketById() {
        System.out.println();
        System.out.println("--- Search Ticket by ID ---");

        int ticketId = readTicketId("Enter the ticket ID to search for: ");

        List<Ticket> sortedTickets =
                SortingAlgorithms.sortByTicketId(ticketManager.getAllTickets());

        Ticket foundTicket =
                SearchingAlgorithms.binarySearchById(sortedTickets, ticketId);

        if (foundTicket == null) {
            System.out.println("No ticket was found with ID " + ticketId + ".");
        } else {
            System.out.println(foundTicket);
        }
    }

    /**
     * Searches every ticket field for a keyword using linear search.
     */
    private void searchTicketsByKeyword() {
        System.out.println();
        System.out.println("--- Search Tickets by Keyword ---");

        String keyword = readLine("Enter a keyword to search for: ");

        List<Ticket> matchingTickets = SearchingAlgorithms.linearSearchByKeyword(
                ticketManager.getAllTickets(),
                keyword
        );

        if (matchingTickets.isEmpty()) {
            System.out.println("No tickets matched the keyword \"" + keyword + "\".");
            return;
        }

        for (Ticket ticket : matchingTickets) {
            System.out.println(ticket);
        }
    }

    /**
     * Displays the sort options and prints the tickets in the chosen
     * order without altering the underlying ticket collection.
     */
    private void sortTickets() {
        System.out.println();
        System.out.println("--- Sort Tickets ---");
        System.out.println("1. Ticket ID");
        System.out.println("2. Priority");
        System.out.println("3. Status");
        System.out.println("4. Newest Date");

        String choice = readLine("Enter your choice: ");
        List<Ticket> ticketsCopy = ticketManager.getAllTickets();
        List<Ticket> sortedTickets;

        switch (choice) {
            case "1":
                sortedTickets = SortingAlgorithms.sortByTicketId(ticketsCopy);
                break;
            case "2":
                sortedTickets = SortingAlgorithms.sortByPriority(ticketsCopy);
                break;
            case "3":
                sortedTickets = SortingAlgorithms.sortByStatus(ticketsCopy);
                break;
            case "4":
                sortedTickets = SortingAlgorithms.sortByNewestDate(ticketsCopy);
                break;
            default:
                throw new IllegalArgumentException("Invalid sorting choice.");
        }

        if (sortedTickets.isEmpty()) {
            System.out.println("There are no tickets to sort.");
            return;
        }

        for (Ticket ticket : sortedTickets) {
            System.out.println(ticket);
        }
    }

    /**
     * Saves every ticket to the default tickets.csv file.
     */
    private void saveTicketsToFile() {
        System.out.println();
        System.out.println("--- Save Tickets ---");

        try {
            FileManager.saveTickets(ticketManager.getAllTickets());
            System.out.println(
                    "Tickets saved successfully to "
                            + FileManager.DEFAULT_FILE_NAME + "."
            );
        } catch (IOException exception) {
            System.out.println("Unable to save tickets: " + exception.getMessage());
        }
    }

    /**
     * Loads tickets from the default tickets.csv file, replacing the
     * tickets currently held by the ticket manager.
     *
     * Confirms with the user first when there are unsaved tickets, and
     * only replaces the current records once the file has been loaded
     * successfully, so a missing or invalid file never clears data.
     */
    private void loadTicketsFromFile() {
        System.out.println();
        System.out.println("--- Load Tickets ---");

        if (!ticketManager.isEmpty()) {
            String confirmation = readLine(
                    "Loading will replace the current ticket list. Continue? (Y/N): "
            );

            if (!confirmation.equalsIgnoreCase("Y")) {
                System.out.println("Load cancelled.");
                return;
            }
        }

        try {
            List<Ticket> loadedTickets = FileManager.loadTickets();
            ticketManager.replaceTickets(loadedTickets);
            System.out.println("Loaded " + loadedTickets.size() + " ticket(s) successfully.");
        } catch (IOException exception) {
            System.out.println("Unable to load tickets: " + exception.getMessage());
        } catch (IllegalArgumentException exception) {
            System.out.println("The loaded ticket data is invalid: " + exception.getMessage());
        }
    }

    /**
     * Reads a ticket ID from the console, safely parsing the number.
     */
    private int readTicketId(String prompt) {
        String input = readLine(prompt);

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Ticket ID must be a whole number.");
        }
    }

    /**
     * Reads a priority selection for a new ticket.
     */
    private Priority readPriority() {
        System.out.println("Select priority:");
        System.out.println("1. LOW");
        System.out.println("2. MEDIUM");
        System.out.println("3. HIGH");
        System.out.println("4. CRITICAL");
        String input = readLine("Enter choice: ");

        switch (input) {
            case "1":
                return Priority.LOW;
            case "2":
                return Priority.MEDIUM;
            case "3":
                return Priority.HIGH;
            case "4":
                return Priority.CRITICAL;
            default:
                throw new IllegalArgumentException("Invalid priority choice.");
        }
    }

    /**
     * Reads a priority selection while updating a ticket, allowing 0
     * to keep the current priority unchanged.
     */
    private Priority readPriorityOrKeep(Priority currentPriority) {
        System.out.println("Select priority (0 to keep current: " + currentPriority + "):");
        System.out.println("1. LOW");
        System.out.println("2. MEDIUM");
        System.out.println("3. HIGH");
        System.out.println("4. CRITICAL");
        String input = readLine("Enter choice: ");

        switch (input) {
            case "0":
                return currentPriority;
            case "1":
                return Priority.LOW;
            case "2":
                return Priority.MEDIUM;
            case "3":
                return Priority.HIGH;
            case "4":
                return Priority.CRITICAL;
            default:
                throw new IllegalArgumentException("Invalid priority choice.");
        }
    }

    /**
     * Reads a status selection for a new ticket.
     */
    private TicketStatus readStatus() {
        System.out.println("Select status:");
        System.out.println("1. OPEN");
        System.out.println("2. IN_PROGRESS");
        System.out.println("3. RESOLVED");
        String input = readLine("Enter choice: ");

        switch (input) {
            case "1":
                return TicketStatus.OPEN;
            case "2":
                return TicketStatus.IN_PROGRESS;
            case "3":
                return TicketStatus.RESOLVED;
            default:
                throw new IllegalArgumentException("Invalid status choice.");
        }
    }

    /**
     * Reads a status selection while updating a ticket, allowing 0
     * to keep the current status unchanged.
     */
    private TicketStatus readStatusOrKeep(TicketStatus currentStatus) {
        System.out.println("Select status (0 to keep current: " + currentStatus + "):");
        System.out.println("1. OPEN");
        System.out.println("2. IN_PROGRESS");
        System.out.println("3. RESOLVED");
        String input = readLine("Enter choice: ");

        switch (input) {
            case "0":
                return currentStatus;
            case "1":
                return TicketStatus.OPEN;
            case "2":
                return TicketStatus.IN_PROGRESS;
            case "3":
                return TicketStatus.RESOLVED;
            default:
                throw new IllegalArgumentException("Invalid status choice.");
        }
    }

    /**
     * Reads one line of text and trims surrounding whitespace.
     */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Reads one line of text, returning the current value when the
     * user presses Enter without typing anything.
     */
    private String readOptionalLine(String prompt, String currentValue) {
        String input = readLine(prompt);

        if (input.isEmpty()) {
            return currentValue;
        }

        return input;
    }
}
