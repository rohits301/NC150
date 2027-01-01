/*
 * Product of Array Except Self: answer[i] = product of all numbers except nums[i].
 * Example: nums = [1,2,3,4] -> [24,12,8,6]
 * n = nums.length (at least 2). The returned array is not counted in SC.
 */
// refer NEETCODE - all approaches
class Solution {
    /*
     * BRUTE - multiply all others (TLE)
     * Intuition: do exactly what the question says, for every index.
     * Approach: for each i, multiply every nums[j] with j != i into `product`.
     * Dry run: nums = [1,2,3,4]
     *   i=0: 2 * 3 * 4 = 24
     *   i=1: 1 * 3 * 4 = 12
     *   i=2: 1 * 2 * 4 = 8
     *   i=3: 1 * 2 * 3 = 6    -> [24,12,8,6]
     * TC: O(n^2), for each of the n indices we go through all n numbers
     * SC: O(1)
     */
    public int[] productExceptSelf(int[] nums) {
        int n = nums.length;
        int[] res = new int[n];

        for (int i = 0; i < n; i++) {
            int product = 1;
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    continue;
                }
                product *= nums[j];
            }
            res[i] = product;
        }
        return res;
    }
}

class Solution {
    /*
     * BETTER - left and right product arrays
     * Intuition: answer[i] = (product of everything left of i) * (product of everything right of i).
     * Approach:
     *   1. `lp[i]` = product of the numbers before i, `rp[i]` = product of the numbers after i.
     *   2. lp[0] and rp[n-1] are 1, as there is nothing on that side.
     *   3. Multiply them position by position. No division is needed.
     * Dry run: nums = [1,2,3,4]
     *   lp, left to right: [1, 1*1, 1*2, 2*3]  = [1,1,2,6]
     *   rp, right to left: [12*2, 4*3, 1*4, 1] = [24,12,4,1]
     *   answer = [1*24, 1*12, 2*4, 6*1]        = [24,12,8,6]
     * TC: O(n), three separate passes
     * SC: O(n) for `lp` and `rp`
     */
    public int[] productExceptSelf(int[] nums) {

        int n = nums.length;
        int[] answer = new int[n];
        int[] lp = new int[n]; //left product = product of ele. before i
        int[] rp = new int[n]; //right product = product of ele. after i

        // handling corner cases
        lp[0] = 1;
        rp[n - 1] = 1;
        // creating left product array
        for (int i = 1; i < n; i++) {
            lp[i] = lp[i - 1] * nums[i - 1];
        }
        // creating right product array
        for (int i = n - 2; i >= 0; i--) {
            rp[i] = rp[i + 1] * nums[i + 1];
        }

        for (int i = 0; i < n; i++) {
            answer[i] = lp[i] * rp[i];
        }
        return answer;
    }
}

class Solution {
    /*
     * OPTIMAL - running products
     * Intuition: same idea as BETTER, but keep each side's product in one variable and
     *   build the result directly in `answer`.
     * Approach:
     *   1. Left to right: `left` = product of the numbers before i. Write it to answer[i].
     *   2. Right to left: `right` = product of the numbers after i. Multiply it into answer[i].
     * Dry run: nums = [1,2,3,4]
     *   left to right:
     *     i=1: left = 1, answer[1] = 1
     *     i=2: left = 2, answer[2] = 2
     *     i=3: left = 6, answer[3] = 6     answer = [1,1,2,6]
     *   right to left:
     *     i=2: right = 4,  answer[2] = 2 * 4  = 8
     *     i=1: right = 12, answer[1] = 1 * 12 = 12
     *     i=0: right = 24, answer[0] = 1 * 24 = 24    answer = [24,12,8,6]
     * TC: O(n), two passes
     * SC: O(1), only `left` and `right` besides the answer
     *
     * Why not take the product of all numbers and divide it by nums[i]?
     *   When nums[i] is 0, that is a division by zero, so it fails.
     *   (The problem also asks for a solution without division.)
     *   Multiplying the left and right products handles zeros with no special case:
     *   one zero:  [-1,1,0,-3,3] -> [0,0,9,0,0], only the zero's index is non-zero
     *   two zeros: [0,4,0]       -> [0,0,0], every product still contains a zero
     */
    public int[] productExceptSelf(int[] nums) {

        int n = nums.length;
        int[] answer = new int[n];
        int left = 1, right = 1;
        // initializing corner elements
        answer[0] = 1;
        answer[n - 1] = 1;

        // building answer with left product, that is answer[i] = product of num before i
        for (int i = 1; i < n; i++) {
            left = left * nums[i - 1];
            answer[i] = left;
        }
        // building answer with right product, that is, we have left product already in
        // answer[i], so multiply it with right product of i to get final answer
        for (int i = n - 2; i >= 0; i--) {
            right = right * nums[i + 1];
            answer[i] = answer[i] * right;
        }
        // this handles corner cases as answer[n-1] is updating in the first iteration
        // and ans[0] is updated in the second iteration
        return answer;
    }
}
