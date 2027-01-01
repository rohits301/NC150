/*
 * Search a 2D Matrix: each row is sorted, and the first element of each row is greater than
 * the last element of the previous row. Return true if `target` is in the matrix.
 * Example: matrix = [[1,3,5,7],[10,11,16,20],[23,30,34,60]], target = 16 -> true
 * m = number of rows, n = number of columns
 */
class Solution {
    /*
     * BRUTE - linear search in entire matrix (not coded)
     * Intuition: look at every cell until we find `target`.
     * Approach:
     *   1. Go through the matrix row by row, left to right.
     *   2. Return true on a match, and false after the last cell.
     * Dry run: target = 16
     *   matrix =  row 0:   1   3   5   7
     *             row 1:  10  11  16  20
     *             row 2:  23  30  34  60
     *   row 0: 1, 3, 5, 7     -> no match
     *   row 1: 10, 11, 16     -> 16 found at [1][2], return true
     * TC: O(m * n), in the worst case every cell is checked
     * SC: O(1)
     */

    /*
     * BETTER - binary search in every 1D row of the matrix
     * Intuition: every row is sorted, so each row can be binary searched.
     * Approach:
     *   1. For each row, binary search for `target` with `lo` and `hi` as column indices.
     *   2. Return true as soon as a row has it. If no row has it, return false.
     * Dry run: target = 16
     *   matrix =  row 0:   1   3   5   7
     *             row 1:  10  11  16  20
     *             row 2:  23  30  34  60
     *   row  lo  hi  mid  value  what next
     *    0    0   3   1      3   3 < 16,  lo = 2
     *    0    2   3   2      5   5 < 16,  lo = 3
     *    0    3   3   3      7   7 < 16,  lo = 4, lo > hi, next row
     *    1    0   3   1     11   11 < 16, lo = 2
     *    1    2   3   2     16   found, return true
     * TC: O(m * log n), one binary search over n columns for each of the m rows
     * SC: O(1)
     */
    public boolean searchMatrix(int[][] matrix, int target) {
        int m = matrix.length;
        int n = matrix[0].length;

        for (int i = 0; i < m; i++) {
            int lo = 0, hi = n - 1;
            while (lo <= hi) {
                int mid = lo + (hi - lo) / 2;
                if (matrix[i][mid] == target) {
                    return true;
                }

                if (matrix[i][mid] < target) {
                    lo = mid + 1;
                } else {
                    hi = mid - 1;
                }
            }
        }
        return false;
    }
}

class Solution {

    // refer STRIVER
    /*
     * OPTIMAL - one binary search, treating the matrix as a sorted 1D array
     * Intuition: the matrix has special properties where each row is sorted and the first element
     *   of each row is greater than the last element of the previous row.
     *   This means that matrix is sorted if you go from top left to bottom right, row by row.
     *   So we can treat this 2D matrix as a sorted 1D array and use Binary Search to find the
     *   target.
     * Approach:
     *   1. Binary search over the indices 0 to m * n - 1.
     *   2. Convert `mid` to a cell: row = mid / n, col = mid % n.
     *   3. Compare that cell with `target` and move `lo` or `hi` as in a normal binary search.
     *
     * Formula explanation (INTUITION):
     *   n = number of columns
     *   In every row we have `n` elements, so the first element index will always be a multiple
     *   of `n`. How many complete rows fit before index is my row number.
     *   `row number = index / n`.
     *   Column number is how many elements have gone before me in my row.
     *   It is the number of elements remaining after filling rows, so remainder with `n`.
     *   `col number = index % n`.
     *
     * Dry run: target = 16   (m = 3, n = 4)
     *   index:   0  1  2  3  4  5  6  7  8  9 10 11
     *   value:   1  3  5  7 10 11 16 20 23 30 34 60
     *   row:     0  0  0  0  1  1  1  1  2  2  2  2
     *   col:     0  1  2  3  0  1  2  3  0  1  2  3
     *
     *   lo  hi  mid  cell     value  what next
     *    0  11   5   [1][1]     11   11 < 16, lo = 6
     *    6  11   8   [2][0]     23   23 > 16, hi = 7
     *    6   7   6   [1][2]     16   found, return true
     * TC: O(log(m * n)), one binary search over m * n cells
     * SC: O(1), the 1D array is not built, only indices are converted
     */
    public boolean searchMatrix(int[][] matrix, int target) {
        // BS considering a 1D matrix of m*n
        // convert indices using formula

        int m = matrix.length;
        int n = matrix[0].length;

        int lo = 0, hi = (m * n) - 1;

        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;

            int row = mid / n;
            int col = mid % n;

            if (matrix[row][col] == target) {
                return true; // mid
            }

            if (matrix[row][col] < target) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return false;
    }

}
