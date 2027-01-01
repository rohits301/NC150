/*
 * Coin Change II: count the combinations of coins that add up to amount. Each coin may be used any
 * number of times, and the order does not matter (1+2 and 2+1 are the same combination).
 * Example: amount = 5, coins = [1,2,5] -> 4   (5, 2+2+1, 2+1+1+1, 1+1+1+1+1)
 * n = coins.length
 * i = index of a coin, target = amount still to make. The state (i, target) is the number of
 * combinations that make `target` using coins[0..i].
 * Every approach uses: ways(i, target) = take + notTake
 *   take    = ways(i, target - coins[i])   only if target >= coins[i]; stay on i, a coin can repeat
 *   notTake = ways(i-1, target)
 * Note on int: a smaller state can be larger than an int. Addition in Java only wraps around, so the
 * final answer is still correct because the problem guarantees that it fits.
 */
// refer STRIVER DP 22, for all solutions
class Solution {
    /*
     * BRUTE - recursion, take or not take
     * Intuition: this is DP on subsequences. At every coin we have two choices, take and notTake.
     * Approach:
     *   1. Coin values are >= 1 and one coin can be taken any number of times.
     *   2. Explore all possible ways:
     *      a) Express everything in terms of the index and the amount (target).
     *      b) Explore all possibilities: take and notTake.
     *      c) Add all possibilities and return.
     *   3. Start from i = n-1 and target = amount.
     *   4. take: if target >= coins[i], take coins[i] and recurse with the same index and the
     *      reduced target.
     *   5. notTake: recurse with the next index, i-1 since we start from the back, and the same target.
     *   6. Base case: at i == 0 the target can be made only if it is a multiple of coins[0].
     * Dry run: amount = 5, coins = [1,2,5], written as (i, target)
     *   (2,5) = take (2,0) + notTake (1,5) = 1 + 3 = 4
     *     (2,0) = notTake (1,0) = (0,0) = 1          one way: the single coin 5
     *     (1,5) = take (1,3) + notTake (0,5) = 2 + 1 = 3
     *       (1,3) = take (1,1) + notTake (0,3) = 1 + 1 = 2
     *         (1,1) = notTake (0,1) = 1              2 does not fit into 1
     *         (0,3) = 1                              1+1+1
     *       (0,5) = 1                                1+1+1+1+1
     *   answer = 4
     * TC: exponential, O(2^(amount + n)). Each call branches into at most 2, and one path has at most
     *     `amount` takes (every coin >= 1) and n - 1 skips.
     * SC: O(amount + n), the recursion stack
     */
    public int change(int amount, int[] coins) {
        int n = coins.length;
        return dfs(n-1, amount, n, coins);
    }

