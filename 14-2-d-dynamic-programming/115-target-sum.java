/*
 * Target Sum: put + or - in front of every number so that the total equals target. Count the ways.
 * Example: nums = [1,2,1], target = 2 -> 2   (+1+2-1 and -1+2+1)
 * n = nums.length, totalSum = sum of all nums
 * i = index of the number we are signing. +0 and -0 count as two different expressions.
 *
 * Two ideas are used:
 *   Signs (first two approaches): recurse on (i, remaining target), trying + and -.
 *   Subset sum (last four): split nums into a plus group with sum s1 and a minus group with sum s2.
 *     s1 + s2 = totalSum and s1 - s2 = target, so s1 = (totalSum + target) / 2 = k.
 *     Count the subsets of nums with sum k. For the example: totalSum = 4, k = 3, and the subsets
 *     are {1,2} (the first 1) and {2,1} (the last 1).
 */
// refer NEETCODE - code, and STRIVER - DP 17,18,21
class Solution {
    /*
     * BRUTE - try + and - for every number
     * Intuition: a plus sign, a minus sign, or both may lead to the target, so explore all
     *   possibilities with recursion.
     * Approach:
     *   1. For every i, explore adding a + sign and a - sign.
     *   2. Starting from the back, we want to make `target` with nums[0..i].
     *   3. Plus -> reduce target by nums[i].
     *   4. Minus -> reduce target by -nums[i].
     *   5. The result is the sum of both.
     *   6. Base case: at i == 0 only nums[0] is left, so check both +nums[0] and -nums[0].
     *      This also handles nums[0] = 0, where both checks succeed.
     *      e.g. nums = [0,0,2], target = 2 has 4 ways:
     *        +0 +0 +2,  +0 -0 +2,  -0 +0 +2,  -0 -0 +2
     * Dry run: nums = [1,2,1], target = 2, written as (i, target)
     *   (2,2) = (1,1) + (1,3) = 1 + 1 = 2
     *     (1,1)  [+1 used] = (0,-1) + (0,3) = 1 + 0 = 1        -nums[0] = -1
     *     (1,3)  [-1 used] = (0,1) + (0,5)  = 1 + 0 = 1        +nums[0] = 1
     * TC: O(2^n), two calls per number
     * SC: O(n), the recursion stack
     */
    public int findTargetSumWays(int[] nums, int target) {
        int n = nums.length;
        return dfs(n - 1, target, nums);
    }

    private int dfs(int i, int target, int[] nums) {
        // base case
        if (i == 0) {
            int ways = 0;
            if (nums[0] == target) {
                ways += 1;
            }
            if (-nums[0] == target) {
                ways += 1;
            }
            return ways;
        }

        int plus = dfs(i - 1, target - nums[i], nums);
        int negative = dfs(i - 1, target - (-nums[i]), nums);

        return (plus + negative);
    }
}

class Solution {
    /*
     * BETTER - memoization on (i, remaining target)
     * Intuition: the same (i, target) can be reached with different signs, so store its result.
     *   The target can be negative, so it cannot be used as a column index directly.
     * Approach:
     *   1. Targets that can be made are in the range -totalSum to +totalSum, so a 2D array works.
     *   2. That range has 2*totalSum + 1 values. This is the second dimension.
     *   3. `target` is stored at column `target + totalSum`.
     *   4. NOTE: in the recursion tree the remaining target can go past totalSum (or below
     *      -totalSum) because of the opposite sign, so check index >= 0 && index < dp[0].length
     *      before reading or writing.
     *   5. Integer.MIN_VALUE means not computed.
     * Dry run: nums = [1,2,1], target = 2, totalSum = 4, column = target + 4
     *   (2,2) = (1,1) + (1,3)
     *     (1,1) = (0,-1) + (0,3) = 1      stored at dp[1][5]
     *     (1,3) = (0,1) + (0,5) = 1       stored at dp[1][7]
     *   (2,2) = 2                         stored at dp[2][6]
     *   The other cells stay Integer.MIN_VALUE, and i = 0 is the base case, which is not stored.
     * TC: O(n*totalSum) states are cached (totalSum, not target, sets the table size).
     *     Remaining targets outside the range are not cached, so the worst case is O(2^n),
     *     e.g. when |target| is far larger than totalSum.
     * SC: O(n*totalSum) + O(n), the dp array and the recursion stack
     */
    public int findTargetSumWays(int[] nums, int target) {
        int n = nums.length;
        int totalSum = 0;
        for(int num: nums){
            totalSum += num;
        }
        int[][] dp = new int[n][2*totalSum + 1];
        for(int[] ar: dp){
            Arrays.fill(ar, Integer.MIN_VALUE);
        }
        return dfs(n-1, target, nums, totalSum, dp);
    }
    private int dfs(int i, int target, int [] nums, int totalSum, int[][] dp){
        // base case
        if(i == 0){
            int ways = 0;
            if(nums[0] == target){
                ways += 1;
            }
            if(-nums[0] == target){
                ways += 1;
            }
            return ways;
        }
        
        int index = totalSum + target;
        if(index >= 0 && index < dp[0].length && dp[i][index] != Integer.MIN_VALUE){
            return dp[i][index];
        }
        int plus = dfs(i-1, target - nums[i], nums, totalSum, dp);
        int negative = dfs(i-1, target - (-nums[i]), nums, totalSum, dp);

        if(index >= 0 && index < dp[0].length){
            dp[i][index] = (plus + negative);
        }
        return (plus + negative);
    }
}

