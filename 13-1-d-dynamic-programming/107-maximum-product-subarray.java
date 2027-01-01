/*
 * Maximum Product Subarray: return the largest product of a contiguous, non-empty subarray.
 * Example: nums = [2,3,-2,4] -> 6 (subarray [2,3])
 * n = nums.length; `max` = best product so far, `prd` = product of the current subarray.
 */
class Solution {
    /*
     * BRUTE - multiply every subarray from scratch
     * refer STRIVER
     * NC is complex solution.
     * Intuition: generate all subarrays and find the max product.
     * Approach:
     *   1. For every start i and end j, multiply nums[i..j] with a third loop.
     * Dry run: nums = [2,3,-2,4]
     *   i=0: [2]=2   [2,3]=6    [2,3,-2]=-12   [2,3,-2,4]=-48   -> max = 6
     *   i=1: [3]=3   [3,-2]=-6  [3,-2,4]=-24                    -> max = 6
     *   i=2: [-2]=-2 [-2,4]=-8                                  -> max = 6
     *   i=3: [4]=4                                              -> max = 6
     *   answer = 6
     * TC: O(n^3), three nested loops
     * SC: O(1)
     */
    public int maxProduct(int[] nums) {
        int max = Integer.MIN_VALUE;

        for (int i = 0; i < nums.length; i++) {
            for (int j = i; j < nums.length; j++) {
                int prd = 1;
                for (int k = i; k <= j; k++) {
                    prd = prd * nums[k];
                }
                max = Math.max(max, prd);
            }
        }
        return max;
    }
}

class Solution {
    /*
     * BETTER - keep a running product
     * Intuition: the product of nums[i..j] is the product of nums[i..j-1] times nums[j], so the
     *   third loop is not needed.
     * Approach:
     *   1. For each start i, begin with prd = nums[i] and multiply by one more element at a time.
     *   2. Only find the product of the subarrays and the max among them.
     * Dry run: nums = [2,3,-2,4], max starts at nums[0] = 2
     *   i=0: prd: 2, 6, -12, -48    -> max = 6
     *   i=1: prd: 3, -6, -24        -> max = 6
     *   i=2: prd: -2, -8            -> max = 6
     *   i=3: prd: 4                 -> max = 6
     *   answer = 6
     * TC: O(n^2), two nested loops
     * SC: O(1)
     */
    public int maxProduct(int[] nums) {
        int max = nums[0];

        for (int i = 0; i < nums.length; i++) {
            int prd = nums[i];
            max = Math.max(max, prd); // for case when nums[i] is greatest among all products
            for (int j = i + 1; j < nums.length; j++) {
                prd = prd * nums[j];
                max = Math.max(max, prd);
            }
        }
        return max;
    }
}

class Solution {
    /*
     * OPTIMAL - prefix and suffix product
     * Based on an observation.
     * Intuition: split the array on 0, because a 0 makes the product 0. Inside a part with no 0,
     *   the best subarray always starts at the left end or ends at the right end.
     *   4 cases:
     *     1. all positive: take the whole part
     *     2. even count of negatives: take the whole part, the signs cancel
     *     3. odd count of negatives: drop one negative, either the first one together with
     *        everything before it, or the last one together with everything after it. What is left
     *        is a suffix or a prefix.
     *     4. zeroes: handle each part between zeroes separately, and 0 itself is also a candidate
     * Approach:
     *   1. Multiply a prefix from the left and a suffix from the right at the same time.
     *   2. Update max with both.
     *   3. If one became 0, reset it to 1 for the next element.
     * Dry run 1: nums = [2,3,-2,4]   (odd count of negatives)
     *   i=0: prefix = 2,   suffix = 4    max = 4
     *   i=1: prefix = 6,   suffix = -8   max = 6
     *   i=2: prefix = -12, suffix = -24  max = 6
     *   i=3: prefix = -48, suffix = -48  max = 6
     *   answer = 6
     * Dry run 2: nums = [-2,0,-1]   (a zero)
     *   i=0: prefix = -2, suffix = -1    max = -1
     *   i=1: prefix = 0,  suffix = 0     max = 0,  both reset to 1
     *   i=2: prefix = -1, suffix = -2    max = 0
     *   answer = 0
     * Dry run 3: nums = [-2,3,-4]   (even count of negatives)
     *   i=0: prefix = -2, suffix = -4    max = -2
     *   i=1: prefix = -6, suffix = -12   max = -2
     *   i=2: prefix = 24, suffix = 24    max = 24
     *   answer = 24
     * TC: O(n), one pass
     * SC: O(1)
     */
    public int maxProduct(int[] nums) {
        int max = Integer.MIN_VALUE;
        int n = nums.length;
        int prefix = 1, suffix = 1;

        for (int i = 0; i < n; i++) {
            prefix *= nums[i];
            suffix *= nums[n - i - 1];
            max = Math.max(max, Math.max(prefix, suffix));

            // for next iteration to avoid considering a 0 
            // virtually splitting array on 0
            if (prefix == 0) {
                prefix = 1;
            }
            if (suffix == 0) {
                suffix = 1;
            }
        }
        return max;
    }
}
