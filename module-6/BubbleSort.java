/*
 * Justin Bradley
 * CSD 420 Advanced Java Programming
 * Module 6.2 Programming Assignment
 * November 22, 2026
 *
 * This program sorts arrays using a bubble sort with two generic methods.
 * The first method uses the Comparable interface (the object's natural order).
 * The second method uses a Comparator, so the caller decides the order.
 * The main method tests both methods and prints PASS or FAIL for each test.
 */

import java.util.Arrays;
import java.util.Comparator;

public class BubbleSort {

    /**
     * Sorts an array in its natural order using the Comparable interface.
     * Each pass swaps neighbors that are out of order, so the largest
     * remaining value "bubbles" to the end. If a pass makes no swaps,
     * the array is already sorted and the loop stops early.
     */
    public static <E extends Comparable<E>> void bubbleSort(E[] list) {
        boolean needNextPass = true;

        for (int k = 1; k < list.length && needNextPass; k++) {
            needNextPass = false;

            for (int i = 0; i < list.length - k; i++) {
                // compareTo() returns a positive number if list[i] should come after list[i + 1]
                if (list[i].compareTo(list[i + 1]) > 0) {
                    swap(list, i, i + 1);
                    needNextPass = true;
                }
            }
        }
    }

    /**
     * Sorts an array using a Comparator to decide the order.
     * Same bubble sort as above, but comparator.compare() replaces compareTo().
     */
    public static <E> void bubbleSort(E[] list, Comparator<? super E> comparator) {
        boolean needNextPass = true;

        for (int k = 1; k < list.length && needNextPass; k++) {
            needNextPass = false;

            for (int i = 0; i < list.length - k; i++) {
                // compare() returns a positive number if list[i] should come after list[i + 1]
                if (comparator.compare(list[i], list[i + 1]) > 0) {
                    swap(list, i, i + 1);
                    needNextPass = true;
                }
            }
        }
    }

    /** Swaps two elements in the array. */
    private static <E> void swap(E[] list, int a, int b) {
        E temp = list[a];
        list[a] = list[b];
        list[b] = temp;
    }

    /** Prints PASS if the two arrays match, otherwise FAIL. */
    private static void check(String testName, Object[] actual, Object[] expected) {
        String result = Arrays.equals(actual, expected) ? "PASS" : "FAIL";
        System.out.println(result + ": " + testName + " -> " + Arrays.toString(actual));
    }

    public static void main(String[] args) {
        System.out.println("Comparable tests");

        // Test 1: Integers in natural order (smallest to largest)
        Integer[] numbers = {5, 2, 9, 1, 7};
        bubbleSort(numbers);
        check("Integers ascending", numbers, new Integer[] {1, 2, 5, 7, 9});

        // Test 2: Strings in natural order (alphabetical)
        String[] names = {"Maria", "Alex", "John", "Beth"};
        bubbleSort(names);
        check("Strings alphabetical", names, new String[] {"Alex", "Beth", "John", "Maria"});

        // Test 3: An array that is already sorted should stay the same
        Integer[] sorted = {1, 2, 3, 4};
        bubbleSort(sorted);
        check("Already sorted", sorted, new Integer[] {1, 2, 3, 4});

        // Test 4: An empty array should not cause an error
        Integer[] empty = {};
        bubbleSort(empty);
        check("Empty array", empty, new Integer[] {});

        System.out.println();
        System.out.println("Comparator tests");

        // Test 5: Integers from largest to smallest
        Integer[] scores = {88, 92, 75, 81};
        bubbleSort(scores, Comparator.reverseOrder());
        check("Integers descending", scores, new Integer[] {92, 88, 81, 75});

        // Test 6: Strings sorted by length (shortest first)
        String[] words = {"Christopher", "Ann", "Michael", "Jo"};
        bubbleSort(words, Comparator.comparingInt(String::length));
        check("Strings by length", words, new String[] {"Jo", "Ann", "Michael", "Christopher"});

        // Test 7: Strings in reverse alphabetical order
        String[] cities = {"Denver", "Austin", "Chicago", "Boston"};
        bubbleSort(cities, Comparator.reverseOrder());
        check("Strings reverse alphabetical", cities, new String[] {"Denver", "Chicago", "Boston", "Austin"});
    }
}
