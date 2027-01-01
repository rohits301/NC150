/*
 * Partition Labels: split `s` into as many parts as possible so that each letter appears in at
 * most one part. Return the part sizes. `s` has lowercase English letters.
 * Example: s = "abacbdee" -> [5,1,2], from "abacb", "d", "ee"
 * N = s.length().
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - greedy, close a part at the last occurrence
     * Intuition: a part that contains a letter must reach that letter's last occurrence. Once every
     *   letter in the current part has its last occurrence inside it, close it. Closing as early as
     *   possible makes each part as small as possible, so we get the most parts.
     * Approach:
     *   1. Store the last index of every character: map (char -> last index).
     *   2. Walk through the string. `end` = the farthest last index of any character in the current
     *      part, `size` = the length of the current part.
     *   3. When i == end, none of the part's letters appears later: add `size` to `res` and reset it.
     * Dry run: s = "abacbdee"
     *   index:  0 1 2 3 4 5 6 7
     *   s:      a b a c b d e e
     *   map = {a:2, b:4, c:3, d:5, e:7}
     *   i  char  last  end  size
     *   0   a     2     2    1
     *   1   b     4     4    2
     *   2   a     2     4    3
     *   3   c     3     4    4
     *   4   b     4     4    5    i == end -> res = [5]
     *   5   d     5     5    1    i == end -> res = [5,1]
     *   6   e     7     7    1
     *   7   e     7     7    2    i == end -> res = [5,1,2]
     * TC: O(N), two passes over s
     * SC: O(1), the map and `res` hold at most 26 entries (lowercase letters)
     */
    public List<Integer> partitionLabels(String s) {
        List<Integer> res = new ArrayList<>();

        // maintains the last index of the characters
        // if key is already present the map updates the value
        Map<Character, Integer> map = new HashMap<>();
        for (int i = 0; i < s.length(); i++) {
            map.put(s.charAt(i), i);
        }

        int size = 0, end = 0;
        for (int i = 0; i < s.length(); i++) {
            size++;
            end = Math.max(end, map.get(s.charAt(i)));

            if (i == end) {
                // new partition
                res.add(size);
                size = 0;
            }
        }
        return res;
    }
}
