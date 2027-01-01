/*
 * Word Break: can the string s be cut into words from wordDict? A word may be used many times.
 * Example: s = "leetcode", wordDict = ["leet","code"] -> true
 * n = s.length(), m = wordDict.size(), k = length of the longest word.
 * "i can be segmented" means the part of s from index i to the end can be cut into words.
 */
class Solution {
    /*
     * BRUTE - recursion. Gives TLE.
     * refer NEETCODE
     * Intuition: the first word must match the start of s. Try every word that fits there, and
     *   solve the rest of the string the same way.
     * Approach:
     *   1. For every index in string `s`, we have `wordDict` options.
     *   2. Compare the substring of length word.length() starting at `i` with each `word`.
     *   3. If they match, we proceed from the end of that word, else we try the other words.
     *   4. When the call made after a match returns true, return early.
     *   5. Return false after iterating over all words if none worked.
     *   i == s.length() means the whole string was cut into words.
     * Dry run: s = "cars", wordDict = ["car","ca","rs"]
     *   dfs(0)
     *   |-- "car" matches -> dfs(3), the rest is "s"
     *   |                    "car", "ca", "rs" do not fit -> false
     *   `-- "ca" matches  -> dfs(2), the rest is "rs"
     *                        "car" does not fit, "ca" != "rs", "rs" matches -> dfs(4) = true
     *   answer = true
     * TC: O(2^n * m * k): there are at most about 2^n ways to cut the string, and each call
     *     compares up to m words of up to k characters
     * SC: O(n), recursion stack (each temporary substring is at most k <= n long)
     */
    public boolean wordBreak(String s, List<String> wordDict) {
        return dfs(s, wordDict, 0);
    }

    private boolean dfs(String s, List<String> wordDict, int i) {
        if (i == s.length()) {
            return true;
        }

        for (String w : wordDict) {
            if (i + w.length() <= s.length() && 
                s.substring(i, i + w.length()).equals(w)) {
                
                if (dfs(s, wordDict, i + w.length())) {
                    return true;
                }
            }
        }
        return false;
    }
}

class Solution {
    /*
     * BETTER - top-down (memoization)
     * refer NEETCODE
     * Intuition: whether index i can be segmented does not depend on how we got to i, so solve it
     *   once.
     * Approach:
     *   1. Same recursion.
     *   2. dp[i] = -1 not computed, 0 cannot be segmented, 1 can be segmented.
     * Dry run: s = "aaab", wordDict = ["a","aa"]
     *   dfs(0) "a" -> dfs(1) "a" -> dfs(2) "a" -> dfs(3)
     *   dfs(3): "a" != "b", "aa" does not fit                     dp[3] = 0
     *   dfs(2): "aa" != "ab"                                      dp[2] = 0
     *   dfs(1): "aa" matches -> dfs(3) is 0 in dp                 dp[1] = 0
     *   dfs(0): "aa" matches -> dfs(2) is 0 in dp                 dp[0] = 0
     *   answer = false
     * TC: O(n * m * k), n indexes, m words tried at each, O(k) to compare
     * SC: O(n) + O(n), recursion stack + dp array
     */
    public boolean wordBreak(String s, List<String> wordDict) {
        int[] dp = new int[s.length() + 1];
        Arrays.fill(dp, -1);
        return dfs(s, wordDict, 0, dp);
    }

    private boolean dfs(String s, List<String> wordDict, int i, int[] dp) {

        if (i == s.length()) {
            return true;
        }

        if (dp[i] != -1) {
            return (dp[i] == 0 ? false : true);
        }

        for (String w : wordDict) {
            if (i + w.length() <= s.length() && 
                s.substring(i, i + w.length()).equals(w)) {
                
                if (dfs(s, wordDict, i + w.length(), dp)) {
                    dp[i] = 1;
                    return true;
                }
            }
        }
        dp[i] = 0;
        return false;
    }
}

class Solution {
    /*
     * OPTIMAL - bottom-up (tabulation)
     * Intuition: dp[i] depends only on larger indexes, so fill dp from the back.
     * Approach (converting recursion to tabulation):
     *   1. Copy the base case.
     *   2. Iterate in the opposite direction of the recursion.
     *   3. Copy the recurrence relation.
     *   4. An early return converts to either continue or break, according to the problem.
     *      Here, the early return means the string from index `i` can be segmented, so there is no
     *      more searching, hence BREAK.
     *   5. The answer is at the index where the recursion was first called.
     *
     *   SUMMARY FOR CONTINUE AND BREAK:
     *     break    = "I found the answer for dp[i]. Stop searching for i."
     *                (translates a final `return true` for a subproblem)
     *     continue = "This option (w) won't work. Skip it and try the next option for i."
     *                (translates a guard clause or a pruned path)
     *
     *   dp[i] = true when s from index i can be segmented.
     * Dry run: s = "leetcode", wordDict = ["leet","code"]
     *   start: dp[8] = true (base case), the rest false
     *   i=7, 6, 5: no word matches here                          dp[i] = false
     *   i=4: "code" matches and dp[8] = true                     dp[4] = true
     *   i=3, 2, 1: no word matches here                          dp[i] = false
     *   i=0: "leet" matches and dp[4] = true                     dp[0] = true
     *   index: 0 1 2 3 4 5 6 7 8
     *   dp:    T F F F T F F F T
     *   answer = dp[0] = true
     * TC: O(n * m * k), n indexes, m words, O(k) to compare
     * SC: O(n), dp array
     */
    public boolean wordBreak(String s, List<String> wordDict) {
        int n = s.length();
        boolean[] dp = new boolean[n + 1];
        dp[n] = true; // base case

        for (int i = n - 1; i >= 0; i--) {
            for (String w : wordDict) {
                if (i + w.length() <= s.length() &&
                    s.substring(i, i + w.length()).equals(w)) {

                    if (dp[i + w.length()] == true) {
                        dp[i] = true;
                        break; // We're done with this i, move to i-1
                    }
                }
            }
        }
        return dp[0];
    }
}