    private int dfs(int i, int target, int n, int[] coins){
        if(i == 0){
            return (target % coins[0] == 0)? 1 : 0;
        }
        
        int take = 0;
        if(target >= coins[i]){
            take = dfs(i, target - coins[i], n, coins);
        }
        int notTake = dfs(i-1, target, n, coins);

        return (take + notTake);
    }

}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: the changing parameters are the index and the amount, so store the result per pair.
     * Approach:
     *   1. Standard memoization on (i, target), with -1 meaning not computed.
     *   2. dp has size (n+1) x (amount+1). Row n is never used.
     * Dry run: amount = 5, coins = [1,2,5]
     *   The calls are the ones in the brute force dry run. Row i=0 is the base case, which returns
     *   before dp is used, so it stays -1.
     *   final dp   target:  0    1    2    3    4    5
     *      i=0 (coin 1)    -1   -1   -1   -1   -1   -1
     *      i=1 (coin 2)     1    1   -1    2   -1    3
     *      i=2 (coin 5)     1   -1   -1   -1   -1    4   <- answer = dp[2][5]
     *      i=3             -1   -1   -1   -1   -1   -1
     * TC: O(n*amount), each state is computed once
     * SC: O(n*amount) + O(n + amount), the dp array and the recursion stack
     */
    public int change(int amount, int[] coins) {
        int n = coins.length;
        int[][] dp = new int[n+1][amount+1];
        for(int[] ar: dp){
            Arrays.fill(ar, -1);
        }
        return dfs(n-1, amount, n, coins, dp);
    }

    private int dfs(int i, int target, int n, int[] coins, int[][] dp){
        // base case
        if(i == 0){
            return (target % coins[0] == 0)? 1 : 0;
        }
        
        if(dp[i][target] != -1){
            return dp[i][target];
        }
        int take = 0;
        if(target >= coins[i]){
            take = dfs(i, target - coins[i], n, coins, dp);
        }
        int notTake = dfs(i-1, target, n, coins, dp);

        return dp[i][target] = (take + notTake);
    }

}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: row i needs only row i-1 and earlier targets of row i, so fill row by row.
     * Approach:
     *   1. Copy the base case.
     *   2. Number of changing parameters = number of nested loops.
     *   3. Iterate in the opposite direction of the recursion.
     *   4. Copy the recurrence.
     *   5. The result is at the same index as the first recursion call, dp[n-1][amount].
     * Dry run: amount = 5, coins = [1,2,5]
     *   target:              0  1  2  3  4  5
     *   i=0 (coin 1)         1  1  1  1  1  1     every target is a multiple of 1
     *   i=1 (coins 1,2)      1  1  2  2  3  3     e.g. dp[1][4] = dp[1][2] 2 + dp[0][4] 1 = 3
     *   i=2 (coins 1,2,5)    1  1  2  2  3  4     dp[2][5] = dp[2][0] 1 + dp[1][5] 3 = 4
     *   answer = 4
     * TC: O(n*amount), every cell is filled once
     * SC: O(n*amount), the dp array
     */
    public int change(int amount, int[] coins) {
        int n = coins.length;
        int[][] dp = new int[n][amount + 1];

        // base case
        for (int target = 0; target <= amount; target++) {
            if (target % coins[0] == 0) {
                dp[0][target] = 1;
            }
        }

        // recurrence
        for (int i = 1; i < n; i++) {
            for (int target = 0; target <= amount; target++) {
                int take = 0;
                if (target >= coins[i]) {
                    take = dp[i][target - coins[i]];
                }
                int notTake = dp[i - 1][target];

                dp[i][target] = (take + notTake);
            }
        }
        return dp[n - 1][amount];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two rows
     * Intuition: only rows i and i-1 are used to build the result.
     * Approach:
     *   1. dp[i] -> curr and dp[i-1] -> prev.
     *   2. take reads curr (same coin again), notTake reads prev.
     *   3. Swap `prev` and `curr` after every coin.
     * Dry run: amount = 5, coins = [1,2,5]   (positions are targets 0..5)
     *   base case (coin 1)    prev = [1,1,1,1,1,1]
     *   i=1 (coin 2)          curr = [1,1,2,2,3,3]    then swap
     *   i=2 (coin 5)          curr = [1,1,2,2,3,4]    then swap
     *   answer = prev[5] = 4
     * TC: O(n*amount), every target is processed once per coin
     * SC: O(amount), two arrays of size amount+1
     */
    public int change(int amount, int[] coins) {
        int n = coins.length;
        int[] prev = new int[amount + 1];
        int[] curr = new int[amount + 1];

        // base case
        for (int target = 0; target <= amount; target++) {
            if (target % coins[0] == 0) {
                prev[target] = 1;
            }
        }

        // recurrence
        for (int i = 1; i < n; i++) {
            for (int target = 0; target <= amount; target++) {
                int take = 0;
                if (target >= coins[i]) {
                    take = curr[target - coins[i]];
                }
                int notTake = prev[target];

                curr[target] = (take + notTake);
            }
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[amount];
    }
}
