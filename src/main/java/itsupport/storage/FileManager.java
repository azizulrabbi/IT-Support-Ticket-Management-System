package itsupport.storage;

import itsupport.model.Priority;
import itsupport.model.Ticket;
import itsupport.model.TicketStatus;
import itsupport.util.InputValidator;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Saves and loads support tickets using a CSV file.
 */
public final class FileManager {

    public static final String DEFAULT_FILE_NAME = "tickets.csv";

    private static final String CSV_HEADER =
            "ticketId,requesterName,issueTitle,category,"
                    + "priority,status,createdDate,description";

    private FileManager() {
        // Prevents this utility class from being instantiated.
    }

    /**
     * Saves tickets to the default tickets.csv file.
     */
    public static void saveTickets(List<Ticket> tickets)
            throws IOException {

        saveTickets(
                tickets,
                Path.of(DEFAULT_FILE_NAME)
        );
    }

    /**
     * Saves tickets to a selected CSV file.
     */
    public static void saveTickets(
            List<Ticket> tickets,
            Path filePath) throws IOException {

        if (tickets == null) {
            throw new IllegalArgumentException(
                    "Ticket list cannot be null."
            );
        }

        if (filePath == null) {
            throw new IllegalArgumentException(
                    "File path cannot be null."
            );
        }

        try (BufferedWriter writer =
                     Files.newBufferedWriter(
                             filePath,
                             StandardCharsets.UTF_8)) {

            writer.write(CSV_HEADER);
            writer.newLine();

            for (Ticket ticket : tickets) {
                InputValidator.validateTicket(ticket);
                writer.write(convertTicketToCsv(ticket));
                writer.newLine();
            }
        }
    }

    /**
     * Loads tickets from the default tickets.csv file.
     */
    public static List<Ticket> loadTickets()
            throws IOException {

        return loadTickets(Path.of(DEFAULT_FILE_NAME));
    }

    /**
     * Loads tickets from a selected CSV file.
     *
     * Throws IOException if the file does not exist or is empty,
     * rather than returning an empty list, so callers never mistake
     * a missing or invalid file for a system with no tickets.
     */
    public static List<Ticket> loadTickets(
            Path filePath) throws IOException {

        if (filePath == null) {
            throw new IllegalArgumentException(
                    "File path cannot be null."
            );
        }

        ArrayList<Ticket> tickets = new ArrayList<>();

        if (Files.notExists(filePath)) {
            throw new IOException(
                    "No saved ticket file was found: " + filePath.getFileName()
            );
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(
                             filePath,
                             StandardCharsets.UTF_8)) {

            String header = reader.readLine();

            if (header == null) {
                throw new IOException(
                        "The saved ticket file is empty or invalid: "
                                + filePath.getFileName()
                );
            }

            if (!CSV_HEADER.equals(header.trim())) {
                throw new IOException(
                        "The CSV file has an invalid header."
                );
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                try {
                    Ticket ticket = convertCsvToTicket(line);
                    InputValidator.validateTicket(ticket);
                    tickets.add(ticket);
                } catch (RuntimeException exception) {
                    throw new IOException(
                            "Invalid ticket data at CSV line "
                                    + lineNumber + ".",
                            exception
                    );
                }
            }
        }

        return tickets;
    }

    /**
     * Converts a ticket into one CSV record.
     */
    private static String convertTicketToCsv(
            Ticket ticket) {

        return ticket.getTicketId()
                + "," + escapeCsv(ticket.getRequesterName())
                + "," + escapeCsv(ticket.getIssueTitle())
                + "," + escapeCsv(ticket.getCategory())
                + "," + ticket.getPriority().name()
                + "," + ticket.getStatus().name()
                + "," + ticket.getCreatedDate()
                + "," + escapeCsv(ticket.getDescription());
    }

    /**
     * Converts one CSV record into a Ticket object.
     */
    private static Ticket convertCsvToTicket(
            String line) {

        List<String> values = parseCsvLine(line);

        if (values.size() != 8) {
            throw new IllegalArgumentException(
                    "A ticket record must contain 8 values."
            );
        }

        int ticketId =
                Integer.parseInt(values.get(0).trim());

        Priority priority = Priority.valueOf(
                values.get(4)
                        .trim()
                        .toUpperCase(Locale.ROOT)
        );

        TicketStatus status = TicketStatus.valueOf(
                values.get(5)
                        .trim()
                        .toUpperCase(Locale.ROOT)
        );

        LocalDate createdDate =
                LocalDate.parse(values.get(6).trim());

        return new Ticket(
                ticketId,
                values.get(1),
                values.get(2),
                values.get(3),
                priority,
                status,
                createdDate,
                values.get(7)
        );
    }

    /**
     * Escapes text so commas and quotation marks can be
     * stored safely inside a CSV record.
     */
    private static String escapeCsv(String value) {
        String safeValue = value
                .replace("\r", " ")
                .replace("\n", " ")
                .replace("\"", "\"\"");

        return "\"" + safeValue + "\"";
    }

    /**
     * Parses one CSV row while respecting quoted values.
     */
    private static List<String> parseCsvLine(
            String line) {

        ArrayList<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char currentCharacter = line.charAt(i);

            if (currentCharacter == '"') {
                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    currentValue.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (currentCharacter == ','
                    && !insideQuotes) {

                values.add(currentValue.toString());
                currentValue.setLength(0);
            } else {
                currentValue.append(currentCharacter);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException(
                    "CSV record contains an unclosed quotation mark."
            );
        }

        values.add(currentValue.toString());
        return values;
    }
}