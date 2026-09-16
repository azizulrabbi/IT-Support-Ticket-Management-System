package itsupport.service;

import itsupport.model.Ticket;
import itsupport.util.InputValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Contains manually implemented searching algorithms.
 */
public final class SearchingAlgorithms {

    private SearchingAlgorithms() {
        // Prevents this utility class from being instantiated.
    }

    /**
     * Uses linear search to find tickets containing a keyword.
     *
     * Time complexity: O(n)
     */
    public static List<Ticket> linearSearchByKeyword(
            List<Ticket> tickets,
            String keyword) {

        if (tickets == null) {
            throw new IllegalArgumentException(
                    "Ticket list cannot be null."
            );
        }

        InputValidator.validateRequiredText(
                keyword,
                "Search keyword"
        );

        ArrayList<Ticket> results = new ArrayList<>();
        String searchValue =
                keyword.trim().toLowerCase(Locale.ROOT);

        for (Ticket ticket : tickets) {
            if (matchesKeyword(ticket, searchValue)) {
                results.add(ticket);
            }
        }

        return results;
    }

    /**
     * Uses binary search to find a ticket by ID.
     *
     * The supplied list must already be sorted by ticket ID
     * in ascending order.
     *
     * Time complexity: O(log n)
     */
    public static Ticket binarySearchById(
            List<Ticket> sortedTickets,
            int targetId) {

        if (sortedTickets == null) {
            throw new IllegalArgumentException(
                    "Ticket list cannot be null."
            );
        }

        InputValidator.validateTicketId(targetId);

        int low = 0;
        int high = sortedTickets.size() - 1;

        while (low <= high) {
            int middle = low + (high - low) / 2;
            Ticket middleTicket = sortedTickets.get(middle);
            int middleId = middleTicket.getTicketId();

            if (middleId == targetId) {
                return middleTicket;
            }

            if (middleId < targetId) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }

        return null;
    }

    /**
     * Checks whether any searchable ticket field contains
     * the supplied keyword.
     */
    private static boolean matchesKeyword(
            Ticket ticket,
            String keyword) {

        return String.valueOf(ticket.getTicketId())
                .contains(keyword)
                || containsIgnoreCase(
                        ticket.getRequesterName(),
                        keyword
                )
                || containsIgnoreCase(
                        ticket.getIssueTitle(),
                        keyword
                )
                || containsIgnoreCase(
                        ticket.getCategory(),
                        keyword
                )
                || containsIgnoreCase(
                        ticket.getPriority().name(),
                        keyword
                )
                || containsIgnoreCase(
                        ticket.getStatus().name(),
                        keyword
                )
                || containsIgnoreCase(
                        ticket.getDescription(),
                        keyword
                );
    }

    /**
     * Performs a case-insensitive text comparison.
     */
    private static boolean containsIgnoreCase(
            String text,
            String keyword) {

        return text != null
                && text.toLowerCase(Locale.ROOT)
                .contains(keyword);
    }
}
