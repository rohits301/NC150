/*
 * Valid Parenthesis String: `s` has '(', ')' and '*'. A '*' can be '(', ')' or empty.
 * Can `s` be a valid parenthesis string?
 * Examples: s = "(*))" -> true, s = "**(" -> false
 * n = s.length(); `i` = current index; `count` = number of '(' still open.
 */
// refer STRIVER
class Solution {
    /*
     * BRUTE - try all three meanings of every '*'
     * Intuition: keep the number of open brackets. '(' adds 1, ')' removes 1, and for '*' we try
     *   all three choices.
     * Approach:
     *   1. dfs(i, count) answers: can s from index `i` be valid with `count` brackets open?
     *   2. If count < 0, a ')' has no '(' before it: return false.
     *   3. If i == n, return true only if count == 0.
     *   4. '(' -> dfs(i+1, count+1), ')' -> dfs(i+1, count-1).
     *   5. '*' -> true if any of count+1 ('('), count-1 (')') or count (empty) works.
     * Dry run: s = "**("   (dfs(i, count), x = false)
     *   dfs(0,0) '*'
     *   |-- dfs(1,1) '*'
     *   |   |-- dfs(2,2) '(' -> dfs(3,3)   x
     *   |   |-- dfs(2,0) '(' -> dfs(3,1)   x
     *   |   |-- dfs(2,1) '(' -> dfs(3,2)   x
     *   |-- dfs(1,-1)                      x
     *   |-- dfs(1,0) '*'
     *       |-- dfs(2,1) '(' -> dfs(3,2)   x
     *       |-- dfs(2,-1)                  x
     *       |-- dfs(2,0) '(' -> dfs(3,1)   x
     *   answer = false. dfs(2,1) and dfs(2,0) are solved twice.
     * TC: O(3^n), 3 choices whenever we meet a '*'
     * SC: O(n), recursion stack
     */
    public boolean checkValidString(String s) {
        int n = s.length();
        return dfs(0, 0, s, n);
    }

    private boolean dfs(int i, int count, String s, int n) {
        if (count < 0) {
            // closing bracket came before opening, or '*' as ')' made count negative
            return false;
        }
        if (i == n) {
            // Reached end of string, valid if all open brackets are closed
            return (count == 0);
        }

        boolean res = false; // Stores the result for the current path

        if (s.charAt(i) == '(') {
            res = dfs(i + 1, count + 1, s, n);
        } else if (s.charAt(i) == ')') {
            res = dfs(i + 1, count - 1, s, n);
        } else { // s.charAt(i) == '*'
            // Explore three possibilities for '*'
            res = dfs(i + 1, count + 1, s, n) || // '*' as '('
                  dfs(i + 1, count - 1, s, n) || // '*' as ')'
                  dfs(i + 1, count, s, n);      // '*' as empty
        }

        return res;
    }
}

// refer STRIVER
class Solution {
    /*
     * BETTER - memoization
     * Intuition: the result depends only on (i, count), so save it.
     * Approach:
     *   1. Same recursion as brute force.
     *   2. dp[i][count] = -1 not calculated, 0 false, 1 true.
     * Dry run: s = "**("
     *   dfs(0,0) -> dfs(1,1)
     *     dfs(2,2) = false -> dp[2][2] = 0
     *     dfs(2,0) = false -> dp[2][0] = 0
     *     dfs(2,1) = false -> dp[2][1] = 0       so dp[1][1] = 0
     *   dfs(1,-1): count < 0, false
     *   dfs(1,0)
     *     dfs(2,1): dp[2][1] = 0, reused
     *     dfs(2,-1): false
     *     dfs(2,0): dp[2][0] = 0, reused         so dp[1][0] = 0
     *   dp[0][0] = 0 -> false
     * TC: O(n^2), there are about n * n states (i, count), each solved once with at most 3 calls
     * SC: O(n^2), the dp array, plus O(n) recursion stack
     */
    public boolean checkValidString(String s) {
        int n = s.length();
        int[][] dp = new int[n + 1][n + 1];
        for (int[] ar : dp) {
            Arrays.fill(ar, -1);
        }
        return dfs(0, 0, s, n, dp);
    }

