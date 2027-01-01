/*
 * Product of Array Except Self: answer[i] = product of all numbers except nums[i].
 * Example: nums = [1,2,3,4] -> [24,12,8,6]
 * n = nums.length (at least 2). The returned array is not counted in SC.
 */
// refer NEETCODE - all approaches
class Solution {
    /*
     * BRUTE - multiply all others (TLE)
     * Intuition: do exactly what the question says for every index.
     * Approach: for each i, multiply every nums[j] with j != i into `product`.
     * Dry run: i=0: 2*3*4 = 24, i=1: 1*3*4 = 12, i=2: 8, i=3: 6
     * TC: O(n^2)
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
     * Intuition: answer[i] = (product left of i) * (product right of i).
     * Approach:
     *   1. `lp[i]` = product of everything before i; `rp[i]` = product of everything after i.
     *   2. lp[0] and rp[n-1] are 1, as there is nothing on that side.
     *   3. Multiply them position by position. No division is needed.
     * Dry run: lp = [1,1,2,6], rp = [24,12,4,1] -> answer = [24,12,8,6]
     * TC: O(n)
     * SC: O(n)
     */
    public int[] productExceptSelf(int[] nums) {

        int n = nums.length;
        int[] answer = new int[n];
        int[] lp = new int[n];
        int[] rp = new int[n];

        lp[0] = 1;
        rp[n - 1] = 1;
        for (int i = 1; i < n; i++) {
            lp[i] = lp[i - 1] * nums[i - 1];
        }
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
     * Intuition: same as BETTER, but keep each side's product in one variable
     *   and use `answer` itself for storage.
     * Approach:
     *   1. Left to right: `left` = product before i; write it to answer[i].
     *   2. Right to left: `right` = product after i; multiply it into answer[i].
     * Dry run:
     *   pass 1: answer = [1,1,2,6]
     *   pass 2: i=2: right=4  -> answer[2]=8
     *           i=1: right=12 -> answer[1]=12
     *           i=0: right=24 -> answer[0]=24  -> [24,12,8,6]
     * TC: O(n)
     * SC: O(1)
     *
     * Why not divide the total product by nums[i]: it breaks when there is a zero.
     *   [-1,1,0,-3,3] -> [0,0,9,0,0]    [0,4,0] -> [0,0,0]
     */
    public int[] productExceptSelf(int[] nums) {

        int n = nums.length;
        int[] answer = new int[n];
        int left = 1, right = 1;
        answer[0] = 1; // nothing to the left of index 0
        answer[n - 1] = 1;

        for (int i = 1; i < n; i++) {
            left = left * nums[i - 1];
            answer[i] = left;
        }
        for (int i = n - 2; i >= 0; i--) {
            right = right * nums[i + 1];
            answer[i] = answer[i] * right;
        }
        return answer;
    }
}
