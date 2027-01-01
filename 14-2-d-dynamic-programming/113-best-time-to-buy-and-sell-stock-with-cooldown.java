/*
 * Best Time to Buy and Sell Stock with Cooldown: trade as many times as you like, hold at most one
 * share, and after selling you cannot buy on the next day. Return the maximum profit.
 * Example: prices = [1,2,3,0,2] -> 3 (buy 1, sell 2, cooldown, buy 0, sell 2)
 * n = prices.length
 * i = current day. buy = 1 means we may buy today (we hold nothing), buy = 0 means we hold a share
 * and may sell it.
 * This is like Stock II (LC. 122), except that after a sell we continue from i+2, not i+1:
 *   buy = 1: max(-prices[i] + (i+1, 0),  (i+1, 1))     buy, or skip the day
 *   buy = 0: max( prices[i] + (i+2, 1),  (i+1, 0))     sell, or skip the day
 */
// refer STRIVER - DP39, for all solutions
class Solution {
    /*
     * BRUTE - recursion (TLE)
     * Intuition: every day we either act or skip, so try both.
     * Approach:
     *   1. Same approach as Stock II (LC. 122).
     *   2. Change: after a sell we cannot buy on i+1 because of the cooldown, but we can from i+2.
     *   3. Base case: i can now reach prices.length + 1 because of i+2, hence the check is i >= n.
     *   4. In the base case the profit is 0, as we cannot buy or sell.
     * Dry run: prices = [1,3,2], written as (i, buy)
     *   (0,1) = max(-1 + (1,0)=3, (1,1)=0) = 2
     *     (1,0) = max(3 + (3,1)=0, (2,0)=2) = 3          sell at 3, or keep holding
     *       (2,0) = max(2 + (4,1)=0, (3,0)=0) = 2
     *     (1,1) = max(-3 + (2,0)=2, (2,1)=0) = 0
     *       (2,1) = max(-2 + (3,0)=0, (3,1)=0) = 0
     *   answer = 2 (buy at 1, sell at 3). (2,0) is computed twice.
     * TC: O(2^n), up to two calls per day
     * SC: O(n), the recursion stack
     */
    public int maxProfit(int[] prices) {
        return dfs(0, 1, prices);
    }