    private boolean dfs(int i, int count, String s, int n, int[][] dp) {
        if (count < 0) {
            return false;
        }
        if (i == n) {
            return (count == 0);
        }

        if (dp[i][count] != -1) {
            return (dp[i][count] == 0) ? false : true;
        }
        boolean res = false; 

        if (s.charAt(i) == '(') {
            res = dfs(i + 1, count + 1, s, n, dp);
        } else if (s.charAt(i) == ')') {
            res = dfs(i + 1, count - 1, s, n, dp);
        } else { 
            res = dfs(i + 1, count + 1, s, n, dp) || 
                    dfs(i + 1, count - 1, s, n, dp) || 
                    dfs(i + 1, count, s, n, dp); 
        }

        dp[i][count] = (res == false) ? 0 : 1;
        return res;
    }
}

// refer STRIVER
class Solution {
    /*
     * BETTER - tabulation
     * Intuition: row `i` depends only on row i+1, so fill the table from the last row upwards.
     * Approach:
     *   1. Copy the base case: dp[n][0] = true.
     *   2. Number of nested loops = number of changing parameters (`i` and `count`).
     *   3. Iterate in the opposite order of the recursion.
     *   4. Copy the recurrence.
     *   5. The answer is at the same index as the first recursive call: dp[0][0].
     *   NOTE: there are boundary checks for count - 1 < 0 and count + 1 > n.
     * Dry run: s = "(*))"   (T = true, F = false)
     *                count: 0 1 2 3 4
     *   dp[4] (base)        T F F F F
     *   dp[3]  ')'          F T F F F    from count-1 below
     *   dp[2]  ')'          F F T F F    from count-1 below
     *   dp[1]  '*'          F T T T F    from count+1, count-1 or count below
     *   dp[0]  '('          T T T F F    from count+1 below
     *   dp[0][0] = T -> true
     * TC: O(n^2), n rows of n+1 counts, O(1) work each
     * SC: O(n^2), the dp table
     */
    public boolean checkValidString(String s) {
        int n = s.length();
        boolean[][] dp = new boolean[n + 1][n + 1];
        // base case
        dp[n][0] = true;

        for (int i = n - 1; i >= 0; i--) {
            for (int count = 0; count <= n; count++) {
                boolean res = false;

                if (s.charAt(i) == '(') {
                    if (count + 1 <= n) {
                        res = dp[i + 1][count + 1];
                    }
                } else if (s.charAt(i) == ')') {
                    if (count - 1 >= 0) {
                        res = dp[i + 1][count - 1];
                    }
                } else {
                    boolean open = false;
                    if (count + 1 <= n) {
                        open = dp[i + 1][count + 1];
                    }
                    boolean close = false;
                    if (count - 1 >= 0) {
                        close = dp[i + 1][count - 1];
                    }
                    boolean empty = dp[i + 1][count];

                    res = open || close || empty;
                }

                dp[i][count] = res;
            }
        }
        return dp[0][0];
    }
}

