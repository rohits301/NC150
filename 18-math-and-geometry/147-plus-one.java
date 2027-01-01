/*
 * Plus One: `digits` holds a large number, most significant digit first. Add 1 to it.
 * Example: digits = [1,2,9] -> [1,3,0]
 * n = digits.length.
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - add one from the right and stop at the first digit below 9
     * Intuition: adding 1 only changes the trailing 9s and the digit just before them.
     * Approach:
     *   1. We can return the same array by just incrementing the unit's place by 1.
     *   2. If the unit's place has a nine, e.g. digits[i] = 9, then digits[i] = 0, and 1 is
     *      carried to digits[i-1].
     *   3. So, instead of creating a new array, we can return the original array with updated
     *      values.
     *   4. Edge case - the array has an overflowing 1:
     *        a) digits = [9],   res = [1,0]
     *        b) digits = [9,9], res = [1,0,0]
     *   5. So, in that case, all the other digits are zero and there is a leading 1.
     *      Hence, we create an array of size = n + 1 and set `res[0] = 1` for the leading 1.
     * Dry run: digits = [1,2,9]
     *   i=2: 9 is not < 9 -> digits[2] = 0    [1,2,0]
     *   i=1: 2 < 9        -> digits[1] = 3    [1,3,0] -> return
     * Dry run: digits = [9,9]
     *   i=1: 9 -> digits[1] = 0    [9,0]
     *   i=0: 9 -> digits[0] = 0    [0,0]
     *   loop ends, carry left over -> res = new int[3], res[0] = 1 -> [1,0,0]
     * TC: O(n), each digit is visited at most once
     * SC: O(1) extra, except when all digits are 9: then a new array of size n + 1 is returned
     */
    public int[] plusOne(int[] digits) {
        int n = digits.length;
        for (int i = n - 1; i >= 0; i--) {
            if (digits[i] < 9) {
                digits[i] += 1;
                return digits;
            }
            digits[i] = 0;
        }

        // reaching here implies, there is an overflowing 1 as carry.
        int[] res = new int[n + 1];
        res[0] = 1;
        return res;
    }
}
