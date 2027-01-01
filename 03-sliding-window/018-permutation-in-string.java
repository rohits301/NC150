/*
 * Permutation in String: return true if some substring of s2 is a permutation of s1.
 * Example: s1 = "ab", s2 = "eidbaooo"  ->  true ("ba")
 * n = s1.length() (choti string), m = s2.length() (badi string). Only lowercase English letters.
 * In every approach:
 *   - a permutation of s1 has length n, so only the substrings (windows) of s2 of length n matter;
 *   - if n > m, the answer is false.
 */
class Solution {
    // refer LEETCODE Editorial and NEETCODE for code and expln.
    /*
     * BRUTE - sort every window and compare
     * Intuition: permutations are anagrams of each other, and two strings are anagrams if their
     *   sorted strings are equal.
     * Approach:
     *   1. A string of length n has up to n! permutations, so don't generate them.
     *   2. Instead, check if `s1` is an anagram of any substring of `s2`.
     *   3. Slight optimization: instead of generating all substrings of `s2`, generate only those
     *      of length n, by looping over the start index from `0 to m-n`.
     * Dry run: s1 = "ab", s2 = "eidbaooo"   (sortedS1 = "ab")
     *   i=0: "ei" -> sorted "ei"  != "ab"
     *   i=1: "id" -> sorted "di"  != "ab"
     *   i=2: "db" -> sorted "bd"  != "ab"
     *   i=3: "ba" -> sorted "ab"  == "ab" -> true
     * TC: O((m - n + 1) * n log n), one sort of length n for each window of s2. Sorting s1 once
     *     is O(n log n), which is no larger.
     * SC: O(n + x), the substring and the char arrays have size n, and x is the extra space of the
     *     sort. Arrays.sort(char[]) uses Dual-Pivot Quicksort (typically x = O(log n)); for large
     *     arrays it uses counting sort, with a count array of fixed size 65536.
     */
    public boolean checkInclusion(String s1, String s2) {
        if (s1.length() > s2.length()) {
            return false;
        }

        int n = s1.length();
        int m = s2.length();

        String sortedS1 = sort(s1);

        for (int i = 0; i <= m - n; i++) {
            int j = i + n; // generate n-length substrings in s2
            String subStr = s2.substring(i, j);
            String sortedSubstr = sort(subStr);

            if (sortedS1.equals(sortedSubstr)) {
                return true;
            }
        }
        return false;
    }

    private String sort(String s) {
        char[] temp = s.toCharArray();
        Arrays.sort(temp);
        return new String(temp);
    }
}

class Solution {
    // refer LEETCODE Editorial - Approach 4
    /*
     * BETTER - compare letter counts instead of sorting
     * Intuition: if both strings have the same frequency array, they are anagrams. That is, the
     *   same characters appear in both strings with the same frequency.
     * Approach:
     *   1. Make a frequency array `s1Arr` for `s1`.
     *   2. Generating substrings of length n is not required, we only need their frequency
     *      arrays. So for `i = 0 to m-n`, build `s2Arr` for the characters i to i+n-1 of `s2`.
     *   3. Compare both arrays. If they are equal, return true, else check the next window.
     *   4. In the end, return false.
     * Dry run: s1 = "ab", s2 = "eidbaooo"   (only the non-zero counts are shown)
     *   s1Arr = {a:1, b:1}
     *   i=0: "ei" -> s2Arr = {e:1, i:1} -> not equal
     *   i=1: "id" -> s2Arr = {d:1, i:1} -> not equal
     *   i=2: "db" -> s2Arr = {b:1, d:1} -> not equal
     *   i=3: "ba" -> s2Arr = {a:1, b:1} -> equal -> true
     * TC: O(n + (m - n + 1) * (n + 26)). n to count s1, then each window takes n steps to count
     *     and 26 to compare. This is O(n * m) up to the constant 26 (O((n + 26) * m)).
     * SC: O(26) = O(1), two arrays of size 26 are in use at a time
     */
    public boolean checkInclusion(String s1, String s2) {
        if (s1.length() > s2.length()) {
            return false;
        }

        int n = s1.length();
        int m = s2.length();

        int[] s1Arr = new int[26];
        for (int i = 0; i < n; i++) {
            s1Arr[s1.charAt(i) - 'a']++;
        }

        for (int i = 0; i <= m - n; i++) {
            int[] s2Arr = new int[26];

            for (int j = 0; j < n; j++) {
                char ch = s2.charAt(i + j);
                s2Arr[ch - 'a']++;
            }

            if (matches(s1Arr, s2Arr)) {
                return true;
            }
        }
        return false;
    }

