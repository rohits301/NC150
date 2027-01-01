/*
 * Min Cost Climbing Stairs: cost[i] is paid when you step off stair i, and then you climb 1 or 2
 * stairs. You may start at stair 0 or stair 1. What is the least total cost to reach the top,
 * which is just past the last stair (index n)?
 * Example: cost = [10,15,30,5,40] -> 20 (start at 1: pay 15, go to 3: pay 5, go to the top)
 * n = cost.length.
 */
class Solution {
    /*
     * BRUTE - try every path. TLE.
     * refer NEETCODE
     * Intuition: at every index we have two choices, take 1 step or 2 steps. So we try out all
     *   possibilities and proceed with whichever is the minimum of the two.
     * Approach:
     *   1. dfs(i) = cheapest cost to get from stair i to the top.
     *   2. Base case: `i >= cost.length`, return 0. We stop at `cost.length`, but since we can take
     *      two steps, we can reach one more than `cost.length` also.
     *   3. Otherwise dfs(i) = cost[i] + min(dfs(i + 1), dfs(i + 2)).
     *   4. Answer = min(dfs from 0, dfs from 1), since both 0 and 1 can be starting points.
     * Dry run: cost = [10,15,30,5,40]   (dfs(5) and dfs(6) are at or past the top: 0)
     *   dfs(0) = 10 + min(20, 35) = 30
     *   |-- dfs(1) = 15 + min(35, 5) = 20
     *   |   |-- dfs(2) = 30 + min(5, 40) = 35
     *   |   |   |-- dfs(3) = 5 + min(40, 0) = 5
     *   |   |   |   |-- dfs(4) = 40 + min(0, 0) = 40
     *   |   |   |   `-- dfs(5) = 0
     *   |   |   `-- dfs(4) = 40
     *   |   `-- dfs(3) = 5        (worked out again)
     *   `-- dfs(2) = 35           (worked out again)
     *   dfs(1) = 20               (the second starting point, worked out again)
     *   answer = min(30, 20) = 20
     * TC: O(2^n), two choices at every stair (upper bound; the calls grow like 1.6^n)
     * SC: O(n), recursion stack
     */
    public int minCostClimbingStairs(int[] cost) {
        return Math.min(dfs(cost, 0), dfs(cost, 1));
    }

    private int dfs(int[] cost, int i){
        if(i >= cost.length){
            return 0;
        }

        int minCost = 0;
        minCost += cost[i] + Math.min(dfs(cost, i + 1), dfs(cost, i + 2));
        return minCost; 
    }
}

class Solution {
    /*
     * BETTER - memoization
     * refer NEETCODE
     * Intuition: the same recursion, just use an array to store the results so that every stair is
     *   solved once.
     * Approach:
     *   1. The recursion, base case and answer are the same as in the brute force.
     *   2. dp[i] = stored result of dfs(i), and -1 means not computed yet.
     *   3. dp1 is used for the start at stair 0 and dp2 for the start at stair 1.
     * Dry run: cost = [10,15,30,5,40], dp1 (index 0..5) = [-1,-1,-1,-1,-1,-1]
     *   dfs(0) goes down through dfs(1), dfs(2), dfs(3), dfs(4); values are stored coming back up
     *     dp1[4] = 40 + min(0, 0) = 40     dp1 = [-1,-1,-1,-1,40,-1]
     *     dp1[3] =  5 + min(40, 0) = 5     dp1 = [-1,-1,-1, 5,40,-1]
     *     dp1[2] = 30 + min(5, 40) = 35    dp1 = [-1,-1,35, 5,40,-1]   (dfs(4) read from dp1)
     *     dp1[1] = 15 + min(35, 5) = 20    dp1 = [-1,20,35, 5,40,-1]   (dfs(3) read from dp1)
     *     dp1[0] = 10 + min(20, 35) = 30   dp1 = [30,20,35, 5,40,-1]   (dfs(2) read from dp1)
     *   dfs(1) with dp2 fills dp2[1..4] = [20,35,5,40] the same way and returns 20
     *   answer = min(30, 20) = 20
     * TC: O(n), each stair is computed once in dp1 and at most once in dp2
     * SC: O(n), two dp arrays of size n + 1, plus the recursion stack of depth about n
     */
    public int minCostClimbingStairs(int[] cost) {
        int[] dp1 = new int[cost.length + 1];
        int[] dp2 = new int[cost.length + 1];
        Arrays.fill(dp1, -1);
        Arrays.fill(dp2, -1);

        return Math.min(dfs(cost, 0, dp1), dfs(cost, 1, dp2));
    }

