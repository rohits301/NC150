/*
 * Longest Substring Without Repeating Characters: return the length of the longest substring of s
 * in which no character appears twice.
 * Example: s = "ABCBABCDBA" -> 4 ("ABCD")
 * n = s.length(); u = number of distinct characters in s. s holds English letters, digits,
 * symbols and spaces, so u stays small (under 128) however long s is.
 */
class Solution {
    // refer STRIVER
    /*
     * BRUTE - extend a substring from every start
     * Intuition: no repeating characters -> think HashSet to detect a duplicate.
     * Approach:
     *   1. Make all substrings with no repeating characters and calculate their length.
     *   2. For each start `i`, use a new set and extend `j` until a character is already in it.
     *   3. Update `maxLength` after the inner loop ends, since it has then found the longest
     *      valid substring starting at `i`.
     * Dry run: s = "ABCBABCDBA"   (TEST CASE)
     *   index:     0 1 2 3 4 5 6 7 8 9
     *   char:      A B C B A B C D B A
     *   i=0: takes "ABC",  stops at B, length 3, maxLength = 3
     *   i=1: takes "BC",   stops at B, length 2, maxLength = 3
     *   i=2: takes "CBA",  stops at B, length 3, maxLength = 3
     *   i=3: takes "BA",   stops at B, length 2, maxLength = 3
     *   i=4: takes "ABCD", stops at B, length 4, maxLength = 4
     *   i=5: takes "BCD",  stops at B, length 3, maxLength = 4
     *   i=6: takes "CDBA", end of s,   length 4, maxLength = 4
     *   i=7: takes "DBA",  end of s,   length 3, maxLength = 4
     *   i=8: takes "BA",   end of s,   length 2, maxLength = 4
     *   i=9: takes "A",    end of s,   length 1, maxLength = 4
     *   answer = 4
     * TC: O(n * u) on average. From each start, at most u characters are added before one repeats.
     *     (If u is not treated as a limit, this is at most O(n^2).)
     * SC: O(min(n, u)) for the set
     */
    public int lengthOfLongestSubstring(String s) {

        int maxLength = 0;

        for (int i = 0; i < s.length(); i++) {
            Set<Character> set = new HashSet<>();
            int length = 0;
            for (int j = i; j < s.length(); j++) {
                char ch = s.charAt(j);
                if (set.contains(ch)) {
                    break;
                } else {
                    set.add(ch);
                    length += 1;
                }
            }
            maxLength = Math.max(maxLength, length);
        }
        return maxLength;
    }
}

class Solution {
    /*
     * BETTER - sliding window with a set, remove from the left one by one
     * Intuition: whenever the question is about a substring or subarray, think about the sliding
     *   window approach.
     * Approach:
     *   1. Concept - the window contains the valid scenario. Length of window = `right - left + 1`.
     *   2. Whenever the window becomes invalid, we remove characters from `left` and make it valid
     *      again.
     *   3. We still need a Set to check whether the window is valid.
     *   4. When we encounter a repeating character, we start removing elements one-by-one from
     *      `left`.
     *   5. It has an inner loop, yet the complexity is linear, because every element is accessed
     *      only twice: once while adding it to the set and a second time while removing it.
     * Dry run: s = "ABCBABCDBA"   (window = s from left to right, set = its characters)
     *   right  char  removed from left   left  window   maxLength
     *     0     A    -                     0    A           1
     *     1     B    -                     0    AB          2
     *     2     C    -                     0    ABC         3
     *     3     B    A, B                  2    CB          3
     *     4     A    -                     2    CBA         3
     *     5     B    C, B                  4    AB          3
     *     6     C    -                     4    ABC         3
     *     7     D    -                     4    ABCD        4
     *     8     B    A, B                  6    CDB         4
     *     9     A    -                     6    CDBA        4
     *   answer = 4
     * TC: O(n) on average. `right` moves n times and `left` moves at most n times (2n steps),
     *     with O(1) set operations.
     * SC: O(min(n, u)), the set holds the distinct characters of the window
     */
    public int lengthOfLongestSubstring(String s) {
        int maxLength = 0;
        int left = 0, right = 0;
        int n = s.length();
        Set<Character> set = new HashSet<>();

        while (right < n) {
            char rightChar = s.charAt(right);

            if (!set.contains(rightChar)) {
                set.add(rightChar);
                maxLength = Math.max(maxLength, right - left + 1);
            } else {
                while (set.contains(rightChar)) {
                    set.remove(s.charAt(left));
                    left++;
                }
                set.add(rightChar);
                // we do not update maxLength here, as left has increased so, current window length cannot beat the `maxLength`
            }
            right++;
        }
        return maxLength;
    }
}

class Solution {
    /*
     * OPTIMAL - sliding window with last seen index, `left` jumps (one pass)
     * Intuition: instead of shrinking the window one character at a time when a duplicate is found,
     *   jump the left pointer directly to the next position after the last occurrence of the
     *   duplicate character.
     * Approach:
     *   1. Optimize the sliding window approach by avoiding one-by-one character removal.
     *   2. Use a Map<Character, Integer> to store the lastSeenIndex of each character.
     *   3. When we encounter a repeating character, we jump the `left` pointer to
     *      `lastSeenIndex + 1`, skipping over unnecessary elements.
     *   4. However, before updating `left`, we must ensure it never moves backward.
     *   5. To prevent this, we use `left = max(left, map.get(rightChar) + 1)`.
     *      If the character was seen and is inside the current window, we move the left pointer
     *      to 1 + (its last position). If it was seen before the window, `left` stays.
     * Dry run: s = "ABCBABCDBA"   (map = character -> last seen index)
     *   right  char  last seen  left  window  maxLength  map after this step
     *     0     A       -         0   A           1      {A=0}
     *     1     B       -         0   AB          2      {A=0, B=1}
     *     2     C       -         0   ABC         3      {A=0, B=1, C=2}
     *     3     B       1         2   CB          3      {A=0, B=3, C=2}
     *     4     A       0         2   CBA         3      {A=4, B=3, C=2}   A at 0 is outside
     *     5     B       3         4   AB          3      {A=4, B=5, C=2}
     *     6     C       2         4   ABC         3      {A=4, B=5, C=6}   C at 2 is outside
     *     7     D       -         4   ABCD        4      {A=4, B=5, C=6, D=7}
     *     8     B       5         6   CDB         4      {A=4, B=8, C=6, D=7}
     *     9     A       4         6   CDBA        4      {A=9, B=8, C=6, D=7}   A at 4 is outside
     *   answer = 4
     * TC: O(n) on average, `right` visits each character once with O(1) map operations
     * SC: O(min(n, u)), one map entry per distinct character
     */
    public int lengthOfLongestSubstring(String s) {
        int left = 0, right = 0;
        int n = s.length();
        int maxLength = 0;
        Map<Character, Integer> map = new HashMap<>();

        while (right < n) {
            char rightChar = s.charAt(right);
            // `left` is jumping instead of sliding to optimise
            // before setting it, check whether `left` is in the window under consideration
            if (map.containsKey(rightChar)) {
                left = Math.max(left, map.get(rightChar) + 1);
            }

            maxLength = Math.max(maxLength, right - left + 1);
            map.put(rightChar, right);
            right++;
        }
        return maxLength;
    }
}
