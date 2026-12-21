/*
 * Justin Bradley
 * CSD 420 Module 11.3 Review (redo of Module 10.2 Programming Assignment)
 * December 20, 2026
 *
 * A simple window for viewing and updating fan records in the "fans" table
 * of the MySQL database "databasedb" (user "student1", password "pass").
 *   - Display: enter an ID and click Display to load that fan's record.
 *   - Update:  edit the name or team fields and click Update to save the changes.
 * The program does not create or delete the table. It must already exist:
 *   fans(ID int PRIMARY KEY, firstname varchar(25), lastname varchar(25), favoriteteam varchar(25))
 *
 * Changes from the original 10.2 submission: added comments inside every method
 * that describe what each step of the code does, per instructor feedback.
 */

import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class BradleyStoreData {

    // Database connection details (location of the database, user name, and password)
    private static final String URL = "jdbc:mysql://localhost:3306/databasedb";
    private static final String USER = "student1";
    private static final String PASSWORD = "pass";

    // Text boxes the user types into and reads from
    private final JTextField idField = new JTextField();
    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JTextField teamField = new JTextField();

    // Message line at the bottom of the window that reports results and errors
    private final JLabel statusLabel = new JLabel("Enter an ID and click Display.");

    /** Builds and shows the window with the Display and Update buttons. */
    public void storeData() {
        // Create the main window and a panel that lays out its parts in a grid
        // (6 rows, 2 columns, with 5 pixels of space between each part)
        JFrame frame = new JFrame("Fan Records");
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));

        // Add a label and a text box for each field in the fans table
        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("First Name:"));
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name:"));
        panel.add(lastNameField);
        panel.add(new JLabel("Favorite Team:"));
        panel.add(teamField);

        // Create the two buttons and place them side by side
        JButton displayButton = new JButton("Display");
        JButton updateButton = new JButton("Update");
        panel.add(displayButton);
        panel.add(updateButton);

        // Add the status message on the last row
        panel.add(statusLabel);

        // Tell each button which method to run when it is clicked
        displayButton.addActionListener(e -> displayRecord());
        updateButton.addActionListener(e -> updateRecord());

        // Put the panel in the window, set its size, close the program when
        // the window is closed, and show the window on screen
        frame.add(panel);
        frame.setSize(400, 250);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    /** Loads the record for the ID entered and shows it in the fields. */
    private void displayRecord() {
        // SQL query that finds one fan by ID; the ? is filled in below
        String sql = "SELECT firstname, lastname, favoriteteam FROM fans WHERE ID = ?";

        // Open a connection and prepare the query; try-with-resources closes both automatically
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Read the ID the user typed, convert it to a number, and put it in place of the ?
            stmt.setInt(1, Integer.parseInt(idField.getText().trim()));

            // Run the query and get the matching row back in a ResultSet
            try (ResultSet rs = stmt.executeQuery()) {
                // next() moves to the first row; it returns false if no fan has that ID
                if (rs.next()) {
                    // Copy each column from the row into its text box
                    firstNameField.setText(rs.getString("firstname"));
                    lastNameField.setText(rs.getString("lastname"));
                    teamField.setText(rs.getString("favoriteteam"));
                    statusLabel.setText("Record loaded.");
                } else {
                    // No match: empty the boxes and let the user know
                    clearFields();
                    statusLabel.setText("No record with that ID.");
                }
            }
        } catch (NumberFormatException ex) {
            // The ID box was empty or contained something other than a whole number
            statusLabel.setText("ID must be a whole number.");
        } catch (SQLException ex) {
            // The connection or query failed (for example, the database is not running)
            statusLabel.setText("Database error: " + ex.getMessage());
        }
    }

    /** Saves the changes in the fields back to the record with the ID entered. */
    private void updateRecord() {
        // SQL statement that changes all three fields for one fan; each ? is filled in below
        String sql = "UPDATE fans SET firstname = ?, lastname = ?, favoriteteam = ? WHERE ID = ?";

        // Open a connection and prepare the update; try-with-resources closes both automatically
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Fill in the new values from the text boxes, in the same order as the ? marks
            stmt.setString(1, firstNameField.getText().trim());
            stmt.setString(2, lastNameField.getText().trim());
            stmt.setString(3, teamField.getText().trim());
            stmt.setInt(4, Integer.parseInt(idField.getText().trim()));

            // Run the update; it returns how many rows were changed (1 if the ID exists, 0 if not)
            int rows = stmt.executeUpdate();

            // Report the result to the user
            statusLabel.setText(rows > 0 ? "Record updated." : "No record with that ID.");

        } catch (NumberFormatException ex) {
            // The ID box was empty or contained something other than a whole number
            statusLabel.setText("ID must be a whole number.");
        } catch (SQLException ex) {
            // The connection or update failed (for example, the database is not running)
            statusLabel.setText("Database error: " + ex.getMessage());
        }
    }

    /** Clears the name and team fields. */
    private void clearFields() {
        // Empty each text box except the ID, so the user can see which ID was searched
        firstNameField.setText("");
        lastNameField.setText("");
        teamField.setText("");
    }

    public static void main(String[] args) {
        // Call storeData to build and show the window. invokeLater runs it on
        // Swing's event thread, which is where all window code is supposed to run.
        SwingUtilities.invokeLater(() -> new BradleyStoreData().storeData());
    }
}
