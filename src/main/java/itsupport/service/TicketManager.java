package itsupport.service;

import itsupport.model.Ticket;
import itsupport.util.InputValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages all ticket records and provides CRUD operations.
 */
public class TicketManager {

    private final ArrayList<Ticket> tickets;

    /**
     * Creates an empty ticket manager.
     */
    public TicketManager() {
        tickets = new ArrayList<>();
    }

    /**
     * Adds a valid ticket to the system.
     */
    public void addTicket(Ticket ticket) {
        InputValidator.validateTicket(ticket);

        if (ticketIdExists(ticket.getTicketId())) {
            throw new IllegalArgumentException(
                    "A ticket with ID "
                            + ticket.getTicketId()
                            + " already exists."
            );
        }

        tickets.add(ticket);
    }

    /**
     * Finds a ticket using its unique ID.
     */
    public Ticket findTicketById(int ticketId) {
        InputValidator.validateTicketId(ticketId);

        for (Ticket ticket : tickets) {
            if (ticket.getTicketId() == ticketId) {
                return ticket;
            }
        }

        return null;
    }

    /**
     * Updates an existing ticket.
     */
    public boolean updateTicket(Ticket updatedTicket) {
        InputValidator.validateTicket(updatedTicket);

        for (int i = 0; i < tickets.size(); i++) {
            if (tickets.get(i).getTicketId()
                    == updatedTicket.getTicketId()) {

                tickets.set(i, updatedTicket);
                return true;
            }
        }

        return false;
    }

    /**
     * Deletes a ticket using its ID.
     */
    public boolean deleteTicket(int ticketId) {
        InputValidator.validateTicketId(ticketId);

        for (int i = 0; i < tickets.size(); i++) {
            if (tickets.get(i).getTicketId() == ticketId) {
                tickets.remove(i);
                return true;
            }
        }

        return false;
    }

    /**
     * Returns a copy of all ticket records.
     */
    public List<Ticket> getAllTickets() {
        return new ArrayList<>(tickets);
    }

    /**
     * Returns the total number of tickets.
     */
    public int getTicketCount() {
        return tickets.size();
    }

    /**
     * Checks whether the ticket collection is empty.
     */
    public boolean isEmpty() {
        return tickets.isEmpty();
    }

    /**
     * Removes all ticket records.
     */
    public void clearTickets() {
        tickets.clear();
    }

    /**
     * Replaces the current records with loaded tickets.
     */
    public void replaceTickets(List<Ticket> loadedTickets) {
        if (loadedTickets == null) {
            throw new IllegalArgumentException(
                    "Loaded ticket list cannot be null."
            );
        }

        ArrayList<Ticket> validatedTickets = new ArrayList<>();

        for (Ticket ticket : loadedTickets) {
            InputValidator.validateTicket(ticket);

            if (ticketIdExists(
                    validatedTickets,
                    ticket.getTicketId())) {

                throw new IllegalArgumentException(
                        "Duplicate ticket ID found in loaded data: "
                                + ticket.getTicketId()
                );
            }

            validatedTickets.add(ticket);
        }

        tickets.clear();
        tickets.addAll(validatedTickets);
    }

    /**
     * Checks whether a ticket ID already exists.
     */
    private boolean ticketIdExists(int ticketId) {
        return ticketIdExists(tickets, ticketId);
    }

    /**
     * Checks a supplied list for a particular ticket ID.
     */
    private boolean ticketIdExists(
            List<Ticket> ticketList,
            int ticketId) {

        for (Ticket ticket : ticketList) {
            if (ticket.getTicketId() == ticketId) {
                return true;
            }
        }

        return false;
    }
}