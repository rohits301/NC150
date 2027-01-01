/*
 * Longest Repeating Character Replacement: you may change at most k letters of s to any other
 * uppercase letter. Return the length of the longest substring with all letters equal that you
 * can get.
 * Example: s = "AABABBA", k = 1  ->  4 ("AABA": replace the one B)
 * n = s.length(). s has only uppercase English letters.
 * In every approach: keep the most common letter of a substring and replace the rest, so
 *   letters to replace = length - maxFrequency   (valid when this is <= k)
 */
class Solution {
    // refer NEETCODE
    /*
     * BRUTE - check every substring, count letters in a map
     * Intuition: a substring works if the letters other than its most common one are at most k.
     * Approach:
     *   1. Try every substring starting at i and ending at j.
     *   2. `map` counts the letters in it, `maxFrequency` is the count of the most common one.
     *   3. Letters to replace = length - maxFrequency. If that exceeds k, stop extending: a longer
     *      substring from the same i never needs fewer replacements.
     * Dry run: s = "AABABBA", k = 1   (replace = length - maxFrequency)
     *   i=0: j=0 "A"     map {A=1}      maxF 1  replace 0 -> maxLength 1
     *        j=1 "AA"    map {A=2}      maxF 2  replace 0 -> maxLength 2
     *        j=2 "AAB"   map {A=2,B=1}  maxF 2  replace 1 -> maxLength 3
     *        j=3 "AABA"  map {A=3,B=1}  maxF 3  replace 1 -> maxLength 4
     *        j=4 "AABAB" map {A=3,B=2}  maxF 3  replace 2 > k -> break
     *   i=1: "A", "AB", "ABA" are valid; "ABAB"  {A=2,B=2} replace 2 -> break
     *   i=2: "B", "BA", "BAB", "BABB" {A=1,B=3} replace 1 are valid (length 4);
     *        "BABBA" {A=2,B=3} replace 2 -> break
     *   i=3: "A", "AB", "ABB" are valid; "ABBA"  {A=2,B=2} replace 2 -> break
     *   i=4: "B", "BB", "BBA" are valid, end of s
     *   i=5, 6: substrings of length 2 or less
     *   answer = 4
     * TC: O(n^2), at most n * (n + 1) / 2 substrings, each extended in O(1)
     * SC: O(26) = O(1), the map holds at most 26 keys
     */
    public int characterReplacement(String s, int k) {
        int maxLength = 0;
        int n = s.length();

        for (int i = 0; i < n; i++) {
            Map<Character, Integer> map = new HashMap<>();
            int maxFrequency = 0;
            for (int j = i; j < n; j++) {
                char ch = s.charAt(j);
                map.put(ch, map.getOrDefault(ch, 0) + 1);
                maxFrequency = Math.max(maxFrequency, map.get(ch));
                // windowSize = j-i+1;
                if ((j - i + 1) - maxFrequency > k) {
                    break;
                }
                maxLength = Math.max(maxLength, j - i + 1);
            }
        }
        return maxLength;
    }
}

class Solution {
    /*
     * BETTER - array instead of map (same complexity, faster in practice)
     * Intuition: there are only 26 possible letters, so `freq[26]` can replace the map.
     * Approach:
     *   1. Same as above, with `freq[26]` instead of a map (index = ch - 'A').
     *   2. This avoids hashing and auto-boxing of `Character` and `Integer`.
     * Dry run: s = "AABABBA", k = 1   (freq shown as [A,B], the other 24 counts stay 0)
     *   i=0: j=0 "A"     freq [1,0]  maxF 1  replace 0 -> maxLength 1
     *        j=1 "AA"    freq [2,0]  maxF 2  replace 0 -> maxLength 2
     *        j=2 "AAB"   freq [2,1]  maxF 2  replace 1 -> maxLength 3
     *        j=3 "AABA"  freq [3,1]  maxF 3  replace 1 -> maxLength 4
     *        j=4 "AABAB" freq [3,2]  maxF 3  replace 2 > k -> break
     *   i=1: breaks at "ABAB"  freq [2,2]
     *   i=2: "BABB" freq [1,3] replace 1 is valid (length 4); breaks at "BABBA" freq [2,3]
     *   i=3: breaks at "ABBA"  freq [2,2]
     *   i=4, 5, 6: at most 3 letters left, nothing longer than 4
     *   answer = 4
     * TC: O(n^2), at most n * (n + 1) / 2 substrings, each extended in O(1)
     * SC: O(26) = O(1)
     */
    public int characterReplacement(String s, int k) {
        int maxLength = 0;
        int n = s.length();

        for (int i = 0; i < n; i++) {
            int[] freq = new int[26];
            int maxFrequency = 0;
            for (int j = i; j < n; j++) {
                char ch = s.charAt(j);
                freq[ch - 'A']++;
                maxFrequency = Math.max(maxFrequency, freq[ch - 'A']);
                // windowSize = j-i+1;
                if ((j - i + 1) - maxFrequency > k) {
                    break;
                }
                maxLength = Math.max(maxLength, j - i + 1);
            }
        }
        return maxLength;
    }
}

