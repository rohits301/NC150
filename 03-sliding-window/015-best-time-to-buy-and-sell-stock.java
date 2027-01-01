/*
 * Best Time to Buy and Sell Stock: prices[i] is the price on day i. Buy on one day and sell on a
 * later day, only once. Return the maximum profit, or 0 if no profit is possible.
 * Example: prices = [7,1,5,3,6,4] -> 5 (buy at 1, sell at 6)
 * n = prices.length.
 */
class Solution {
    // refer NEETCODE
    /*
     * BRUTE - try every pair of buy day and sell day
     * Intuition: the answer is the best `sell price - buy price` with the sell day after the buy day.
     * Approach:
     *   1. For every price, we will try to buy and sell on every other price after that.
     *   2. Keep track of maximum profit so far.
     *   3. Return maximum profit so far.
     * Dry run: prices = [7,1,5,3,6,4]
     *   i=0 (buy 7): profits -6 -2 -4 -1 -3 -> max = 0, maxSoFar = 0
     *   i=1 (buy 1): profits  4  2  5  3    -> max = 5, maxSoFar = 5
     *   i=2 (buy 5): profits -2  1 -1       -> max = 1, maxSoFar = 5
     *   i=3 (buy 3): profits  3  1          -> max = 3, maxSoFar = 5
     *   i=4 (buy 6): profits -2             -> max = 0, maxSoFar = 5
     *   i=5 (buy 4): no later day           -> max = 0, maxSoFar = 5
     *   answer = 5
     * TC: O(n^2), every pair (i, j) with i < j is checked once
     * SC: O(1)
     */
    public int maxProfit(int[] prices) {
        int n = prices.length;
        int maxSoFar = 0;

        for (int i = 0; i < n; i++) {
            int max = 0;
            // buy at prices[i]
            for (int j = i + 1; j < n; j++) {
                // sell at prices[j]
                max = Math.max(max, prices[j] - prices[i]);
            }
            maxSoFar = Math.max(maxSoFar, max);
        }
        return maxSoFar;
    }
}

class Solution {
    /*
     * OPTIMAL - two pointers (sliding window type solution)
     * Intuition: for a given sell day, the best buy day is the cheapest day before it.
     * Approach:
     *   1. We can buy and sell only once.
     *   2. Use two pointers, left and right.
     *   3. left pointer is the buying price, right pointer is the selling price.
     *   4. We start by buying on the first day, so left=0 and right=1 initially.
     *   5. Calculate profit = prices[right] - prices[left].
     *   6. If profit > 0, we can make a profit, so update max profit.
     *   7. If profit <= 0, we cannot make a profit, so move the left pointer to right.
     *   8. Move the right pointer to the next position.
     *   9. The key here is jumping the left pointer to right when the price at right is not higher
     *      than the price at left. We can only buy once, and the day at right is an equal or
     *      better day to buy for every later sell day.
     *   10. Return the maximum profit.
     * Dry run: prices = [7,1,5,3,6,4]
     *   start: left=0 (7), max=0
     *   right=1 (1): profit 1 - 7 = -6 -> left = 1,  max = 0
     *   right=2 (5): profit 5 - 1 =  4 -> left = 1,  max = 4
     *   right=3 (3): profit 3 - 1 =  2 -> left = 1,  max = 4
     *   right=4 (6): profit 6 - 1 =  5 -> left = 1,  max = 5
     *   right=5 (4): profit 4 - 1 =  3 -> left = 1,  max = 5
     *   answer = 5
     * TC: O(n), `right` visits each day once
     * SC: O(1)
     */
    public int maxProfit(int[] prices) {
        int left = 0, right = 1, n = prices.length;
        int max = 0;

        // left = buying price, right = selling price
        while (right < n) {
            int profit = prices[right] - prices[left];
            if (profit > 0) {
                max = Math.max(max, profit);
            } else {
                left = right; // jump `left` to `right` because the price at `right` is not higher
                // we can only buy once, so we need to reset `left` to `right`
            }
            right++;
        }
        return max;
    }
}

class Solution {
    // refer STRIVER DP 35. - PREFERRED SOLUTION
    /*
     * OPTIMAL - remember the minimum price so far
     * Intuition: to maximize profit, we have to buy on the day the stock price is minimum and sell
     *   later when the price is maximum. So carry the minimum forward while scanning.
     * Approach:
     *   1. We can buy and sell only once.
     *   2. If we buy on the `i`th day, we can sell only after it, on days i+1 to n-1.
     *   3. Start with the first day as the buying day (min = prices[0]) and scan from `i=1`.
     *   4. Keep track of profit. If profit is negative, don't sell on the `i`th day. That price is
     *      lower than `min`, so it becomes the new `min`.
     *   5. We buy when price = `min` and sell on the `i`th day if that gives a bigger profit.
     *   NOTE: It is a DP problem, because we are remembering the minimum as we are going forward.
     * Dry run: prices = [7,1,5,3,6,4]
     *   start: min=7, maxProfit=0
     *   i=1 (1): profit -6 -> min = 1,  maxProfit = 0
     *   i=2 (5): profit  4 -> min = 1,  maxProfit = 4
     *   i=3 (3): profit  2 -> min = 1,  maxProfit = 4
     *   i=4 (6): profit  5 -> min = 1,  maxProfit = 5
     *   i=5 (4): profit  3 -> min = 1,  maxProfit = 5
     *   answer = 5
     * TC: O(n), one pass
     * SC: O(1)
     */
    public int maxProfit(int[] prices) {
        int maxProfit = 0;
        int min = prices[0]; // we have to buy on the 0th day so `min=prices[0]` initially

        for (int i = 1; i < prices.length; i++) {
            int profit = prices[i] - min;
            if (profit >= 0) {
                maxProfit = Math.max(maxProfit, profit);
            } else {
                min = prices[i]; // update min if current price is less than min
            }
        }
        return maxProfit;
    }
}
