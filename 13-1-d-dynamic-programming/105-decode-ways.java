/*
 * Decode Ways: letters are encoded as 'A' -> "1", 'B' -> "2", ..., 'Z' -> "26". s holds only
 * digits. In how many ways can it be decoded?
 * Example: s = "226" -> 3 ("2 2 6" = BBF, "22 6" = VF, "2 26" = BZ)
 * n = s.length().
 * At index i:
 *   one digit:  allowed if s[i] is not '0' (a code cannot start with 0)
 *   two digits: allowed if s[i] is '1', or s[i] is '2' and s[i+1] < '7' (that is 10..26)
 * ways(i) = number of ways to decode s from index i to the end, and ways(n) = 1.
 */
class Solution {
    /*
     * BETTER - top-down memoization
     * Intuition: the first code takes 1 or 2 digits, and the rest is the same problem on a shorter
     *   string. The same suffix is reached in many ways, so save its answer.
     * Approach:
     *   1. i == n: the whole string is decoded, count 1.
     *   2. Add ways(i + 1) if one digit is allowed, and ways(i + 2) if two digits are allowed.
     *   3. dp[i] = stored ways(i), and -1 means not computed yet.
     * Dry run: s = "226", dp = [-1,-1,-1]
     *   dfs(0): '2' takes one digit -> dfs(1): '2' takes one digit -> dfs(2): '6'
     *     dfs(2): one digit -> dfs(3) = 1; no second digit left       dp = [-1,-1, 1]
     *     dfs(1): two digits "26" -> dfs(3) = 1, total 1 + 1 = 2      dp = [-1, 2, 1]
     *   dfs(0): two digits "22" -> dfs(2) = 1 (memo), total 2 + 1     dp = [ 3, 2, 1]
     *   answer = 3
     *   With a zero: s = "106": dfs(2) = 1; dfs(1) = 0 ('0' cannot start a code);
     *                dfs(0) = dfs(1) + dfs(2) for "10" = 0 + 1 = 1
     * TC: O(n), each index is solved once with constant work
     * SC: O(n), dp array and recursion stack
     */
    public int numDecodings(String s) {
        int[] dp = new int[s.length()];
        Arrays.fill(dp, -1);
        return dfs(s, 0, s.length(), dp);
    }

    private int dfs(String s, int i, int n, int[] dp) {
        if (i == n) {
            return 1;
        }
        if (dp[i] != -1) {
            return dp[i];
        }
        int res = 0;
        // cannot start with 0
        if (s.charAt(i) > '0') {
            res += dfs(s, i + 1, n, dp);
        }
        // if we have double digit, then check if it's valid
        if (i < n - 1) {
            if (s.charAt(i) == '1' ||
                    (s.charAt(i) == '2' && s.charAt(i + 1) < '7')) {
                res += dfs(s, i + 2, n, dp);
            }
        }
        dp[i] = res;
        return res;
    }
}

class Solution {
    /*
     * BETTER - bottom-up tabulation
     * refer Neetcode
     * Intuition: ways(i) needs only ways(i + 1) and ways(i + 2), so fill dp from the back.
     * Approach:
     *   1. dp[i] = the number of decodings for the substring from i to n.
     *   2. dp[n] = 1, the base case: there is only one way to decode the empty string, do nothing.
     *   3. s[i] == '0' gives 0. Otherwise add dp[i+1], and dp[i+2] if two digits are allowed.
     * Dry run: s = "226"
     *   start: dp = [_, _, _, 1]
     *   i=2: '6' -> dp[3] = 1; no second digit                 dp = [_, _, 1, 1]
     *   i=1: '2' -> dp[2] = 1, "26" allowed, + dp[3] = 1       dp = [_, 2, 1, 1]
     *   i=0: '2' -> dp[1] = 2, "22" allowed, + dp[2] = 1       dp = [3, 2, 1, 1]
     *   answer = dp[0] = 3
     * TC: O(n), one loop
     * SC: O(n), dp array of size n + 1
     */
    public int numDecodings(String s) {
        int n = s.length();
        int[] dp = new int[n + 1];
        // dp[i] = the number of decodings for substring i to n.
        dp[n] = 1; // the stopping condition (base case). For the empty substring at the end,
        // there's only one way to decode, i.e., do nothing.

        for (int i = n - 1; i >= 0; i--) {
            if (s.charAt(i) == '0') {
                dp[i] = 0;
            } else {
                dp[i] += dp[i + 1];
                if (i < n - 1) {
                    if (s.charAt(i) == '1' ||
                            s.charAt(i) == '2' && s.charAt(i + 1) < '7') {
                        dp[i] += dp[i + 2];
                    }
                }
            }
        }
        return dp[0];
    }
}

class Solution {
    /*
     * OPTIMAL - space optimized tabulation
     * refer NEETCODE
     * Intuition: we only require the previous two states.
     * Approach:
     *   1. dp = value for the current index i, dp1 = for i + 1, dp2 = for i + 2.
     *   2. Same rule as the tabulation, then shift: dp2 = dp1, dp1 = dp, dp = 0.
     * Dry run: s = "226"
     *   start: dp1 = 1, dp2 = 0
     *   i=2: dp = dp1 = 1, no second digit              -> dp2 = 1, dp1 = 1
     *   i=1: dp = dp1 = 1, "26" allowed, + dp2 = 1 -> 2 -> dp2 = 1, dp1 = 2
     *   i=0: dp = dp1 = 2, "22" allowed, + dp2 = 1 -> 3 -> dp2 = 2, dp1 = 3
     *   answer = dp1 = 3
     * TC: O(n), one loop
     * SC: O(1), a few variables
     */
    public int numDecodings(String s) {
        int n = s.length();

        int dp2 = 0; // for currentIndex + 2
        int dp1 = 1; // for currentIndex + 1, the no. of decodings for substring(n) = 1, because after s.length()-1, at s.length(), i.e., for empty string, there is only 1 way
        int dp = 0; // for currentIndex
        // dp & dp2 are placeholders

        for (int i = n - 1; i >= 0; i--) {
            if (s.charAt(i) == '0') {
                dp = 0;
            } else {
                dp += dp1;
                if (i < n - 1) {
                    if (s.charAt(i) == '1' ||
                            (s.charAt(i) == '2' && s.charAt(i + 1) < '7')) {
                        dp += dp2;
                    }
                }
            }
            dp2 = dp1;
            dp1 = dp;
            dp = 0;
        }
        return dp1; // after the last iteration, the answer is in dp1.
    }
}
