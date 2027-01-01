/*
 * Sum of Two Integers: compute a + b without using the '+' or '-' operators.
 * Example: a = 5, b = 3 -> 8
 * `a` = sum without the carries so far, `b` = carries still to be added.
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - add with xor, carry with and
     * Intuition: adding two bits gives a sum bit (a ^ b) and a carry bit (a & b), and the
     *   carry belongs one place to the left.
     * Approach:
     *   1. The sum without carry is calculated using XOR: a ^ b.
     *   2. The carry is calculated using AND and left shift: (a & b) << 1.
     *   3. The carry is left-shifted because it needs to be added to the next higher bit.
     *   4. Negative numbers are handled automatically due to Java's integer representation
     *      (two's complement).
     *   5. Repeat until there is no carry left (b == 0).
     *   Note: compute the carry (`temp`) first, because it needs the old value of `a`.
     * Dry run: a = 5, b = 3   (lowest 4 bits)
     *   step  a       b       temp = (a & b) << 1   new a = a ^ b
     *   1     0101    0011    0010                  0110
     *   2     0110    0010    0100                  0100
     *   3     0100    0100    1000                  0000
     *   4     0000    1000    0000                  1000
     *   b = 0: stop -> answer = a = 1000 = 8
     *
     * Dry run with a negative number: a = -2, b = 3   (32 bits, middle bits shown as ...)
     *   step  a          b          temp       new a
     *   1     11...1110  00...0011  00...0100  11...1101 (-3)
     *   2     11...1101  00...0100  00...1000  11...1001 (-7)
     *   3     11...1001  00...1000  00..10000  11..10001 (-15)
     *   Steps 4 to 30 go on the same way: the carry moves one place left each time.
     *   31    10...0001  10...0000  00...0000  00...0001 (1)
     *   The last carry is shifted out of the 32 bits, so b = 0 -> answer = 1
     * TC: O(1), at most 32 iterations, because the lowest 1 of the carry moves at least one
     *     place left every time
     * SC: O(1)
     */
    public int getSum(int a, int b) {

        while(b != 0){
            int temp = ((a & b) << 1);
            a = (a ^ b);
            b = temp;
        }
        return a;
    }
}
