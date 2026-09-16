package itsupport;

import itsupport.model.Priority;
import itsupport.model.Ticket;
import itsupport.model.TicketStatus;
import itsupport.service.SearchingAlgorithms;
import itsupport.service.SortingAlgorithms;
import itsupport.service.TicketManager;
import itsupport.storage.FileManager;
import itsupport.util.InputValidator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for the IT Support Ticket Management System.
 */
class TicketSystemTest {

    /**
     * Builds a fully valid ticket using the exact Ticket constructor.
     */
    private static Ticket buildTicket(
            int ticketId,
            String requesterName,
            String issueTitle,
            String category,
            Priority priority,
            TicketStatus status,
            LocalDate createdDate,
            String description) {

        return new Ticket(
                ticketId,
                requesterName,
                issueTitle,
                category,
                priority,
                status,
                createdDate,
                description
        );
    }

    /**
     * Builds a valid ticket with placeholder text fields, keeping the
     * caller focused on the id, priority, status, and date that matter
     * for a given test.
     */
    private static Ticket buildTicket(
            int ticketId,
            Priority priority,
            TicketStatus status,
            LocalDate createdDate) {

        return buildTicket(
                ticketId,
                "Requester " + ticketId,
                "Issue " + ticketId,
                "Category " + ticketId,
                priority,
                status,
                createdDate,
                "Description for ticket " + ticketId
        );
    }

    /**
     * Manually checks whether a ticket list contains a ticket with the
     * given ID, without relying on any built-in searching utility.
     */
    private static boolean containsTicketWithId(
            List<Ticket> tickets,
            int ticketId) {

        for (Ticket ticket : tickets) {
            if (ticket.getTicketId() == ticketId) {
                return true;
            }
        }

        return false;
    }

    @Nested
    class TicketManagerTests {

        private TicketManager ticketManager;

        @BeforeEach
        void createEmptyTicketManager() {
            ticketManager = new TicketManager();
        }

        @Test
        void addingValidTicket_increasesTicketCount() {
            Ticket ticket = buildTicket(
                    1, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)
            );

            ticketManager.addTicket(ticket);

            assertEquals(1, ticketManager.getTicketCount());
        }

