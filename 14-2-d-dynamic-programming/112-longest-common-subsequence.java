/*
 * Longest Common Subsequence: return the length of the longest subsequence that both strings have.
 * A subsequence keeps the order of the characters but may skip some of them.
 * Example: text1 = "acd", text2 = "ced" -> 2 ("cd")
 * n = text1.length(), m = text2.length()
 * i is an index into text1 and j is an index into text2.
 */
// refer STRIVER for all solutions
class Solution {
    /*
     * BRUTE - recursion on two indices
     * Intuition: listing all subsequences of both strings and comparing them is not feasible. So
     *   build the common subsequence while comparing, using indices instead of new strings.
     * Approach:
     *   1. We need two indices, one for each string. dfs(i, j) = LCS of text1[0..i] and text2[0..j].
     *   2. We start from the back. Starting from the front works too, there is no special reason.
     *   3. Match -> 1 + the LCS of the rest of both strings.
     *   4. No match -> maximum of (i-1, j) and (i, j-1), so that both possibilities are considered.
     *   5. Base case: no string left to compare, i < 0 or j < 0 -> 0.
     * Dry run: text1 = "acd", text2 = "ced", written as (i,j)
     *   (2,2) d=d -> 1 + (1,1) = 1 + 1 = 2
     *     (1,1) c!=e -> max((0,1), (1,0)) = max(0, 1) = 1
     *       (0,1) a!=e -> max((-1,1), (0,0)) = 0
     *         (-1,1) = 0                      no text1 left
     *         (0,0) a!=c -> max((-1,0), (0,-1)) = 0
     *       (1,0) c=c -> 1 + (0,-1) = 1 + 0 = 1
     *   answer = 2
     * TC: O(2^(n+m)), a mismatch makes two calls and each call removes at least one character
     * SC: O(n + m), maximum depth of the recursion
     */
    public int longestCommonSubsequence(String text1, String text2) {
        int n = text1.length();
        int m = text2.length();
        return dfs(n-1, m-1, text1, text2);
    }

    private int dfs(int i, int j, String text1, String text2){
        // base case
        // for -ve indices,cannot compare strings, hence, lcs = 0
        if(i < 0 || j < 0){
            return 0;
        }

        // every call returns the lcs of text1[0..i] & text2[0..j]
        if(text1.charAt(i) == text2.charAt(j)){
            return 1 + dfs(i-1, j-1, text1, text2);
        }

        // the split call
        return Math.max(dfs(i-1, j, text1, text2), dfs(i, j-1, text1, text2));
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: the same (i, j) pair is reached through different branches, so compute it once.
     * Approach:
     *   1. Same recursion as above.
     *   2. dp[i][j] = LCS of text1[0..i] and text2[0..j], and -1 means not computed yet.
     * Dry run: text1 = "acd", text2 = "ced"
     *   The calls are the same as in the brute force dry run, because this small example never asks
     *   for the same pair twice. In longer strings it does, and the stored value is returned.
     *   final dp          c    e    d
     *              a      0    0   -1
     *              c      1    1   -1
     *              d     -1   -1    2      <- answer = dp[2][2] = 2
     * TC: O(n*m), each of the n*m pairs is computed once
     * SC: O(n*m) + O(n+m), the dp array and the recursion stack
     */
    public int longestCommonSubsequence(String text1, String text2) {
        int n = text1.length();
        int m = text2.length();
        int[][] dp = new int[n][m];
        for(int[] ar: dp){
            Arrays.fill(ar, -1);
        }
        return dfs(n-1, m-1, text1, text2, dp);
    }

    private int dfs(int i, int j, String text1, String text2, int[][]dp){
        // base case
        // for -ve indices,cannot compare strings, hence, lcs = 0
        if(i < 0 || j < 0){
            return 0;
        }

        if(dp[i][j] != -1){
            return dp[i][j];
        }
        // every call returns the lcs of text1[0..i] & text2[0..j]
        if(text1.charAt(i) == text2.charAt(j)){
            return dp[i][j] = 1 + dfs(i-1, j-1, text1, text2, dp);
        }

        // the split call
        return dp[i][j] = Math.max(dfs(i-1, j, text1, text2, dp), dfs(i, j-1, text1, text2, dp));
    }
}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: dp[i][j] needs only the cell above, the cell on the left and the diagonal one.
     * Approach:
     *   1. The base case of the recursion was for negative indices.
     *   2. An array has no negative indices, so simulate them by shifting the indices one to the right.
     *   3. So dp[i][j] = LCS of the first i characters of text1 and the first j of text2, and the
     *      strings are considered from 1 to n and 1 to m.
     *   4. The base case becomes row 0 and column 0 of dp, which are 0.
     *   5. Match -> 1 + diagonal. No match -> max(above, left).
     * Dry run: text1 = "acd", text2 = "ced"
     *                 ""   c    e    d
     *           ""     0   0    0    0
     *           a      0   0    0    0     a matches nothing
     *           c      0   1    1    1     c=c: 1 + diagonal 0
     *           d      0   1    1    2     d=d: 1 + diagonal dp[2][2] = 1
     *   answer = dp[n][m] = 2, where the entire strings are considered
     * TC: O(n*m), every cell is filled once
     * SC: O(n*m), the dp array
     */
    public int longestCommonSubsequence(String text1, String text2) {
        int n = text1.length();
        int m = text2.length();
        int[][] dp = new int[n + 1][m + 1];

        for (int i = 0; i <= n; i++) {
            dp[i][0] = 0;
        }
        for (int j = 0; j <= m; j++) {
            dp[0][j] = 0;
        }

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        // the answer will be on dp[n][m] where we consider the entire string
        return dp[n][m];
    }

}