class Solution {
    // refer Neetcode's video
    /*
     * OPTIMAL - sliding window
     * Intuition: keep the most common letter in the window, replace the rest.
     * Approach:
     *   1. Keep a window [left, right].
     *   2. `freq` stores the count of each letter inside the window.
     *   3. `maxFrequency` stores the highest count seen in any window so far. It is never reduced,
     *      so it can be larger than the highest count in the current window.
     *   4. Grow with `right`. If length - maxFrequency > k, shrink from `left`. One step of
     *      shrinking is always enough, because the window grew by only one.
     *   5. `maxLength` stores the longest valid window.
     *   NOTE: freq[26] works because s has only uppercase English letters.
     *
     * Interview explanation for having invalid windows in inner while loop:
     *   maxFrequency is the highest count of any letter in any window so far.
     *   A window is valid if `length - maxFrequency <= k`.
     *   Once I hit that limit, the window can only get longer if maxFrequency increases.
     *   That means the letter I just added has a new highest count, so the new best length comes
     *   from a valid window.
     *   When I remove a letter from the left, the window may still be invalid, but I don't
     *   recompute maxFrequency. The window is the same length as my best, so it can tie it at best
     *   but not beat it.
     *   For example, AABA has length 4 and maxFrequency 3. A later window, ABAB, also has length 4.
     *   Using 3 there is technically wrong, but it doesn't change the answer.
     *
     * Dry run: s = "AABABBA", k = 1   (freq shown as [A,B]; "check" = length - maxF after adding)
     *   right  add  freq   maxF  check            removed  freq   window  maxLength
     *     0     A   [1,0]    1   1 - 1 = 0           -     [1,0]  A           1
     *     1     A   [2,0]    2   2 - 2 = 0           -     [2,0]  AA          2
     *     2     B   [2,1]    2   3 - 2 = 1           -     [2,1]  AAB         3
     *     3     A   [3,1]    3   4 - 3 = 1           -     [3,1]  AABA        4
     *     4     B   [3,2]    3   5 - 3 = 2 > k       A     [2,2]  ABAB        4
     *     5     B   [2,3]    3   5 - 3 = 2 > k       A     [1,3]  BABB        4
     *     6     A   [2,3]    3   5 - 3 = 2 > k       B     [2,2]  ABBA        4
     *   answer = 4
     *   (ABAB and ABBA really need 2 replacements. They are kept only because maxF is still 3.)
     * TC: O(n), `right` moves n times and `left` moves at most n times
     * SC: O(26) = O(1)
     */
    public int characterReplacement(String s, int k) {
        int maxLength = 0;
        int n = s.length();
        int left = 0, right = 0;
        int[] freq = new int[26];
        int maxFrequency = 0;

        while (right < n) {
            char ch = s.charAt(right);
            freq[ch - 'A']++;
            maxFrequency = Math.max(maxFrequency, freq[ch - 'A']);

            // count of replaceable characters should be <= k for a valid window
            // when window is invalid, we start sliding the window
            while ((right - left + 1) - maxFrequency > k) {
                freq[s.charAt(left) - 'A']--;
                left++;
            }
            maxLength = Math.max(maxLength, right - left + 1);
            right++;
        }
        return maxLength;
    }
}