        @Test
        void addingTicketWithDuplicateId_throwsIllegalArgumentException() {
            Ticket firstTicket = buildTicket(
                    1, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)
            );
            Ticket duplicateTicket = buildTicket(
                    1, Priority.HIGH, TicketStatus.OPEN, LocalDate.of(2026, 1, 2)
            );
            ticketManager.addTicket(firstTicket);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> ticketManager.addTicket(duplicateTicket)
            );
        }

        @Test
        void findingExistingTicketById_returnsCorrectTicket() {
            Ticket ticket = buildTicket(
                    7, Priority.MEDIUM, TicketStatus.OPEN, LocalDate.of(2026, 1, 5)
            );
            ticketManager.addTicket(ticket);

            Ticket foundTicket = ticketManager.findTicketById(7);

            assertNotNull(foundTicket);
            assertEquals(7, foundTicket.getTicketId());
        }

        @Test
        void findingNonexistentTicketById_returnsNull() {
            // No tickets have been added, so findTicketById must return
            // null rather than throwing, matching TicketManager's API.
            Ticket foundTicket = ticketManager.findTicketById(999);

            assertNull(foundTicket);
        }

        @Test
        void updatingExistingTicket_changesEditableFields() {
            Ticket originalTicket = buildTicket(
                    3,
                    "Original Requester",
                    "Original Issue",
                    "Original Category",
                    Priority.LOW,
                    TicketStatus.OPEN,
                    LocalDate.of(2026, 1, 1),
                    "Original description text"
            );
            ticketManager.addTicket(originalTicket);

            Ticket updatedTicket = buildTicket(
                    3,
                    "Updated Requester",
                    "Updated Issue",
                    "Updated Category",
                    Priority.CRITICAL,
                    TicketStatus.RESOLVED,
                    LocalDate.of(2026, 1, 1),
                    "Updated description text"
            );
            boolean wasUpdated = ticketManager.updateTicket(updatedTicket);

            Ticket storedTicket = ticketManager.findTicketById(3);
            assertTrue(wasUpdated);
            assertEquals("Updated Requester", storedTicket.getRequesterName());
            assertEquals(Priority.CRITICAL, storedTicket.getPriority());
            assertEquals(TicketStatus.RESOLVED, storedTicket.getStatus());
        }

        @Test
        void updatingNonexistentTicket_returnsFalse() {
            // A fully valid ticket is used so the failure is caused only
            // by the missing ID, not by validation rejecting the ticket.
            Ticket neverAddedTicket = buildTicket(
                    42, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)
            );

            boolean wasUpdated = ticketManager.updateTicket(neverAddedTicket);

            assertFalse(wasUpdated);
        }

        @Test
        void deletingExistingTicket_removesTicketFromCollection() {
            Ticket ticket = buildTicket(
                    5, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)
            );
            ticketManager.addTicket(ticket);

            boolean wasDeleted = ticketManager.deleteTicket(5);

            assertTrue(wasDeleted);
            assertEquals(0, ticketManager.getTicketCount());
            assertNull(ticketManager.findTicketById(5));
        }

        @Test
        void deletingNonexistentTicket_returnsFalse() {
            boolean wasDeleted = ticketManager.deleteTicket(123);

            assertFalse(wasDeleted);
        }
    }

    @Nested
    class SortingAlgorithmsTests {

        @Test
        void sortByTicketId_ordersTicketsAscendingById() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(30, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(10, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(20, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));

            List<Ticket> sortedTickets = SortingAlgorithms.sortByTicketId(tickets);

            assertEquals(10, sortedTickets.get(0).getTicketId());
            assertEquals(20, sortedTickets.get(1).getTicketId());
            assertEquals(30, sortedTickets.get(2).getTicketId());
        }

        @Test
        void sortByPriority_ordersCriticalHighMediumLow() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(1, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(2, Priority.CRITICAL, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(3, Priority.MEDIUM, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(4, Priority.HIGH, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));

            List<Ticket> sortedTickets = SortingAlgorithms.sortByPriority(tickets);

            assertEquals(Priority.CRITICAL, sortedTickets.get(0).getPriority());
            assertEquals(Priority.HIGH, sortedTickets.get(1).getPriority());
            assertEquals(Priority.MEDIUM, sortedTickets.get(2).getPriority());
            assertEquals(Priority.LOW, sortedTickets.get(3).getPriority());
        }

        @Test
        void sortByStatus_ordersOpenThenInProgressThenResolved() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(1, Priority.LOW, TicketStatus.RESOLVED, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(2, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(3, Priority.LOW, TicketStatus.IN_PROGRESS, LocalDate.of(2026, 1, 1)));

            List<Ticket> sortedTickets = SortingAlgorithms.sortByStatus(tickets);

            assertEquals(TicketStatus.OPEN, sortedTickets.get(0).getStatus());
            assertEquals(TicketStatus.IN_PROGRESS, sortedTickets.get(1).getStatus());
            assertEquals(TicketStatus.RESOLVED, sortedTickets.get(2).getStatus());
        }

        @Test
        void sortByNewestDate_placesLatestTicketFirst() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(1, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(2, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 3, 15)));
            tickets.add(buildTicket(3, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 2, 10)));

            List<Ticket> sortedTickets = SortingAlgorithms.sortByNewestDate(tickets);

            assertEquals(2, sortedTickets.get(0).getTicketId());
            assertEquals(3, sortedTickets.get(1).getTicketId());
            assertEquals(1, sortedTickets.get(2).getTicketId());
        }

        @Test
        void sortingByAnyField_doesNotLoseTicketRecords() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(5, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(1, Priority.HIGH, TicketStatus.RESOLVED, LocalDate.of(2026, 2, 1)));
            tickets.add(buildTicket(3, Priority.CRITICAL, TicketStatus.IN_PROGRESS, LocalDate.of(2026, 3, 1)));

            List<Ticket> sortedTickets = SortingAlgorithms.sortByTicketId(tickets);

            assertEquals(tickets.size(), sortedTickets.size());
            assertTrue(containsTicketWithId(sortedTickets, 5));
            assertTrue(containsTicketWithId(sortedTickets, 1));
            assertTrue(containsTicketWithId(sortedTickets, 3));
        }
    }

    @Nested
    class SearchingAlgorithmsTests {

        @Test
        void binarySearchById_findsExistingTicketInSortedList() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(30, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(10, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(20, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            List<Ticket> sortedTickets = SortingAlgorithms.sortByTicketId(tickets);

            Ticket foundTicket = SearchingAlgorithms.binarySearchById(sortedTickets, 20);

            assertNotNull(foundTicket);
            assertEquals(20, foundTicket.getTicketId());
        }

        @Test
        void binarySearchById_returnsNullWhenTicketNotFound() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(10, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            tickets.add(buildTicket(20, Priority.LOW, TicketStatus.OPEN, LocalDate.of(2026, 1, 1)));
            List<Ticket> sortedTickets = SortingAlgorithms.sortByTicketId(tickets);

            Ticket foundTicket = SearchingAlgorithms.binarySearchById(sortedTickets, 999);

            assertNull(foundTicket);
        }

        @Test
        void linearSearchByKeyword_isCaseInsensitive() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(
                    1, "Jane Doe", "Printer OFFLINE", "Hardware",
                    Priority.LOW, TicketStatus.OPEN,
                    LocalDate.of(2026, 1, 1), "The office printer is offline"
            ));

            List<Ticket> matchingTickets =
                    SearchingAlgorithms.linearSearchByKeyword(tickets, "offline");

            assertEquals(1, matchingTickets.size());
            assertEquals(1, matchingTickets.get(0).getTicketId());
        }

        @Test
        void linearSearchByKeyword_returnsEmptyListWhenNoMatch() {
            List<Ticket> tickets = new ArrayList<>();
            tickets.add(buildTicket(
                    1, "Jane Doe", "Printer offline", "Hardware",
                    Priority.LOW, TicketStatus.OPEN,
                    LocalDate.of(2026, 1, 1), "The office printer is offline"
            ));

            List<Ticket> matchingTickets =
                    SearchingAlgorithms.linearSearchByKeyword(tickets, "database");

            assertTrue(matchingTickets.isEmpty());
        }
    }

    @Nested
    class FileManagerTests {

        @TempDir
        Path tempDirectory;

        @Test
        void savingAndLoadingTickets_preservesEveryField() throws IOException {
            Path filePath = tempDirectory.resolve("preserved-tickets.csv");
            Ticket originalTicket = buildTicket(
                    1,
                    "Jane Doe",
                    "Cannot log in",
                    "Accounts",
                    Priority.HIGH,
                    TicketStatus.IN_PROGRESS,
                    LocalDate.of(2026, 4, 20),
                    "User cannot log into the payroll system"
            );
            List<Ticket> ticketsToSave = new ArrayList<>();
            ticketsToSave.add(originalTicket);

            FileManager.saveTickets(ticketsToSave, filePath);
            List<Ticket> loadedTickets = FileManager.loadTickets(filePath);

            assertEquals(1, loadedTickets.size());
            Ticket loadedTicket = loadedTickets.get(0);
            assertEquals(originalTicket.getTicketId(), loadedTicket.getTicketId());
            assertEquals(originalTicket.getRequesterName(), loadedTicket.getRequesterName());
            assertEquals(originalTicket.getIssueTitle(), loadedTicket.getIssueTitle());
            assertEquals(originalTicket.getCategory(), loadedTicket.getCategory());
            assertEquals(originalTicket.getPriority(), loadedTicket.getPriority());
            assertEquals(originalTicket.getStatus(), loadedTicket.getStatus());
            assertEquals(originalTicket.getCreatedDate(), loadedTicket.getCreatedDate());
            assertEquals(originalTicket.getDescription(), loadedTicket.getDescription());
        }

        @Test
        void savingAndLoadingTickets_handlesCommasAndQuotationMarksInFields() throws IOException {
            Path filePath = tempDirectory.resolve("special-characters-tickets.csv");
            Ticket originalTicket = buildTicket(
                    2,
                    "Doe, John",
                    "Cannot access \"admin\" panel",
                    "Access, Security",
                    Priority.CRITICAL,
                    TicketStatus.OPEN,
                    LocalDate.of(2026, 5, 1),
                    "User reports, quote: \"it just says access denied\""
            );
            List<Ticket> ticketsToSave = new ArrayList<>();
            ticketsToSave.add(originalTicket);

            FileManager.saveTickets(ticketsToSave, filePath);
            List<Ticket> loadedTickets = FileManager.loadTickets(filePath);

            Ticket loadedTicket = loadedTickets.get(0);
            assertEquals("Doe, John", loadedTicket.getRequesterName());
            assertEquals("Cannot access \"admin\" panel", loadedTicket.getIssueTitle());
            assertEquals("Access, Security", loadedTicket.getCategory());
            assertEquals(
                    "User reports, quote: \"it just says access denied\"",
                    loadedTicket.getDescription()
            );
        }

        @Test
        void loadingMissingFile_throwsIOExceptionInsteadOfReturningEmptyList() {
            Path missingFilePath = tempDirectory.resolve("does-not-exist.csv");

            assertThrows(
                    IOException.class,
                    () -> FileManager.loadTickets(missingFilePath)
            );
        }
    }

    @Nested
    class ValidationTests {

        @Test
        void validateTicketId_rejectsZero() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> InputValidator.validateTicketId(0)
            );
        }

        @Test
        void validateTicketId_rejectsNegativeValue() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> InputValidator.validateTicketId(-5)
            );
        }

        @Test
        void validateRequiredText_rejectsNullValue() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> InputValidator.validateRequiredText(null, "Requester name")
            );
        }

        @Test
        void validateRequiredText_rejectsBlankValue() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> InputValidator.validateRequiredText("   ", "Requester name")
            );
        }

        @Test
        void validateDescription_rejectsDescriptionShorterThanFiveCharacters() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> InputValidator.validateDescription("Hi")
            );
        }
    }
}
