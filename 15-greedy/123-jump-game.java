/*
 * Jump Game: you start at index 0, and nums[i] is the longest jump allowed from index i.
 * Can you reach the last index?
 * Examples: nums = [2,3,1,1,4] -> true, nums = [3,2,1,0,4] -> false
 * n = nums.length; `i` = current index; `end` = farthest index one jump from `i` can reach.
 */
// refer NEETCODE video solution and Striver video as well
class Solution {
    /*
     * BRUTE - try every jump with recursion
     * Intuition: from index i we may jump to any index from i+1 to `end`. The end is reachable from
     *   i if it is reachable from any one of them.
     * Approach:
     *   1. dfs(i) answers: can the last index be reached from `i`?
     *   2. If `i` is the last index, return true.
     *   3. Call dfs(jump) for every jump from i+1 to `end`, and stop at the first true.
     * Dry run: nums = [3,2,1,0,4]   (x = returns false)
     *   dfs(0), can go to 1..3
     *   |-- dfs(1), can go to 2..3
     *   |   |-- dfs(2), can go to 3
     *   |   |   |-- dfs(3), nums[3] = 0, no jump      x
     *   |   |-- dfs(3)                                x
     *   |-- dfs(2), can go to 3
     *   |   |-- dfs(3)                                x
     *   |-- dfs(3)                                    x
     *   answer = false. 8 calls, and dfs(3) is solved 4 times.
     * TC: O(2^n). An index has up to n options, but jumps only go forward, so a path is an
     *     increasing list of indices: each index in between is either landed on or skipped.
     *     e.g. n = 4: {0,3}, {0,1,3}, {0,2,3}, {0,1,2,3} = 2^(n-2) paths
     *     (n^n is also an upper bound, but far too loose)
     * SC: O(n), recursion stack
     */
    public boolean canJump(int[] nums) {
        return dfs(nums, 0);
    }

    private boolean dfs(int[] nums, int i) {
        if (i == nums.length - 1) {
            return true; // reached the end index so return true
        }

        int end = Math.min(nums.length - 1, i + nums[i]); // this is the maximum end index that can be reached
        // in the array size range, we take min to avoid going out of array bounds

        // at every level my options are from i+1 to end
        // in case when nums[i] = 0, end = i and loop does not execute
        // so we return false directly
        for (int jump = i + 1; jump <= end; jump++) {
            if (dfs(nums, jump)) {
                return true;
            }
        }
        return false;
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: the recursion solves the same index again and again, so remember each result.
     * Approach:
     *   1. Same recursion as brute force.
     *   2. dp[i] = -1 not known yet, 0 cannot reach the end, 1 can reach the end.
     *   3. A failed index stores dp[i] = 0 itself. A successful index is marked by its caller
     *      (dp[jump] = 1).
     * Dry run: nums = [3,2,1,0,4], dp = [-1,-1,-1,-1,-1]
     *   dfs(0) -> dfs(1) -> dfs(2) -> dfs(3): no jump       dp = [-1,-1,-1, 0,-1]
     *   dfs(2): its only jump failed                        dp = [-1,-1, 0, 0,-1]
     *   dfs(1): jump 3, dp[3] = 0, reused                   dp = [-1, 0, 0, 0,-1]
     *   dfs(0): jumps 2 and 3, both 0, reused               dp = [ 0, 0, 0, 0,-1]
     *   answer = false
     *
     *   A true case: nums = [2,3,1,1,4]
     *   dfs(0) -> dfs(1) -> dfs(2) -> dfs(3) -> dfs(4): last index, true
     *   each caller marks the index it jumped to            dp = [-1, 1, 1, 1, 1]
     *   answer = true
     * TC: O(n^2) in the worst case, each index tries its options (up to n) only once
     * SC: O(n), the dp array and the recursion stack are both O(n)
     */
    public boolean canJump(int[] nums) {
        int[] dp = new int[nums.length];
        Arrays.fill(dp, -1);
        return dfs(nums, 0, dp);
    }

    private boolean dfs(int[] nums, int i, int[] dp){
        if(i == nums.length - 1){
            return true; // reached the end index so return true
        }

        if(dp[i] != -1){
            return (dp[i]==1)? true : false;
        }

        int end = Math.min(nums.length - 1, i+nums[i]); // this is the maximum end index that can be reached
        // in the array size range, we take min to avoid going out of array bounds

        // at every level my options are from i+1 to end
        // in case when nums[i] = 0, end = i and loop does not execute
        // so we return false directly
        for(int jump = i + 1; jump <= end; jump++){
            if(dfs(nums, jump, dp)){
                dp[jump] = 1;
                return true;
            }
        }
        dp[i] = 0;
        return false;
    }
}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: dp[i] depends only on indices to its right, so fill dp from right to left.
     * Approach:
     *   1. dp[i] = true if the last index can be reached from `i`.
     *   2. dp[n-1] = true.
     *   3. For each `i`, look for any jump with dp[jump] = true.
     * Dry run: nums = [2,3,1,1,4]   (T = true, F = false)
     *   start: dp = [F,F,F,F,T]
     *   i=3: jump 4: dp[4] = T -> dp[3] = T       dp = [F,F,F,T,T]
     *   i=2: jump 3: dp[3] = T -> dp[2] = T       dp = [F,F,T,T,T]
     *   i=1: jump 2: dp[2] = T -> dp[1] = T       dp = [F,T,T,T,T]
     *   i=0: jump 1: dp[1] = T -> dp[0] = T       dp = [T,T,T,T,T]
     *   answer = true
     *
     *   A false case: nums = [3,2,1,0,4]
     *   start: dp = [F,F,F,F,T]
     *   i=3: nums[3] = 0, no jump
     *   i=2: jump 3: F
     *   i=1: jumps 2, 3: F, F
     *   i=0: jumps 1, 2, 3: F, F, F               dp = [F,F,F,F,T]
     *   answer = false
     * TC: O(n^2) in the worst case, each index may check up to n jumps
     * SC: O(n), the dp array
     */
    public boolean canJump(int[] nums) {
        int n = nums.length;
        boolean[] dp = new boolean[n];
        // base case for bottom-up
        dp[n - 1] = true; // at n-1, I need no jumps, i.e., 0 jumps, to reach n-1. Hence, always true.

        // we explore all options(jumps) for each index
        // if there is even one true for a jump, that indicates,
        // it is possible to reach end index from there
        // hence, for every dp[jump] = true, we have dp[i] = true;
        // and we don't need to process for other jumps for same "i"
        for (int i = n - 2; i >= 0; i--) {
            int end = Math.min(n - 1, i + nums[i]); // this is the maximum end index that can be reached
            for (int jump = i + 1; jump <= end; jump++) {
                if (dp[jump]) {
                    dp[i] = true;
                    break;
                }
            }
        }
        return dp[0];
    }

}

