/*
 * Justin Bradley
 * CSD 420 Module 8.2 Programming Assignment
 * November 29, 2026
 *
 * Uses three threads to write random characters to a TextArea:
 *   Thread 1: random letters (a-z)
 *   Thread 2: random digits (0-9)
 *   Thread 3: random symbols (! @ # $ % & *)
 * Each thread outputs 10,000 characters. Every character is added to the
 * TextArea as soon as it is generated, so the three types appear mixed together.
 * When all three threads finish, test code counts each type and prints PASS or FAIL.
 */

import java.util.Random;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class BradleyThreeThreads extends Application {

    private static final int COUNT = 10000;   // characters per thread
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%&*";

    private final TextArea textArea = new TextArea();
    private int charsOnLine = 0;   // only changed on the JavaFX thread

    @Override
    public void start(Stage stage) {
        textArea.setEditable(false);
        stage.setTitle("BradleyThreeThreads");
        stage.setScene(new Scene(textArea, 600, 400));
        stage.show();

        // One thread for each type of character
        Thread letters = new Thread(makeTask(LETTERS));
        Thread digits = new Thread(makeTask(DIGITS));
        Thread symbols = new Thread(makeTask(SYMBOLS));

        // Daemon threads stop automatically if the window is closed early
        letters.setDaemon(true);
        digits.setDaemon(true);
        symbols.setDaemon(true);

        letters.start();
        digits.start();
        symbols.start();

        // A helper thread waits for all three to finish, then runs the tests
        Thread checker = new Thread(() -> {
            try {
                letters.join();
                digits.join();
                symbols.join();
            } catch (InterruptedException e) {
                return;
            }
            Platform.runLater(this::runTests);
        });
        checker.setDaemon(true);
        checker.start();
    }

    /** Returns a task that outputs COUNT random characters picked from the given set. */
    private Runnable makeTask(String characterSet) {
        return () -> {
            Random random = new Random();
            for (int i = 1; i <= COUNT; i++) {
                char c = characterSet.charAt(random.nextInt(characterSet.length()));

                // Only the JavaFX thread may change the TextArea, so hand the character to it
                Platform.runLater(() -> addCharacter(c));

                // Short pause every 10 characters so the three threads take turns
                if (i % 10 == 0) {
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }
        };
    }

    /** Adds one character to the TextArea, starting a new line every 80 characters. */
    private void addCharacter(char c) {
        textArea.appendText(String.valueOf(c));
        charsOnLine++;
        if (charsOnLine == 80) {
            textArea.appendText("\n");
            charsOnLine = 0;
        }
    }

    /** Test code: checks the output after all three threads have finished. */
    private void runTests() {
        String text = textArea.getText().replace("\n", "");
        int letterCount = 0;
        int digitCount = 0;
        int symbolCount = 0;
        int switches = 0;   // how many times the character type changes

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (typeOf(c) == 1) {
                letterCount++;
            } else if (typeOf(c) == 2) {
                digitCount++;
            } else if (typeOf(c) == 3) {
                symbolCount++;
            }
            if (i > 0 && typeOf(c) != typeOf(text.charAt(i - 1))) {
                switches++;
            }
        }

        System.out.println("Running tests");
        check("10,000 letters (found " + letterCount + ")", letterCount == COUNT);
        check("10,000 digits (found " + digitCount + ")", digitCount == COUNT);
        check("10,000 symbols (found " + symbolCount + ")", symbolCount == COUNT);
        check("30,000 characters total (found " + text.length() + ")", text.length() == 3 * COUNT);
        check("Characters are mixed together (" + switches + " type changes)", switches > 1000);
    }

    /** Returns 1 for a letter, 2 for a digit, 3 for a symbol, 0 for anything else. */
    private int typeOf(char c) {
        if (LETTERS.indexOf(c) >= 0) {
            return 1;
        } else if (DIGITS.indexOf(c) >= 0) {
            return 2;
        } else if (SYMBOLS.indexOf(c) >= 0) {
            return 3;
        }
        return 0;
    }

    /** Prints PASS or FAIL for one test. */
    private void check(String testName, boolean passed) {
        System.out.println((passed ? "PASS: " : "FAIL: ") + testName);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
