/*
 * Reverse Integer: reverse the digits of x. Return 0 if the result does not fit in a 32-bit
 * signed integer. 64-bit integers are not allowed.
 * Example: x = -123 -> -321
 * `res` = the reversed number built so far, `digit` = the last digit taken from x.
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - move digits one by one, checking for overflow first
     * Intuition: Multiplying the result by 10 shifts its digits left, and adding the next digit
     *   appends it to the end. This process reverses the number.
     * Approach:
     *   1. Reverse the integer by extracting digits one by one (`x % 10`, then `x / 10`) and
     *      building the result using `res = res * 10 + digit`.
     *   2. In Java, x % 10 keeps the sign of x, so negative numbers need no separate handling.
     *
     * Edge Case Explanation:
     *   1. The reversed number may overflow the 32-bit signed integer range.
     *   2. For positive numbers (e.g., x = 2147483647), reversing gives 7463847412, which exceeds
     *      Integer.MAX_VALUE (2147483647).
     *   3. To detect overflow before it happens, check if `res > MAX / 10` or
     *      (`res == MAX / 10` and `digit > 7`).
     *   4. This works because if `res` is at the threshold (`214748364`), only digits 0-7 can be
     *      safely added.
     *   5. If `digit > 7`, the result will exceed the maximum allowed value.
     *   6. For negative numbers (e.g., x = -2147483648), reversing gives -8463847412, which is
     *      less than Integer.MIN_VALUE (-2147483648).
     *   7. To detect underflow, check if `res < MIN / 10` or (`res == MIN / 10` and `digit < -8`).
     *   8. This works because if `res` is at the threshold (`-214748364`), only digits -8 to 0
     *      are safe.
     *   9. If `digit < -8`, the result will be less than the minimum allowed value.
     *   10. These checks ensure we never build a number larger than Integer.MAX_VALUE or smaller
     *       than Integer.MIN_VALUE during reversal.
     *   11. If overflow or underflow is detected, return 0.
     *
     * Dry run: x = -123
     *   digit = -3, x = -12, res = 0:   both checks false -> res = -3
     *   digit = -2, x = -1,  res = -3:  both checks false -> res = -32
     *   digit = -1, x = 0,   res = -32: both checks false -> res = -321
     *   x = 0: stop -> answer = -321
     *
     * Dry run, overflow: x = 1534236469   (MAX / 10 = 214748364, MAX % 10 = 7)
     *   digits 9,6,4,6,3,2,4,3,5 are added with both checks false:
     *   res = 9, 96, 964, 9646, 96463, 964632, 9646324, 96463243, 964632435
     *   last step: digit = 1, x = 0, res = 964632435
     *     res > MAX / 10?                          964632435 > 214748364, yes -> return 0
     *     (res == MAX / 10 and digit > 7) and the underflow check are not needed
     *
     * Dry run, just fits: x = 1463847412
     *   digits 2,1,4,7,4,8,3,6,4 give res = 214748364
     *   last step: digit = 1, x = 0, res = 214748364
     *     res > MAX / 10?                    214748364 > 214748364, no
     *     res == MAX / 10 and digit > 7?     equal, but 1 > 7, no
     *     res < MIN / 10?                    214748364 < -214748364, no
     *     res == MIN / 10 and digit < -8?    not equal, no
     *     res = 2147483641 -> answer = 2147483641
     * TC: O(log10 |x|), one iteration per digit of x, so at most 10 for an int
     * SC: O(1)
     */
    public int reverse(int x) {
        int MAX = Integer.MAX_VALUE; // 2147483647
        int MIN = Integer.MIN_VALUE; // -2147483648

        int res = 0;
        while (x != 0) {
            int digit = x % 10;
            x = x / 10;

            if (res > MAX / 10 ||
                (res == MAX / 10 && digit > MAX % 10)) {
                // System.out.println(res);
                return 0;
            }

            if (res < MIN / 10 ||
                (res == MIN / 10 && digit < MIN % 10)) {
                // System.out.println(res);
                return 0;
            }
            res = res * 10 + digit;
        }
        return res;
    }
}
