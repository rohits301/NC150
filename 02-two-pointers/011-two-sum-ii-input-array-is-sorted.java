/*
 * Two Sum II: `numbers` is sorted. Return the 1-based indices of the two numbers that add up
 * to target. There is exactly one solution, and the same element can't be used twice.
 * Example: numbers = [2,7,11,15], target = 9 -> [1,2]
 * n = numbers.length
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - two pointers
     * Intuition: the array is sorted, so we know how to change the sum. Moving `i` right makes
     *   it bigger, and moving `j` left makes it smaller.
     * Approach:
     *   1. Use two pointers, one at the beginning (i) and one at the end (j) of the array.
     *   2. Calculate the sum of the elements at these two pointers.
     *   3. If the sum is equal to the target, return the indices (1-based).
     *   4. If the sum is less than the target, move the left pointer (i) to the right.
     *   5. If the sum is greater than the target, move the right pointer (j) to the left.
     * Dry run: numbers = [1,3,4,5,7,10,11], target = 9
     *   index (0-based): 0:1  1:3  2:4  3:5  4:7  5:10  6:11
     *   i=0, j=6: 1 + 11 = 12 > 9 -> j--
     *   i=0, j=5: 1 + 10 = 11 > 9 -> j--
     *   i=0, j=4: 1 + 7  = 8  < 9 -> i++
     *   i=1, j=4: 3 + 7  = 10 > 9 -> j--
     *   i=1, j=3: 3 + 5  = 8  < 9 -> i++
     *   i=2, j=3: 4 + 5  = 9      -> return [3,4] (1-based)
     * TC: O(n), every step moves one pointer, so there are at most n - 1 steps
     * SC: O(1), only the pointers and the 2-element answer
     */
    public int[] twoSum(int[] numbers, int target) {
        int n = numbers.length;
        int[] ans = new int[2];

        int i = 0, j = n - 1;
        while (i < j) {
            int sum = numbers[i] + numbers[j];

            if (sum < target) {
                i++;
            } else if (sum > target) {
                j--;
            } else {
                // sum == target
                ans[0] = i + 1;
                ans[1] = j + 1;
                break; // since only one solution, we can break
            }
        }

        return ans;
    }
}
