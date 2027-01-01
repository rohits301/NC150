/*
 * House Robber II: like House Robber, but the houses are in a circle, so the first and the last
 * house are adjacent too.
 * Example: nums = [2,7,9,3,1] -> 11 (houses 0 and 2: 2 + 9)
 * n = nums.length.
 * Building upon the solution for House Robber: the only change is for the circular array. The
 * first and last house cannot both be taken, so there are two types of start and end:
 *   houses 0..n-2 (without the last) and houses 1..n-1 (without the first).
 * The answer is the larger of the two. n = 1 is handled separately, as both ranges are empty.
 */
class Solution {
    /*
     * BRUTE - recursion on each range
     * refer LC solutions
     * Intuition: on a straight row of houses, try both choices for every house.
     * Approach:
     *   1. robHelper(start, end) = most money from houses start..end.
     *   2. start > end: no house, return 0.
     *   3. pick = arr[start] + robHelper(start + 2), notPick = robHelper(start + 1).
     * Dry run: nums = [2,7,9,3,1]   (h(start) = robHelper(start, end))
     *   range 0..3 = [2,7,9,3]
     *     h(0) = max(2 + h(2), h(1)) = max(11, 10) = 11
     *     |-- h(2) = max(9 + h(4), h(3)) = max(9, 3) = 9       h(4) = 0, past the end
     *     `-- h(1) = max(7 + h(3), h(2)) = max(10, 9) = 10     h(3) = 3
     *   range 1..4 = [7,9,3,1]
     *     h(1) = max(7 + h(3), h(2)) = max(10, 10) = 10
     *     |-- h(3) = max(3 + h(5), h(4)) = max(3, 1) = 3       h(5) = 0, h(4) = 1
     *     `-- h(2) = max(9 + h(4), h(3)) = max(10, 3) = 10
     *   answer = max(11, 10) = 11
     * TC: O(2^n), exponential, robHelper has no memo (upper bound; the calls grow like 1.6^n)
     * SC: O(n), recursion stack
     */
    public int rob(int[] nums) {
        int n = nums.length;
        if (n == 1) {
            return nums[0];
        }

        return Math.max(robHelper(nums, 0, n - 2), robHelper(nums, 1, n - 1));
    }

    private int robHelper(int[] arr, int start, int end) {
        if (start > end) {
            return 0;
        }

        int pick = arr[start] + robHelper(arr, start + 2, end);
        int notPick = robHelper(arr, start + 1, end);
        return Math.max(pick, notPick);
    }
}

class Solution {
    /*
     * BETTER - memoization (top-down)
     * refer LC solutions
     * Intuition: robHelper is asked for the same start many times, so save each result.
     * Approach:
     *   1. We keep two separate dp arrays for the results of the two ranges, because the same
     *      start gives a different result when `end` is different.
     *   2. dp[start] = stored result of robHelper(start, end), and -1 means not computed yet.
     * Dry run: nums = [2,7,9,3,1]
     *   range 0..3 (dp1), values are stored from the back as the recursion returns
     *     dp1[3] = 3    dp1 = [-1,-1,-1, 3,-1]
     *     dp1[2] = 9    dp1 = [-1,-1, 9, 3,-1]
     *     dp1[1] = 10   dp1 = [-1,10, 9, 3,-1]
     *     dp1[0] = 11   dp1 = [11,10, 9, 3,-1]
     *   range 1..4 (dp2)
     *     dp2[4] = 1    dp2 = [-1,-1,-1,-1, 1]
     *     dp2[3] = 3    dp2 = [-1,-1,-1, 3, 1]
     *     dp2[2] = 10   dp2 = [-1,-1,10, 3, 1]
     *     dp2[1] = 10   dp2 = [-1,10,10, 3, 1]
     *   answer = max(dp1[0], dp2[1]) = max(11, 10) = 11
     * TC: O(n), 2 * O(n): each range computes every start once
     * SC: O(n), two dp arrays and the recursion stack
     */
    public int rob(int[] nums) {
        int n = nums.length;
        if (n == 1) {
            return nums[0];
        }

        int[] dp1 = new int[n];
        int[] dp2 = new int[n];
        Arrays.fill(dp1, -1);
        Arrays.fill(dp2, -1);

        return Math.max(robHelper(nums, 0, n - 2, dp1), robHelper(nums, 1, n - 1, dp2));
    }

    private int robHelper(int[] arr, int start, int end, int[] dp) {
        if (start > end) {
            return 0;
        }
        if (dp[start] != -1) {
            return dp[start];
        }

        int pick = arr[start] + robHelper(arr, start + 2, end, dp);
        int notPick = robHelper(arr, start + 1, end, dp);
        return dp[start] = Math.max(pick, notPick);
    }
}

