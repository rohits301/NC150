class Solution {
    // refer NEETCODE
    // BRUTE FORCE
    // T: O(n^2)
    // S: O(26) = O(1), map holds at most 26 keys
    /*
     * - Try every substring starting at i and ending at j.
     * - `map` counts letters in it, `maxFrequency` is the count of the most common one.
     * - Letters to replace = length - maxFrequency. If that exceeds k, stop extending.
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
    // BETTER - array instead of map (same complexity, faster in practice)
    // T: O(n^2)
    // S: O(26) = O(1)
    /*
     * Same as above, with `freq[26]` instead of a map.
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
    // OPTIMAL
    // T: O(n)
    // S: O(26) = O(1)
    /*
     * Example: s = "AABABBA", k = 1  ->  4 ("AABA": replace the one B)
     *
     * Intuition:
     * - Keep the most common letter in the window, replace the rest.
     *
     * Approach:
     * - Keep a window [left, right].
     * - `freq` stores the count of each letter inside the window.
     * - `maxFrequency` stores the highest count seen, so length - maxFrequency = replacements needed.
     * - Grow with `right`. If replacements > k, shrink from `left`.
     * - `maxLength` stores the longest valid window.
     * NOTE: freq[26] works because s has only uppercase English letters.
     */
    /*
     * example - s="AABABBA", k=1.
     * Interview explanation for having invalid windows in inner while loop - 
     * maxFrequency is the highest count of any letter in any window so far.
     * A window is valid if `length - maxFrequency <= k`. 
     * Once I hit that limit, the window can only get longer if maxFrequency increases. 
     * That means the letter I just added has a new highest count, so the new best length comes from a valid window.
     * When I remove a letter from the left, the window may still be invalid, but I don't recompute maxFrequency. 
     * The window is the same length as my best, so it can tie it at best but not beat it. 
     * For example, AABA has length 4 and maxFrequency 3. 
     * A later window, ABAB, also has length 4. Using 3 there is technically wrong, but it doesn't change the answer.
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
