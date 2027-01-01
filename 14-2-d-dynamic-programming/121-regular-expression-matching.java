/*
 * Regular Expression Matching: does the pattern p match the whole string s?
 * "." matches any one character, and "x*" matches zero or more copies of x.
 * Example: s = "aab", p = "c*a*b" -> true   ("c*" matches nothing, "a*" matches "aa", then "b")
 * n = s.length(), m = p.length()
 * i = position in s, j = position in p
 * match = i < n and (s[i] == p[j] or p[j] == '.')
 * If p[j+1] == '*':  zeroMatch = (i, j+2), oneOrMoreMatch = match and (i+1, j)
 * Otherwise:         match and (i+1, j+1)
 */
// refer NEETCODE - explanation and code, for all solutions. The NEETCODE video has more readable code.
class Solution {
    /*
     * BRUTE - recursion
     * Intuition: a "*" matches 0 or more characters, and we have to explore all of those choices.
     * Approach:
     *   1. Examples of what a pattern can stand for:
     *      s = "aa", p = "a*":   "a*" can stand for "", "a", "aa", "aaa", ...
     *      s = "aab", p = ".*":  ".*" can stand for any string, e.g. "", "a", "ab", "xyz", ...
     *      With a "*", it is pure regex matching: we check the preceding character ("a" in "a*"),
     *      and it can repeat 0 or more times.
     *   2. A "." can stand for any one character, so it counts as a match.
     *   3. The "*" case: we check whether the next character is "*", because a "*" always has a
     *      preceding character (given). Two choices:
     *      - Don't use it: skip the character and the "*", so j+2, and i stays the same.
     *      - The preceding character matches s[i]: move to i+1 and keep j, so the same "*" can
     *        match more characters.
     *      Either choice can succeed, so return true if zeroMatch OR oneOrMoreMatch is true.
     *   4. No "*": if the characters match, move both forward, else false.
     *   5. Base case:
     *      a) p and s are both used up -> true.
     *      b) p is used up but s is not -> false, s is not fully matched. E.g. s = "abc", p = "b*".
     *      c) s is used up but p is not: handled by the recursion itself, e.g. s = "", p = "a", or
     *         s = "b", p = "b*c". `match` is false, and j moves on until we get the answer.
     * Dry run: s = "aab", p = "c*a*b", written as (i, j)
     *   (0,0) "c*": 'a' != 'c', only zeroMatch -> (0,2)
     *     (0,2) "a*": zeroMatch -> (0,4): 'a' != 'b' -> false
     *                 oneOrMore: 'a' = 'a' -> (1,2)
     *       (1,2) "a*": zeroMatch -> (1,4): 'a' != 'b' -> false
     *                   oneOrMore -> (2,2)
     *         (2,2) "a*": zeroMatch -> (2,4): 'b' = 'b' -> (3,5)
     *           (3,5) both used up -> true
     *   answer = true
     * TC: O(2^(n+m)), up to two calls at each step
     * SC: O(n+m), the depth is at most the sum of both lengths
     * Note on the code: when zeroMatch and oneOrMoreMatch are both false, it does not return false.
     * It falls through to `if (match)` and compares the "*" as a normal character. The result is still
     * false, because s never contains '*', so the answer is right but that step is wasted. The next
     * approaches return the OR directly.
     */
    public boolean isMatch(String s, String p) {
        int n = s.length();
        int m = p.length();
        return dfs(0, 0, n, m, s, p);
    }

