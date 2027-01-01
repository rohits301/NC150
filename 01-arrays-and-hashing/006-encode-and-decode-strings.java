/*
 * Encode and Decode Strings: turn a list of strings into one string, and back again.
 * Premium problem on LeetCode; available on LintCode.
 * Example: ["hi","a#b"] -> "2#hi3#a#b" -> ["hi","a#b"]
 */
// From LintCode
class Solution {
    /*
     * OPTIMAL - length prefix
     * Intuition: a separator alone is not enough, because a string may contain the separator.
     *   If we write the length before each string, we know how many characters belong to it.
     * Approach:
     *   encode: for each string, write (length + "#" + string) into `sb`.
     *   decode: 1. `i` is where a length starts. Move `j` forward to the next "#".
     *           2. The digits between `i` and `j` give `len`.
     *           3. Take the `len` characters after "#". A "#" or digit inside them does not matter.
     *           4. Move `i` and `j` to the start of the next length.
     * Dry run: strs = ["hi","a#b"]
     *   encode:
     *     "hi"  -> sb = "2#hi"
     *     "a#b" -> sb = "2#hi3#a#b"
     *   decode:
     *     index: 0 1 2 3 4 5 6 7 8
     *     char:  2 # h i 3 # a # b
     *     i=0, j moves to 1 -> len = 2, take index 2..3 = "hi",  i = j = 4
     *     i=4, j moves to 5 -> len = 3, take index 6..8 = "a#b", i = j = 9
     *     j = length of the string -> stop -> ["hi","a#b"]
     * TC: O(L + n) for encode and for decode; n = number of strings, L = total characters in them.
     *     Each character is handled once, plus a length and a "#" for each string.
     *     n counts separately because empty strings still take space: ["",""] -> "0#0#"
     * SC: O(L + n) for the encoded string or the decoded list
     */
    public String encode(List<String> strs) {
        StringBuilder sb = new StringBuilder();

        for(String str: strs){
            sb.append(str.length()).append("#").append(str);
        }
        return sb.toString();
    }

    // "i" is always on the number
    // "j" is on "#"
    // and "j+1" on first character of string
    public List<String> decode(String str) {
        List<String> strs = new ArrayList<>();
        int i = 0, j = 0;

        while(j < str.length()){
            while(str.charAt(j) != '#'){
                j++;
            }

            // now str.charAt(j) = '#'
            int len = Integer.parseInt(str.substring(i, j));
            i = j + 1 + len;
            strs.add(str.substring(j + 1, i));

            // setup for next iteration
            j = i;
        }
        return strs;
    }
}
