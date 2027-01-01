/*
 * Valid Anagram: do s and t contain the same letters the same number of times?
 * Example: s = "anagram", t = "nagaram" -> true
 * n = s.length(). Strings of different length can never be anagrams.
 * s and t have only lowercase English letters.
 */
class Solution {
    /*
     * BRUTE - sorting
     * Intuition: two anagrams become the same string once their letters are sorted.
     * Approach: turn both strings into char arrays, sort them and compare.
     * Dry run: s = "anagram", t = "nagaram"
     *   sorted s1 = [a,a,a,g,m,n,r]
     *   sorted t1 = [a,a,a,g,m,n,r]  -> equal -> true
     * TC: O(n log n) for sorting both arrays
     * SC: O(n) for the two char arrays
     */
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }

        char[] s1 = s.toCharArray();
        char[] t1 = t.toCharArray();
        Arrays.sort(s1);
        Arrays.sort(t1);

        // compare whether two arrays are equal
        return Arrays.equals(s1, t1);
    }
}

class Solution {
    /*
     * BETTER - HashMap counts
     * Intuition: add 1 for every letter of s and subtract 1 for every letter of t.
     *   If they are anagrams, everything cancels out to 0.
     * Approach:
     *   1. `map` stores letter -> (times seen in s) - (times seen in t).
     *   2. Walk both strings together.
     *   3. Every count must be 0 at the end.
     * Dry run: s = "aab", t = "aba"
     *   i=0: s has 'a' (+1), t has 'a' (-1) -> {a:0}
     *   i=1: s has 'a' (+1), t has 'b' (-1) -> {a:1, b:-1}
     *   i=2: s has 'b' (+1), t has 'a' (-1) -> {a:0, b:0}
     *   all counts are 0 -> true
     * TC: O(n), one pass over the strings and then at most 26 counts are checked
     * SC: O(1), the map holds at most 26 letters
     */
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }

        Map<Character, Integer> map = new HashMap<>();

        // increase frequency of characters of "s"
        // decrease frequency of characters of "t"
        for (int i = 0; i < s.length(); i++) {
            char ch1 = s.charAt(i);
            char ch2 = t.charAt(i);
            map.put(ch1, map.getOrDefault(ch1, 0) + 1);
            map.put(ch2, map.getOrDefault(ch2, 0) - 1);
        }

        for (int freq : map.values()) {
            if (freq != 0) {
                return false;
            }
        }
        return true;
    }
}

class Solution {
    /*
     * OPTIMAL - count array
     * Intuition: there are only 26 possible letters, so an array can do the job of the map.
     * Approach: same as BETTER, with `freq[letter - 'a']` as the count of that letter.
     * Dry run: s = "rat", t = "car"
     *   i=0: freq[r] = 1,  freq[c] = -1
     *   i=1: freq[a] = 1,  then freq[a] = 0
     *   i=2: freq[t] = 1,  freq[r] = 0
     *   freq[c] = -1 and freq[t] = 1 are not 0 -> false
     * TC: O(n), one pass over the strings and one over the 26 slots
     * SC: O(1), the array always has 26 slots
     *
     * Follow-up (Unicode input): 26 slots are not enough, so use a HashMap keyed by code point.
     */
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }

        // a freq array of size 26 to map all characters
        int[] freq = new int[26];

        // increase frequency of characters of "s"
        // decrease frequency of characters of "t"
        for (int i = 0; i < s.length(); i++) {
            freq[s.charAt(i) - 'a']++;
            freq[t.charAt(i) - 'a']--;
        }

        for (int f : freq) {
            if (f != 0) {
                return false;
            }
        }
        return true;
    }
}
