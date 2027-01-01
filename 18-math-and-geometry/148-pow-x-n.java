/*
 * Pow(x, n): compute x raised to the power n.
 * Example: x = 2.0, n = 10 -> 1024.0;  x = 2.0, n = -3 -> 0.125
 * n = the exponent, |n| = its absolute value.
 * `res` = the answer built so far, `nn` = |n| stored as a long, counted down to 0.
 *
 * NOTE: if n is negative, there is a chance its positive equivalent will overflow `int`.
 * eg. `n = -2147483648, nn = 2147483648`, which is greater than the `int` range, hence we need
 * `long` to store it (Integer.MIN_VALUE = -2^31).
 * Edge cases: x == 0 -> 0, and n == 0 -> 1. The constraints say either x != 0 or n > 0,
 * so 0^0 and 0^(negative) are never asked.
 */
// refer STRIVER for explanation, NEETCODE for code
class Solution {
    /*
     * BRUTE - multiply |n| times (TLE)
     * Intuition: x^n is x multiplied by itself n times.
     * Approach:
     *   1. Keep multiplying `res` by x until `nn` (the exponent) becomes 0.
     *   2. For -ve `n`, we return 1 / res in the end.
     *   3. if x == 0 -> res = 0
     *   4. if n == 0 -> res = 1
     * Dry run: x = 2, n = -3
     *   nn = -3 < 0 -> nn = 3, res = 1
     *   multiply: res = 2   (nn = 2)
     *   multiply: res = 4   (nn = 1)
     *   multiply: res = 8   (nn = 0)
     *   n < 0 -> return 1 / 8 = 0.125
     * TC: O(|n|), one multiplication per unit of the exponent, up to about 2 * 10^9
     * SC: O(1)
     */
    public double myPow(double x, int n) {
        if (x == 0) {
            return 0;
        }

        if (n == 0) {
            return 1;
        }
        double res = 1.0;
        long nn = n; // first convert to long, then multiply with -1 if reqd.
        if (nn < 0) {
            nn *= -1; // convert to positive exponent
        }

        while (nn-- > 0) {
            res *= x;
        }

        return n < 0 ? (1.0 / res) : res;
    }
}

// refer STRIVER
class Solution {
    /*
     * OPTIMAL - binary exponentiation
     * Intuition: instead of performing n multiplications (brute force), we halve the exponent
     *   and square the base. This reduces the number of multiplications from O(|n|) to
     *   O(log |n|), with the same result.
     * Approach:
     *   1. x^n = (x*x)^(n/2)          if n is even
     *      x^n = x * x^(n-1)          if n is odd (n - 1 is even)
     *   2. Convert n to long to safely handle Integer.MIN_VALUE.
     *   3. For negative n, compute x^n as 1 / x^(-n).
     * Dry run: x = 2, n = 10
     *   nn    parity    action            x     res
     *   10    even      x = x*x, nn = 5   4     1
     *    5    odd       res *= x, nn = 4  4     4
     *    4    even      x = x*x, nn = 2   16    4
     *    2    even      x = x*x, nn = 1   256   4
     *    1    odd       res *= x, nn = 0  256   1024
     *   n >= 0 -> return 1024
     *   (for n = -10 the steps are the same and the result is 1 / 1024)
     * TC: O(log |n|), `nn` is halved at least every second iteration
     * SC: O(1)
     */
    public double myPow(double x, int n) {
        if (x == 0) {
            return 0;
        }

        if (n == 0) {
            return 1;
        }

        double res = 1.0;
        long nn = n; // first convert to long, then multiply with -1 if reqd.
        if (nn < 0) {
            nn *= -1;
        }

        while (nn > 0) {
            if (nn % 2 == 1) {
                res *= x;
                nn -= 1;
            } else {
                // even
                x = x * x;
                nn /= 2;
            }
        }

        return n < 0 ? (1.0 / res) : res;
    }
}
