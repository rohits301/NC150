/*
 * Burst Balloons: bursting balloon k earns left * nums[k] * right, where left and right are its
 * current neighbours (1 if there is none). Burst all of them for the most coins.
 * Example: nums = [3,1,5,8] -> 167
 * n = nums.length
 * coins = nums with an extra 1 at both ends: [1,3,1,5,8,1] (indices 0..5), to avoid edge cases.
 * (i, j) = the most coins from bursting all balloons at indices i..j, while coins[i-1] and
 * coins[j+1] are still there. k = the balloon that is burst LAST in that range.
 */
// refer STRIVER DP 51 (v. good explanation), for all solutions
class Solution {
    /*
     * BRUTE - partition recursion on the last balloon (TLE)
     * Intuition:
     *   1. The order of bursting decides the coins. Different orders give different answers,
     *      so this is partition DP.
     *   2. Suppose we choose the FIRST balloon k to burst. The subproblems (i, k-1) and (k+1, j)
     *      are then not independent, because the balloons on both sides become neighbours.
     *      E.g. [b1,b2,b3,b4,b5,b6], burst b4 first: profit = b3*b4*b5, and what remains is
     *      [b1,b2,b3] and [b5,b6]. If we burst b5 next, b3 later earns b2*b3*b6. If we burst b6
     *      instead, b3 earns b2*b3*b5. So the left part depends on the right part.
     *   3. So we think in reverse and choose the balloon that is burst LAST. E.g. nums = [3,1,5,8]
     *      with 8 last: it earns 1*8*1 (the added 1s are its neighbours). All earlier bursts on its
     *      left happen while 8 is still there, so profit for 3 is calculated with 8 in mind.
     *      E.g. [b1..b6] with b4 last: the last state is 1*b4*1, and every earlier state on the left
     *      of b4 still has b4 as its right wall, as does every state on the right as its left wall.
     *      So the two sides are independent.
     * Approach:
     *   1. profit = coins[i-1]*coins[k]*coins[j+1] + (i, k-1) + (k+1, j): this is the profit if k is
     *      burst last in i..j. Take the maximum over k.
     *   2. Base case: if i crosses j, return 0.
     *   3. A Java array cannot grow, so copy nums into an ArrayList with a 1 at both ends.
     * Dry run: nums = [3,1,5,8], coins = [1,3,1,5,8,1]
     *   (1,4), each k = the last balloon:
     *     k=1: 1*3*1 + (1,0)=0  + (2,4)=159 = 162
     *     k=2: 1*1*1 + (1,1)=3  + (3,4)=48  = 52
     *     k=3: 1*5*1 + (1,2)=30 + (4,4)=40  = 75
     *     k=4: 1*8*1 + (1,3)=159 + (5,4)=0  = 167   <- max
     *   one smaller range, (1,2), with walls coins[0]=1 and coins[3]=5:
     *     k=1: 1*3*5 + (2,2)=15 = 30
     *     k=2: 1*1*5 + (1,1)=3  = 8          -> (1,2) = 30
     * TC: exponential, O(3^n)
     * SC: O(n), the recursion stack and the coins list
     */
    public int maxCoins(int[] nums) {
        int n = nums.length;
        List<Integer> coins = new ArrayList<>();
        coins.add(1);
        for (int num : nums) {
            coins.add(num);
        }
        coins.add(1);

        return dfs(1, n, coins);
    }

    private int dfs(int i, int j, List<Integer> coins) {
        if (i > j) {
            return 0;
        }

        int max = Integer.MIN_VALUE;
        for (int k = i; k <= j; k++) {
            int profit = coins.get(i - 1) * coins.get(k) * coins.get(j + 1) +
                    dfs(i, k - 1, coins) +
                    dfs(k + 1, j, coins);

            max = Math.max(max, profit);
        }
        return max;
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: there are only about n^2 ranges (i, j), and the brute force solves them repeatedly.
     * Approach:
     *   1. Standard memoization on (i, j), with -1 meaning not computed.
     * Dry run: nums = [3,1,5,8]
     *   final dp      j=1    j=2    j=3    j=4
     *      i=1          3     30    159    167    <- answer = dp[1][4]
     *      i=2         -1     15    135    159
     *      i=3         -1     -1     40     48
     *      i=4         -1     -1     -1     40
     *   e.g. dp[2][3] (walls 3 and 8): k=2: 3*1*8 + dp[3][3]=40 -> 64
     *                                  k=3: 3*5*8 + dp[2][2]=15 -> 135
     * TC: O(n^3), about n^2 states and a loop of up to n values of k in each
     * SC: O(n^2) + O(n) + O(n), the dp array, the coins list and the recursion stack
     */
    public int maxCoins(int[] nums) {
        int n = nums.length;
        List<Integer> coins = new ArrayList<>();
        coins.add(1);
        for (int num : nums) {
            coins.add(num);
        }
        coins.add(1);

        int[][] dp = new int[n + 1][n + 1];
        for (int[] ar : dp) {
            Arrays.fill(ar, -1);
        }
        return dfs(1, n, coins, dp);
    }

    private int dfs(int i, int j, List<Integer> coins, int[][] dp) {
        if (i > j) {
            return 0;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }
        int max = Integer.MIN_VALUE;
        for (int k = i; k <= j; k++) {
            int profit = coins.get(i - 1) * coins.get(k) * coins.get(j + 1) +
                    dfs(i, k - 1, coins, dp) +
                    dfs(k + 1, j, coins, dp);

            max = Math.max(max, profit);
        }
        return dp[i][j] = max;
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation
     * Intuition: a range needs only shorter ranges: (i, k-1) ends earlier and (k+1, j) starts later.
     * Approach:
     *   1. Copy the base case.
     *   2. Number of nested loops = number of changing parameters, plus the loop over k.
     *   3. Iterate in the opposite order of the recursion: i from n down to 1, j upwards.
     *   4. Copy the recurrence.
     *   5. The answer is at the same indices as the first recursion call, dp[1][n].
     *   6. dp has size n+2, because dp[k+1][j] reads row n+1 when k = n.
     * Dry run: nums = [3,1,5,8], cells are filled in this order (i > j is skipped and stays 0)
     *   i=4:  dp[4][4] = 40
     *   i=3:  dp[3][3] = 40,  dp[3][4] = 48
     *   i=2:  dp[2][2] = 15,  dp[2][3] = 135,  dp[2][4] = 159
     *   i=1:  dp[1][1] = 3,   dp[1][2] = 30,   dp[1][3] = 159,  dp[1][4] = 167
     *   answer = dp[1][4] = 167
     * TC: O(n^3), about n^2 ranges and a loop of up to n values of k in each
     * SC: O(n^2) + O(n), the dp array and the coins list
     */
    public int maxCoins(int[] nums) {
        int n = nums.length;
        List<Integer> coins = new ArrayList<>();
        coins.add(1);
        for (int num : nums) {
            coins.add(num);
        }
        coins.add(1);

        int[][] dp = new int[n + 2][n + 2];
        for (int i = n; i >= 1; i--) {
            for (int j = 1; j <= n; j++) {
                // base case
                if (i > j) {
                    continue;
                }
                // recurrence
                int max = Integer.MIN_VALUE;
                for (int k = i; k <= j; k++) {
                    int profit = coins.get(i - 1) * coins.get(k) * coins.get(j + 1) +
                            dp[i][k - 1] +
                            dp[k + 1][j];

                    max = Math.max(max, profit);
                }
                dp[i][j] = max;
            }
        }
        return dp[1][n];
    }

}
