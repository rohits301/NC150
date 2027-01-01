/*
 * Coin Change: given coin values (each can be used any number of times), return the fewest
 * coins that add up to `amount`, or -1 if it cannot be done.
 * Example: coins = [1,3,4,5], amount = 7 -> 2 (3 + 4)
 * n = number of coins; A = amount.
 * NO GREEDY: taking the largest coin first gives 5 + 1 + 1 = 3 coins for this example, but the
 * answer is 2.
 * best(a) = fewest coins for amount a = 1 + the smallest best(a - coin) over all coins <= a.
 */
class Solution {
    /*
     * BRUTE - recursion
     * refer NEETCODE
     * STRIVER solution is 2D DP, Neetcode's solution is much simpler and straightforward.
     * Intuition: try every coin as the next coin, and solve the smaller amount that is left.
     * Approach:
     *   1. amount == 0: no coin is required, return 0.
     *   2. For every coin that is not larger than amount: 1 + dfs(amount - coin), keep the smallest.
     *   3. res = 1e9 means "not possible"; it is turned into -1 at the end.
     * Dry run: coins = [1,3,4,5], amount = 7
     *   dfs(7) tries
     *   |-- coin 1 -> dfs(6) = 2   (3 + 3)
     *   |-- coin 3 -> dfs(4) = 1   (4)
     *   |-- coin 4 -> dfs(3) = 1   (3)
     *   `-- coin 5 -> dfs(2) = 2   (1 + 1)
     *   dfs(7) = 1 + min(2, 1, 1, 2) = 2
     *   Each of these calls opens its own tree the same way, for example
     *     dfs(3): coin 1 -> dfs(2) = 2, coin 3 -> dfs(0) = 0, so dfs(3) = 1
     *   and the same amounts are solved again and again.
     *   answer = 2
     * TC: O(n^A) as an upper bound for n >= 2: up to n branches at each call, and the recursion is
     *     at most A calls deep (smallest coin = 1). With a single coin it is O(A).
     * SC: O(A), recursion stack
     */
    public int coinChange(int[] coins, int amount) {
        int minCoins = dfs(coins, amount);
        return (minCoins >= 1e9) ? -1 : minCoins;
    }

    private int dfs(int[] coins, int amount) {
        if (amount == 0) {
            return 0; // no coin is required to make amount = 0
        }

        int res = (int) 1e9; // min. number of coins
        for (int coin : coins) {
            if (amount - coin >= 0) {
                int numberOfCoins = 1 + dfs(coins, amount - coin);
                res = Math.min(res, numberOfCoins);
            }
        }
        return res;
    }
}

class Solution {
    /*
     * BETTER - memoization (top-down DP)
     * Intuition: best(a) is asked for many times, so save it.
     * Approach:
     *   1. dp[a] = stored best(a), and -1 means not computed yet.
     *   2. Same recursion with a lookup before it and a store after it.
     * Dry run: coins = [1,3,4,5], amount = 7
     *   coin 1 is tried first, so the calls go down 7 -> 6 -> 5 -> ... -> 0, and dp is filled
     *   coming back up:
     *     a     :  1  2  3  4  5  6
     *     dp[a] :  1  2  1  1  1  2
     *     for example dp[3] = min(1 + dp[2], 1 + 0) = 1   (coin 1, coin 3)
     *   back at a = 7, the other coins only read dp:
     *     coin 3: 1 + dp[4] = 2,  coin 4: 1 + dp[3] = 2,  coin 5: 1 + dp[2] = 3
     *     coin 1: 1 + dp[6] = 3
     *   dp[7] = 2 -> answer = 2
     * TC: O(n * A), for every amount all coin options are explored once
     * SC: O(A), dp array of size A + 1, plus the recursion stack (up to A deep)
     */
    public int coinChange(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, -1);

        int minCoins = dfs(coins, amount, dp);
        return (minCoins >= 1e9) ? -1 : minCoins;
    }

    private int dfs(int[] coins, int amount, int[] dp) {
        if (amount == 0) {
            return 0; // no coin is required to make amount = 0
        }

        if (dp[amount] != -1) {
            return dp[amount];
        }

        int res = (int) 1e9; // min. number of coins
        for (int coin : coins) {
            if (amount - coin >= 0) {
                res = Math.min(res, 1 + dfs(coins, amount - coin, dp));
            }
        }
        return dp[amount] = res;
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation (bottom-up DP)
     * Same TC as memoization, with less space in practice as no stack space is required.
     * Intuition: fill dp from small amounts to large ones.
     * Approach:
     *   1. dp[i] = minimum number of coins required to make amount = i.
     *   2. dp[0] = 0, every other entry starts at amount + 1, which means "not possible yet".
     *   3. Take one coin at a time, and for every amount j >= coin:
     *      dp[j] = min(dp[j], 1 + dp[j - coin]).
     * Dry run: coins = [1,3,4,5], amount = 7   (8 = amount + 1)
     *   amount:        0  1  2  3  4  5  6  7
     *   start:        [0, 8, 8, 8, 8, 8, 8, 8]
     *   after coin 1: [0, 1, 2, 3, 4, 5, 6, 7]
     *   after coin 3: [0, 1, 2, 1, 2, 3, 2, 3]
     *   after coin 4: [0, 1, 2, 1, 1, 2, 2, 2]
     *   after coin 5: [0, 1, 2, 1, 1, 1, 2, 2]
     *   answer = dp[7] = 2
     * TC: O(n * A), two nested loops
     * SC: O(A), dp array of size A + 1
     */
    public int coinChange(int[] coins, int amount) {
        // amount + 1 can stand for "not possible", instead of 1e9 or Integer.MAX_VALUE
        // assume, denomination 1 coin, so max coins required = amount.
        // hence, amount + 1 is bigger than all possible answers
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;

        // dp[i] = minimum number of coins required to make amount = i.

        // order of the below loops doesn't affect TC
        for (int i = 0; i < coins.length; i++) {
            for (int j = 1; j <= amount; j++) {
                if (j - coins[i] >= 0) {
                    dp[j] = Math.min(dp[j], 1 + dp[j - coins[i]]);
                }
            }
        }
        return (dp[amount] >= amount + 1) ? -1 : dp[amount];
    }
}
