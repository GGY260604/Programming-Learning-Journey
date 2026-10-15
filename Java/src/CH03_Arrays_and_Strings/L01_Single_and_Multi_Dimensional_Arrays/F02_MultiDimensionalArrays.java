// Package declaration mirroring our src/ directory structure
package CH03_Arrays_and_Strings.L01_Single_and_Multi_Dimensional_Arrays;

/**
 * File Name: F02_MultiDimensionalArrays.java
 * Class Name: F02_MultiDimensionalArrays
 * Purpose: Demonstrates creation, traversal, and jagged structure behavior
 * of multi-dimensional arrays in Java.
 */
public class F02_MultiDimensionalArrays {

    public static void main(String[] args) {
        System.out.println("=== 1. Regular 2D Rectangular Matrix ===");
        // Declaring and initializing a 3x3 grid using literal shorthand
        int[][] matrix = {
                { 1, 2, 3 },
                { 4, 5, 6 },
                { 7, 8, 9 }
        };

        // Traversing a 2D matrix using nested loops
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                System.out.print(matrix[i][j] + "\t");
            }
            System.out.println(); // New line per row
        }

        System.out.println("\n=== 2. Jagged (Ragged) Arrays ===");
        // In Java, a 2D array is literally an "array of arrays".
        // This means rows do not have to be of equal length!
        int[][] jaggedArray = new int[3][]; // Allocate 3 rows, but leave column sizes undefined

        jaggedArray[0] = new int[2]; // Row 0 has 2 columns
        jaggedArray[1] = new int[4]; // Row 1 has 4 columns
        jaggedArray[2] = new int[1]; // Row 2 has 1 column

        // Assigning values to the jagged array
        jaggedArray[0][0] = 10;
        jaggedArray[0][1] = 20;
        jaggedArray[1][0] = 30;
        jaggedArray[1][1] = 40;
        jaggedArray[1][2] = 50;
        jaggedArray[1][3] = 60;
        jaggedArray[2][0] = 70;

        // Traversing the jagged array using enhanced for-loops
        int rowIndex = 0;
        for (int[] row : jaggedArray) {
            System.out.print("Row " + rowIndex++ + " elements: ");
            for (int val : row) {
                System.out.print(val + " ");
            }
            System.out.println();
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. "Array of Arrays" Memory Model:
 * - In C++ (like `int matrix[3][3]`), 2D arrays can be contiguous blocks of
 * memory.
 * - In Java, multi-dimensional arrays are implemented as arrays of references
 * (an array
 * where each element points to another independent 1D array on the Heap).
 * 
 * 2. Jagged Arrays:
 * - Because of this array-of-arrays architecture, Java naturally supports
 * ragged or
 * jagged arrays where inner rows have varying lengths, saving memory when
 * storing
 * sparse or non-uniform data structures.
 * 
 * 3. Why this matters for Architecture / Spring:
 * - While you rarely manipulate low-level matrices directly in enterprise web
 * apps, understanding
 * heap-allocated reference structures helps explain how memory management and
 * object references
 * behave under the hood in Java.
 * =============================================================================
 * ===
 */