/*
 * Valid Palindrome: after dropping everything except letters and digits, and ignoring case,
 * does s read the same from both ends?
 * Example: s = "A man, a plan, a canal: Panama" -> true
 * n = s.length(); `i` moves from the start and `j` from the end.
 */
class Solution {
    /*
     * BRUTE - clean the string first, using String methods
     * Intuition: once only lowercase letters and digits are left, just compare both ends.
     * Approach:
     *   1. Remove non-alphanumeric characters with a regex and convert to lowercase.
     *      (Strings are immutable in Java, so this builds a new string.)
     *   2. Compare the characters at `i` and `j`.
     *   3. If they are not equal, return false. Else move both towards the middle.
     *   4. If the pointers cross each other, return true.
     * Dry run: s = "Ab, b:a"
     *   cleaned s = "abba"
     *   index:      0123
     *   i=0, j=3: 'a' == 'a'
     *   i=1, j=2: 'b' == 'b'
     *   i=2, j=1: pointers crossed -> true
     * TC: O(n), the regex, lowercase and comparison passes each read the string once
     * SC: O(n) for the new cleaned string
     */
    public boolean isPalindrome(String s) {
        if (s.length() == 1) {
            return true;
        }

        // to remove non-alphanumeric characters and then convert to lowercase
        s = s.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();

        int i = 0, j = s.length() - 1;
        while (i <= j) {
            char chi = s.charAt(i);
            char chj = s.charAt(j);
            if (chi != chj) {
                return false;
            }
            i++;
            j--;
        }
        return true;
    }
}

class Solution {
    /*
     * OPTIMAL - two pointers with our own character check
     * Intuition: skip the unwanted characters while comparing, so no new string is needed.
     * Approach: two pointers but without any external library
     *   1. `isAlphanumeric()` checks whether a character is a-z, A-Z or 0-9.
     *   2. If the character at `i` or `j` is not alphanumeric, move past it.
     *   3. Convert both characters to lowercase if they are uppercase, by adding ('a' - 'A').
     *      That is 32, e.g. 'B' (66) + 32 = 'b' (98).
     * Dry run: s = "Ab, b:a"
     *   index:  0:'A' 1:'b' 2:',' 3:' ' 4:'b' 5:':' 6:'a'
     *   i=0, j=6: 'A' -> 'a', equals 'a'   -> i=1, j=5
     *   i=1, j=5: s[5] = ':' not wanted    -> j=4
     *   i=1, j=4: 'b' equals 'b'           -> i=2, j=3
     *   i=2, j=3: s[2] = ',' not wanted    -> i=3
     *   i=3, j=3: s[3] = ' ' not wanted    -> i=4
     *   i=4 > j=3: stop -> true
     *
     *   Why not just add 32 to everything: s = "0P". '0' (48) + 32 = 'P' (80), which would
     *   wrongly match. So we only add 32 to uppercase letters. "0P" -> false.
     * TC: O(n), each step moves `i` or `j`, so there are at most n steps
     * SC: O(1), only the two pointers and two chars
     */
    public boolean isPalindrome(String s) {
        int i = 0, j = s.length() - 1;
        while (i <= j) {
            char ch1 = s.charAt(i);
            char ch2 = s.charAt(j);

            if (!isAlphanumeric(ch1)) {
                i++;
            } else if (!isAlphanumeric(ch2)) {
                j--;
            } else {
                // both i and j are alphanumeric
                // convert ch1 and ch2 to lowercase if they are uppercase
                // ONLY WORKS FOR ASCII CHARACTERS
                if (ch1 >= 'A' && ch1 <= 'Z') {
                    ch1 += 'a' - 'A';
                }
                if (ch2 >= 'A' && ch2 <= 'Z') {
                    ch2 += 'a' - 'A';
                }

                if (ch1 != ch2) {
                    return false;
                }
                i++;
                j--;
            }
        }
        return true;
    }

    private boolean isAlphanumeric(char ch) {
        if (ch >= 'A' && ch <= 'Z') {
            return true;
        } else if (ch >= 'a' && ch <= 'z') {
            return true;
        } else if (ch >= '0' && ch <= '9') {
            return true;
        }
        return false;
    }
}

class Solution {
    /*
     * OPTIMAL - two pointers with Character methods (suggested by ChatGPT, same complexity)
     * Intuition: same as above, with Java doing the character checks.
     * Approach: use `Character.isLetterOrDigit()` to check for alphanumeric characters and
     *   `Character.toLowerCase()` to convert to lowercase. These also work beyond ASCII.
     * Dry run: s = "0, P"
     *   i=0, j=3: '0' is a digit, 'P' is a letter -> compare '0' with 'p' -> not equal -> false
     * TC: O(n), each step moves `i` or `j`
     * SC: O(1), no new string is built
     */
    public boolean isPalindrome(String s) {
        int i = 0, j = s.length() - 1;

        while (i <= j) {
            char ch1 = s.charAt(i);
            char ch2 = s.charAt(j);

            if (!Character.isLetterOrDigit(ch1)) {
                i++;
            } else if (!Character.isLetterOrDigit(ch2)) {
                j--;
            } else {
                // Both i and j are alphanumeric
                // Convert to lowercase for case-insensitive comparison
                if (Character.toLowerCase(ch1) != Character.toLowerCase(ch2)) {
                    return false;
                }
                i++;
                j--;
            }
        }

        return true;
    }
}
