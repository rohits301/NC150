/*
 * Spiral Matrix: return all elements of an m x n matrix in spiral order
 * (clockwise, starting at the top-left, moving inwards).
 * Example: [[1,2,3],[4,5,6],[7,8,9]] -> [1,2,3,6,9,8,7,4,5]
 * m = number of rows, n = number of columns.
 * `top`, `bottom`, `left`, `right` = borders of the part not visited yet (all inclusive).
 */
// refer STRIVER
class Solution {
    /*
     * OPTIMAL - four pointers, peel off one side at a time
     * Intuition:
     *   1. We need to traverse the matrix in a spiral order.
     *   2. We can achieve this by maintaining four pointers: top, bottom, left, and right.
     *   3. We will keep moving in the right, down, left, and up directions while updating the pointers.
     * Approach:
     *   1. Initialize the four pointers.
     *   2. Use a while loop to traverse the matrix in a spiral order.
     *   3. Update the pointers after each direction is completed.
     *   4. Continue the process until all elements are traversed.
     *   Why the extra if-checks?
     *   The while condition is tested only once per round, but top and right change in the
     *   middle of the round. The checks avoid adding elements twice when only a single row
     *   or a single column is left.
     *     Single row, e.g. {{1, 2, 3}}: after the top row, top > bottom. Without
     *       `top <= bottom`, the loop over matrix[bottom][i] would add 2, 1 again.
     *     Single column, e.g. {{1}, {2}, {3}}: after the right column, left > right. Without
     *       `left <= right`, the loop over matrix[i][left] would add 2 again.
     * Dry run: matrix =  1  2  3  4
     *                    5  6  7  8
     *                    9 10 11 12
     *   start: top=0, bottom=2, left=0, right=3
     *   round 1:
     *     right: row 0, columns 0..3    add 1,2,3,4     top=1
     *     down:  column 3, rows 1..2    add 8,12        right=2
     *     left:  top 1 <= bottom 2: row 2, columns 2..0    add 11,10,9    bottom=1
     *     up:    left 0 <= right 2: column 0, rows 1..1    add 5          left=1
     *   round 2: top=1, bottom=1, left=1, right=2
     *     right: row 1, columns 1..2    add 6,7         top=2
     *     down:  column 2, rows 2..1    nothing         right=1
     *     left:  top 2 <= bottom 1 is false: skipped
     *     up:    left 1 <= right 1: column 1, i from 1 down to 2, nothing    left=2
     *   top > bottom: stop
     *   ans = [1,2,3,4,8,12,11,10,9,5,6,7]
     * TC: O(m * n), every element is added once
     * SC: O(1) extra space; the answer list of m * n elements is not counted
     */
    public List<Integer> spiralOrder(int[][] matrix) {
        // directions -> right, bottom, left, top
        int m = matrix.length;
        int n = matrix[0].length;
        int top = 0, bottom = m - 1;
        int left = 0, right = n - 1;
        List<Integer> ans = new ArrayList<>();

        while (top <= bottom && left <= right) {
            for (int i = left; i <= right; i++) {
                ans.add(matrix[top][i]);
            }
            top++;

            for (int i = top; i <= bottom; i++) {
                ans.add(matrix[i][right]);
            }
            right--;

            if (top <= bottom) {
                for (int i = right; i >= left; i--) {
                    ans.add(matrix[bottom][i]);
                }
                bottom--;
            }

            if (left <= right) {
                for (int i = bottom; i >= top; i--) {
                    ans.add(matrix[i][left]);
                }
                left++;
            }
        }
        return ans;
    }
}
