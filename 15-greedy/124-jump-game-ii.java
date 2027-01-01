/*
 * Jump Game II: you start at index 0, and nums[i] is the longest jump allowed from index i.
 * Return the minimum number of jumps to reach the last index. It is guaranteed to be reachable.
 * Example: nums = [2,3,1,1,4] -> 2  (0 -> 1 -> 4)
 * n = nums.length; `end` = farthest index one jump from `i` can reach;
 * `maxValue` = a number larger than any real answer, used as "no way found yet".
 */
// refer NEETCODE for code
class Solution {
    /*
     * BRUTE - recursion (TLE)
     * Intuition: build on Jump Game I recursion. Now we need the number of jumps, so count them.
     * Approach:
     *   1. Every time we jump, we add 1 for the jump and call dfs(jump) to solve the remaining
     *      problem.
     *   2. dfs(i) gives the minimum jumps required to reach n-1 from `i`.
     *   3. Base case: when i == n-1, no more jumps are needed, so the answer is 0.
     *   4. Edge case: when nums[i] = 0, we cannot jump, so the result is `maxValue`. It does not
     *      affect the minimum when another choice is smaller. It could also be handled directly
     *      (commented code), but the loop already handles it.
     * Dry run: nums = [2,3,1,1,4]
     *   dfs(0), can go to 1..2
     *   |-- dfs(1), can go to 2..4
     *   |   |-- dfs(2), can go to 3
     *   |   |   |-- dfs(3), can go to 4
     *   |   |       |-- dfs(4) = 0        dfs(3) = 1, dfs(2) = 2
     *   |   |-- dfs(3)
     *   |   |   |-- dfs(4) = 0            dfs(3) = 1
     *   |   |-- dfs(4) = 0
     *   |       dfs(1) = min(1+2, 1+1, 1+0) = 1
     *   |-- dfs(2)
     *       |-- dfs(3)
     *           |-- dfs(4) = 0            dfs(3) = 1, dfs(2) = 2
     *   dfs(0) = min(1+dfs(1), 1+dfs(2)) = min(2, 3) = 2
     * TC: O(2^n), exponential. An index has up to n options, but jumps only go forward, so a path
     *     is an increasing list of indices: each index in between is either landed on or skipped.
     *     e.g. n = 4: {0,3}, {0,1,3}, {0,2,3}, {0,1,2,3} = 2^(n-2) paths
     * SC: O(n), recursion stack
     */
    public static final int maxValue = 1000000; // can be anything >= nums.length as max jumps can be nums.length

    public int jump(int[] nums) {
        int n = nums.length;
        return dfs(0, n, nums);
    }

    private int dfs(int i, int n, int[] nums) {
        if (i == n - 1) {
            return 0;
        }

        // if(nums[i] == 0){
        //     return maxValue;
        // }

        int end = Math.min(n - 1, i + nums[i]);

        int min = maxValue;
        for (int jump = i + 1; jump <= end; jump++) {
            int count = 1 + dfs(jump, n, nums);
            min = Math.min(min, count);
        }
        return min;
    }
}

// refer NEETCODE for code
class Solution {
    /*
     * BETTER - memoization
     * Intuition: dfs(i) always returns the same value, so calculate it once and save it.
     * Approach:
     *   1. Standard memoization: dp[i] = minimum jumps from `i`, -1 = not calculated yet.
     * Dry run: nums = [2,3,1,1,4], dp = [-1,-1,-1,-1,-1]
     *   dfs(0) -> dfs(1) -> dfs(2) -> dfs(3) -> dfs(4) = 0 (base case, not stored)
     *   dfs(3) = 1 + 0 = 1                                  dp = [-1,-1,-1, 1,-1]
     *   dfs(2) = 1 + 1 = 2                                  dp = [-1,-1, 2, 1,-1]
     *   dfs(1): jump 2 -> 1+2, jump 3 -> 1+1 (dp[3] reused), jump 4 -> 1+0
     *           min = 1                                     dp = [-1, 1, 2, 1,-1]
     *   dfs(0): jump 1 -> 1+1, jump 2 -> 1+2 (dp[2] reused)
     *           min = 2                                     dp = [ 2, 1, 2, 1,-1]
     *   answer = 2
     * TC: O(n^2) in the worst case, every index has up to n jumps and is solved once
     * SC: O(n), the dp array and the recursion stack are both O(n)
     */
    public static final int maxValue = 1000000;
    