// refer NEETCODE for all approaches
class Solution {
    /*
     * OPTIMAL - greedy, move the goal post
     * Intuition: re-imagine the problem. In the tabulation solution, instead of exploring all jumps,
     *   we only check whether one jump can reach the goal or cross it (>=). If it can, the goal post
     *   shifts to `i`, because reaching `i` is now enough.
     *   (Any jump length up to nums[i] is allowed, so reaching past the goal means we can also land
     *   exactly on it.)
     * Approach:
     *   1. `goal` starts at the last index.
     *   2. Go from right to left. If i + nums[i] >= goal, set goal = i.
     *   3. In the end, if goal == 0, we have an answer.
     * Dry run: nums = [2,3,1,1,4], goal = 4
     *   i=4: 4 + 4 = 8 >= 4 -> goal = 4
     *   i=3: 3 + 1 = 4 >= 4 -> goal = 3
     *   i=2: 2 + 1 = 3 >= 3 -> goal = 2
     *   i=1: 1 + 3 = 4 >= 2 -> goal = 1
     *   i=0: 0 + 2 = 2 >= 1 -> goal = 0  -> true
     *
     *   nums = [3,2,1,0,4], goal = 4
     *   i=4: 4 + 4 = 8 >= 4 -> goal = 4
     *   i=3: 3 + 0 = 3 <  4
     *   i=2: 2 + 1 = 3 <  4
     *   i=1: 1 + 2 = 3 <  4
     *   i=0: 0 + 3 = 3 <  4     goal stays 4 -> false
     * TC: O(n), one pass
     * SC: O(1)
     */
    public boolean canJump(int[] nums) {
        // re-imagine the problem
        // in the dp tabulation solution, instead of exploring all jumps, we check if
        // the jump is possible and it makes us reach the goal or cross it (>=)
        // we shift the goal post, that is, the endIndex we want to reach to "i"
        // in the end if the goal == 0, means, we have an answer.

        int goal = nums.length - 1; // initially, the goal is to reach the end of the array
        for (int i = nums.length - 1; i >= 0; i--) {
            if (i + nums[i] >= goal) {
                goal = i;
            }
        }
        return (goal == 0) ? true : false;
    }

}
