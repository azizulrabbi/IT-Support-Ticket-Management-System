package itsupport.model;

import java.time.LocalDate;

/**
 * Represents one IT support request in the system.
 */
public class Ticket {

    private int ticketId;
    private String requesterName;
    private String issueTitle;
    private String category;
    private Priority priority;
    private TicketStatus status;
    private LocalDate createdDate;
    private String description;

    /**
     * Creates a new support ticket.
     */
    public Ticket(
            int ticketId,
            String requesterName,
            String issueTitle,
            String category,
            Priority priority,
            TicketStatus status,
            LocalDate createdDate,
            String description) {

        this.ticketId = ticketId;
        this.requesterName = requesterName;
        this.issueTitle = issueTitle;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.createdDate = createdDate;
        this.description = description;
    }

    public int getTicketId() {
        return ticketId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getIssueTitle() {
        return issueTitle;
    }

    public void setIssueTitle(String issueTitle) {
        this.issueTitle = issueTitle;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns a readable ticket description for the text-based interface.
     */
    @Override
    public String toString() {
        return String.format(
                "ID: %d | Requester: %s | Issue: %s | Category: %s | "
                        + "Priority: %s | Status: %s | Date: %s | Description: %s",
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
}