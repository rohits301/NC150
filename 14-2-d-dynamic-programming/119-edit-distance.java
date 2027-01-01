/*
 * Edit Distance: the minimum number of insert, delete and replace operations that turn word1
 * into word2.
 * Example: word1 = "horse", word2 = "ros" -> 3   (replace h with r, delete r, delete e)
 * n = word1.length(), m = word2.length()
 * i walks over word1 and j over word2.
 * On a mismatch: insert = 1 + (i, j-1), delete = 1 + (i-1, j), replace = 1 + (i-1, j-1).
 */
// refer STRIVER DP 33, for all solutions
class Solution {
    /*
     * BRUTE - recursion (TLE)
     * Intuition: it is always possible to convert word1 into word2. To find the minimum number of
     *   operations we need to explore all of them, hence recursion.
     * Approach:
     *   1. The three operations:
     *      a) Insert: i stays. The character is inserted at i+1 (hypothetically) and matches
     *         word2[j], so continue with dfs(i, j-1).
     *      b) Delete: we delete at i and match the rest of word1 with j: dfs(i-1, j).
     *      c) Replace: we replace the character at i with the matching one, then match the rest
     *         of both words: dfs(i-1, j-1).
     *   2. If the characters match, no operation is needed, return directly.
     *   3. The result is the minimum over all operations.
     *   4. Base case:
     *      a) word1 is used up: the only option is to insert the remaining j+1 characters of word2.
     *      b) word2 is used up: the only option is to delete the remaining i+1 characters of word1.
     * Dry run: word1 = "ab", word2 = "c", written as (i, j)
     *   (1,0) b!=c -> insert 1+(1,-1)=3, delete 1+(0,0)=2, replace 1+(0,-1)=2 -> 2
     *     (1,-1) = 2                                  delete "ab"
     *     (0,0) a!=c -> insert 1+(0,-1)=2, delete 1+(-1,0)=2, replace 1+(-1,-1)=1 -> 1
     *     (0,-1) = 1
     *   answer = 2 (replace one character, delete the other)
     * TC: O(3^(n+m)), three calls on a mismatch and the depth is at most n + m
     * SC: O(n+m), the recursion stack
     */
    public int minDistance(String word1, String word2) {
        int n = word1.length();
        int m = word2.length();
        return dfs(n - 1, m - 1, word1, word2);
    }

    private int dfs(int i, int j, String word1, String word2) {
        if (i < 0) {
            return j + 1;
        }
        if (j < 0) {
            return i + 1;
        }

        if (word1.charAt(i) == word2.charAt(j)) {
            return dfs(i - 1, j - 1, word1, word2);
        }

        int insert = 1 + dfs(i, j - 1, word1, word2);
        int delete = 1 + dfs(i - 1, j, word1, word2);
        int replace = 1 + dfs(i - 1, j - 1, word1, word2);

        return Math.min(insert, Math.min(delete, replace));
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: many operation orders lead to the same (i, j), so compute each pair once.
     * Approach:
     *   1. Change to 1-based dp, because i < 0 cannot be an array index.
     *   2. The first call is (n, m), and it goes down towards 0.
     *   3. String indices are reduced by 1.
     *   4. Base case: return i or j directly, no need to add 1 with 1-based indices.
     * Dry run: word1 = "horse", word2 = "ros". Here (i, j) counts characters.
     *   (5,3) e!=s -> min(1+(5,2), 1+(4,3), 1+(4,2))
     *     (4,3) s=s -> (3,2) = 2
     *       (3,2) r!=o -> min(1+(3,1), 1+(2,2), 1+(2,1)), where (2,2) = 1
     *   (4,3) = 2 gives delete = 3, the smallest, so (5,3) = 3.
     *   Values of (i, j) near the answer:  (5,2) = 4, (4,3) = 2, (4,2) = 3
     *   answer = 3
     * TC: O(n*m), each state is computed once
     * SC: O(n*m) + O(n+m), the dp array and the recursion stack
     */
    public int minDistance(String word1, String word2) {
        int n = word1.length();
        int m = word2.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int[] ar : dp) {
            Arrays.fill(ar, -1);
        }
        return dfs(n, m, word1, word2, dp);
    }