    private boolean matches(int[] a, int[] b) {
        return Arrays.equals(a, b);
    }
}

class Solution {
    // refer LEETCODE Editorial - Approach 5
    /*
     * OPTIMAL - sliding window of letter counts
     * Intuition: two neighbouring windows differ by only two characters, the one entering and the
     *   one leaving, so update the counts instead of counting again.
     * Approach:
     *   1. ALGORITHM: use the Sliding Window technique, which suits "substring" or "subarray"
     *      problems.
     *   2. DATA STRUCTURE: two frequency maps (arrays of size 26) to store character counts.
     *   3. MODEL: think of `s1` as the "pattern" and `s2` as the "text" we're searching within.
     *   4. GOAL: find if any permutation (anagram) of the pattern is a substring of the text.
     *   5. INITIALIZATION:
     *      - Fill `s1Arr` with character frequencies of the pattern `s1`.
     *      - Fill `s2Arr` with frequencies of the first window (the first n characters) of `s2`.
     *   6. FIRST CHECK: compare the two arrays. If they match, the first window is a valid
     *      permutation, and we can return true.
     *   7. SLIDING:
     *      - Iterate from the end of the first window (`i = n`) to the end of `s2`.
     *      - In each step, slide the window one position to the right:
     *        a. Add the new character entering the window (`s2.charAt(i)`).
     *        b. Remove the old character leaving the window (`s2.charAt(i - n)`).
     *   8. CHECK WITHIN LOOP: after each slide, compare the arrays. If they are equal at any
     *      point, a permutation has been found.
     *      NOTE: because the check happens *after* the window slides, the loop checks every
     *      window, including the very last one. No final check after the loop is required.
     * Dry run: s1 = "ab", s2 = "eidbaooo"   (only the non-zero counts are shown)
     *   s1Arr = {a:1, b:1}
     *   first window "ei":            s2Arr = {e:1, i:1} -> not equal
     *   i=2: add d, remove e -> "id": s2Arr = {d:1, i:1} -> not equal
     *   i=3: add b, remove i -> "db": s2Arr = {b:1, d:1} -> not equal
     *   i=4: add a, remove d -> "ba": s2Arr = {a:1, b:1} -> equal -> true
     * TC: O(n + 26 * (m - n + 1)) = O(m) for 26 letters. n steps for the first window, then each
     *     of the m - n slides does 2 updates and a compare of 26 counts.
     * SC: O(26) = O(1), two arrays of size 26
     */
    public boolean checkInclusion(String s1, String s2) {
        if (s1.length() > s2.length()) {
            return false;
        }
        int n = s1.length();
        int m = s2.length();

        int[] s1Arr = new int[26];
        int[] s2Arr = new int[26];
        // first window
        for (int i = 0; i < n; i++) {
            s1Arr[s1.charAt(i) - 'a']++;
            s2Arr[s2.charAt(i) - 'a']++;
        }

        if (matches(s1Arr, s2Arr)) {
            return true;
        }

        for (int i = n; i < m; i++) {
            char chAdd = s2.charAt(i);
            char chRemove = s2.charAt(i - n);
            s2Arr[chAdd - 'a']++;
            s2Arr[chRemove - 'a']--;

            if (matches(s1Arr, s2Arr)) {
                return true;
            }
        }
        return false;
    }

    private boolean matches(int[] a, int[] b) {
        return Arrays.equals(a, b);
    }
}
