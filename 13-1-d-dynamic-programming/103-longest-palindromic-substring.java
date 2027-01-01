/*
 * Longest Palindromic Substring: return the longest substring of s that reads the same forwards
 * and backwards. If several have that length, any one of them is accepted.
 * Example: s = "babad" -> "bab" ("aba" is also correct)
 * n = s.length().
 * s[i..j] (both ends included) is a palindrome if s[i] == s[j] and s[i+1..j-1] is a palindrome.
 */
class Solution {
    /*
     * BETTER - recursion + memoization
     * Brute -> Recursion, Memoization -> Better
     * Intuition: whether s[i..j] is a palindrome depends on the smaller substring inside it, and
     *   that answer can be saved and used again.
     * Approach:
     *   1. Try every (i, j) with i <= j and remember the longest one that is a palindrome.
     *   2. solve(i, j): if i >= j, return true. Else the two end characters must match and
     *      solve(i + 1, j - 1) must be true.
     *   3. dp[i][j] = -1 not computed, 0 not a palindrome, 1 palindrome.
     * Dry run: s = "abba"   (start and maxLength are updated only by a longer palindrome)
     *   i=0: j=0 "a"    i >= j, true                   -> start=0, maxLength=1
     *        j=1 "ab"   a != b, dp[0][1] = 0
     *        j=2 "abb"  a != b, dp[0][2] = 0
     *        j=3 "abba" a == a -> solve(1,2): b == b -> solve(2,1): i >= j, true
     *                   dp[1][2] = 1, dp[0][3] = 1     -> start=0, maxLength=4
     *   i=1: j=1 "b"    true, length 1
     *        j=2 "bb"   dp[1][2] is already 1 (memo), length 2
     *        j=3 "bba"  b != a, dp[1][3] = 0
     *   i=2: j=2 "b"    true      j=3 "ba"  b != a, dp[2][3] = 0
     *   i=3: j=3 "a"    true
     *   answer = "abba"
     * TC: O(n^2), each of the n^2 (i, j) states is solved once
     * SC: O(n^2), the dp table, plus O(n) auxiliary space for recursion
     */
    public String longestPalindrome(String s) {
        int maxLength = 0;
        int start = 0;
        int[][] dp = new int[s.length()][s.length()];
        for (int[] ar : dp) {
            Arrays.fill(ar, -1);
        }

        for (int i = 0; i < s.length(); i++) {
            for (int j = i; j < s.length(); j++) {
                if (solve(s, i, j, dp)) {
                    if (j - i + 1 > maxLength) {
                        maxLength = j - i + 1;
                        start = i;
                    }
                }
            }
        }
        return s.substring(start, start + maxLength);
    }

    private boolean solve(String s, int i, int j, int[][] dp) {
        // i == j, single character case, odd-length susbtring
        // i > j, empty string case, even-length substring
        // both are palindrome, so return true
        if (i >= j) {
            return true;
        }

        if (dp[i][j] != -1) {
            return dp[i][j] == 0 ? false : true;
        }
        if (s.charAt(i) == s.charAt(j)) {
            boolean val = solve(s, i + 1, j - 1, dp);
            dp[i][j] = val == false ? 0 : 1;
            return val;
        }
        dp[i][j] = 0;
        return false;
    }
}

class Solution {
    /*
     * BRUTE - check substrings, longest first
     * Iteration brute force (with improvements) - passed
     * refer LEETCODE EDITORIAL
     * Intuition: we are interested in the largest length, so check the longest substrings first and
     *   return the first palindrome found.
     * Approach:
     *   1. For length = n down to 0, try every start index.
     *   2. Check the substring with two pointers moving towards each other.
     *   There is 1 substring of len = n, 2 of len = n-1, 3 of len = n-2 ... and n of len = 1, but we
     *   don't check them all; we return from wherever we find the largest palindrome. This reduces
     *   the practical running time.
     * Dry run: s = "babad"
     *   length=5: "babad"  b != d
     *   length=4: "baba"   b != a
     *             "abad"   a != d
     *   length=3: "bab"    b == b, pointers meet -> return "bab"
     * TC: O(n^3), O(n^2) substrings and O(n) to check each one (worst case)
     * SC: O(1) extra, the returned answer is not counted
     */
    public String longestPalindrome(String s) {
        for(int length = s.length(); length >= 0; length--){
            for(int start = 0; start <= s.length() - length; start++){
                if(isPalindrome(s, start, start + length)){
                    return s.substring(start, start+length);
                }
            }
        }
        return "";
    }
    private boolean isPalindrome(String s, int i, int j){
        int left = i;
        int right = j-1;

        while(left < right){
            if(s.charAt(left) != s.charAt(right)){
                return false;
            }
            left++;
            right--;
        }
        return true;
    }
}

