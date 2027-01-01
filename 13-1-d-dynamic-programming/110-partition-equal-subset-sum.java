/*
 * Partition Equal Subset Sum: can nums be split into two groups with the same sum?
 * Example: nums = [1,5,11,5] -> true ([1,5,5] and [11])
 * THE MAIN PROBLEM IS - partition the array and find if any subset gives sum = `target`,
 * where target = totalSum / 2. If the total sum is odd, the answer is false straight away.
 * n = nums.length; all values are positive.
 */
class Solution {
    /*
     * BRUTE - recursion
     * refer STRIVER - DP14 and DP15 lectures
     * Intuition: a subset sum means we can generate all subsets recursively and check if any of
     *   them has sum = `target`. But if we only need the sum, why generate the subsets and store
     *   them? The sum can be calculated on the fly while we are creating a subset.
     * Approach:
     *   1. Subsets, subsequences and subarrays:
     *        Subarray: contiguous part of an array. There are n*(n+1)/2 of them.
     *        Subsequence: need not be contiguous, but keeps the order. (2^n) - 1 non-empty ones.
     *        Subset: the same choices as a subsequence, plus the empty set. 2^n of them.
     *   2. To create a subset there are 2 choices for every index, `pick` and `notPick`:
     *        pick    -> i-1 and target - nums[i]
     *        notPick -> i-1 and target (remains as it is)
     *   3. We have a subset satisfying the condition if either picking or not picking the current
     *      element works, so OR `pick` and `notPick`.
     *   4. Base cases:
     *        a) target == 0: achieved the target, true
     *        b) i == 0: can we achieve the target with nums[0]?
     *   NOTE:
     *   1. In array questions, to write a recurrence, a rule of thumb is to identify the changing
     *      states. One is always the index and the other is generally the condition we want to
     *      satisfy. Here they are the current index `i` and the `target` sum remaining.
     *   2. I have done this from i = n-1 to i = 0, but it can be done in reverse as well.
     * Dry run: nums = [1,5,11,5], sum = 22, target = 11   (d(i, target))
     *   d(3,11) = T
     *   |-- pick 5:  d(2,6) = T
     *   |            |-- pick 11: not possible, 11 > 6
     *   |            `-- notPick: d(1,6) = T
     *   |                         |-- pick 5:  d(0,1): nums[0] == 1 -> T
     *   |                         `-- notPick: d(0,6): 1 != 6       -> F
     *   `-- notPick: d(2,11) = T      (`|` does not short-circuit, so this side runs too)
     *                |-- pick 11: d(1,0): target 0 -> T
     *                `-- notPick: d(1,11) = F
     *                             |-- pick 5:  d(0,6):  F
     *                             `-- notPick: d(0,11): F
     *   answer = true
     * TC: O(2^n), two options (pick, notPick) at each of the n indexes, worst case
     * SC: O(n), recursion stack
     */
    public boolean canPartition(int[] nums) {
        // here target = totalSum / 2;
        int sum = 0;
        for (int num : nums) {
            sum += num;
        }

        if (sum % 2 != 0) {
            return false; // odd sum, cannot partition to equal sum subset
        }

        return canPartitionTargetSumSubset(nums, sum / 2);
    }

    private boolean canPartitionTargetSumSubset(int[] nums, int target) {
        int n = nums.length;
        return dfs(nums, n - 1, target);
    }

    private boolean dfs(int[] nums, int i, int target) {
        //base case
        if (target == 0) {
            return true;
        }

        if (i == 0) {
            return (nums[0] == target);
        }

        boolean pick = false;
        if (target >= nums[i]) {
            pick = dfs(nums, i - 1, target - nums[i]);
        }
        boolean notPick = dfs(nums, i - 1, target);
        return (pick | notPick);
    }
}

class Solution {
    /*
     * BETTER - memoization
     * refer STRIVER - DP14 and DP15 lectures
     * Intuition: the same (i, target) pair is reached through different choices, so save it.
     * Approach:
     *   1. Memoize the recursion above.
     *   2. A boolean array is not enough, because we need three states:
     *      -1 (not visited), 0 (visited and false), 1 (visited and true).
     *   3. So the return type changes to int.
     *   4. Save before returning.
     * Dry run: nums = [1,5,11,5], target = 11
     *   The calls are the same tree as in the brute force. Entries saved, in order:
     *     dp[1][6]  = 1
     *     dp[2][6]  = 1
     *     dp[1][11] = 0
     *     dp[2][11] = 1
     *     dp[3][11] = 1
     *   (calls with target 0 or i == 0 return before the dp array is used)
     *   answer = true
     * TC: O(n * target), each (i, target) state is solved once
     * SC: O(n * target) + O(n), dp array + recursion stack
     */
    public boolean canPartition(int[] nums) {
        // here target = totalSum / 2;
        int sum = 0;
        for (int num : nums) {
            sum += num;
        }

        if (sum % 2 != 0) {
            return false; // odd sum, cannot partition to equal sum subset
        }

        return canPartitionTargetSumSubset(nums, sum / 2);
    }

    private boolean canPartitionTargetSumSubset(int[] nums, int target) {
        int n = nums.length;
        int[][] dp = new int[n][target+1];
        for (int[] ar : dp) {
            Arrays.fill(ar, -1);
        }
        return (dfs(nums, n - 1, target, dp) == 1);
    }