// refer STRIVER
class Solution {
    /*
     * BETTER - tabulation with two rows (space optimization)
     * Intuition: `i` depends only on `i+1`, so two rows are enough.
     * Approach:
     *   1. Since we iterate from the back, row i+1 is `prev` and row i is `curr`.
     *   2. The loop starts at i = n-1, so `prev` is row n. Hence the base case is set on `prev`.
     *   3. After each row, swap the two arrays. The answer ends up in prev[0].
     * Dry run: s = "(*))", rows show counts 0..4
     *                   prev (row i+1)    curr (row i)
     *   base            T F F F F
     *   i=3 ')'         T F F F F         F T F F F
     *   i=2 ')'         F T F F F         F F T F F
     *   i=1 '*'         F F T F F         F T T T F
     *   i=0 '('         F T T T F         T T T F F
     *   after the last swap prev[0] = T -> true
     * TC: O(n^2), n passes over n+1 counts
     * SC: O(n), two 1D arrays
     */
    public boolean checkValidString(String s) {
        int n = s.length();
        boolean[] prev = new boolean[n + 1];
        boolean[] curr = new boolean[n + 1];
        // base case
        prev[0] = true;

        for (int i = n - 1; i >= 0; i--) {
            for (int count = 0; count <= n; count++) {
                boolean res = false;

                if (s.charAt(i) == '(') {
                    if (count + 1 <= n) {
                        res = prev[count + 1];
                    }
                } else if (s.charAt(i) == ')') {
                    if (count - 1 >= 0) {
                        res = prev[count - 1];
                    }
                } else {
                    boolean open = false;
                    if (count + 1 <= n) {
                        open = prev[count + 1];
                    }
                    boolean close = false;
                    if (count - 1 >= 0) {
                        close = prev[count - 1];
                    }
                    boolean empty = prev[count];

                    res = open || close || empty;
                }

                curr[count] = res;
            }
            boolean[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[0];
    }
}

// refer STRIVER
class Solution {
    /*
     * OPTIMAL - greedy, keep a range of open counts
     * Intuition:
     *   1. Same idea as brute force, but instead of one count we keep the smallest and largest count
     *      that is possible: [min, max].
     *   2. In the count approach, count < 0 meant a closing bracket had been added to a balanced
     *      string, so that choice was false.
     *   3. Each character changes the count by -1 (closing), 0 (empty) or +1 (opening), so the
     *      possible counts always form a range with no gaps.
     * Approach:
     *   '(' -> min and max both go up by 1.
     *   ')' -> min and max both go down by 1.
     *   '*' -> min goes down by 1 ('*' used as ')'), max goes up by 1 ('*' used as '(').
     *   After each character:
     *   - If max < 0, return false: there are too many ')' even if every '*' were '('.
     *   - If min < 0, reset it to 0: a '*' was used as ')' without need, so treat it as empty.
     *   At the end the string is valid if min == 0, i.e. all open brackets can be closed.
     * Dry run: s = "(*))"
     *   char  min       max
     *    (     1         1
     *    *     0         2
     *    )    -1 -> 0    1
     *    )    -1 -> 0    0
     *   min = 0 -> true
     *
     *   s = "**("
     *    *    -1 -> 0    1
     *    *    -1 -> 0    2
     *    (     1         3
     *   min = 1 -> false, one '(' can never be closed
     *
     *   s = "())": the counts are (1,1), (0,0), (-1,-1). max < 0 -> false
     * TC: O(n), one pass
     * SC: O(1)
     */
    public boolean checkValidString(String s) {
        int min = 0; // min_open: Minimum possible count of open parentheses needed
        int max = 0; // max_open: Maximum possible count of open parentheses present

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') {
                min++;
                max++;
            } else if (c == ')') {
                min--;
                max--;
            } else { // c == '*'
                // min follows '*' used as ')', max follows '*' used as '('.
                // Effectively, '*' as ')' helps reduce 'min'.
                min--;
                // If '*' is '(', max increases.
                max++;
            }

            // If max becomes negative at any point, it means we have too many ')'
            // that cannot be balanced even if all '*' were '('.
            if (max < 0) {
                return false;
            }
            // min cannot be less than 0. If it is, it means a '*' was used as ')'
            // unnecessarily, so we can treat that '*' as empty instead.
            // This ensures min tracks the "necessary" open brackets.
            if (min < 0) {
                min = 0;
            }
        }
        // For the string to be valid, all open brackets must be closable.
        // The minimum number of open brackets that must exist at the end should be 0.
        return min == 0;
    }
}