class Solution {
    /*
     * BETTER - DP tabulation
     * refer LEETCODE EDITORIAL
     * Intuition: fill in short substrings first, so that for a longer one the inner part is
     *   already known.
     * Approach:
     *   In the dp array, imagine the string on both sides of the table, denoted by `i` and `j`.
     *   The substring under consideration starts at `i` and ends at `j`.
     *   1. `i` to `i`: a substring of length 1 is always a palindrome.
     *   2. `i` to `i+1`: length 2, palindrome if charAt(i) == charAt(i+1).
     *   3. Length 3 or more (s[i..j]): the first and last characters are equal (s[i] == s[j]) and
     *      the inner substring s[i+1..j-1] is already marked as a palindrome in dp.
     *   ans = {start, end} of the last palindrome marked. Lengths only grow, so it is a longest one.
     *   (dp[0][n-1] is true only when the whole string is a palindrome.)
     * Dry run: s = "babad"   (rows i, columns j, T = true, . = false)
     *                    j: 0 1 2 3 4
     *                       b a b a d
     *              i=0 b    T . T . .
     *              i=1 a      T . T .
     *              i=2 b        T . .
     *              i=3 a          T .
     *              i=4 d            T
     *   length 1: the diagonal is T, ans = {4,4}
     *   length 2: "ba", "ab", "ba", "ad" -> none
     *   length 3: (0,2) b == b and dp[1][1] -> T, ans = {0,2}
     *             (1,3) a == a and dp[2][2] -> T, ans = {1,3}
     *             (2,4) b != d
     *   length 4: (0,3) b != a     (1,4) a != d
     *   length 5: (0,4) b != d
     *   answer = s[1..3] = "aba"
     * TC: O(n^2), time to fill the n x n dp table
     * SC: O(n^2), the dp array
     */
    public String longestPalindrome(String s) {
        int[] ans = new int[2];
        int n = s.length();
        boolean[][] dp = new boolean[n][n];

        // 1 - length substrings
        for (int i = 0; i < n; i++) {
            dp[i][i] = true;
            ans[0] = i;
            ans[1] = i;
        }
        // 2 - length substrings
        for (int i = 0; i < n - 1; i++) {
            if (s.charAt(i) == s.charAt(i + 1)) {
                dp[i][i + 1] = true;
                ans[0] = i;
                ans[1] = i + 1;
            }
        }
        // 3 and more length substrings
        for (int diff = 2; diff < n; diff++) {
            for (int i = 0; i < n - diff; i++) {
                int j = i + diff;
                if (s.charAt(i) == s.charAt(j)
                    && dp[i + 1][j - 1]) {
                    dp[i][j] = true;
                    ans[0] = i;
                    ans[1] = j;
                }
            }
        }
        int i = ans[0], j = ans[1];
        return s.substring(i, j + 1);
    }
}

