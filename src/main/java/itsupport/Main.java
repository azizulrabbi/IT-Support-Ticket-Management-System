package itsupport;

import java.lang.reflect.InvocationTargetException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import itsupport.service.TicketManager;
import itsupport.ui.GuiInterface;
import itsupport.ui.TextInterface;

/**
 * Entry point for the IT Support Ticket Management System.
 *
 * Lets the user choose between the graphical interface and the
 * text-based interface, then starts only the interface chosen.
 */
public class Main {

    public static void main(String[] args) {
        applySystemLookAndFeel();

        // Holds the dialog result; an array is used because the
        // Runnable passed to invokeAndWait cannot return a value.
        int[] selectedOption = {JOptionPane.CLOSED_OPTION};

        try {
            SwingUtilities.invokeAndWait(
                    () -> selectedOption[0] = showInterfaceSelectionDialog()
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Startup was interrupted before a choice could be made.");
            return;
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            String causeMessage = (cause != null) ? cause.getMessage() : exception.getMessage();
            System.out.println("An error occurred while showing the interface selection dialog: "
                    + causeMessage);
            return;
        }

        launchSelectedInterface(selectedOption[0]);
    }

    /**
     * Applies the operating system's look and feel. If it cannot be
     * applied, the application continues with the default look and feel.
     */
    private static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception exception) {
            // Continue using the default look and feel.
        }
    }

    /**
     * Displays the interface-selection dialog and returns the chosen
     * option index, or JOptionPane.CLOSED_OPTION if it was dismissed.
     */
    private static int showInterfaceSelectionDialog() {
        String[] options = {
                "Graphical Interface",
                "Text-Based Interface",
                "Exit"
        };

        return JOptionPane.showOptionDialog(
                null,
                "Choose your preferred interface:",
                "IT Support Ticket Management System",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
    }

    /**
     * Starts the interface matching the user's choice. Any other
     * result, including a closed dialog, exits gracefully without
     * opening either interface.
     */
    private static void launchSelectedInterface(int selectedOption) {
        TicketManager ticketManager = new TicketManager();

        if (selectedOption == 0) {
            GuiInterface guiInterface = new GuiInterface(ticketManager);
            guiInterface.showInterface();
        } else if (selectedOption == 1) {
            TextInterface textInterface = new TextInterface(ticketManager);
            textInterface.start();
        }
    }
}
