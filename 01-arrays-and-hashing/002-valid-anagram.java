/*
 * Valid Anagram: do s and t contain the same letters the same number of times?
 * Example: s = "anagram", t = "nagaram" -> true
 * n = s.length(); strings of different length can never be anagrams.
 * s and t have only lowercase English letters.
 */
class Solution {
    /*
     * BRUTE - sorting
     * Intuition: anagrams become identical once their letters are sorted.
     * Approach: sort both character arrays and compare them.
     * Dry run: "anagram" -> "aaagmnr", "nagaram" -> "aaagmnr" -> equal -> true.
     * TC: O(n log n)
     * SC: O(n) for the two character arrays
     */
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }

        char[] s1 = s.toCharArray();
        char[] t1 = t.toCharArray();
        Arrays.sort(s1);
        Arrays.sort(t1);

        return Arrays.equals(s1, t1);
    }
}

class Solution {
    /*
     * BETTER - HashMap counts
     * Intuition: letters of s add to a count, letters of t cancel it. Anagrams cancel fully.
     * Approach:
     *   1. `map` stores letter -> (count in s) - (count in t).
     *   2. Walk both strings together, +1 for s and -1 for t.
     *   3. Every count must end at 0.
     * Dry run: s = "ab", t = "ba"
     *   i=0: a=1, b=-1
     *   i=1: b=0, a=0   -> all zero -> true
     * TC: O(n)
     * SC: O(1), at most 26 keys
     */
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }

        Map<Character, Integer> map = new HashMap<>();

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
     * Intuition: only 26 letters are possible, so an array can replace the map.
     * Approach: same as BETTER, with `freq[letter - 'a']` as the count.
     * Dry run: s = "ab", t = "ca"
     *   i=0: freq[a]=1, freq[c]=-1
     *   i=1: freq[b]=1, freq[a]=0   -> b and c are not zero -> false
     * TC: O(n)
     * SC: O(1)
     *
     * Follow-up (Unicode input): use a HashMap keyed by code point, since 26 slots are not enough.
     */
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }

        int[] freq = new int[26];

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
