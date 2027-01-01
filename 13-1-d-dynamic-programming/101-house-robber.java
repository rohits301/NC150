/*
 * House Robber: nums[i] is the money in house i. Two adjacent houses cannot both be robbed.
 * What is the most money you can take?
 * Example: nums = [2,7,9,3,1] -> 12 (houses 0, 2, 4: 2 + 9 + 1)
 * n = nums.length.
 * For each house there are two choices:
 *   pick    = nums[i] + best up to house i - 2   (skipping the adjacent value)
 *   notPick = best up to house i - 1
 */
class Solution {
    /*
     * BRUTE - recursion
     * refer STRIVER
     * Intuition: every house is either robbed or not, so try both and keep the larger.
     * Approach:
     *   1. helper(idx) = most money from houses 0..idx.
     *   2. idx == 0: only one house, take it. idx < 0: no house, 0.
     *   3. Otherwise return max(pick, notPick).
     * Dry run: nums = [2,7,9,3,1]
     *   h(4) = max(1 + h(2), h(3)) = max(12, 11) = 12
     *   |-- pick:    h(2) = max(9 + h(0), h(1)) = max(11, 7) = 11
     *   |            |-- h(0) = 2
     *   |            `-- h(1) = max(7 + h(-1), h(0)) = max(7, 2) = 7
     *   `-- notPick: h(3) = max(3 + h(1), h(2)) = max(10, 11) = 11
     *                |-- h(1) = 7      (worked out again)
     *                `-- h(2) = 11     (worked out again)
     *   answer = 12
     * TC: O(2^n), two choices every time (upper bound; the calls grow like 1.6^n)
     * SC: O(n), recursion stack
     */
    public int rob(int[] nums) {
        int n = nums.length;
        return helper(n - 1, nums);
    }

    private int helper(int idx, int[] nums) {
        if (idx == 0) {
            return nums[idx];
        }
        if (idx < 0) {
            return 0;
        }

        int pick = nums[idx] + helper(idx - 2, nums); // skipping adjacent value
        int notPick = 0 + helper(idx - 1, nums);

        return Math.max(pick, notPick);
    }
}

class Solution {
    /*
     * BETTER - memoization
     * refer STRIVER
     * Intuition: h(idx) is asked for again and again, so save it and skip the unnecessary calls.
     * Approach:
     *   1. dp[idx] = stored result of helper(idx), and -1 means not computed yet.
     *   2. Same recursion, with a lookup before it and a store after it.
     * Dry run: nums = [2,7,9,3,1], dp = [-1,-1,-1,-1,-1]
     *   h(4) asks h(2), which asks h(0) = 2 and h(1)   (h(0) is a base case, not stored)
     *     dp[1] = max(7 + 0, 2)  = 7     dp = [-1, 7,-1,-1,-1]
     *     dp[2] = max(9 + 2, 7)  = 11    dp = [-1, 7,11,-1,-1]
     *   h(4) then asks h(3), which reads dp[1] = 7 and dp[2] = 11
     *     dp[3] = max(3 + 7, 11) = 11    dp = [-1, 7,11,11,-1]
     *     dp[4] = max(1 + 11, 11) = 12   dp = [-1, 7,11,11,12]
     *   answer = 12
     * TC: O(n), each index is computed once
     * SC: O(n) + O(n), recursion stack + dp array
     */
    public int rob(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];
        Arrays.fill(dp, -1);
        return helper(n - 1, dp, nums);
    }

    private int helper(int idx, int[] dp, int[] nums) {
        if (idx == 0) {
            return nums[idx];
        }
        if (idx < 0) {
            return 0;
        }

        if(dp[idx] != -1){
            return dp[idx];
        }

        int pick = nums[idx] + helper(idx - 2, dp, nums);
        int notPick = 0 + helper(idx - 1, dp, nums);

        return dp[idx] = Math.max(pick, notPick);
    }
}

