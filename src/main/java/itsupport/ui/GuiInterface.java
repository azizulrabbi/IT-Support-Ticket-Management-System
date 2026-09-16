package itsupport.ui;

import itsupport.model.Priority;
import itsupport.model.Ticket;
import itsupport.model.TicketStatus;
import itsupport.service.SearchingAlgorithms;
import itsupport.service.SortingAlgorithms;
import itsupport.service.TicketManager;
import itsupport.storage.FileManager;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides the Swing graphical interface for the ticket system.
 */
public class GuiInterface extends JFrame {

    private static final String[] COLUMN_NAMES = {
            "ID", "Requester", "Issue", "Category",
            "Priority", "Status", "Created Date", "Description"
    };

    private static final Color PRIMARY_BLUE = new Color(25, 55, 109);
    private static final Color LIGHT_BLUE = new Color(224, 236, 249);
    private static final Color PANEL_WHITE = Color.WHITE;

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    private final TicketManager ticketManager;

    private JTable ticketTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchTypeComboBox;
    private JComboBox<String> sortComboBox;
    private JLabel statusBarLabel;

    /**
     * Creates the graphical interface backed by the supplied ticket manager.
     */
    public GuiInterface(TicketManager ticketManager) {
        super("IT Support Ticket Management System");
        this.ticketManager = ticketManager;
        initialiseWindow();
    }

