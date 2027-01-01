/*
 * Interleaving String: can s3 be formed by merging s1 and s2, keeping the order of the characters
 * inside each of them?
 * Example: s1 = "ab", s2 = "ac", s3 = "acab" -> true   ("ac" from s2, then "ab" from s1)
 * n = s1.length(), m = s2.length()
 * i = characters used from s1, j = characters used from s2, so the next character of s3 is at i+j.
 * If n + m != s3.length() the answer is false at once. The problem is about s3 being made of all
 * of s1 and all of s2.
 */
// refer NEETCODE - code and explanation, for all solutions
class Solution {
    /*
     * BRUTE - recursion (TLE)
     * Intuition: the current character s3[i+j] may match s1[i] or s2[j]. Those are two decisions,
     *   so explore both.
     * Approach:
     *   1. If s1[i] == s3[i+j], make sure i is valid and explore this path.
     *   2. If s2[j] == s3[i+j], make sure j is valid and explore this path.
     *   3. If either path succeeds, the result is true.
     *   4. Base case: both s1 and s2 are finished, so s3 was formed successfully -> true.
     *   NOTE: we check i < s1.length() before every comparison, because i may have reached the end,
     *   and then s1[i] does not exist. Similarly for j.
     * Dry run: s1 = "ab", s2 = "ac", s3 = "acab", written as (i, j)
     *   (0,0) s3[0]='a' matches s1[0] and s2[0], try both
     *     (1,0) s3[1]='c': s1[1]='b' no, s2[0]='a' no -> false
     *     (0,1) s3[1]='c': matches s2[1]
     *       (0,2) s3[2]='a': matches s1[0]
     *         (1,2) s3[3]='b': matches s1[1]
     *           (2,2) both finished -> true
     *   answer = true
     * TC: O(2^(n+m)), up to two calls per character of s3
     * SC: O(n+m), the recursion stack
     */
    public boolean isInterleave(String s1, String s2, String s3) {
        if (s1.length() + s2.length() != s3.length()) {
            return false;
        }
        return dfs(0, 0, s1, s2, s3);
    }