    private int dfs(int i, int buy, int[] prices) {
        if (i >= prices.length) {
            return 0;
        }

        int profit = 0;
        if (buy == 1) {
            profit = Math.max(-prices[i] + dfs(i + 1, 0, prices),
                                0 + dfs(i + 1, 1, prices));
        } else {
            profit = Math.max(prices[i] + dfs(i + 2, 1, prices),
                                0 + dfs(i + 1, 0, prices));
        }
        return profit;
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: there are only n * 2 different (i, buy) states, so store each result before returning.
     * Approach:
     *   1. Same recursion, with dp[i][buy] = -1 meaning not computed yet.
     *   2. Profits are never negative, so -1 cannot be a real value.
     * Dry run: prices = [1,2,3,0,2]
     *   final dp       buy=0   buy=1
     *      i=0           4       3     <- answer = dp[0][1]
     *      i=1           4       2
     *      i=2           3       2
     *      i=3           2       2
     *      i=4           2       0
     *      i=5, 6       -1      -1     returned by the base case, never stored
     *   dp[i][0] can be larger than dp[i][1], because we already own a share that we can sell.
     * TC: O(n), n * 2 states with O(1) work each
     * SC: O(n), the dp table of size (n+2) * 2 and the recursion stack
     */
    public int maxProfit(int[] prices) {
        int n = prices.length;
        int[][] dp = new int[n+2][2];
        for(int[] ar: dp){
            Arrays.fill(ar, -1);
        }
        return dfs(0, 1, prices, dp);
    }

    private int dfs(int i, int buy, int[] prices, int[][] dp) {
        if (i >= prices.length) {
            return 0;
        }

        if(dp[i][buy] != -1){
            return dp[i][buy];
        }

        int profit = 0;
        if (buy == 1) {
            profit = Math.max(-prices[i] + dfs(i + 1, 0, prices, dp),
                                0 + dfs(i + 1, 1, prices, dp));
        } else {
            profit = Math.max(prices[i] + dfs(i + 2, 1, prices, dp),
                                0 + dfs(i + 1, 0, prices, dp));
        }
        return dp[i][buy] = profit;
    }
}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: day i depends only on days i+1 and i+2, so fill from the last day backwards.
     * Approach (convert the recursion to tabulation):
     *   1. Copy the base case.
     *   2. Number of states/parameters = number of nested loops.
     *   3. Iterate in the opposite direction of the recursion.
     *   4. Copy the recurrence.
     *   5. The answer is at the indices of `dp` that match the first recursion call, dp[0][1].
     *   Note: Java arrays are 0 by default, so the base case needs no explicit assignment.
     * Dry run: prices = [1,2,3,0,2]   (rows i=5 and i=6 are all 0)
     *   day  price   dp[i][0] = max(price + dp[i+2][1], dp[i+1][0])   dp[i][1] = max(-price + dp[i+1][0], dp[i+1][1])
     *   i=4    2     max(2+0, 0) = 2                                  max(-2+0, 0) = 0
     *   i=3    0     max(0+0, 2) = 2                                  max(-0+2, 0) = 2
     *   i=2    3     max(3+0, 2) = 3                                  max(-3+2, 2) = 2
     *   i=1    2     max(2+2, 3) = 4                                  max(-2+3, 2) = 2
     *   i=0    1     max(1+2, 4) = 4                                  max(-1+4, 2) = 3
     *   answer = dp[0][1] = 3
     * TC: O(n), n * 2 cells
     * SC: O(n), the dp table of size (n+2) * 2
     */
    public int maxProfit(int[] prices) {
        int n = prices.length;
        int[][] dp = new int[n + 2][2];

        for (int i = n - 1; i >= 0; i--) {
            for (int buy = 0; buy <= 1; buy++) {
                int profit = 0;
                if (buy == 1) {
                    profit = Math.max(-prices[i] + dp[i + 1][0],
                                        0 + dp[i + 1][1]);
                } else {
                    profit = Math.max(prices[i] + dp[i + 2][1],
                                        0 + dp[i + 1][0]);
                }
                dp[i][buy] = profit;
            }
        }

        return dp[0][1];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two previous days
     * Intuition: we depend only on days i+1 and i+2, so keep just those and the current day.
     * Approach:
     *   1. curr -> day i, prev1 -> day i+1, prev2 -> day i+2, each of size 2 (buy = 0 and 1).
     *   2. Replace dp[i] -> curr, dp[i+1] -> prev1, dp[i+2] -> prev2.
     *   3. Move the arrays along after the inner loop, because by then both buy and sell have been
     *      computed for the current day.
     * Dry run: prices = [1,2,3,0,2]   (each pair is [buy=0, buy=1])
     *   day   price   prev1 (i+1)   prev2 (i+2)   curr (i)
     *   i=4     2       [0,0]         [0,0]        [2,0]
     *   i=3     0       [2,0]         [0,0]        [2,2]
     *   i=2     3       [2,2]         [2,0]        [3,2]
     *   i=1     2       [3,2]         [2,2]        [4,2]
     *   i=0     1       [4,2]         [3,2]        [4,3]
     *   answer = prev1[1] = 3
     * TC: O(n), one pass over the days
     * SC: O(1), three arrays of size 2
     */
    public int maxProfit(int[] prices) {
        int n = prices.length;
        int[] prev2 = new int[2]; // i+2
        int[] prev1 = new int[2]; // i+1

        for (int i = n - 1; i >= 0; i--) {
            int[] curr = new int[2]; // i
            for (int buy = 0; buy <= 1; buy++) {
                int profit = 0;
                if (buy == 1) {
                    profit = Math.max(-prices[i] + prev1[0],
                            0 + prev1[1]);
                } else {
                    profit = Math.max(prices[i] + prev2[1],
                            0 + prev1[0]);
                }
                curr[buy] = profit;
            }
            // swap -> prev2 becomes prev1, prev1 becomes curr
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1[1];
    }
}
