/*
 * Distinct Subsequences: in how many ways can t be picked out of s as a subsequence?
 * Example: s = "baag", t = "bag" -> 2   (b, first a, g) and (b, second a, g)
 * n = s.length(), m = t.length()
 * i walks over s and j over t.
 * Recurrence: if s[i] == t[j], ways = (use s[i]: move i and j) + (skip s[i]: move i only).
 *             Otherwise, ways = skip s[i].
 * Note on int: a smaller state can be larger than an int. Addition in Java only wraps around, so the
 * final answer is still correct because the problem guarantees that it fits.
 */
// refer STRIVER DP 32, for all solutions
class Solution {
    /*
     * BRUTE - recursion (TLE)
     * Intuition: compare the characters of t with those of s, in all the different ways.
     *   E.g. s = "babgbag", t = "bag": first match the last "g" of s with the "g" of t, then match
     *   the middle "g" of s with it, and so on. We explore all possibilities, so use recursion.
     * Approach:
     *   1. DP on strings:
     *      a) Express everything in terms of indices i and j.
     *      b) Explore all possibilities: match and notMatch.
     *      c) Write the recurrence.
     *      d) Base case: when does the process stop.
     *   2. Start from i = n-1 and j = m-1.
     *   3. Two cases:
     *      a) s[i] == t[j]: either we use this character or we don't.
     *         If we use it, move both i and j.
     *         If we don't, move only i and match t[j] with some other i later.
     *      b) s[i] != t[j]: move i. Maybe a later i matches.
     *   4. Base case:
     *      a) j < 0: all characters of t have matched -> 1.
     *      b) i < 0 while t still has characters: no match -> 0.
     *   NOTE: dfs(i, j) = number of distinct subsequences of s[0..i] that are equal to t[0..j].
     * Dry run: s = "baag", t = "bag", written as (i, j)
     *   (3,2) g=g -> (2,1) + (2,2) = 2 + 0 = 2
     *     (2,1) a=a -> (1,0) + (1,1) = 1 + 1 = 2
     *       (1,0) a!=b -> (0,0) = 1
     *       (1,1) a=a  -> (0,0) + (0,1) = 1 + 0 = 1
     *         (0,0) b=b -> (-1,-1) + (-1,0) = 1 + 0 = 1
     *     (2,2) a!=g -> (1,2) -> (0,2) -> (-1,2) = 0
     *   answer = 2
     * TC: O(2^n), each call makes at most 2 calls and moves one step back in s, so depth <= n.
     *     It is not 2^(min(n,m)): for s = "aaa...a", t = "a" (m = 1) it still makes about 2n calls.
     * SC: O(n), the recursion stack, since i decreases in every call
     */
    public int numDistinct(String s, String t) {
        int n = s.length();
        int m = t.length();
        return dfs(n - 1, m - 1, s, t);
    }

    private int dfs(int i, int j, String s, String t) {
        // base case
        if (j < 0) {
            return 1;
        }
        if (i < 0) {
            return 0;
        }

        int match = 0, notMatch = 0;
        if (s.charAt(i) == t.charAt(j)) {
            match = dfs(i - 1, j - 1, s, t) + dfs(i - 1, j, s, t);
        } else {
            notMatch = dfs(i - 1, j, s, t);
        }
        return (match + notMatch);
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: two parameters, i and j, so store the results in a 2D array.
     * Approach:
     *   1. The recursion used 0-based indices with base cases at negative indices. dp cannot store
     *      negative indices, so shift every index by +1 to simulate them.
     *   2. The size becomes (n+1) x (m+1), and the first call is (n, m).
     *   3. The base cases become i == 0 and j == 0.
     *   4. The recurrence stays the same; only the character indices change to i-1 and j-1.
     * Dry run: s = "baag", t = "bag". Here (i, j) counts characters.
     *   (4,3) g=g -> (3,2) 2 + (3,3) 0 = 2
     *     (3,2) a=a -> (2,1) 1 + (2,2) 1 = 2
     *       (2,1) a!=b -> (1,1) = 1
     *       (2,2) a=a  -> (1,1) 1 + (1,2) 0 = 1      (1,1) is read from dp
     *   final dp      j=1   j=2   j=3       (row 0 and column 0 are base cases, never stored)
     *      i=1 'b'     1     0     0
     *      i=2 'a'     1     1     0        (only the cells that were asked for are filled)
     *      i=3 'a'    -1     2     0
     *      i=4 'g'    -1    -1     2
     *   answer = dp[4][3] = 2
     * TC: O(n*m), each state is computed once
     * SC: O(n*m) + O(n), the dp array and the recursion stack
     */
    public int numDistinct(String s, String t) {
        int n = s.length();
        int m = t.length();
        int[][] dp = new int[n+1][m+1];
        for(int[] ar: dp){
            Arrays.fill(ar, -1);
        }
        return dfs(n, m, s, t, dp);
    }

    private int dfs(int i, int j, String s, String t, int[][] dp) {
        // base case
        if (j == 0) {
            return 1;
        }
        if (i == 0) {
            return 0;
        }

        if(dp[i][j] != -1){
            return dp[i][j];
        }

        int match = 0, notMatch = 0;
        if (s.charAt(i - 1) == t.charAt(j - 1)) {
            match = dfs(i - 1, j - 1, s, t, dp) + dfs(i - 1, j, s, t, dp);
        } else {
            notMatch = dfs(i - 1, j, s, t, dp);
        }
        return dp[i][j] = (match + notMatch);
    }
}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: dp[i][j] needs only the row above, so fill row by row.
     * Approach (convert to tabulation):
     *   1. Copy the base cases. The order matters: dp[0][j] = 0 is set first and dp[i][0] = 1
     *      second, so that dp[0][0] ends up as 1 (an empty t can be formed in one way).
     *   2. Number of changing parameters = number of nested loops.
     *   3. Iterate in the opposite order of the recursion.
     *   4. Copy the recurrence.
     *   5. The result is at the same indices as the first recursion call.
     * Dry run: s = "baag", t = "bag"
     *              ""   b    a    g
     *        ""     1   0    0    0
     *        b      1   1    0    0
     *        a      1   1    1    0
     *        a      1   1    2    0     dp[3][2] = diagonal 1 + above 1
     *        g      1   1    2    2     dp[4][3] = diagonal 2 + above 0
     *   answer = dp[4][3] = 2
     * TC: O(n*m), every cell is filled once
     * SC: O(n*m), the dp array
     */
    public int numDistinct(String s, String t) {
        int n = s.length();
        int m = t.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int j = 0; j <= m; j++) {
            dp[0][j] = 0; // first row
        }
        for (int i = 0; i <= n; i++) {
            dp[i][0] = 1; // first column
        }

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                int match = 0, notMatch = 0;
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    match = dp[i - 1][j - 1] + dp[i - 1][j];
                } else {
                    notMatch = dp[i - 1][j];
                }
                dp[i][j] = (match + notMatch);
            }
        }
        return dp[n][m];
    }
}