    private boolean dfs(int i, int j, String s1, String s2, String s3) {
        if (i == s1.length() && j == s2.length()) {
            return true;
        }

        boolean matchS1 = false;
        if (i < s1.length() && s1.charAt(i) == s3.charAt(i + j)) {
            matchS1 = dfs(i + 1, j, s1, s2, s3);
        }

        boolean matchS2 = false;
        if (j < s2.length() && s2.charAt(j) == s3.charAt(i + j)) {
            matchS2 = dfs(i, j + 1, s1, s2, s3);
        }

        boolean res = (matchS1 || matchS2);
        return res;
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: different paths reach the same (i, j), and what is left to match is then identical.
     * Approach:
     *   1. Use int[][] dp and not boolean, because we need three states:
     *      true (1), false (0) and unvisited (-1).
     * Dry run: s1 = "ab", s2 = "ac", s3 = "acab"
     *   The calls are the ones in the brute force dry run. (1,0) is stored as false and
     *   (1,2), (0,2), (0,1), (0,0) are stored as true.
     *   final dp      j=0   j=1   j=2
     *      i=0         1     1     1
     *      i=1         0    -1     1
     *      i=2        -1    -1    -1     (2,2) is the base case and is not stored
     * TC: O(n*m), each (i, j) is computed once
     * SC: O(n*m) + O(n+m), the dp array and the recursion stack
     */
    public boolean isInterleave(String s1, String s2, String s3) {
        int n = s1.length();
        int m = s2.length();
        if (s1.length() + s2.length() != s3.length()) {
            return false;
        }

        int[][] dp = new int[n + 1][m + 1];
        for (int[] ar : dp) {
            Arrays.fill(ar, -1);
        }
        return dfs(0, 0, s1, s2, s3, dp);
    }

    private boolean dfs(int i, int j, String s1, String s2, String s3, int[][] dp) {
        if (i == s1.length() && j == s2.length()) {
            return true;
        }

        if (dp[i][j] != -1) {
            return (dp[i][j] == 1) ? true : false;
        }

        boolean matchS1 = false;
        if (i < s1.length() && s1.charAt(i) == s3.charAt(i + j)) {
            matchS1 = dfs(i + 1, j, s1, s2, s3, dp);
        }

        boolean matchS2 = false;
        if (j < s2.length() && s2.charAt(j) == s3.charAt(i + j)) {
            matchS2 = dfs(i, j + 1, s1, s2, s3, dp);
        }

        boolean res = (matchS1 || matchS2);
        dp[i][j] = (res == true) ? 1 : 0;
        return res;
    }
}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: dp[i][j] needs only dp[i+1][j] and dp[i][j+1], so fill from the end.
     * Approach:
     *   1. Same steps as any conversion to tabulation.
     *   2. The recurrence is copied as it is.
     *   3. We cannot shorten the loops to start at i = n-1 and j = m-1, because we also have to
     *      compute dp[i][m] and dp[n][j], the edge cases where one string is used up.
     *   4. Since i starts from n, s1[i] is not valid there, so the `if` checks i before comparing
     *      s1 with s3. Similarly for j = m.
     * Dry run: s1 = "ab", s2 = "ac", s3 = "acab"   (T = true, F = false)
     *               j=0 ('a')   j=1 ('c')   j=2 (s2 used up)
     *   i=0 ('a')       T           T           T
     *   i=1 ('b')       F           F           T
     *   i=2 (used up)   F           F           T      <- dp[2][2] = true is the base case
     *   Rows are filled from bottom to top, each from right to left.
     *   e.g. dp[0][0]: s1[0] = s3[0] but dp[1][0] = F; s2[0] = s3[0] and dp[0][1] = T -> T
     *   answer = dp[0][0] = true
     * TC: O(n*m), every cell is filled once
     * SC: O(n*m), the dp array
     */
    public boolean isInterleave(String s1, String s2, String s3) {
        if (s1.length() + s2.length() != s3.length()) {
            return false;
        }
        int n = s1.length();
        int m = s2.length();

        boolean[][] dp = new boolean[n + 1][m + 1];

        for (int i = n; i >= 0; i--) {
            for (int j = m; j >= 0; j--) {
                if (i == n && j == m) {
                    dp[i][j] = true; // base case
                } else {
                    boolean matchS1 = false, matchS2 = false;
                    if (i < n && s1.charAt(i) == s3.charAt(i + j)) {
                        matchS1 = dp[i + 1][j];
                    }
                    if (j < m && s2.charAt(j) == s3.charAt(i + j)) {
                        matchS2 = dp[i][j + 1];
                    }
                    dp[i][j] = (matchS1 || matchS2);
                }
            }
        }
        return dp[0][0];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two rows
     * Intuition: row i needs only row i+1 and itself.
     * Approach:
     *   1. prev -> dp[i+1], curr -> dp[i], swap after each row.
     * Dry run: s1 = "ab", s2 = "ac", s3 = "acab"   (positions are j = 0..2)
     *   i=2    curr = [F,F,T]    then swap
     *   i=1    curr = [F,F,T]    then swap
     *   i=0    curr = [T,T,T]    then swap
     *   answer = prev[0] = true
     * TC: O(n*m), every (i, j) is computed once
     * SC: O(m), two arrays of size m+1
     */
    public boolean isInterleave(String s1, String s2, String s3) {
        if (s1.length() + s2.length() != s3.length()) {
            return false;
        }
        int n = s1.length();
        int m = s2.length();

        boolean[] prev = new boolean[m+1];
        boolean[] curr = new boolean[m+1];

        for (int i = n; i >= 0; i--) {
            for (int j = m; j >= 0; j--) {
                if (i == n && j == m) {
                    curr[j] = true; // base case
                } else {
                    boolean matchS1 = false, matchS2 = false;
                    if (i < n && s1.charAt(i) == s3.charAt(i + j)) {
                        matchS1 = prev[j];
                    }
                    if (j < m && s2.charAt(j) == s3.charAt(i + j)) {
                        matchS2 = curr[j + 1];
                    }
                    curr[j] = (matchS1 || matchS2);
                }
            }
            boolean[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[0];
    }
}
