/*
 * Justin Bradley
 * CSD 420 Module 10.2 Programming Assignment
 * December 13, 2026
 *
 * A simple window for viewing and updating fan records in the "fans" table
 * of the MySQL database "databasedb" (user "student1", password "pass").
 *   - Display: enter an ID and click Display to load that fan's record.
 *   - Update:  edit the name or team fields and click Update to save the changes.
 * The program does not create or delete the table. It must already exist:
 *   fans(ID int PRIMARY KEY, firstname varchar(25), lastname varchar(25), favoriteteam varchar(25))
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

    // Database connection details
    private static final String URL = "jdbc:mysql://localhost:3306/databasedb";
    private static final String USER = "student1";
    private static final String PASSWORD = "pass";

    // Input fields shown in the window
    private final JTextField idField = new JTextField();
    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JTextField teamField = new JTextField();
    private final JLabel statusLabel = new JLabel("Enter an ID and click Display.");

    /** Builds and shows the window with the Display and Update buttons. */
    public void storeData() {
        JFrame frame = new JFrame("Fan Records");
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));

        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("First Name:"));
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name:"));
        panel.add(lastNameField);
        panel.add(new JLabel("Favorite Team:"));
        panel.add(teamField);

        JButton displayButton = new JButton("Display");
        JButton updateButton = new JButton("Update");
        panel.add(displayButton);
        panel.add(updateButton);

        panel.add(statusLabel);

        // Button actions
        displayButton.addActionListener(e -> displayRecord());
        updateButton.addActionListener(e -> updateRecord());

        frame.add(panel);
        frame.setSize(400, 250);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    /** Loads the record for the ID entered and shows it in the fields. */
    private void displayRecord() {
        String sql = "SELECT firstname, lastname, favoriteteam FROM fans WHERE ID = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Integer.parseInt(idField.getText().trim()));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    firstNameField.setText(rs.getString("firstname"));
                    lastNameField.setText(rs.getString("lastname"));
                    teamField.setText(rs.getString("favoriteteam"));
                    statusLabel.setText("Record loaded.");
                } else {
                    clearFields();
                    statusLabel.setText("No record with that ID.");
                }
            }
        } catch (NumberFormatException ex) {
            statusLabel.setText("ID must be a whole number.");
        } catch (SQLException ex) {
            statusLabel.setText("Database error: " + ex.getMessage());
        }
    }

    /** Saves the changes in the fields back to the record with the ID entered. */
    private void updateRecord() {
        String sql = "UPDATE fans SET firstname = ?, lastname = ?, favoriteteam = ? WHERE ID = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstNameField.getText().trim());
            stmt.setString(2, lastNameField.getText().trim());
            stmt.setString(3, teamField.getText().trim());
            stmt.setInt(4, Integer.parseInt(idField.getText().trim()));

            int rows = stmt.executeUpdate();
            statusLabel.setText(rows > 0 ? "Record updated." : "No record with that ID.");

        } catch (NumberFormatException ex) {
            statusLabel.setText("ID must be a whole number.");
        } catch (SQLException ex) {
            statusLabel.setText("Database error: " + ex.getMessage());
        }
    }

    /** Clears the name and team fields. */
    private void clearFields() {
        firstNameField.setText("");
        lastNameField.setText("");
        teamField.setText("");
    }

    public static void main(String[] args) {
        // Start the window on the Swing event thread
        SwingUtilities.invokeLater(() -> new BradleyStoreData().storeData());
    }
}
