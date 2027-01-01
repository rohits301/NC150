/*
 * Maximum Subarray: find the largest sum of a contiguous, non-empty subarray.
 * Example: nums = [-2,1,-3,4,-1,2,1,-5,4] -> 6, from [4,-1,2,1]
 * n = nums.length; `max` = best subarray sum found so far; `sum` = sum of the current subarray.
 */
// refer STRIVER
class Solution {
    /*
     * BRUTE - add up every subarray from scratch
     * Intuition: the answer is one of the subarrays, so calculate the sum of all of them.
     * Approach:
     *   1. `i` is the start and `j` is the end of a subarray. Try every such pair.
     *   2. Add nums[i..j] with a third loop `k`.
     *   3. Keep the largest sum in `max`.
     * Dry run: nums = [-2,3,-1,2]
     *   i  j  subarray       sum  max
     *   0  0  [-2]            -2   -2
     *   0  1  [-2,3]           1    1
     *   0  2  [-2,3,-1]        0    1
     *   0  3  [-2,3,-1,2]      2    2
     *   1  1  [3]              3    3
     *   1  2  [3,-1]           2    3
     *   1  3  [3,-1,2]         4    4
     *   2  2  [-1]            -1    4
     *   2  3  [-1,2]           1    4
     *   3  3  [2]              2    4
     *   answer = 4
     * TC: O(n^3), there are about n^2/2 subarrays and adding one up takes up to n steps
     * SC: O(1)
     */
    public int maxSubArray(int[] nums) {
        int max = Integer.MIN_VALUE;
        int n = nums.length;

        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {
                int sum = 0;
                for (int k = i; k <= j; k++) {
                    sum += nums[k];
                }
                max = Math.max(max, sum);
            }
        }
        return max;
    }
}

class Solution {
    /*
     * BETTER - keep a running sum for each start
     * Intuition: the sum of nums[i..j] is the sum of nums[i..j-1] plus nums[j], so the third loop
     *   is not needed.
     * Approach:
     *   1. Fix the start `i` and reset `sum` to 0.
     *   2. Move the end `j` to the right, add nums[j] to `sum` and update `max`.
     * Dry run: nums = [-2,3,-1,2]
     *   i=0: j=0: sum = -2, max = -2
     *        j=1: sum =  1, max =  1
     *        j=2: sum =  0, max =  1
     *        j=3: sum =  2, max =  2
     *   i=1: j=1: sum =  3, max =  3
     *        j=2: sum =  2, max =  3
     *        j=3: sum =  4, max =  4
     *   i=2: j=2: sum = -1, max =  4
     *        j=3: sum =  1, max =  4
     *   i=3: j=3: sum =  2, max =  4
     *   answer = 4
     * TC: O(n^2), two nested loops with one addition inside
     * SC: O(1)
     */
    public int maxSubArray(int[] nums) {
        int max = Integer.MIN_VALUE;
        int n = nums.length;

        for (int i = 0; i < n; i++) {
            int sum = 0;
            for (int j = i; j < n; j++) {
                sum += nums[j];
                max = Math.max(max, sum);
            }
        }
        return max;
    }
}

// refer NEETCODE FOR OTHER APPROACHES
class Solution {
    /*
     * OPTIMAL - Kadane's algorithm
     * Intuition: a subarray whose sum is negative only lowers any sum that extends it. So we never
     *   carry a negative sum forward: we drop it and start again from the next element.
     * Approach:
     *   1. Add nums[i] to `sum`.
     *   2. Update `max` if `sum` is larger. Do this before the reset, so that when all numbers are
     *      negative the answer is the largest of them and not 0.
     *   3. If `sum` < 0, reset it to 0.
     *   To print the subarray (commented code) - STRIVER: `start` is set when `sum` is 0, and
     *   [ansStart, ansEnd] is saved whenever `max` improves.
     * Dry run: nums = [-2,1,-3,4,-1,2,1,-5,4]
     *   i  nums[i]  sum  max  start  [ansStart,ansEnd]
     *   0     -2     -2   -2    0    [0,0]   sum < 0 -> reset to 0
     *   1      1      1    1    1    [1,1]
     *   2     -3     -2    1    1    [1,1]   sum < 0 -> reset to 0
     *   3      4      4    4    3    [3,3]
     *   4     -1      3    4    3    [3,3]
     *   5      2      5    5    3    [3,5]
     *   6      1      6    6    3    [3,6]
     *   7     -5      1    6    3    [3,6]
     *   8      4      5    6    3    [3,6]
     *   answer = 6, the subarray is nums[3..6] = [4,-1,2,1]
     * TC: O(n), one pass
     * SC: O(1)
     */
    public int maxSubArray(int[] nums) {
        int max = Integer.MIN_VALUE;
        int n = nums.length;
        // int start = 0, ansStart = -1, ansEnd = -1;
        int sum = 0;
        for (int i = 0; i < n; i++) {
            // if (sum == 0) {
            //     start = i;
            // }
            sum += nums[i];

            if (sum > max) {
                max = sum;
                // ansStart = start;
                // ansEnd = i;
            }

            if (sum < 0) {
                sum = 0;
            }
        }
        // printSubarray(nums, ansStart, ansEnd);
        return max;
    }

    private void printSubarray(int[] nums, int start, int end) {
        for (int i = start; i <= end; i++) {
            System.out.print(nums[i]);

            // If it's not the last element, print a comma
            if (i < end) {
                System.out.print(",");
            }
        }
        System.out.println();
    }
}
