/*
 * Reverse Bits: reverse the order of the 32 bits of n.
 * Example: n = 10 (00000000000000000000000000001010)
 *          -> 1342177280 (01010000000000000000000000000000)
 * `res` = the reversed number being built; bit positions are 0 (rightmost) to 31 (leftmost).
 */
// refer NEETCODE
public class Solution {
    /*
     * OPTIMAL - move the bits one by one
     * Intuition: reversing means the bit at position i goes to position 31 - i.
     * Approach:
     *   1. Right shift the number by i and use '&' with 1 to extract bit i.
     *      (`n >> i` does not change n. For a negative n, `>>` fills the left side with 1s,
     *      but `& 1` keeps only the one bit we want.)
     *   2. To reverse the bits, set the extracted bit at position (31 - i) in the result,
     *      using `bit << (31 - i)` and '|'.
     *   3. Do this for all 32 positions, because leading 0s become trailing 0s.
     * Dry run: n = 10 = 00000000000000000000000000001010
     *   start: res = 00000000000000000000000000000000
     *   i=0: (n >> 0) & 1 = 0 -> nothing set
     *        res = 00000000000000000000000000000000
     *   i=1: (n >> 1) & 1 = 1 -> set position 30
     *        res = 01000000000000000000000000000000
     *   i=2: (n >> 2) & 1 = 0 -> nothing set
     *        res = 01000000000000000000000000000000
     *   i=3: (n >> 3) & 1 = 1 -> set position 28
     *        res = 01010000000000000000000000000000
     *   i=4 to 31: n >> i is 0, so every bit is 0 and res does not change
     *   answer = 01010000000000000000000000000000 = 1342177280
     * TC: O(1), the loop always runs 32 times
     * SC: O(1)
     */
    public int reverseBits(int n) {
        int res = 0;
        for (int i = 0; i < 32; i++) {
            int bit = ((n >> i) & 1);
            res |= (bit << (31 - i));
        }
        return res;
    }
}