    /**
     * Builds and arranges every panel that makes up the main window.
     */
    private void initialiseWindow() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                confirmExit();
            }
        });

        setLayout(new BorderLayout());
        getContentPane().setBackground(PANEL_WHITE);

        add(createHeaderPanel(), BorderLayout.NORTH);

        JPanel centrePanel = new JPanel(new BorderLayout());
        centrePanel.setBackground(PANEL_WHITE);

        JPanel controlsPanel = new JPanel(new BorderLayout());
        controlsPanel.setBackground(PANEL_WHITE);
        controlsPanel.add(createSearchPanel(), BorderLayout.WEST);
        controlsPanel.add(createSortPanel(), BorderLayout.EAST);

        centrePanel.add(controlsPanel, BorderLayout.NORTH);
        centrePanel.add(createTablePanel(), BorderLayout.CENTER);
        centrePanel.add(createActionPanel(), BorderLayout.SOUTH);

        add(centrePanel, BorderLayout.CENTER);
        add(createStatusBarPanel(), BorderLayout.SOUTH);

        setSize(1250, 700);
        setMinimumSize(new Dimension(1000, 600));

        refreshAllTickets();
    }

    /**
     * Creates the header panel showing the application title and subtitle.
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_BLUE);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("IT Support Ticket Management System");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PANEL_WHITE);

        JLabel subtitleLabel = new JLabel("Manage and track internal support requests");
        subtitleLabel.setFont(SUBTITLE_FONT);
        subtitleLabel.setForeground(LIGHT_BLUE);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        panel.add(textPanel, BorderLayout.WEST);
        return panel;
    }

    /**
     * Creates the search section with a text field, search type, and buttons.
     */
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panel.setBackground(PANEL_WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Search"));

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(LABEL_FONT);

        searchField = new JTextField(15);
        searchField.setFont(LABEL_FONT);

        searchTypeComboBox = new JComboBox<>(new String[]{"Ticket ID", "Keyword"});
        searchTypeComboBox.setFont(LABEL_FONT);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchButton.addActionListener(event -> searchTickets());
        showAllButton.addActionListener(event -> refreshAllTickets());

        panel.add(searchLabel);
        panel.add(searchField);
        panel.add(searchTypeComboBox);
        panel.add(searchButton);
        panel.add(showAllButton);

        return panel;
    }

    /**
     * Creates the sorting section with a sort type selector and button.
     */
    private JPanel createSortPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panel.setBackground(PANEL_WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Sort"));

        JLabel sortLabel = new JLabel("Sort by:");
        sortLabel.setFont(LABEL_FONT);

        sortComboBox = new JComboBox<>(
                new String[]{"Ticket ID", "Priority", "Status", "Newest Date"}
        );
        sortComboBox.setFont(LABEL_FONT);

        JButton sortButton = new JButton("Sort");
        sortButton.addActionListener(event -> sortTickets());

        panel.add(sortLabel);
        panel.add(sortComboBox);
        panel.add(sortButton);

        return panel;
    }

    /**
     * Creates the table panel that lists every ticket.
     */
    private JPanel createTablePanel() {
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ticketTable = new JTable(tableModel);
        ticketTable.setFont(TABLE_FONT);
        ticketTable.setRowHeight(28);
        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ticketTable.setFillsViewportHeight(true);
        ticketTable.setAutoCreateRowSorter(false);

        configureTableHeader(ticketTable);
        configureColumnWidths(ticketTable);

        JScrollPane scrollPane = new JScrollPane(ticketTable);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_WHITE);
        panel.setBorder(new EmptyBorder(5, 10, 5, 10));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Configures the table header so its column names stay clearly
     * visible no matter which look and feel is active.
     *
     * Some look and feels (notably the Windows look and feel) ignore
     * a JTableHeader's own font/foreground/background when painting
     * column names, so a dedicated header cell renderer is installed
     * to guarantee the text is always drawn with these settings.
     */
    private void configureTableHeader(JTable table) {
        JTableHeader tableHeader = table.getTableHeader();

        Font headerFont = new Font("SansSerif", Font.BOLD, 13);
        Color headerForeground = new Color(20, 30, 60);
        Color headerBackground = new Color(214, 231, 248);

        tableHeader.setFont(headerFont);
        tableHeader.setForeground(headerForeground);
        tableHeader.setBackground(headerBackground);
        tableHeader.setPreferredSize(
                new Dimension(tableHeader.getPreferredSize().width, 32)
        );
        tableHeader.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setOpaque(true);
        headerRenderer.setFont(headerFont);
        headerRenderer.setForeground(headerForeground);
        headerRenderer.setBackground(headerBackground);
        headerRenderer.setBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 225))
        );

        tableHeader.setDefaultRenderer(headerRenderer);
    }

    /**
     * Assigns sensible preferred widths to every ticket table column.
     */
    private void configureColumnWidths(JTable table) {
        int[] preferredWidths = {60, 140, 170, 100, 80, 100, 100, 300};

        for (int columnIndex = 0; columnIndex < preferredWidths.length; columnIndex++) {
            table.getColumnModel()
                    .getColumn(columnIndex)
                    .setPreferredWidth(preferredWidths[columnIndex]);
        }
    }

    /**
     * Creates the row of primary action buttons.
     */
    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(LIGHT_BLUE);
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JButton addButton = new JButton("Add Ticket");
        JButton updateButton = new JButton("Update Ticket");
        JButton deleteButton = new JButton("Delete Ticket");
        JButton saveButton = new JButton("Save Tickets");
        JButton loadButton = new JButton("Load Tickets");
        JButton exitButton = new JButton("Exit");

        addButton.addActionListener(event -> showTicketForm(null));
        updateButton.addActionListener(event -> showUpdateTicketForm());
        deleteButton.addActionListener(event -> deleteSelectedTicket());
        saveButton.addActionListener(event -> saveTickets());
        loadButton.addActionListener(event -> loadTickets());
        exitButton.addActionListener(event -> confirmExit());

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(saveButton);
        panel.add(loadButton);
        panel.add(exitButton);

        return panel;
    }

    /**
     * Creates the status bar shown at the bottom of the window.
     */
    private JPanel createStatusBarPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_BLUE);
        panel.setBorder(new EmptyBorder(6, 15, 6, 15));

        statusBarLabel = new JLabel("Total tickets: 0");
        statusBarLabel.setFont(LABEL_FONT);
        statusBarLabel.setForeground(PANEL_WHITE);

        panel.add(statusBarLabel, BorderLayout.WEST);
        return panel;
    }

    /**
     * Reloads the table with every ticket currently stored.
     */
    private void refreshAllTickets() {
        refreshTable(ticketManager.getAllTickets());
    }

    /**
     * Replaces the table contents with the supplied ticket list.
     */
    private void refreshTable(List<Ticket> tickets) {
        tableModel.setRowCount(0);

        for (Ticket ticket : tickets) {
            tableModel.addRow(new Object[]{
                    ticket.getTicketId(),
                    ticket.getRequesterName(),
                    ticket.getIssueTitle(),
                    ticket.getCategory(),
                    ticket.getPriority(),
                    ticket.getStatus(),
                    ticket.getCreatedDate(),
                    ticket.getDescription()
            });
        }

        updateStatusBar();
    }

    /**
     * Updates the status bar with the current total ticket count.
     */
    private void updateStatusBar() {
        statusBarLabel.setText("Total tickets: " + ticketManager.getTicketCount());
    }

    /**
     * Opens the pre-filled update form for the currently selected ticket.
     */
    private void showUpdateTicketForm() {
        int selectedRow = ticketTable.getSelectedRow();

        if (selectedRow == -1) {
            showErrorDialog("Please select a ticket row to update.");
            return;
        }

        int ticketId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Ticket existingTicket = ticketManager.findTicketById(ticketId);

        if (existingTicket == null) {
            showErrorDialog("The selected ticket could not be found.");
            return;
        }

        showTicketForm(existingTicket);
    }

    /**
     * Displays the add/update ticket form.
     *
     * A null existingTicket opens the form in add mode; a non-null
     * existingTicket pre-fills the form and disables the ID field.
     */
    private void showTicketForm(Ticket existingTicket) {
        boolean isUpdateMode = existingTicket != null;

        JTextField ticketIdField = new JTextField(10);
        JTextField requesterField = new JTextField(20);
        JTextField issueTitleField = new JTextField(20);
        JTextField categoryField = new JTextField(20);
        JComboBox<Priority> priorityComboBox = new JComboBox<>(Priority.values());
        JComboBox<TicketStatus> statusComboBox = new JComboBox<>(TicketStatus.values());
        JTextArea descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        if (existingTicket != null) {
            ticketIdField.setText(String.valueOf(existingTicket.getTicketId()));
            ticketIdField.setEditable(false);
            requesterField.setText(existingTicket.getRequesterName());
            issueTitleField.setText(existingTicket.getIssueTitle());
            categoryField.setText(existingTicket.getCategory());
            priorityComboBox.setSelectedItem(existingTicket.getPriority());
            statusComboBox.setSelectedItem(existingTicket.getStatus());
            descriptionArea.setText(existingTicket.getDescription());
        }

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Ticket ID:"));
        formPanel.add(ticketIdField);
        formPanel.add(new JLabel("Requester:"));
        formPanel.add(requesterField);
        formPanel.add(new JLabel("Issue Title:"));
        formPanel.add(issueTitleField);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryField);
        formPanel.add(new JLabel("Priority:"));
        formPanel.add(priorityComboBox);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusComboBox);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(new JScrollPane(descriptionArea));

        String dialogTitle = isUpdateMode ? "Update Ticket" : "Add Ticket";

        int result = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                dialogTitle,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int ticketId = Integer.parseInt(ticketIdField.getText().trim());
            Priority priority = (Priority) priorityComboBox.getSelectedItem();
            TicketStatus status = (TicketStatus) statusComboBox.getSelectedItem();

            LocalDate createdDate = (existingTicket != null)
                    ? existingTicket.getCreatedDate()
                    : LocalDate.now();

            Ticket ticket = new Ticket(
                    ticketId,
                    requesterField.getText().trim(),
                    issueTitleField.getText().trim(),
                    categoryField.getText().trim(),
                    priority,
                    status,
                    createdDate,
                    descriptionArea.getText().trim()
            );

            if (isUpdateMode) {
                ticketManager.updateTicket(ticket);
                JOptionPane.showMessageDialog(
                        this,
                        "Ticket updated successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                ticketManager.addTicket(ticket);
                JOptionPane.showMessageDialog(
                        this,
                        "Ticket added successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            refreshAllTickets();

        } catch (NumberFormatException exception) {
            showErrorDialog("Ticket ID must be a whole number.");
        } catch (IllegalArgumentException exception) {
            showErrorDialog(exception.getMessage());
        }
    }

    /**
     * Deletes the currently selected ticket after confirmation.
     */
    private void deleteSelectedTicket() {
        int selectedRow = ticketTable.getSelectedRow();

        if (selectedRow == -1) {
            showErrorDialog("Please select a ticket row to delete.");
            return;
        }

        int ticketId = (Integer) tableModel.getValueAt(selectedRow, 0);

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete ticket " + ticketId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        boolean wasDeleted = ticketManager.deleteTicket(ticketId);

        if (wasDeleted) {
            refreshAllTickets();
            JOptionPane.showMessageDialog(
                    this,
                    "Ticket deleted successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            showErrorDialog("The ticket could not be deleted.");
        }
    }

    /**
     * Runs a search based on the selected search type.
     */
    private void searchTickets() {
        String searchValue = searchField.getText().trim();
        String searchType = (String) searchTypeComboBox.getSelectedItem();

        try {
            if ("Ticket ID".equals(searchType)) {
                searchByTicketId(searchValue);
            } else {
                searchByKeyword(searchValue);
            }
        } catch (IllegalArgumentException exception) {
            showErrorDialog(exception.getMessage());
        }
    }

    /**
     * Sorts a copy of the tickets by ID, then uses binary search to
     * locate the requested ticket.
     */
    private void searchByTicketId(String searchValue) {
        int ticketId;

        try {
            ticketId = Integer.parseInt(searchValue);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Ticket ID must be a whole number.");
        }

        List<Ticket> sortedTickets =
                SortingAlgorithms.sortByTicketId(ticketManager.getAllTickets());

        Ticket foundTicket =
                SearchingAlgorithms.binarySearchById(sortedTickets, ticketId);

        if (foundTicket == null) {
            refreshTable(new ArrayList<>());
            showErrorDialog("No ticket was found with ID " + ticketId + ".");
        } else {
            List<Ticket> results = new ArrayList<>();
            results.add(foundTicket);
            refreshTable(results);
        }
    }

    /**
     * Searches every ticket field for a keyword using linear search.
     */
    private void searchByKeyword(String keyword) {
        List<Ticket> matchingTickets = SearchingAlgorithms.linearSearchByKeyword(
                ticketManager.getAllTickets(),
                keyword
        );

        refreshTable(matchingTickets);

        if (matchingTickets.isEmpty()) {
            showErrorDialog("No tickets matched the keyword \"" + keyword + "\".");
        }
    }

    /**
     * Sorts every ticket using the option chosen in the sort combo box.
     */
    private void sortTickets() {
        String sortType = (String) sortComboBox.getSelectedItem();
        List<Ticket> ticketsCopy = ticketManager.getAllTickets();
        List<Ticket> sortedTickets;

        switch (sortType) {
            case "Ticket ID":
                sortedTickets = SortingAlgorithms.sortByTicketId(ticketsCopy);
                break;
            case "Priority":
                sortedTickets = SortingAlgorithms.sortByPriority(ticketsCopy);
                break;
            case "Status":
                sortedTickets = SortingAlgorithms.sortByStatus(ticketsCopy);
                break;
            case "Newest Date":
                sortedTickets = SortingAlgorithms.sortByNewestDate(ticketsCopy);
                break;
            default:
                showErrorDialog("Invalid sorting choice.");
                return;
        }

        refreshTable(sortedTickets);
    }

    /**
     * Saves every ticket to the default tickets.csv file.
     */
    private void saveTickets() {
        try {
            FileManager.saveTickets(ticketManager.getAllTickets());
            JOptionPane.showMessageDialog(
                    this,
                    "Tickets saved successfully to " + FileManager.DEFAULT_FILE_NAME + ".",
                    "Save Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException exception) {
            showErrorDialog("Unable to save tickets: " + exception.getMessage());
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
    private void loadTickets() {
        if (!ticketManager.isEmpty()) {
            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Loading tickets will replace the current ticket list. "
                            + "Unsaved changes may be lost. Continue?",
                    "Confirm Load",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            List<Ticket> loadedTickets = FileManager.loadTickets();
            ticketManager.replaceTickets(loadedTickets);
            refreshAllTickets();
            JOptionPane.showMessageDialog(
                    this,
                    "Loaded " + loadedTickets.size() + " ticket(s) successfully.",
                    "Load Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException exception) {
            showErrorDialog("Unable to load tickets: " + exception.getMessage());
        } catch (IllegalArgumentException exception) {
            showErrorDialog("The loaded ticket data is invalid: " + exception.getMessage());
        }
    }

    /**
     * Asks the user whether to save before exiting, then exits only
     * once the user has confirmed one of the exit options.
     */
    private void confirmExit() {
        Object[] options = {"Save and Exit", "Exit Without Saving", "Cancel"};

        int choice = JOptionPane.showOptionDialog(
                this,
                "Do you want to save your tickets before exiting?",
                "Confirm Exit",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                FileManager.saveTickets(ticketManager.getAllTickets());
                System.exit(0);
            } catch (IOException exception) {
                showErrorDialog("Unable to save tickets: " + exception.getMessage());
            }
        } else if (choice == JOptionPane.NO_OPTION) {
            System.exit(0);
        }
    }

    /**
     * Displays an error message dialog.
     */
    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Centres the window on screen and makes it visible.
     *
     * Dispatched through the Event Dispatch Thread so callers on any
     * thread can safely show the interface.
     */
    public void showInterface() {
        SwingUtilities.invokeLater(() -> {
            setLocationRelativeTo(null);
            setVisible(true);
        });
    }
}
