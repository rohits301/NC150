/*
 * Multiply Strings: num1 and num2 are non-negative integers given as strings. Return their
 * product as a string, without BigInteger or converting the whole input to an integer.
 * Example: num1 = "123", num2 = "456" -> "56088"
 * m = num1.length(), n = num2.length().
 * `s1`, `s2` = the inputs reversed, so index 0 is the units digit.
 * `res` = digits of the product, also units first.
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - school multiplication on an int array
     * Intuition: multiply digit by digit like on paper, and add each result into its place.
     * Approach:
     *   1. The product has at most m + n digits, so `res` has size m + n.
     *      Eg. 999*999 = 998001 (3+3)
     *   2. In multiplying we start with the units place, and then move to tens, hundreds.
     *   3. So, we reverse the given strings to make our lives easier in managing indices.
     *      e.g. "123" * "456" -> s1 = "321", s2 = "654"
     *   4. Instead of directly keeping a string, we calculate the result in an integer array
     *      and convert it to a string in the end.
     *   5. The index for the answer is `i+j`. - by observation
     *      (units * tens goes to tens, tens * tens goes to hundreds, and so on)
     *   6. Add the product to res[i+j]. Then carry = res[i+j] / 10 moves to res[i+j+1], and
     *      res[i+j] % 10 stays.
     *   7. Before converting to a string, we eliminate leading zeroes.
     *   NOTE: Edge case is when any of the strings is "0". All of `res` is then zero, skipping
     *   the zeroes would return an empty string, so it is handled separately.
     * Dry run: num1 = "123", num2 = "456"  ->  s1 = "321", s2 = "654", res = size 6
     *   res is shown as index 0..5 (units first)
     *   i  j   product   res[i+j] before + product    res after
     *   0  0   3*6=18     0 + 18 = 18                 [8,1,0,0,0,0]
     *   0  1   3*5=15     1 + 15 = 16                 [8,6,1,0,0,0]
     *   0  2   3*4=12     1 + 12 = 13                 [8,6,3,1,0,0]
     *   1  0   2*6=12     6 + 12 = 18                 [8,8,4,1,0,0]
     *   1  1   2*5=10     4 + 10 = 14                 [8,8,4,2,0,0]
     *   1  2   2*4=8      2 +  8 = 10                 [8,8,4,0,1,0]
     *   2  0   1*6=6      4 +  6 = 10                 [8,8,0,1,1,0]
     *   2  1   1*5=5      1 +  5 = 6                  [8,8,0,6,1,0]
     *   2  2   1*4=4      1 +  4 = 5                  [8,8,0,6,5,0]
     *   skip the leading zero (index 5), read index 4 down to 0 -> "56088"
     * TC: O(m * n) for the two loops; reversing and building the string add O(m + n)
     * SC: O(m + n), the reversed strings, `res` and the StringBuilder
     */
    public String multiply(String num1, String num2) {
        // handle separately as not handled in the rest of the code.
        if (num1.equals("0") || num2.equals("0")) {
            return "0";
        }

        int m = num1.length();
        int n = num2.length();

        String s1 = new StringBuilder(num1).reverse().toString();
        String s2 = new StringBuilder(num2).reverse().toString();
        int[] res = new int[m + n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                int product = (s1.charAt(i) - '0') * (s2.charAt(j) - '0');

                res[i + j] += product; // actual product
                res[i + j + 1] += res[i + j] / 10; // carry
                res[i + j] = res[i + j] % 10; // value to be stored at index
            }
        }

        int i = res.length - 1;
        StringBuilder sb = new StringBuilder();
        // skip leading zeroes in the result
        while (i >= 0 && res[i] == 0) {
            i--;
        }
        // append remaining digits
        while (i >= 0) {
            sb.append(res[i]);
            i--;
        }

        return sb.toString();
    }
}