class Solution {
    /*
     * OPTIMAL - tabulation with two rows
     * Intuition: only the previous row is needed, so keep two rows of size m+1.
     * Approach:
     *   1. When text1[i] == text2[j], the answer builds on dp[i-1][j-1].
     *      When they differ, it is max(dp[i-1][j], dp[i][j-1]).
     *   2. So besides the current row we only track dp[i-1], the previous row.
     *      current row -> curr[], previous row -> prev[]
     *   3. Swap the two arrays after each row.
     * Dry run: text1 = "acd", text2 = "ced"   (positions: "", c, e, d)
     *                  prev          curr after the row
     *   start          [0,0,0,0]
     *   i=1 ('a')      [0,0,0,0]     [0,0,0,0]
     *   i=2 ('c')      [0,0,0,0]     [0,1,1,1]
     *   i=3 ('d')      [0,1,1,1]     [0,1,1,2]
     *   After the last swap `prev` is [0,1,1,2], so the answer is prev[m] = 2.
     * TC: O(n*m), every pair of positions is processed once
     * SC: O(m), two arrays of size m+1
     */
    public int longestCommonSubsequence(String text1, String text2) {
        int n = text1.length();
        int m = text2.length();
        int[] prev = new int[m+1];
        int[] curr = new int[m+1];
        // building upon the tabulation solution
        // we need only previous row for the answer
        // when text1[i] == text2[j] -> dp[i-1][j-1] has the ans.
        // when text1[i] != text2[j] -> max(dp[i-1][j], dp[i][j-1]) has the ans.
        // so we need track of only dp[i-1] i.e. previous row
        // number of columns = m in our case
        // current row -> curr[], previous row -> prev[]
        
        // base case, the previous row is 0 (similar to -ve indices)
        // below code is not required as JAVA has 0 as default value in arrays
        // for (int j = 0; j <= m; j++) {
        //     prev[j] = 0;
        //     curr[j] = 0;
        // }

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    curr[j] = 1 + prev[j - 1]; // prev is already i-1
                } else {
                    curr[j] = Math.max(prev[j], curr[j - 1]);
                }
            }
            // VERY IMP. STEP
            // SWAP the arrays, do not just assign prev = curr.
            // Striver codes in C++, where prev = curr copies the vector. In Java it copies only the
            // reference, so both names would point to the same array.
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        // the answer will be in prev[m] as after the last iteration
        // prev holds the most recent ans.
        return prev[m];
    }

}