class Solution {
    /*
     * BRUTE - recursion on subset sum = k
     * Intuition: see "Subset sum" at the top. This is similar to Striver DP 18.
     * Approach:
     *   1. The problem is now: count the ways to get subset sum k = (totalSum + target) / 2.
     *   2. Edge cases (the previous approach had one for an index out of bounds, here we have these):
     *      a) totalSum + target > 2*totalSum, that is target > totalSum. The count would be 0
     *         anyway, so this only returns early.
     *      b) totalSum + target must be even. Otherwise the two groups don't exist.
     *      c) totalSum + target < 0. This means target < -totalSum, which cannot be made.
     *   3. pick -> reduce k by nums[i] and move on. notPick -> move on with the same k.
     *   4. Base case at i == 0:
     *      a) k == 0 and nums[0] == 0 -> 2, because picking and not picking the 0 are two
     *         different subsets (+0 and -0). e.g. nums = [0,0,2], target = 2.
     *      b) k == 0, or nums[0] == k -> 1.
     *      c) else 0.
     *   NOTE: a 0 that is not at i = 0, e.g. nums = [1,0,2], target = 1: pick and notPick make the
     *   same call, and we add both, so +0 and -0 are both counted.
     * Dry run: nums = [1,2,1], target = 2 -> k = (4 + 2) / 2 = 3, written as (i, k)
     *   (2,3) = pick (1,2) + notPick (1,3) = 1 + 1 = 2
     *     (1,2) = pick (0,0) + notPick (0,2) = 1 + 0 = 1      (0,0): k = 0, take nothing
     *     (1,3) = pick (0,1) + notPick (0,3) = 1 + 0 = 1      (0,1): nums[0] == 1
     * TC: O(2^n), two calls per number
     * SC: O(n), the recursion stack
     */
    public int findTargetSumWays(int[] nums, int target) {
        int n = nums.length;
        int totalSum = 0;
        for (int num : nums) {
            totalSum += num;
        }
        if ((totalSum + target) > 2 * totalSum ||
            (totalSum + target) % 2 != 0 || 
            (totalSum + target) < 0) {
            return 0;
        }

        int k = (totalSum + target) / 2;

        return dfs(n - 1, k, nums);
    }

    private int dfs(int i, int k, int[] nums) {
        // base case
        if (i == 0) {
            if (k == 0 && nums[0] == 0) {
                return 2;
            }
            if (k == 0 || nums[0] == k) {
                return 1;
            }
            return 0;
        }

        int pick = 0;
        if (k >= nums[i]) {
            pick = dfs(i - 1, k - nums[i], nums);
        }
        int notPick = dfs(i - 1, k, nums);

        return (pick + notPick);
    }
}

class Solution {
    /*
     * BETTER - memoization on subset sum
     * Intuition: k is never negative, so (i, k) can index a 2D array directly.
     * Approach:
     *   1. Standard memoization on (i, k).
     *   2. Initialize with -1, as a number of ways cannot be negative.
     * Dry run: nums = [1,2,1], target = 2, k = 3
     *   (2,3) = pick (1,2) + notPick (1,3)
     *     (1,2) = (0,0) 1 + (0,2) 0 = 1     stored at dp[1][2]
     *     (1,3) = (0,1) 1 + (0,3) 0 = 1     stored at dp[1][3]
     *   dp[2][3] = 2. All other cells stay -1.
     * TC: O(n*(k+1)), each state is computed once, k = (totalSum + target) / 2
     * SC: O(n*(k+1)) + O(n), the dp array and the recursion stack
     */
    public int findTargetSumWays(int[] nums, int target) {
        int n = nums.length;
        int totalSum = 0;
        for (int num : nums) {
            totalSum += num;
        }
        if ((totalSum + target) > 2 * totalSum ||
            (totalSum + target) % 2 != 0 || 
            (totalSum + target) < 0) {
            return 0;
        }

        int k = (totalSum + target) / 2;
        int[][] dp = new int[n][k + 1];
        for(int[] ar: dp){
            Arrays.fill(ar, -1);
        }

        return dfs(n - 1, k, nums, dp);
    }

