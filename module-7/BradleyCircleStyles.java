/*
 * Justin Bradley
 * CSD 420 Module 7.2 Programming Assignment
 * November 29, 2026
 *
 * Displays four circles styled by an external CSS file (mystyle.css):
 *   - Circle 1: white with black outline (style class), inside a bordered pane
 *   - Circle 2: white with black outline (style class)
 *   - Circle 3: red (ID)
 *   - Circle 4: green (ID)
 * Test code at the end checks that each style was applied and prints PASS or FAIL.
 * Run from the folder that holds mystyle.css.
 */

import java.io.File;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class BradleyCircleStyles extends Application {

    private static final File STYLE_SHEET = new File("mystyle.css");

    @Override
    public void start(Stage stage) {
        // Circle 1 sits inside a pane so the pane can get the black border
        Circle circle1 = new Circle(20);
        circle1.getStyleClass().add("plaincircle");
        StackPane borderPane = new StackPane(circle1);
        borderPane.getStyleClass().add("border");

        // Circle 2 uses the same style class as circle 1
        Circle circle2 = new Circle(20);
        circle2.getStyleClass().add("plaincircle");

        // Circles 3 and 4 are styled by ID
        Circle circle3 = new Circle(20);
        circle3.setId("redcircle");

        Circle circle4 = new Circle(20);
        circle4.setId("greencircle");

        HBox row = new HBox(5, borderPane, circle2, circle3, circle4);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(5));

        // Load the external style sheet
        Scene scene = new Scene(row, 220, 200);
        scene.getStylesheets().add(STYLE_SHEET.toURI().toString());

        stage.setTitle("Exercise31_01");
        stage.setScene(scene);
        stage.show();

        // Apply the CSS now so the tests can read the final colors
        row.applyCss();
        runTests(circle1, circle2, circle3, circle4, borderPane);
    }

    /** Checks that each circle picked up the right style and prints the results. */
    private void runTests(Circle c1, Circle c2, Circle c3, Circle c4, StackPane pane) {
        System.out.println("Running style tests");
        check("Style sheet file found", STYLE_SHEET.exists());
        check("Circle 1 is white", Color.WHITE.equals(c1.getFill()));
        check("Circle 1 has black outline", Color.BLACK.equals(c1.getStroke()));
        check("Circle 2 is white", Color.WHITE.equals(c2.getFill()));
        check("Circle 3 is red", Color.RED.equals(c3.getFill()));
        check("Circle 4 is green", Color.GREEN.equals(c4.getFill()));
        check("First pane has border class", pane.getStyleClass().contains("border"));
    }

    /** Prints PASS or FAIL for one test. */
    private void check(String testName, boolean passed) {
        System.out.println((passed ? "PASS: " : "FAIL: ") + testName);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
