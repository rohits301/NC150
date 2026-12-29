class Solution {
    // refer NEETCODE - all approaches
    // BRUTE FORCE - TLE
    // T: O(n^2), S: O(1)
    /*
     * For each index i, multiply every element except nums[i].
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
    // BETTER
    // T: O(n), S: O(n)
    /*
     * Example: nums = [1,2,3,4]  ->  [24,12,8,6]
     *
     * Approach:
     * - answer[i] = (product of everything left of i) * (product of everything right of i).
     * - `lp[i]` stores the left product:  [1, 1, 2, 6]
     * - `rp[i]` stores the right product: [24, 12, 4, 1]
     * - lp[0] and rp[n-1] are 1, since there is nothing on that side.
     * - Multiply them position by position. No division needed.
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
    // OPTIMAL
    // T: O(n), S: O(1) extra space (answer array is not counted)
    /*
     * Example: nums = [1,2,3,4]  ->  [24,12,8,6]
     *
     * Approach:
     * - Same idea as above, without the two extra arrays.
     * - Pass 1 (left to right): `left` is the running product before i; write it to answer[i].
     *   answer = [1, 1, 2, 6]
     * - Pass 2 (right to left): `right` is the running product after i; multiply it in.
     *   answer = [24, 12, 8, 6]
     *
     * Edge cases (why this beats dividing the total product by nums[i]):
     * - One zero:  [-1,1,0,-3,3] -> [0,0,9,0,0], only the zero's index is non-zero.
     * - Two zeros: [0,4,0]       -> [0,0,0], every product still contains a zero.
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
