/*
 * Encode and Decode Strings: turn a list of strings into one string, and back again.
 * Premium problem on LeetCode; available on LintCode.
 * Example: ["hi","a#b"] -> "2#hi3#a#b" -> ["hi","a#b"]
 */
class Solution {
    /*
     * OPTIMAL - length prefix
     * Intuition: a separator alone fails because a string may contain it. If each string is
     *   preceded by its length, we know exactly how many characters to take.
     * Approach:
     *   encode: for each string write length + "#" + string into `sb`.
     *   decode: `i` is the start of a length. Move `j` to the next "#", read `len`,
     *           take the `len` characters after "#", then move both to the following length.
     *           A "#" or digit inside a string is never read as a separator.
     * Dry run:
     *   encode: "hi" -> "2#hi", "a#b" -> "3#a#b", result "2#hi3#a#b"
     *   decode: i=0, j=1, len=2, take "hi",  i=j=4
     *           i=4, j=5, len=3, take "a#b", i=j=9 = end
     * TC: O(L + n) for each of encode and decode
     * SC: O(L + n) for the encoded string or the decoded list
     *   n = number of strings, L = total characters in them
     *   n counts separately because empty strings still take space: ["",""] -> "0#0#"
     */
    public String encode(List<String> strs) {
        StringBuilder sb = new StringBuilder();

        for(String str: strs){
            sb.append(str.length()).append("#").append(str);
        }
        return sb.toString();
    }

    public List<String> decode(String str) {
        List<String> strs = new ArrayList<>();
        int i = 0, j = 0;

        while(j < str.length()){
            while(str.charAt(j) != '#'){
                j++;
            }

            int len = Integer.parseInt(str.substring(i, j));
            i = j + 1 + len;
            strs.add(str.substring(j + 1, i));

            j = i;
        }
        return strs;
    }
}