class Solution {
    /*
     * OPTIMAL - expand around the center
     * refer Java brains
     * Intuition: a palindrome has equal characters at its two ends and a palindrome between them.
     *   So instead of checking all substrings separately (O(n^3) brute force), start at a center
     *   and expand outwards while it is still a palindrome. This saves extra loops.
     * Approach:
     *   1. A palindrome can be:
     *        odd length:  the center is a single character (e.g. "aba", center 'b')
     *        even length: the center is between two characters (e.g. "abba", between "bb")
     *   2. So try both centers at each position:
     *        expandAroundCenter(s, start, start, ans)      odd length
     *        expandAroundCenter(s, start, start + 1, ans)  even length
     *      The last index is skipped: a center there can only give length 1.
     *   3. ans = {start index, length} of the longest palindrome found. It is replaced only by a
     *      strictly longer one.
     * Dry run: s = "babad"   (begin/end are the values when the loop stops)
     *   start=0 odd:  begin=-1, end=1  length 1  -> ans = {0,1}
     *           even: "ba" differ      length 0
     *   start=1 odd:  begin=-1, end=3  length 3  -> ans = {0,3}   ("bab")
     *           even: "ab" differ      length 0
     *   start=2 odd:  begin=0,  end=4  length 3  (b != d; not longer than 3)
     *           even: "ba" differ      length 0
     *   start=3 odd:  begin=2,  end=4  length 1  (b != d)
     *           even: "ad" differ      length 0
     *   answer = s.substring(0, 3) = "bab"
     * TC: O(n^2), about 2n centers and each expands at most n/2 steps
     * SC: O(1), the returned answer is not counted
     */
    public String longestPalindrome(String s) {
        if (s.length() < 2) {
            return s;
        }

        int[] ans = new int[2]; // Stores the starting index and length of the longest palindrome found.
        // Use each index (except the last) as a potential center
        for (int start = 0; start < s.length() - 1; start++) {
            expandAroundCenter(s, start, start, ans); // odd length palindromes
            expandAroundCenter(s, start, start + 1, ans); // even length palindromes
        }
        int resStart = ans[0];
        int resLength = ans[1];
        return s.substring(resStart, resStart + resLength);
    }

    private void expandAroundCenter(String s, int begin, int end, int[] ans) {
        while (begin >= 0 && end < s.length()
                && s.charAt(begin) == s.charAt(end)) {
            begin--;
            end++;
        }
        
        // When expansion stops, the actual palindrome length is (end - begin - 1)
        // Example: "aba", after expansion stops: begin = -1, end = 3, length = 3 - (-1) - 1 = 3
        int length = end - begin - 1;
        if (length > ans[1]) {
            ans[0] = begin + 1;
            ans[1] = length;
        }
    }
}

/*
 * OPTIMAL - MAX: MANACHER'S ALGO. (described here, not coded)
 * Intuition: expanding around every center compares the same characters many times. Inside a
 *   palindrome that is already known, the right half mirrors the left half, so a center on the
 *   right can start from the size of its mirror center.
 * Approach:
 *   1. Put '#' between all characters and at both ends: "babad" -> t = "#b#a#b#a#d#". Every
 *      palindrome in t has odd length, so one case covers odd and even lengths.
 *   2. p[i] = how far the palindrome centered at t[i] reaches on each side. It is also the
 *      length of that palindrome in s.
 *   3. Keep (center, right) of the known palindrome that reaches furthest right.
 *   4. For i < right, start with p[i] = min(right - i, p[2 * center - i]), else with 0.
 *   5. Expand while the characters on both sides match, then update (center, right).
 *   6. The largest p[i] gives the answer: it starts at (i - p[i]) / 2 in s.
 * Dry run: s = "babad", t = "#b#a#b#a#d#"
 *    i  t[i]  starting p          p[i] after expanding   center, right
 *    0   #    0                   0                      0, 0
 *    1   b    0                   1                      1, 2
 *    2   #    0                   0                      1, 2
 *    3   a    0                   3                      3, 6
 *    4   #    min(2, p[2]=0) = 0  0                      3, 6
 *    5   b    min(1, p[1]=1) = 1  3                      5, 8
 *    6   #    min(2, p[4]=0) = 0  0                      5, 8
 *    7   a    min(1, p[3]=3) = 1  1                      5, 8
 *    8   #    0                   0                      5, 8
 *    9   d    0                   1                      9, 10
 *   10   #    0                   0                      9, 10
 *   Largest p is 3, first at i = 3: start (3 - 3) / 2 = 0, length 3 -> "bab"
 * TC: O(n), every successful comparison while expanding moves `right` further, and `right`
 *     can only move about 2n times
 * SC: O(n), t and p
 */