    private int dfs(int i, int k, int[] nums, int[][] dp) {
        // base case
        if (i == 0) {
            if (k == 0 && nums[0] == 0) {
                return 2;
            }
            if (k == 0 || nums[0] == k) {
                return 1;
            }
            return 0;
        }

        if(dp[i][k] != -1){
            return dp[i][k];
        }
        int pick = 0;
        if (k >= nums[i]) {
            pick = dfs(i - 1, k - nums[i], nums, dp);
        }
        int notPick = dfs(i - 1, k, nums, dp);

        return dp[i][k] = (pick + notPick);
    }
}

class Solution {
    /*
     * BETTER - tabulation
     * Intuition: row i needs only row i-1, so fill from the first number to the last.
     * Approach:
     *   1. Base case (row 0), using only nums[0]:
     *      Case 1: nums[0] is 0. We can get sum 0 in two ways, (+0) or (-0), so dp[0][0] = 2.
     *      Case 2: nums[0] is not 0. To get sum 0 we must not pick it, so dp[0][0] = 1.
     *              If nums[0] <= k, there is also 1 way to get sum nums[0], by picking it.
     *   2. dp[i][j] = pick dp[i-1][j - nums[i]] (if j >= nums[i]) + notPick dp[i-1][j].
     * Dry run: nums = [1,2,1], target = 2, k = 3
     *   sum j:               0  1  2  3
     *   i=0 (nums[0] = 1)    1  1  0  0
     *   i=1 (nums[1] = 2)    1  1  1  1      dp[1][2] = dp[0][0] + dp[0][2] = 1 + 0
     *   i=2 (nums[2] = 1)    1  2  2  2      dp[2][3] = dp[1][2] + dp[1][3] = 1 + 1
     *   answer = dp[2][3] = 2
     * TC: O(n*(k+1)), every cell is filled once
     * SC: O(n*(k+1)), the dp array
     */
    public int findTargetSumWays(int[] nums, int target) {
        int n = nums.length;
        int totalSum = 0;
        for (int num : nums) {
            totalSum += num;
        }
        if ((totalSum + target) > 2 * totalSum ||
            (totalSum + target) % 2 != 0 ||
            (totalSum + target) < 0) {
            return 0;
        }

        int k = (totalSum + target) / 2;
        int[][] dp = new int[n][k + 1];
        // base case
        if (nums[0] == 0) {
            dp[0][0] = 2;
        } else {
            // nums[0] != 0
            dp[0][0] = 1;
            if (nums[0] <= k) {
                dp[0][nums[0]] = 1;
            }
        }

        for (int i = 1; i < n; i++) {
            for (int j = 0; j <= k; j++) {
                int pick = 0;
                if (j >= nums[i]) {
                    pick = dp[i - 1][j - nums[i]];
                }
                int notPick = dp[i - 1][j];
                dp[i][j] = (pick + notPick);
            }
        }
        return dp[n - 1][k];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two rows
     * Intuition: only the previous row is read, so keep two arrays of size k+1.
     * Approach:
     *   1. Standard conversion: dp[i-1] -> prev, dp[i] -> curr, swap after each number.
     * Dry run: nums = [1,2,1], target = 2, k = 3   (positions are sums 0..3)
     *   base case (nums[0] = 1)    prev = [1,1,0,0]
     *   i=1 (nums[1] = 2)          curr = [1,1,1,1]    then swap
     *   i=2 (nums[2] = 1)          curr = [1,2,2,2]    then swap
     *   answer = prev[3] = 2
     * TC: O(n*(k+1)), k = (totalSum + target) / 2
     * SC: O(k), two arrays of size k+1
     */
    public int findTargetSumWays(int[] nums, int target) {
        int n = nums.length;
        int totalSum = 0;
        for (int num : nums) {
            totalSum += num;
        }
        if ((totalSum + target) > 2 * totalSum ||
            (totalSum + target) % 2 != 0 ||
            (totalSum + target) < 0) {
            return 0;
        }

        int k = (totalSum + target) / 2;
        int[] prev = new int[k+1];
        int[] curr = new int[k+1];
        // base case
        if (nums[0] == 0) {
            prev[0] = 2;
        } else {
            // nums[0] != 0
            prev[0] = 1;
            if (nums[0] <= k) {
                prev[nums[0]] = 1;
            }
        }

        for (int i = 1; i < n; i++) {
            for (int j = 0; j <= k; j++) {
                int pick = 0;
                if (j >= nums[i]) {
                    pick = prev[j - nums[i]];
                }
                int notPick = prev[j];
                curr[j] = (pick + notPick);
            }
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[k];
    }
}
