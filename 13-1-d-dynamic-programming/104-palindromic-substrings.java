/*
 * Palindromic Substrings: count the substrings of s that are palindromes. Equal substrings at
 * different positions are counted separately.
 * Example: s = "aaa" -> 6 ("a", "a", "a", "aa", "aa", "aaa")
 * n = s.length(); `ans` = number of palindromes found.
 * Basically, this is an extension of the longest palindromic substring problem.
 */
class Solution {
    /*
     * BETTER - DP tabulation
     * Intuition: s[i..j] is a palindrome if its end characters match and the part inside is a
     *   palindrome, so fill short substrings first and count every true entry.
     * Approach:
     *   1. Every substring of length 1 is a palindrome.
     *   2. Length 2: palindrome if both characters are equal.
     *   3. Length 3 or more: s[i] == s[j] and dp[i+1][j-1] is true.
     *   dp[i][j] = true when s[i..j] is a palindrome. diff = j - i.
     * Dry run: s = "aaa"
     *   length 1: dp[0][0], dp[1][1], dp[2][2] = T                ans = 3
     *   length 2: dp[0][1] ('a' == 'a'), dp[1][2] = T             ans = 5
     *   length 3: dp[0][2]: s[0] == s[2] and dp[1][1] = T -> T    ans = 6
     *   table (rows i, columns j):
     *              j: 0 1 2
     *         i=0     T T T
     *         i=1       T T
     *         i=2         T
     *   answer = 6
     * TC: O(n^2), each of the n(n+1)/2 substrings is checked once in O(1)
     * SC: O(n^2), the dp table
     */
    public int countSubstrings(String s) {
        int n = s.length();
        boolean[][] dp = new boolean[n][n];
        int ans = 0;

        // 1
        for (int i = 0; i < n; i++) {
            dp[i][i] = true;
            ans++;
        }

        // 2
        for (int i = 0; i < n - 1; i++) {
            if (s.charAt(i) == s.charAt(i + 1)) {
                dp[i][i + 1] = true;
                ans++;
            }
        }

        // 3 and more
        for (int diff = 2; diff < n; diff++) {
            for (int i = 0; i < n - diff; i++) {
                int j = i + diff;
                if (s.charAt(i) == s.charAt(j) &&
                        dp[i + 1][j - 1] == true) {
                    dp[i][j] = true;
                    ans++;
                }
            }
        }

        return ans;
    }
}

class Solution {
    /*
     * OPTIMAL - expand around the center
     * refer Neetcode
     * Intuition: every palindrome has a center. Expanding outwards from each center finds all of
     *   them, and each successful step is one more palindrome.
     * Approach:
     *   1. For each index try an odd center (start, start) and an even center (start, start + 1).
     *   2. While both ends are inside the string and equal, count 1 and expand.
     *   res = number of palindromes found around one center.
     * Dry run: s = "aaa"
     *   start=0 odd:  s[0..0] = "a" (+1), then begin = -1, stop             -> 1
     *           even: s[0..1] = "aa" (+1), then begin = -1, stop            -> 1   ans = 2
     *   start=1 odd:  s[1..1] = "a" (+1), s[0..2] = "aaa" (+1), stop        -> 2
     *           even: s[1..2] = "aa" (+1), then end = 3, stop               -> 1   ans = 5
     *   start=2 odd:  s[2..2] = "a" (+1), then end = 3, stop                -> 1
     *           even: end = 3 from the start                                -> 0   ans = 6
     *   answer = 6
     * TC: O(n^2), 2n centers and each expands at most about n/2 steps
     * SC: O(1)
     */
    public int countSubstrings(String s) {
        int ans = 0;
        for (int start = 0; start < s.length(); start++) {
            ans += expandAroundCenter(s, start, start);
            ans += expandAroundCenter(s, start, start + 1);
        }

        return ans;
    }

    private int expandAroundCenter(String s, int begin, int end) {
        int res = 0;
        while (begin >= 0 && end < s.length() &&
                s.charAt(begin) == s.charAt(end)) {
            res += 1;
            begin--;
            end++;
        }
        return res;
    }
}
