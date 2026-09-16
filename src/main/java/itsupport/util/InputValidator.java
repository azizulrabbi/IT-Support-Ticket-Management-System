package itsupport.util;

import itsupport.model.Ticket;

/**
 * Provides reusable validation for ticket information.
 */
public final class InputValidator {

    private InputValidator() {
        // Prevents this utility class from being instantiated.
    }

    /**
     * Validates that a ticket ID is a positive number.
     */
    public static void validateTicketId(int ticketId) {
        if (ticketId <= 0) {
            throw new IllegalArgumentException(
                    "Ticket ID must be a positive number."
            );
        }
    }

    /**
     * Validates a required text field.
     */
    public static void validateRequiredText(
            String value,
            String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty."
            );
        }
    }

    /**
     * Validates the ticket description.
     */
    public static void validateDescription(String description) {
        validateRequiredText(description, "Description");

        if (description.trim().length() < 5) {
            throw new IllegalArgumentException(
                    "Description must contain at least 5 characters."
            );
        }
    }

    /**
     * Validates all information stored in a ticket.
     */
    public static void validateTicket(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException(
                    "Ticket cannot be null."
            );
        }

        validateTicketId(ticket.getTicketId());
        validateRequiredText(
                ticket.getRequesterName(),
                "Requester name"
        );
        validateRequiredText(
                ticket.getIssueTitle(),
                "Issue title"
        );
        validateRequiredText(
                ticket.getCategory(),
                "Category"
        );
        validateDescription(ticket.getDescription());

        if (ticket.getPriority() == null) {
            throw new IllegalArgumentException(
                    "Priority must be selected."
            );
        }

        if (ticket.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Status must be selected."
            );
        }

        if (ticket.getCreatedDate() == null) {
            throw new IllegalArgumentException(
                    "Created date cannot be empty."
            );
        }
    }
}