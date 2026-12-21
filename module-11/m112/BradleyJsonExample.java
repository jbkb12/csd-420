/*
 * Justin Bradley
 * CSD 420 Module 11.2 Assignment
 * December 20, 2026
 *
 * Additional JSON-java (org.json) example found while researching the API.
 * Builds a small JSON document in code, reads values back out of it,
 * and converts it to XML using the XML helper class in the same package.
 *
 * Compile and run (Windows, from this folder):
 *   javac -cp .;json-20260719.jar BradleyJsonExample.java
 *   java -cp .;json-20260719.jar BradleyJsonExample
 */

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

public class BradleyJsonExample {

    public static void main(String[] args) {
        // Build a JSON array of course names one value at a time
        JSONArray courses = new JSONArray();
        courses.put("CSD 420");
        courses.put("CSD 370");

        // Build the main JSON object with put(), adding the array as one of its values
        JSONObject student = new JSONObject();
        student.put("name", "Justin");
        student.put("credits", 6);
        student.put("courses", courses);

        // Print the object as JSON text, indented 2 spaces so it is easy to read
        System.out.println("JSON output:");
        System.out.println(student.toString(2));

        // Read values back out with the typed getter methods
        String name = student.getString("name");
        int credits = student.getInt("credits");
        String firstCourse = student.getJSONArray("courses").getString(0);
        System.out.println("\n" + name + " has " + credits + " credits, first course: " + firstCourse);

        // optString() returns a default instead of throwing when a key is missing
        System.out.println("Major: " + student.optString("major", "not listed"));

        // Convert the same JSON object to XML, wrapped in a <student> tag
        System.out.println("\nXML output:");
        System.out.println(XML.toString(student, "student"));
    }
}