    private int dfs(int[] nums, int i, int target, int[][] dp) {
        //base case
        if (target == 0) {
            return 1;
        }

        if (i == 0) {
            return (nums[0] == target) ? 1 : 0;
        }

        if (dp[i][target] != -1) {
            return dp[i][target];
        }

        int pick = 0;
        if (target >= nums[i]) {
            pick = dfs(nums, i - 1, target - nums[i], dp);
        }
        int notPick = dfs(nums, i - 1, target, dp);
        return dp[i][target] = (pick | notPick);
    }
}

class Solution {
    /*
     * BETTER - tabulation
     * refer STRIVER - DP14 and DP15 lectures
     * Intuition: row i only needs row i - 1, so fill the table from the base case upwards.
     * Approach:
     *   1. Tabulation is the bottom-up approach.
     *   2. dp[i][j] = can we get a sum of j using elements from index 0 to i?
     *   3. Converting from recursion:
     *        a) start from the base case of the recursion and go up to n
     *        b) number of changing states = number of nested loops; here index and target, so 2
     *        c) the recurrence relation stays as it is
     *   4. The base case changes a bit:
     *        a) as before, a target of 0 can be achieved by every row
     *        b) for i = 0 the recursion had `return (nums[0] == target)`. Here it means that row 0
     *           can achieve target = nums[0], if that is within the table (nums[0] <= target).
     * Dry run: nums = [1,5,11,5], target = 11   (T = true, . = false)
     *   sum j:        0 1 2 3 4 5 6 7 8 9 10 11
     *   i=0 (1):      T T . . . . . . . .  .  .
     *   i=1 (5):      T T . . . T T . . .  .  .
     *   i=2 (11):     T T . . . T T . . .  .  T
     *   i=3 (5):      T T . . . T T . . .  T  T
     *   answer = dp[3][11] = true
     *   (dp[2][11] comes from pick: dp[1][11 - 11] = T)
     * TC: O(n * target), two nested loops (plus O(n) for the sum)
     * SC: O(n * target), dp array
     */
    public boolean canPartition(int[] nums) {
        // here target = totalSum / 2;
        int sum = 0;
        for (int num : nums) {
            sum += num;
        }

        if (sum % 2 != 0) {
            return false; // odd sum, cannot partition to equal sum subset
        }

        return canPartitionTargetSumSubset(nums, sum / 2);
    }

    private boolean canPartitionTargetSumSubset(int[] nums, int target) {
        int n = nums.length;
        boolean[][] dp = new boolean[n][target + 1];

        // base case
        for (int i = 0; i < n; i++) {
            dp[i][0] = true;
        }

        if (nums[0] <= target) {
            dp[0][nums[0]] = true;
        }

        for (int i = 1; i < n; i++) {
            for (int j = 1; j <= target; j++) {
                boolean pick = false;
                if (j >= nums[i]) {
                    pick = dp[i - 1][j - nums[i]];
                }
                boolean notPick = dp[i - 1][j];
                dp[i][j] = (pick | notPick);
            }
        }
        return dp[n - 1][target];
    }
}

class Solution {
    /*
     * OPTIMAL - tabulation with two rows (space optimized)
     * refer STRIVER - DP14 and DP15 lectures
     * Intuition: space optimization is possible when only the previous state is used. Here we only
     *   need row i-1 to calculate row i.
     * Approach:
     *   1. `prev` is row i-1 and `curr` is row i.
     *   2. Base case:
     *        a) column 0 is false by default in Java, so set it to true in both `prev` and `curr`
     *        b) `prev` represents row 0
     *   3. Swap the two arrays after each row, using temp. Writing only `prev = curr` would copy
     *      the reference, and both names would then point to the same array.
     * Dry run: nums = [1,5,11,5], target = 11   (showing the indexes that are true)
     *   start (nums[0] = 1):        prev = {0,1}
     *   i=1 (5):  curr = {0,1,5,6}        -> after swap prev = {0,1,5,6}
     *   i=2 (11): curr = {0,1,5,6,11}     -> after swap prev = {0,1,5,6,11}
     *   i=3 (5):  curr = {0,1,5,6,10,11}  -> after swap prev = {0,1,5,6,10,11}
     *   answer = prev[11] = true
     * TC: O(n * target), two nested loops (plus O(n) for the sum)
     * SC: O(target), two arrays of size target + 1
     */
    public boolean canPartition(int[] nums) {
        // here target = totalSum / 2;
        int sum = 0;
        for (int num : nums) {
            sum += num;
        }

        if (sum % 2 != 0) {
            return false; // odd sum, cannot partition to equal sum subset
        }

        return canPartitionTargetSumSubset(nums, sum / 2);
    }

    private boolean canPartitionTargetSumSubset(int[] nums, int target) {
        int n = nums.length;
        boolean[] prev = new boolean[target+1];
        boolean[] curr = new boolean[target+1];

        // base case
        prev[0] = true;
        curr[0] = true;

        if (nums[0] <= target) {
            prev[nums[0]] = true;
        }

        for (int i = 1; i < n; i++) {
            for (int j = 1; j <= target; j++) {
                boolean pick = false;
                if (j >= nums[i]) {
                    pick = prev[j - nums[i]];
                }
                boolean notPick = prev[j];
                curr[j] = (pick | notPick);
            }
            // swap arrays
            boolean[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[target];
    }
}