    private int dfs(int[] cost, int i, int[] dp){
        if(i >= cost.length){
            return 0;
        }

        if(dp[i] != -1){
            return dp[i];
        }

        int minCost = 0;
        minCost += cost[i] + Math.min(dfs(cost, i + 1, dp), dfs(cost, i + 2, dp));
        return dp[i] = minCost;
    }
}

class Solution {
    /*
     * BETTER - tabulation (bottom-up)
     * refer NEETCODE
     * Intuition: build upon the recursion, but fill the answers backwards from the top.
     * Approach:
     *   1. The base case is when we reach either `n`, or `n+1` in case of two steps:
     *      dp[n] = 0, dp[n+1] = 0 (don't move, no cost for standing on the top).
     *   2. Build backwards. dp[i] = cost of getting from stair i to the top,
     *      so dp[i] = cost[i] + min(dp[i+1], dp[i+2]),
     *      i.e., the cost of the ith step + the minimum cost after 1 step or 2 steps.
     *   3. Answer = min(dp[0], dp[1]) because we can start from 0 or 1.
     * Dry run: cost = [10,15,30,5,40], n = 5, dp has indexes 0..6
     *   start: dp = [ _, _, _, _, _, 0, 0]
     *   i=4: dp[4] = 40 + min(0, 0)   = 40    dp = [ _, _, _, _,40, 0, 0]
     *   i=3: dp[3] =  5 + min(40, 0)  = 5     dp = [ _, _, _, 5,40, 0, 0]
     *   i=2: dp[2] = 30 + min(5, 40)  = 35    dp = [ _, _,35, 5,40, 0, 0]
     *   i=1: dp[1] = 15 + min(35, 5)  = 20    dp = [ _,20,35, 5,40, 0, 0]
     *   i=0: dp[0] = 10 + min(20, 35) = 30    dp = [30,20,35, 5,40, 0, 0]
     *   answer = min(dp[0], dp[1]) = min(30, 20) = 20
     * TC: O(n), one loop
     * SC: O(n), dp array of size n + 2
     */
    public int minCostClimbingStairs(int[] cost) {
        int n = cost.length;
        int[] dp = new int[n + 2];
        dp[n] = 0;
        dp[n + 1] = 0;
        
        for(int i=n-1; i >= 0; i--){
            dp[i] = cost[i] + Math.min(dp[i + 1], dp[i + 2]);
        }

        return Math.min(dp[0], dp[1]);
    }
}

class Solution {
    /*
     * OPTIMAL - space optimized
     * refer NEETCODE
     * Intuition: build upon the tabulation. Each value uses only the last two, so we only need to
     *   track `prev` and `prev2` like Fibonacci, and the array is not required.
     * Approach:
     *   1. We iterate from the back, because the answer for the later part is calculated first.
     *   2. temp = cost[i] + min(prev, prev2), then shift: prev2 = prev, prev = temp.
     *   3. Answer = min(prev, prev2), the equivalent of dp[0] and dp[1].
     * Dry run: cost = [10,15,30,5,40]
     *   start: prev = 0, prev2 = 0
     *   i=4: temp = 40 + min(0, 0)   = 40  -> prev = 40, prev2 = 0
     *   i=3: temp =  5 + min(40, 0)  = 5   -> prev = 5,  prev2 = 40
     *   i=2: temp = 30 + min(5, 40)  = 35  -> prev = 35, prev2 = 5
     *   i=1: temp = 15 + min(35, 5)  = 20  -> prev = 20, prev2 = 35
     *   i=0: temp = 10 + min(20, 35) = 30  -> prev = 30, prev2 = 20
     *   answer = min(30, 20) = 20
     * TC: O(n), one loop
     * SC: O(1), a few variables
     */
    public int minCostClimbingStairs(int[] cost) {
        int n = cost.length;
        int prev = 0; // dp[i+1]
        int prev2 = 0; // dp[i+2]
        
        for(int i = n - 1; i >= 0; i--){
            int temp = cost[i] + Math.min(prev, prev2);
            prev2 = prev;
            prev = temp;
        }

        return Math.min(prev, prev2);
    }
}