class Solution {
    /*
     * BETTER - tabulation (bottom-up)
     * refer STRIVER
     * Intuition: dp[i] needs only smaller indexes, so fill dp from the left without recursion.
     * Approach:
     *   1. dp[i] = most money from houses 0..i.
     *   2. dp[0] = max(pick, notPick) = max(nums[0], 0) = nums[0].
     *   3. For i >= 1: pick = nums[i] (+ dp[i - 2] when i > 1), notPick = dp[i - 1].
     * Dry run: nums = [2,7,9,3,1]
     *   start: dp[0] = 2                               dp = [2, _, _, _, _]
     *   i=1: pick = 7,           notPick = 2  -> 7     dp = [2, 7, _, _, _]
     *   i=2: pick = 9 + 2 = 11,  notPick = 7  -> 11    dp = [2, 7,11, _, _]
     *   i=3: pick = 3 + 7 = 10,  notPick = 11 -> 11    dp = [2, 7,11,11, _]
     *   i=4: pick = 1 + 11 = 12, notPick = 11 -> 12    dp = [2, 7,11,11,12]
     *   answer = dp[4] = 12
     * TC: O(n), one loop
     * SC: O(n), only the dp array (no recursion stack)
     */
    public int rob(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];
        dp[0] = nums[0]; // max(pick, notPick) => max(nums[0], 0) = nums[0]

        // for i= 1
        // pick = nums[1]
        // notPick = 0 + dp[0] = nums[0]
        for (int i = 1; i < n; i++) {
            int pick = nums[i];
            if (i > 1) {
                pick += dp[i - 2];
            }
            int notPick = 0 + dp[i - 1];
            dp[i] = Math.max(pick, notPick);
        }
        return dp[n - 1];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two variables (space optimized)
     * refer STRIVER
     * Intuition: we only need the last two values to calculate the answer.
     * Approach:
     *   1. prev1 = best up to house i - 1, prev2 = best up to house i - 2.
     *   2. Start with prev1 = nums[0] and prev2 = 0.
     *   3. curr = max(pick, notPick), then shift both one step forward.
     * Dry run: nums = [2,7,9,3,1]
     *   start: prev1 = 2, prev2 = 0
     *   i=1: pick = 7,           notPick = 2,  curr = 7   -> prev2 = 2,  prev1 = 7
     *   i=2: pick = 9 + 2 = 11,  notPick = 7,  curr = 11  -> prev2 = 7,  prev1 = 11
     *   i=3: pick = 3 + 7 = 10,  notPick = 11, curr = 11  -> prev2 = 11, prev1 = 11
     *   i=4: pick = 1 + 11 = 12, notPick = 11, curr = 12  -> prev2 = 11, prev1 = 12
     *   answer = prev1 = 12
     * TC: O(n), one loop
     * SC: O(1), no extra space required
     */
    public int rob(int[] nums) {
        int n = nums.length;
        int prev1 = nums[0];
        int prev2 = 0;

        for (int i = 1; i < n; i++) {
            int pick = nums[i];
            if (i > 1) {
                pick += prev2;
            }
            int notPick = 0 + prev1;
            int curr = Math.max(pick, notPick);
            prev2 = prev1;
            prev1 = curr;
        }
        return prev1;
    }
}

class Solution {
    /*
     * OPTIMAL - Fibonacci-like loop (space optimized)
     * refer NEETCODE
     * Intuition: the same two values as above. Starting both at 0 means house 0 and house 1 need no
     *   special handling.
     * Approach:
     *   1. prev1 = last value, prev2 = second last value, both 0.
     *   2. temp = max(prev1, prev2 + nums[i]): the max if I don't take nums[i], or if I take it.
     *   3. Shift: prev2 = prev1, prev1 = temp.
     * Dry run: nums = [2,7,9,3,1]
     *   start: prev1 = 0, prev2 = 0
     *   i=0: temp = max(0, 0 + 2)   = 2   -> prev2 = 0,  prev1 = 2
     *   i=1: temp = max(2, 0 + 7)   = 7   -> prev2 = 2,  prev1 = 7
     *   i=2: temp = max(7, 2 + 9)   = 11  -> prev2 = 7,  prev1 = 11
     *   i=3: temp = max(11, 7 + 3)  = 11  -> prev2 = 11, prev1 = 11
     *   i=4: temp = max(11, 11 + 1) = 12  -> prev2 = 11, prev1 = 12
     *   answer = prev1 = 12
     * TC: O(n), one loop
     * SC: O(1), no extra space required
     */
    public int rob(int[] nums) {
        int n = nums.length;
        int prev1 = 0; // last value
        int prev2 = 0; // second last value
        for(int i=0; i<n; i++){
            int temp = Math.max(prev1, prev2 + nums[i]); // the max if I don't take nums[i], if I take nums[i]
            prev2 = prev1;
            prev1 = temp;
        }
        return prev1;
    }
}
