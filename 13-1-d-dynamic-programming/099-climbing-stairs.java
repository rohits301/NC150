/*
 * Climbing Stairs: there are n stairs and each move climbs 1 or 2 of them. In how many different
 * ways can you reach the top?
 * Example: n = 4 -> 5 (1+1+1+1, 1+1+2, 1+2+1, 2+1+1, 2+2)
 * ways(k) = number of ways to climb k stairs. The last move is 1 or 2 stairs, so
 * ways(k) = ways(k - 1) + ways(k - 2). This is similar to the Fibonacci number sequence.
 */
class Solution {
    /*
     * BRUTE - recurse from the ground upwards (own solution)
     * Parameterized recursion. TLE.
     * Intuition: from stair `idx` we can move to idx + 1 or idx + 2, so try both and count the
     *   paths that land exactly on n.
     * Approach:
     *   1. Start at stair 0.
     *   2. idx == n: we reached the top, count 1 way.
     *   3. idx > n: we jumped past the top, count 0.
     *   4. Otherwise add the counts from idx + 1 and idx + 2.
     * Dry run: n = 4   (dfs(idx), the number after "=" is what the call returns)
     *   dfs(0) = 5
     *   |-- dfs(1) = 3
     *   |   |-- dfs(2) = 2
     *   |   |   |-- dfs(3) = 1
     *   |   |   |   |-- dfs(4) = 1   (top)
     *   |   |   |   `-- dfs(5) = 0   (past the top)
     *   |   |   `-- dfs(4) = 1       (top)
     *   |   `-- dfs(3) = 1
     *   |       |-- dfs(4) = 1
     *   |       `-- dfs(5) = 0
     *   `-- dfs(2) = 2               (same subtree as the dfs(2) above, worked out again)
     *       |-- dfs(3) = 1
     *       |   |-- dfs(4) = 1
     *       |   `-- dfs(5) = 0
     *       `-- dfs(4) = 1
     *   answer = 5
     * TC: O(2^n), two choices at every stair. This is an upper bound; the number of calls really
     *     grows like 1.6^n, which is still exponential.
     * SC: O(n), recursion stack, at most about n calls deep
     */
    public int climbStairs(int n) {
        return dfs(0, n);
    }
    private int dfs(int idx, int n){
        if(idx == n){
            return 1;
        }
        if(idx > n){
            return 0;
        }

        int count = 0;
        count += dfs(idx+1, n);
        count += dfs(idx+2, n);
        return count;
    }
}

class Solution {
    /*
     * BRUTE - recurse from the top downwards
     * refer STRIVER DP-1 video
     * TLE.
     * Intuition: the last move onto stair n came from stair n - 1 or stair n - 2, so
     *   ways(n) = ways(n - 1) + ways(n - 2), like the Fibonacci numbers.
     * Approach:
     *   1. Base case n <= 1: return 1.
     *      Why is it 1 for n = 0? For the 0th stair we have one way - don't move.
     *   2. Otherwise return ways(n - 1) + ways(n - 2).
     * Dry run: n = 4
     *   f(4) = f(3) + f(2) = 3 + 2 = 5
     *   |-- f(3) = f(2) + f(1) = 2 + 1 = 3
     *   |   |-- f(2) = f(1) + f(0) = 1 + 1 = 2
     *   |   `-- f(1) = 1
     *   `-- f(2) = f(1) + f(0) = 1 + 1 = 2    (worked out a second time)
     *   answer = 5
     * TC: O(2^n), 2 decisions at every step (upper bound; it grows like 1.6^n)
     * SC: O(n), recursion stack
     */
    public int climbStairs(int n) {
        if (n <= 1) {
            return 1;
        }
        return climbStairs(n - 1) + climbStairs(n - 2);
    }
}