    private int dfs(int i, int j, String word1, String word2, int[][] dp) {
        if (i == 0) {
            return j;
        }
        if (j == 0) {
            return i;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
            return dp[i][j] = dfs(i - 1, j - 1, word1, word2, dp);
        }

        int insert = 1 + dfs(i, j - 1, word1, word2, dp);
        int delete = 1 + dfs(i - 1, j, word1, word2, dp);
        int replace = 1 + dfs(i - 1, j - 1, word1, word2, dp);

        return dp[i][j] = Math.min(insert, Math.min(delete, replace));
    }
}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: dp[i][j] needs only the left, upper and diagonal cells.
     * Approach:
     *   1. The base cases are copied directly for this question.
     *   2. Number of changing parameters = number of nested loops.
     *   3. Iterate in the opposite order of the recursion.
     *   4. The answer is at the same indices as the first recursion call.
     * Dry run: word1 = "horse", word2 = "ros"
     *              ""   r    o    s
     *        ""     0   1    2    3
     *        h      1   1    2    3     (h,r): replace = 1 + 0
     *        o      2   2    1    2     (o,o) match: diagonal 1
     *        r      3   2    2    2     (r,r) match: diagonal 2
     *        s      4   3    3    2     (s,s) match: diagonal 2
     *        e      5   4    4    3     (e,s): delete = 1 + 2
     *   answer = dp[5][3] = 3
     * TC: O(n*m), every cell is filled once
     * SC: O(n*m), the dp array
     */
    public int minDistance(String word1, String word2) {
        int n = word1.length();
        int m = word2.length();
        int[][] dp = new int[n + 1][m + 1];

        // base case
        for (int j = 0; j <= m; j++) {
            dp[0][j] = j;
        }
        for (int i = 0; i <= n; i++) {
            dp[i][0] = i;
        }

        // recurrence
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = dp[i-1][j-1];
                } else {
                    int insert = 1 + dp[i][j-1];
                    int delete = 1 + dp[i-1][j];
                    int replace = 1 + dp[i-1][j-1];

                    dp[i][j] = Math.min(insert, Math.min(delete, replace));
                }
            }
        }
        return dp[n][m];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two rows
     * Intuition: dp[i] depends only on dp[i-1] (and on itself), so we can space optimize.
     * Approach:
     *   1. dp[i] -> curr, dp[i-1] -> prev.
     *   2. Base cases:
     *      a) First row: every value equals j. When i = 1, `prev` stands for row 0, so prev[j] = j.
     *      b) First column: dp[i][0] = i, so curr[0] = i. Set it inside the loop, because `curr`
     *         is rewritten for every row.
     * Dry run: word1 = "horse", word2 = "ros"   (positions: "", r, o, s)
     *   start        prev = [0,1,2,3]
     *   i=1 ('h')    curr = [1,1,2,3]    then swap
     *   i=2 ('o')    curr = [2,2,1,2]    then swap
     *   i=3 ('r')    curr = [3,2,2,2]    then swap
     *   i=4 ('s')    curr = [4,3,3,2]    then swap
     *   i=5 ('e')    curr = [5,4,4,3]    then swap
     *   answer = prev[3] = 3
     * TC: O(n*m), every pair of positions is processed once
     * SC: O(m), two arrays of size m+1
     */
    public int minDistance(String word1, String word2) {
        int n = word1.length();
        int m = word2.length();
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        // base case
        for (int j = 0; j <= m; j++) {
            prev[j] = j;
        }

        // recurrence
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            for (int j = 1; j <= m; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    curr[j] = prev[j - 1];
                } else {
                    int insert = 1 + curr[j - 1];
                    int delete = 1 + prev[j];
                    int replace = 1 + prev[j - 1];

                    curr[j] = Math.min(insert, Math.min(delete, replace));
                }
            }
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[m];
    }
}