class Solution {
    /*
     * BETTER - copy the two ranges into lists, then use two variables
     * refer STRIVER
     * Tabulation.
     * Intuition: build the two straight rows of houses as lists and run House Robber on each.
     * Approach:
     *   1. a1 = houses 0 to n-2, a2 = houses 1 to n-1.
     *   2. helper(list): prev = best up to house i - 1, prev2 = best up to house i - 2.
     *      take = arr[i] (+ prev2 when i > 1), notTake = prev.
     * Dry run: nums = [2,7,9,3,1]
     *   a1 = [2,7,9,3], start: prev = 2, prev2 = 0
     *     i=1: take 7,         notTake 2  -> prev = 7,  prev2 = 2
     *     i=2: take 9 + 2 = 11, notTake 7 -> prev = 11, prev2 = 7
     *     i=3: take 3 + 7 = 10, notTake 11 -> prev = 11, prev2 = 11
     *   a2 = [7,9,3,1], start: prev = 7, prev2 = 0
     *     i=1: take 9,          notTake 7  -> prev = 9,  prev2 = 7
     *     i=2: take 3 + 7 = 10, notTake 9  -> prev = 10, prev2 = 9
     *     i=3: take 1 + 9 = 10, notTake 10 -> prev = 10, prev2 = 10
     *   answer = max(11, 10) = 11
     * TC: O(n), one pass to build the lists and one pass over each list
     * SC: O(n), the two lists (the loop in helper itself uses O(1))
     */
    public int rob(int[] nums) {
        int n = nums.length;
        if (n == 1) {
            return nums[0];
        }

        List<Integer> a1 = new ArrayList<>(); // 0 to n-2
        List<Integer> a2 = new ArrayList<>(); // 1 to n-1

        for (int i = 0; i < n; i++) {
            if (i != n - 1) {
                a1.add(nums[i]);
            }
            if (i != 0) {
                a2.add(nums[i]);
            }
        }

        return Math.max(helper(a1), helper(a2));
    }

    private int helper(List<Integer> arr) {
        int n = arr.size();
        int prev2 = 0;
        int prev = arr.get(0);

        for (int i = 1; i < n; i++) {
            int take = arr.get(i);
            if (i > 1) {
                take += prev2;
            }
            int notTake = prev;

            int curr = Math.max(take, notTake);
            prev2 = prev;
            prev = curr;
        }
        return prev;
    }
}

class Solution {
    /*
     * OPTIMAL - two variables on index ranges (space optimized)
     * refer NEETCODE
     * Intuition: the lists are not needed. Run the same loop over nums from `start` to `end`.
     * Approach:
     *   1. robHelper(start, end): prev1 = last value, prev2 = second last value, both 0.
     *   2. temp = max(prev1, prev2 + arr[i]), then shift.
     * Dry run: nums = [2,7,9,3,1]
     *   start=0, end=3
     *     i=0: temp = max(0, 0 + 2)  = 2   -> prev2 = 0,  prev1 = 2
     *     i=1: temp = max(2, 0 + 7)  = 7   -> prev2 = 2,  prev1 = 7
     *     i=2: temp = max(7, 2 + 9)  = 11  -> prev2 = 7,  prev1 = 11
     *     i=3: temp = max(11, 7 + 3) = 11  -> prev2 = 11, prev1 = 11
     *   start=1, end=4
     *     i=1: temp = max(0, 0 + 7)  = 7   -> prev2 = 0,  prev1 = 7
     *     i=2: temp = max(7, 0 + 9)  = 9   -> prev2 = 7,  prev1 = 9
     *     i=3: temp = max(9, 7 + 3)  = 10  -> prev2 = 9,  prev1 = 10
     *     i=4: temp = max(10, 9 + 1) = 10  -> prev2 = 10, prev1 = 10
     *   answer = max(11, 10) = 11
     * TC: O(n), two passes
     * SC: O(1), a few variables
     */
    public int rob(int[] nums) {
        int n = nums.length;
        if (n == 1) {
            return nums[0];
        }

        return Math.max(robHelper(nums, 0, n - 2), robHelper(nums, 1, n - 1));
    }

    private int robHelper(int[] arr, int start, int end) {
        int prev1 = 0;
        int prev2 = 0;

        for (int i = start; i <= end; i++) {
            int temp = Math.max(prev1, prev2 + arr[i]);
            prev2 = prev1;
            prev1 = temp;
        }
        return prev1;
    }
}
