package itsupport.service;

import itsupport.model.Priority;
import itsupport.model.Ticket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Contains manually implemented merge-sort operations.
 */
public final class SortingAlgorithms {

    private SortingAlgorithms() {
        // Prevents this utility class from being instantiated.
    }

    /**
     * Sorts tickets by ID in ascending order.
     *
     * Time complexity: O(n log n)
     * Space complexity: O(n)
     */
    public static List<Ticket> sortByTicketId(
            List<Ticket> tickets) {

        validateTicketList(tickets);

        return mergeSort(
                tickets,
                (first, second) -> Integer.compare(
                        first.getTicketId(),
                        second.getTicketId()
                )
        );
    }

    /**
     * Sorts tickets from the highest to the lowest priority.
     */
    public static List<Ticket> sortByPriority(
            List<Ticket> tickets) {

        validateTicketList(tickets);

        return mergeSort(
                tickets,
                (first, second) -> Integer.compare(
                        getPriorityRank(second.getPriority()),
                        getPriorityRank(first.getPriority())
                )
        );
    }

    /**
     * Sorts tickets by status:
     * OPEN, IN_PROGRESS, and RESOLVED.
     */
    public static List<Ticket> sortByStatus(
            List<Ticket> tickets) {

        validateTicketList(tickets);

        return mergeSort(
                tickets,
                Comparator.comparingInt(
                        ticket -> ticket.getStatus().ordinal()
                )
        );
    }

    /**
     * Sorts tickets by creation date, with newest tickets first.
     */
    public static List<Ticket> sortByNewestDate(
            List<Ticket> tickets) {

        validateTicketList(tickets);

        return mergeSort(
                tickets,
                (first, second) -> second.getCreatedDate()
                        .compareTo(first.getCreatedDate())
        );
    }

    /**
     * Recursively divides and sorts a ticket list.
     */
    private static List<Ticket> mergeSort(
            List<Ticket> tickets,
            Comparator<Ticket> comparator) {

        if (tickets.size() <= 1) {
            return new ArrayList<>(tickets);
        }

        int middle = tickets.size() / 2;

        ArrayList<Ticket> leftHalf = new ArrayList<>();
        ArrayList<Ticket> rightHalf = new ArrayList<>();

        for (int i = 0; i < middle; i++) {
            leftHalf.add(tickets.get(i));
        }

        for (int i = middle; i < tickets.size(); i++) {
            rightHalf.add(tickets.get(i));
        }

        List<Ticket> sortedLeft =
                mergeSort(leftHalf, comparator);

        List<Ticket> sortedRight =
                mergeSort(rightHalf, comparator);

        return merge(
                sortedLeft,
                sortedRight,
                comparator
        );
    }

    /**
     * Combines two sorted lists into one sorted list.
     */
    private static List<Ticket> merge(
            List<Ticket> left,
            List<Ticket> right,
            Comparator<Ticket> comparator) {

        ArrayList<Ticket> merged = new ArrayList<>();

        int leftIndex = 0;
        int rightIndex = 0;

        while (leftIndex < left.size()
                && rightIndex < right.size()) {

            Ticket leftTicket = left.get(leftIndex);
            Ticket rightTicket = right.get(rightIndex);

            if (comparator.compare(
                    leftTicket,
                    rightTicket) <= 0) {

                merged.add(leftTicket);
                leftIndex++;
            } else {
                merged.add(rightTicket);
                rightIndex++;
            }
        }

        while (leftIndex < left.size()) {
            merged.add(left.get(leftIndex));
            leftIndex++;
        }

        while (rightIndex < right.size()) {
            merged.add(right.get(rightIndex));
            rightIndex++;
        }

        return merged;
    }

    /**
     * Returns a numeric rank for each priority.
     */
    private static int getPriorityRank(
            Priority priority) {

        return switch (priority) {
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
            case CRITICAL -> 4;
        };
    }

    /**
     * Validates the supplied list.
     */
    private static void validateTicketList(
            List<Ticket> tickets) {

        if (tickets == null) {
            throw new IllegalArgumentException(
                    "Ticket list cannot be null."
            );
        }
    }
}