    private boolean dfs(int i, int j, int n, int m, String s, String p) {
        // base case
        if (i == n && j == m) {
            return true;
        }
        if (j == m) {
            return false;
        }

        boolean match = (i < n) && (s.charAt(i) == p.charAt(j) || p.charAt(j) == '.');

        // if "*"
        if (j + 1 < m && p.charAt(j + 1) == '*') {
            // 0, don't use "*"
            boolean zeroMatch = dfs(i, j + 2, n, m, s, p);
            // 1 or more, use "*"
            boolean oneOrMoreMatch = match && dfs(i + 1, j, n, m, s, p);
            if (zeroMatch || oneOrMoreMatch) {
                return true;
            }
        }

        if (match) {
            return dfs(i + 1, j + 1, n, m, s, p);
        }
        return false;
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * Intuition: the same (i, j) is reached in several ways, so store its result.
     * Approach:
     *   1. For a "*" there are only the two cases zeroMatch and oneOrMoreMatch, so return whatever
     *      their OR gives, true or false. (`if (zeroMatch || oneOrMoreMatch) return true` followed
     *      by the normal-character check is not the right form.)
     *   2. dp[i][j]: 1 = true, 0 = false, -1 = not computed.
     * Dry run: s = "aab", p = "c*a*b"
     *   The calls are the ones in the brute force dry run. Stored results:
     *     (2,4)=1, (2,2)=1, (1,4)=0, (1,2)=1, (0,4)=0, (0,2)=1, (0,0)=1
     *   final dp      j=0   j=1   j=2   j=3   j=4   j=5
     *      i=0         1    -1     1    -1     0    -1
     *      i=1        -1    -1     1    -1     0    -1
     *      i=2        -1    -1     1    -1     1    -1
     *      i=3        -1    -1    -1    -1    -1    -1     (3,5) is the base case, not stored
     * TC: O(n*m), each state is computed once
     * SC: O(n*m) + O(n+m), the dp array and the recursion stack
     */
    public boolean isMatch(String s, String p) {
        int n = s.length();
        int m = p.length();
        int[][] dp = new int[n+1][m+1];
        for(int[] ar: dp){
            Arrays.fill(ar, -1);
        }
        return dfs(0, 0, n, m, s, p, dp);
    }

    private boolean dfs(int i, int j, int n, int m, String s, String p, int[][] dp) {
        // base case
        if (i == n && j == m) {
            return true;
        }
        if (j == m) {
            return false;
        }

        if(dp[i][j] != -1){
            return (dp[i][j] == 1)? true : false;
        }
        boolean res = false;
        boolean match = (i < n) && (s.charAt(i) == p.charAt(j) || p.charAt(j) == '.');

        // if "*"
        if (j + 1 < m && p.charAt(j + 1) == '*') {
            // 0, don't use "*"
            boolean zeroMatch = dfs(i, j + 2, n, m, s, p, dp);
            // 1 or more, use "*"
            boolean oneOrMoreMatch = match && dfs(i + 1, j, n, m, s, p, dp);
            res = (zeroMatch || oneOrMoreMatch);
            dp[i][j] = (res == false)? 0: 1;
            return res;
        }

        if (match) {
            res = dfs(i + 1, j + 1, n, m, s, p, dp);
            dp[i][j] = (res == false)? 0: 1;
            return res;
        }
        res = false;
        dp[i][j] = (res == false)? 0: 1;
        return res;
    }
}

class Solution {
    /*
     * BETTER - bottom-up (tabulation)
     * Intuition: dp[i][j] needs only cells with a larger i or j, so fill from the end.
     * Approach:
     *   1. Copy the base case.
     *   2. Iterate in the opposite order of the recursion.
     *   3. Copy the recurrence.
     *   4. The answer is at the same indices as the first recursion call.
     *   5. Replace every return with continue.
     * Dry run: s = "aab", p = "c*a*b"   (T = true, F = false)
     *               j=0    j=1    j=2    j=3    j=4    j=5
     *               'c'    '*'    'a'    '*'    'b'    end
     *   i=0 'a'      T      F      T      F      F      F
     *   i=1 'a'      T      F      T      F      F      F
     *   i=2 'b'      T      F      T      F      T      F
     *   i=3 end      F      F      F      F      F      T     <- base case
     *   e.g. dp[2][4]: 'b' = 'b' -> dp[3][5] = T
     *        dp[2][2]: "a*" -> dp[2][4] = T
     *   answer = dp[0][0] = true
     * TC: O(n*m), every cell is filled once
     * SC: O(n*m), the dp array
     */
    public boolean isMatch(String s, String p) {
        int n = s.length();
        int m = p.length();
        boolean[][] dp = new boolean[n + 1][m + 1];

        // base case
        dp[n][m] = true;
        // for all cases except when `i=n`
        for (int i = 0; i < n; i++) {
            dp[i][m] = false;
        }

        for (int i = n; i >= 0; i--) {
            for (int j = m - 1; j >= 0; j--) {
                boolean match = (i < n) && (s.charAt(i) == p.charAt(j) || p.charAt(j) == '.');

                // if "*"
                if (j + 1 < m && p.charAt(j + 1) == '*') {
                    // 0, don't use "*"
                    boolean zeroMatch = dp[i][j + 2];
                    // 1 or more, use "*"
                    boolean oneOrMoreMatch = match && dp[i + 1][j];
                    dp[i][j] = (zeroMatch || oneOrMoreMatch);
                    continue;
                }

                if (match) {
                    dp[i][j] = dp[i + 1][j + 1];
                    continue;
                }
                dp[i][j] = false;
            }
        }
        return dp[0][0];
    }
}

class Solution {
    /*
     * BETTER - tabulation, shorter form
     * Intuition: same table as above.
     * Approach:
     *   1. The continue statements are replaced by splitting the logic into if-else blocks.
     *   2. The last two cases become one line: dp[i][j] = match && dp[i+1][j+1].
     * Dry run: s = "aab", p = "c*a*b"   (rows are filled from i=3 to i=0, each from j=4 to j=0)
     *               j=0    j=1    j=2    j=3    j=4    j=5
     *   i=3          F      F      F      F      F      T
     *   i=2          T      F      T      F      T      F
     *   i=1          T      F      T      F      F      F
     *   i=0          T      F      T      F      F      F
     *   Row i=2: j=4 'b' = 'b' and dp[3][5] -> T;   j=2 "a*": zeroMatch dp[2][4] = T -> T
     *   answer = dp[0][0] = true
     * TC: O(n*m), every cell is filled once
     * SC: O(n*m), the dp array
     */
    public boolean isMatch(String s, String p) {
        int n = s.length();
        int m = p.length();
        boolean[][] dp = new boolean[n + 1][m + 1];

        // base case
        dp[n][m] = true;
        // for all cases except when `i=n`
        for (int i = 0; i < n; i++) {
            dp[i][m] = false;
        }

        for (int i = n; i >= 0; i--) {
            for (int j = m - 1; j >= 0; j--) {
                boolean match = (i < n) && (s.charAt(i) == p.charAt(j) || p.charAt(j) == '.');

                // if "*"
                if (j + 1 < m && p.charAt(j + 1) == '*') {
                    // 0, don't use "*"
                    boolean zeroMatch = dp[i][j + 2];
                    // 1 or more, use "*"
                    boolean oneOrMoreMatch = match && dp[i + 1][j];
                    dp[i][j] = (zeroMatch || oneOrMoreMatch);
                } else {
                    dp[i][j] = match && dp[i+1][j+1];
                }
            }
        }
        return dp[0][0];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two rows
     * Intuition: row i depends only on row i+1 and on itself.
     * Approach:
     *   1. dp[i+1] -> prev, since i goes from n down to 0. dp[i] -> curr.
     *   2. Base cases:
     *      a) Set curr[m] = dp[i][m] for the current row: when the pattern is used up (j = m), the
     *         string must be used up too (i = n). So dp[i][m] is true only if i == n.
     *      b) `prev` starts as an imaginary row n+1 with prev[m] = true and the rest false. In the
     *         row i = n, `match` is false, so these values are never actually read.
     *   3. Swap the rows after each i.
     * Dry run: s = "aab", p = "c*a*b"   (positions are j = 0..5)
     *   i=3    curr = [F,F,F,F,F,T]    then swap
     *   i=2    curr = [T,F,T,F,T,F]    then swap
     *   i=1    curr = [T,F,T,F,F,F]    then swap
     *   i=0    curr = [T,F,T,F,F,F]    then swap
     *   answer = prev[0] = true
     * TC: O(n*m), every (i, j) is computed once
     * SC: O(m), two arrays of size m+1
     */
    public boolean isMatch(String s, String p) {
        int n = s.length();
        int m = p.length();
        boolean[] prev = new boolean[m + 1];
        boolean[] curr = new boolean[m + 1];

        // base case
        prev[m] = true;

        for (int i = n; i >= 0; i--) {
            curr[m] = (i == n); // base case
            for (int j = m - 1; j >= 0; j--) {
                boolean match = (i < n) && (s.charAt(i) == p.charAt(j) || p.charAt(j) == '.');

                // if "*"
                if (j + 1 < m && p.charAt(j + 1) == '*') {
                    // 0, don't use "*"
                    boolean zeroMatch = curr[j + 2];
                    // 1 or more, use "*"
                    boolean oneOrMoreMatch = match && prev[j];
                    curr[j] = (zeroMatch || oneOrMoreMatch);
                } else {
                    curr[j] = match && prev[j + 1];
                }
            }
            boolean[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[0];
    }
}
