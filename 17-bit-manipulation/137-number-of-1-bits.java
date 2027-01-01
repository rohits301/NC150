/*
 * Number of 1 Bits: count the set bits (1s) in the binary form of n.
 * Example: n = 11 (binary 1011) -> 3
 * `res` = number of set bits counted so far.
 * Both solutions loop while n > 0, which fits the constraint 1 <= n <= 2^31 - 1.
 *   A negative int (bit 31 set) would return 0.
 */
// refer NEETCODE
class Solution {
    /*
     * BRUTE - check the bits one by one
     * Intuition: n % 2 is the last bit of n, and shifting right by one brings the next bit
     *   to the last place.
     * Approach:
     *   1. Add n % 2 to `res`.
     *   2. Shift n right by one.
     *   3. Repeat until n becomes 0.
     * Dry run: n = 44 (binary 101100)
     *   n = 101100 (44): last bit 0 -> res = 0
     *   n = 10110  (22): last bit 0 -> res = 0
     *   n = 1011   (11): last bit 1 -> res = 1
     *   n = 101    (5):  last bit 1 -> res = 2
     *   n = 10     (2):  last bit 0 -> res = 2
     *   n = 1      (1):  last bit 1 -> res = 3
     *   n = 0: stop -> answer = 3   (6 iterations)
     * TC: O(1), one iteration per bit up to the highest set bit, so at most 31 for an int
     * SC: O(1)
     */
    public int hammingWeight(int n) {
        int res = 0;
        while (n > 0) {
            res += (n % 2); // remainder is either 1 or 0
            // 1 => the bit is set
            // 0 => the bit is not set
            n = (n >> 1); // dividing the number by 2
        }
        return res;
    }
}

class Solution {
    /*
     * OPTIMAL - BIT MASK, jumping over the zeros from one set bit to the next
     * Intuition: `n - 1` turns the lowest set bit of n into 0 and the 0s below it into 1s.
     *   So `n & (n - 1)` removes exactly the lowest set bit.
     * Approach:
     *   1. Use Kernighan's Algorithm.
     *   2. Repeatedly flip the least significant set bit of the number to 0.
     *   3. This is done using the expression `n & (n - 1)`, which clears the lowest set bit.
     *   4. Repeat until the number becomes 0. The number of steps is the number of set bits.
     * Dry run: n = 44 (binary 101100)
     *   n = 101100 (44), n - 1 = 101011 (43), n & (n - 1) = 101000 (40) -> res = 1
     *   n = 101000 (40), n - 1 = 100111 (39), n & (n - 1) = 100000 (32) -> res = 2
     *   n = 100000 (32), n - 1 = 011111 (31), n & (n - 1) = 000000 (0)  -> res = 3
     *   n = 0: stop -> answer = 3   (3 iterations, the brute force needs 6)
     * TC: O(1), one iteration per set bit, so at most 31 for a positive int
     * SC: O(1)
     */
    public int hammingWeight(int n) {
        int res = 0;
        while (n > 0) {
            // the below operation is - Kernighan's Algorithm
            // decrease 1 from number
            // so if its last bit is 1, this will make it 0
            // (in general, the lowest 1 becomes 0 and the 0s below it become 1s)
            // "&" to remove that 1 from n
            // so that the new value of "n" doesn't contain the counted 1
            n = (n & (n - 1));
            res += 1;
        }
        return res;
    }
}