class Solution {
    /*
     * OPTIMAL - two rows
     * Intuition: only rows i and i-1 are used.
     * Approach:
     *   1. curr -> dp[i], prev -> dp[i-1].
     *   2. Setting the first row to 0 is redundant, so it is removed (Java arrays start at 0).
     *   3. match and notMatch are not needed: only one of `if` and `else` runs, so assign the
     *      result to curr[j] directly.
     *   4. Swap prev and curr after the inner loop.
     * Dry run: s = "baag", t = "bag"   (positions: "", b, a, g)
     *   start         prev = [1,0,0,0]
     *   i=1 ('b')     curr = [1,1,0,0]    then swap
     *   i=2 ('a')     curr = [1,1,1,0]    then swap
     *   i=3 ('a')     curr = [1,1,2,0]    then swap
     *   i=4 ('g')     curr = [1,1,2,2]    then swap
     *   answer = prev[3] = 2
     * TC: O(n*m), every pair of positions is processed once
     * SC: O(m), two arrays of size m+1
     */
    public int numDistinct(String s, String t) {
        int n = s.length();
        int m = t.length();
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        prev[0] = 1; // base case
        curr[0] = 1; // base case

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    curr[j] = prev[j - 1] + prev[j];
                } else {
                    curr[j] = prev[j];
                }
            }
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[m];
    }
}

class Solution {
    // ???
    /*
     * OPTIMAL - one row, filled from right to left
     * Intuition: this can be trimmed further to a single array, because we rely only on the previous
     *   row. BUT, IMPORTANT: do not remove conditions or keep the loop order blindly.
     * Approach:
     *   1. prev[j] = prev[j-1] + prev[j] on a match. On a mismatch prev[j] stays as it is.
     *   2. A forward loop over j gives a WRONG ANSWER: prev[j-1] has already been updated in this
     *      row, so the line would mean dp[i][j] = dp[i][j-1] + dp[i-1][j], while we need
     *      dp[i-1][j-1] + dp[i-1][j].
     *      e.g. s = "a", t = "aa": forward gives 1, the correct answer is 0.
     *   3. Solution: use a backward loop, so prev[j-1] still holds the old row.
     *   4. Similar to the 1D array optimization of 0/1 knapsack.
     * Dry run: s = "baag", t = "bag"   (positions: "", b, a, g; j goes 3, 2, 1)
     *   start        [1,0,0,0]
     *   i=1 ('b')    j=1 matches: prev[1] = 1 + 0     -> [1,1,0,0]
     *   i=2 ('a')    j=2 matches: prev[2] = 1 + 0     -> [1,1,1,0]
     *   i=3 ('a')    j=2 matches: prev[2] = 1 + 1     -> [1,1,2,0]
     *   i=4 ('g')    j=3 matches: prev[3] = 2 + 0     -> [1,1,2,2]
     *   answer = prev[3] = 2
     * TC: O(n*m), every pair of positions is processed once
     * SC: O(m), one array of size m+1
     */
    public int numDistinct(String s, String t) {
        int n = s.length();
        int m = t.length();
        int[] prev = new int[m + 1];
        prev[0] = 1; // base case

        for (int i = 1; i <= n; i++) {
            for (int j = m; j >= 1; j--) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    prev[j] = prev[j - 1] + prev[j];
                }
            }
        }
        return prev[m];
    }
}
