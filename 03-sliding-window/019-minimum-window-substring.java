/*
 * Minimum Window Substring: return the shortest substring of s that has every character of t,
 * counting repeats (two A's in t need two A's in the window). Return "" if there is none.
 * Example: s = "ADOBECODEBANC", t = "ABC"  ->  "BANC"
 * m = s.length(), n = t.length(). s and t hold uppercase and lowercase English letters.
 */
class Solution {
    /*
     * BRUTE - from every start, extend until the substring has all of t (TLE)
     * Intuition: for a fixed start, the first end that covers t gives the shortest window there.
     * Approach:
     *   1. Count the characters of `t` in a map `need`.
     *   2. For every starting index `i` of `s`, create a map `have` for the characters and their
     *      frequencies in the substring starting at `i`.
     *   3. Keep adding characters to `have` until it has all characters of `t`.
     *   4. If this valid substring is shorter than the best so far, save it and stop extending.
     *      If it is not shorter, the loop goes on, but nothing later from this `i` can be shorter.
     *   5. Return the minimum substring found, or an empty string if there is none.
     * Dry run: s = "ADOBECODEBANC", t = "ABC", need = {A=1, B=1, C=1}
     *   index:  0 1 2 3 4 5 6 7 8 9 10 11 12
     *   char:   A D O B E C O D E B A  N  C
     *   start  first valid substring  length  best after this start
     *   i=0    "ADOBEC"                  6    "ADOBEC"
     *   i=1    "DOBECODEBA"             10    "ADOBEC"
     *   i=2    "OBECODEBA"               9    "ADOBEC"
     *   i=3    "BECODEBA"                8    "ADOBEC"
     *   i=4    "ECODEBA"                 7    "ADOBEC"
     *   i=5    "CODEBA"                  6    "ADOBEC"   (6 is not less than 6)
     *   i=6    "ODEBANC"                 7    "ADOBEC"
     *   i=7    "DEBANC"                  6    "ADOBEC"
     *   i=8    "EBANC"                   5    "EBANC"
     *   i=9    "BANC"                    4    "BANC"
     *   i=10, 11, 12: no B left, no valid substring
     *   answer = "BANC"
     * TC: O(n + m^2 * d), where d = number of distinct characters in t (at most min(n, 52)).
     *     There are up to m^2 / 2 (i, j) pairs and each checks the d keys of `need`.
     * SC: O(1), each map holds at most 52 letters (the returned string is not counted)
     */
    public String minWindow(String s, String t) {
        int minLength = Integer.MAX_VALUE;
        int m = s.length();
        int minStart = -1;
        Map<Character, Integer> need = new HashMap<>();

        for (char ch : t.toCharArray()) {
            need.put(ch, need.getOrDefault(ch, 0) + 1);
        }

        for (int i = 0; i < m; i++) {
            Map<Character, Integer> have = new HashMap<>();
            for (int j = i; j < m; j++) {
                char ch = s.charAt(j);
                have.put(ch, have.getOrDefault(ch, 0) + 1);

                boolean flag = true;
                for (char key : need.keySet()) {
                    // if we do not have the character or its frequency is less than required, we break
                    // this is the condition to check if we have all characters of `t` in the current substring
                    if (!have.containsKey(key) || have.get(key) < need.get(key)) {
                        flag = false;
                        break;
                    }
                }
                // first occurence where the if condition satisfies is the minimum we can get for a given i because j is increasing throughout, so we break.
                if (flag && minLength > (j - i + 1)) {
                    minLength = j - i + 1;
                    minStart = i;
                    break;
                }
            }
        }
        return (minLength != Integer.MAX_VALUE) ? (s.substring(minStart, minStart + minLength)) : "";
    }
}

class Solution {
    /*
     * OPTIMAL - sliding window with a frequency array (one pass over t and s)
     * Intuition: grow the window until it has all of t, then shrink it from the left while it
     *   still does.
     * Variables:
     *   freq[c] > 0: the window still needs that many more of c.
     *   freq[c] = 0: the window has exactly as many as needed (or c is not in t and not in it).
     *   freq[c] < 0: the window has extra copies of c (including characters not in t).
     *   need: how many characters of t are still missing. need == 0 means the window is valid.
     * Approach:
     *   1. Use a frequency array to keep track of the characters in `t`.
     *   2. Use a sliding window to find the minimum window in `s` that contains all characters
     *      of `t`.
     *   3. Expanding the right end: if freq[rightChar] > 0, this character was missing, so
     *      need--. Then freq[rightChar]--.
     *   4. While need == 0, save the window if it is the shortest, then contract the left end:
     *      freq[leftChar]++, and if it becomes > 0 a required character was lost, so need++.
     *   5. Return the shortest substring found.
     * Dry run: s = "ADOBECODEBANC", t = "ABC"   (freq shown for A, B, C)
     *   start: freq A=1 B=1 C=1, need=3
     *   right  window        freq A,B,C  need
     *     0    A                0,1,1     2
     *     1    AD               0,1,1     2
     *     2    ADO              0,1,1     2
     *     3    ADOB             0,0,1     1
     *     4    ADOBE            0,0,1     1
     *     5    ADOBEC           0,0,0     0  -> shrink
     *            save "ADOBEC" (6), drop A -> need 1
     *     6    DOBECO           1,0,0     1
     *     7    DOBECOD          1,0,0     1
     *     8    DOBECODE         1,0,0     1
     *     9    DOBECODEB        1,-1,0    1
     *    10    DOBECODEBA       0,-1,0    0  -> shrink
     *            DOBECODEBA (10) not shorter, drop D
     *            OBECODEBA  (9)  not shorter, drop O
     *            BECODEBA   (8)  not shorter, drop B -> freq B=0, still valid
     *            ECODEBA    (7)  not shorter, drop E
     *            CODEBA     (6)  not shorter, drop C -> need 1
     *    11    ODEBAN           0,0,1     1
     *    12    ODEBANC          0,0,0     0  -> shrink
     *            ODEBANC (7) not shorter, drop O
     *            DEBANC  (6) not shorter, drop D
     *            save "EBANC" (5), drop E
     *            save "BANC"  (4), drop B -> need 1
     *   answer = "BANC"
     * TC: O(m + n). n steps to count t, then `right` and `left` each move at most m times.
     * SC: O(128) = O(1), a fixed array covering ASCII (the returned string is not counted)
     */
    public String minWindow(String s, String t) {
        int[] freq = new int[128];

        for (char ch : t.toCharArray()) {
            freq[ch]++;
        }

        int left = 0;
        int minLength = s.length() + 1; // alternative to Integer.MAX_VALUE
        int need = t.length();
        int minStart = 0;

        for (int right = 0; right < s.length(); right++) {
            char rightChar = s.charAt(right);
            if (freq[rightChar] > 0) {
                need--; // indicates the required character is found
            }
            freq[rightChar]--; // acquire

            while (need == 0) {
                if (minLength > (right - left + 1)) {
                    minLength = right - left + 1;
                    minStart = left;
                }

                char leftChar = s.charAt(left);
                freq[leftChar]++; // release
                if (freq[leftChar] > 0) {
                    need++; // released a character that must be included
                }
                left++;
            }
        }
        return (minLength > s.length()) ? "" : s.substring(minStart, minStart + minLength);
    }
}
