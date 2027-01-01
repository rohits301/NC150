/*
 * Counting Bits: for every i from 0 to n, count the 1s in the binary form of i.
 * Return the counts in an array of size n + 1.
 * Example: n = 5 -> [0,1,1,2,1,2]
 * `dp[i]` = number of 1s in the binary form of i.
 */
class Solution {
    /*
     * BRUTE - count the bits of every number separately
     * Intuition: solve "number of 1 bits" once for each number from 0 to n.
     * Approach:
     *   1. For every integer up to n, call the function findOnes(i).
     *   2. findOnes(i): while i > 0,
     *      `i & 1` is the last bit (1 if it is set), so add it to `count`,
     *      then `i = i >> 1` (equivalent to i / 2).
     *   3. This O(log n) operation is performed n + 1 times, hence O(n log n) time.
     * Dry run: n = 5
     *   i=0 (0):   loop does not run                   -> dp[0] = 0
     *   i=1 (1):   bits read: 1          count 1       -> dp[1] = 1
     *   i=2 (10):  bits read: 0, 1       count 0, 1    -> dp[2] = 1
     *   i=3 (11):  bits read: 1, 1       count 1, 2    -> dp[3] = 2
     *   i=4 (100): bits read: 0, 0, 1    count 0, 0, 1 -> dp[4] = 1
     *   i=5 (101): bits read: 1, 0, 1    count 1, 1, 2 -> dp[5] = 2
     *   answer = [0,1,1,2,1,2]
     * TC: O(n log n), findOnes(i) takes one step per bit of i, at most about log2(n) + 1 steps
     * SC: O(n) for the answer array, O(1) extra
     */
    public int[] countBits(int n) {
        if (n == 0) {
            return new int[]{0};
        }
        int[] dp = new int[n + 1]; // initially all are 0
        for (int i = 0; i <= n; i++) {
            dp[i] = findOnes(i);
        }
        return dp;
    }

    public int findOnes(int n) {
        int count = 0;
        while (n > 0) {
            count += (n & 1);
            n >>= 1;
        }
        return count;
    }
}

// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - dynamic programming with the highest power of 2
     * Intuition: any integer i >= 1 can be written as `i = offset + remainder`, where offset is
     *   the largest power of 2 ≤ i (its highest bit), and `remainder = i - offset` is the part
     *   without that highest bit. So the bit count of i = 1 (for the highest bit) + the bit
     *   count of the remainder, which is smaller than i and already known.
     *   For i = 5 (binary 101): offset = 4 (100), remainder = 1, so dp[5] = 1 + dp[1] = 2.
     *   For i = 8 (binary 1000): offset = 8 (1000), remainder = 0, so dp[8] = 1 + dp[0] = 1.
     * Approach:
     *   1. Start with offset = 1 and dp[0] = 0.
     *   2. When i reaches offset * 2, i is the next power of 2, so set offset = i.
     *   3. Use the recurrence `dp[i] = 1 + dp[i - offset]`.
     * Dry run: n = 8
     *   i   binary  offset*2 == i?  offset  i - offset  dp[i]
     *   1   0001    2 == 1, no      1       0           1 + dp[0] = 1
     *   2   0010    2 == 2, yes     2       0           1 + dp[0] = 1
     *   3   0011    4 == 3, no      2       1           1 + dp[1] = 2
     *   4   0100    4 == 4, yes     4       0           1 + dp[0] = 1
     *   5   0101    8 == 5, no      4       1           1 + dp[1] = 2
     *   6   0110    8 == 6, no      4       2           1 + dp[2] = 2
     *   7   0111    8 == 7, no      4       3           1 + dp[3] = 3
     *   8   1000    8 == 8, yes     8       0           1 + dp[0] = 1
     *   answer = [0,1,1,2,1,2,2,3,1]
     * TC: O(n), one constant-time step for each i
     * SC: O(n) for the answer array (dp itself), O(1) extra
     */
    public int[] countBits(int n) {
        // dp[i] will hold the number of 1's in the binary representation of i
        int[] dp = new int[n + 1];

        // 'offset' tracks the current highest power of 2 ≤ i
        int offset = 1;

        // We start from i = 1 because dp[0] is already 0
        for (int i = 1; i <= n; i++) {

            /*
             * If we've reached exactly twice the current offset, it means
             * we're now at the next power of two (e.g., from 1 to 2, from 2 to 4, 4 to 8, etc.).
             * So we update offset to reflect this.
             */
            if (offset * 2 == i) {
                offset = i;
            }

            /*
             * Number of set bits in i is:
             * 1 (for the leading bit contributed by offset) + dp[i - offset] (set bits in the remainder after removing that leading bit)
             */
            dp[i] = 1 + dp[i - offset];
        }

        // Return the array populated with bit counts for 0..n
        return dp;
    }
}