    public int jump(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];
        Arrays.fill(dp, -1);
        return dfs(0, n, nums, dp);
    }

    private int dfs(int i, int n, int[] nums, int[] dp) {
        if (i == n - 1) {
            return 0;
        }

        // if(nums[i] == 0){
        //     return maxValue;
        // }

        if(dp[i] != -1){
            return dp[i];
        }
        int end = Math.min(n - 1, i + nums[i]);

        int min = maxValue;
        for (int jump = i + 1; jump <= end; jump++) {
            int count = 1 + dfs(jump, n, nums, dp);
            min = Math.min(min, count);
        }
        return dp[i] = min;
    }
}

// refer NEETCODE for code
class Solution {
    /*
     * BETTER - tabulation
     * Intuition: the recursion only looks to the right, so fill dp from right to left.
     * Approach:
     *   1. Copy the base case: dp[n-1] = 0.
     *   2. Iterate in the opposite order of the recursion.
     *   3. Copy the recurrence: dp[i] = min(1 + dp[jump]).
     *   4. The answer is at the same index as the first recursive call: dp[0].
     * Dry run: nums = [2,3,1,1,4], dp = [0,0,0,0,0]   (0 = initial value, dp[4] = 0 is the base case)
     *   i=3: 1+dp[4] = 1                                min 1    dp = [0,0,0,1,0]
     *   i=2: 1+dp[3] = 2                                min 2    dp = [0,0,2,1,0]
     *   i=1: 1+dp[2] = 3, 1+dp[3] = 2, 1+dp[4] = 1      min 1    dp = [0,1,2,1,0]
     *   i=0: 1+dp[1] = 2, 1+dp[2] = 3                   min 2    dp = [2,1,2,1,0]
     *   answer = 2
     * TC: O(n^2) in the worst case, every index has up to n jumps
     * SC: O(n), the dp array
     */
    public static final int maxValue = 1000000;

    public int jump(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];

        dp[n - 1] = 0;
        for (int i = n - 2; i >= 0; i--) {
            int end = Math.min(n - 1, i + nums[i]);
            int min = maxValue;
            
            for (int jump = i + 1; jump <= end; jump++) {
                int count = 1 + dp[jump];
                min = Math.min(min, count);
            }
            dp[i] = min;
        }
        return dp[0];
    }
}

// refer NEETCODE explanation
class Solution {
    /*
     * OPTIMAL - greedy / BFS over windows
     * Intuition: instead of finding all paths and taking the one with the fewest jumps, find the
     *   range of indices we can reach with each number of jumps.
     *   E.g. nums[0] = 2 -> the farthest we can go is index 2, so the range (window) is 1 to 2.
     * Approach:
     *   1. The window [left, right] holds the indices first reached with `res` jumps.
     *   2. `farthest` = the largest i + nums[i] over the window.
     *   3. The next window starts at left = right + 1 and ends at right = farthest. Add 1 to `res`.
     *   4. Stop once `right` reaches n-1.
     *   5. This works because n-1 is guaranteed to be reachable: a nums[i] = 0 is fine, some earlier
     *      index jumps over it. (Without the guarantee, `right` would stop moving forward and the
     *      loop would not end.)
     * Dry run: nums = [2,3,1,1,4]
     *   index:   0 | 1  2 | 3  4
     *   jumps:   0 |   1  |   2
     *   left=0, right=0, res=0
     *     i=0: 0+2 = 2              farthest = 2 -> left=1, right=2, res=1
     *   left=1, right=2
     *     i=1: 1+3 = 4, i=2: 2+1 = 3  farthest = 4 -> left=3, right=4, res=2
     *   right = 4 = n-1: stop -> answer = 2
     * TC: O(n). There are two nested loops, but the windows do not overlap, so each index is
     *     visited at most once (at worst n windows of length 1).
     * SC: O(1)
     */
    public int jump(int[] nums) {
        int n = nums.length;

        int left = 0, right = 0, res = 0;

        while (right < n - 1) {
            int farthest = 0;
            for (int i = left; i <= right; i++) {
                farthest = Math.max(farthest, i + nums[i]);
            }
            left = right + 1;
            right = farthest;
            res += 1;
        }
        return res;
    }
}