class Solution {
    /*
     * BETTER - memoization
     * refer STRIVER, DP 1
     * Intuition: the recursion above asks for the same ways(k) many times. Saving each answer
     *   avoids the unnecessary calls.
     * Approach:
     *   1. dp[k] = ways(k), and -1 means not computed yet.
     *   2. Same recursion, but return dp[k] if it is already filled, else compute and store it.
     * Dry run: n = 4, dp (index 0..4) = [-1,-1,-1,-1,-1]
     *   helper(4) needs helper(3), which needs helper(2), which needs helper(1)
     *   helper(1) = 1   (base case, not stored)
     *   helper(0) = 1   (base case, not stored)
     *   dp[2] = 1 + 1 = 2                          dp = [-1,-1, 2,-1,-1]
     *   dp[3] = dp[2] + helper(1) = 2 + 1 = 3      dp = [-1,-1, 2, 3,-1]
     *   dp[4] = dp[3] + helper(2) = 3 + 2 = 5      dp = [-1,-1, 2, 3, 5]
     *           (helper(2) is read straight from dp, no recursion)
     *   answer = 5
     * TC: O(n), each k from 2 to n is computed once, with constant work
     * SC: O(n), dp array of size n + 1, plus a recursion stack of depth about n
     */
    public int climbStairs(int n) {
        int[] dp = new int[n + 1];
        Arrays.fill(dp, -1);
        return helper(n, dp);
    }

    private int helper(int n, int[] dp) {
        if (n <= 1) {
            return 1;
        }

        if (dp[n] != -1) {
            return dp[n];
        }
        return dp[n] = helper(n - 1, dp) + helper(n - 2, dp);
    }
}

class Solution {
    /*
     * BETTER - tabulation (bottom-up)
     * refer STRIVER, DP 1
     * Intuition: dp[i] only needs the two entries before it, so fill the array from the left and
     *   drop the recursion.
     * Approach:
     *   1. dp[0] = 1 (1 way - don't move), dp[1] = 1.
     *   2. For i = 2..n: dp[i] = dp[i - 1] + dp[i - 2].
     * Dry run: n = 4
     *   start: dp = [1, 1, _, _, _]
     *   i=2: dp[2] = dp[1] + dp[0] = 1 + 1 = 2   dp = [1, 1, 2, _, _]
     *   i=3: dp[3] = dp[2] + dp[1] = 2 + 1 = 3   dp = [1, 1, 2, 3, _]
     *   i=4: dp[4] = dp[3] + dp[2] = 3 + 2 = 5   dp = [1, 1, 2, 3, 5]
     *   answer = dp[4] = 5
     * TC: O(n), one loop
     * SC: O(n), dp array of size n + 1
     */
    public int climbStairs(int n) {
        int[] dp = new int[n + 1];
        dp[0] = 1; // 1 way - don't move
        dp[1] = 1;

        for (int i = 2; i <= n; i++) {
            dp[i] = dp[i - 1] + dp[i - 2];
        }
        return dp[n];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two variables (space optimized)
     * refer STRIVER, DP 1
     * Intuition: we only need the previous two values to create the answer, hence the array is
     *   not required.
     * Approach:
     *   1. prev2 holds ways(i - 2) and prev holds ways(i - 1).
     *   2. For i = 2..n: curr = prev + prev2, then shift both one step forward.
     * Dry run: n = 4
     *   start: prev2 = 1, prev = 1
     *   i=2: curr = 1 + 1 = 2  -> prev2 = 1, prev = 2
     *   i=3: curr = 2 + 1 = 3  -> prev2 = 2, prev = 3
     *   i=4: curr = 3 + 2 = 5  -> prev2 = 3, prev = 5
     *   answer = prev = 5
     * TC: O(n), one loop
     * SC: O(1), two variables
     */
    public int climbStairs(int n) {
        int prev2 = 1; // 0th stair(ground), 1 way - don't move
        int prev = 1;

        for (int i = 2; i <= n; i++) {
            int curr = prev + prev2;
            prev2 = prev;
            prev = curr;
        }
        return prev;
    }
}
