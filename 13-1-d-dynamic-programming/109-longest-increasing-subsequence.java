/*
 * Longest Increasing Subsequence: return the length of the longest strictly increasing
 * subsequence. A subsequence keeps the order but may skip elements.
 * Example: nums = [2,5,3,4] -> 3 ([2,3,4])
 * n = nums.length.
 * idx = element being decided; prevIdx = index of the last element taken, -1 if none yet.
 * "Take" is allowed only if prevIdx == -1 or nums[idx] > nums[prevIdx].
 * In the dp tables prevIdx is stored at column prevIdx + 1, as there is no index -1.
 */
class Solution {
    /*
     * BRUTE - recursion
     * refer STRIVER
     * Intuition: every element is either in the subsequence or not, so try both.
     * Approach:
     *   1. `dfs` takes the current index `idx` and the index `prevIdx` of the last included element.
     *   2. Not take: move to the next index without changing `prevIdx`.
     *   3. Take (if valid): count 1, move to the next index and set `prevIdx` to the current index.
     *   4. Return the larger of the two.
     *   5. Base case: at the end of the array, return 0.
     *   6. Start with index 0 and prevIdx = -1 (no previous element).
     * Dry run: nums = [2,5,3,4]   (d(idx, prevIdx); the number after "=" is what it returns)
     *   d(0,-1) = 3
     *   |-- skip 2: d(1,-1) = 2
     *   |   |-- skip 5: d(2,-1) = 2          (3, 4)
     *   |   `-- take 5: 1 + d(2,1) = 1       (nothing after 5 is larger)
     *   `-- take 2: 1 + d(1,0) = 1 + 2 = 3
     *       |-- skip 5: d(2,0) = 2
     *       |   |-- skip 3: d(3,0) = 1       (4)
     *       |   `-- take 3: 1 + d(3,2) = 2   (3, 4)
     *       `-- take 5: 1 + d(2,1) = 1
     *   answer = 3
     * TC: O(2^n), going through all possible subsequences
     * SC: O(n), recursion stack
     */
    public int lengthOfLIS(int[] nums) {
        return dfs(nums, 0, -1);
    }
    
    private int dfs(int[] nums, int idx, int prevIdx){
        if(idx == nums.length){
            return 0;
        }

        // not take
        int len = 0 + dfs(nums, idx+1, prevIdx);
        // take
        if(prevIdx == -1 || nums[idx] > nums[prevIdx]){
            len = Math.max(len, 1 + dfs(nums, idx + 1, idx));
        }
        return len;
    }

}

class Solution {
    /*
     * BETTER - memoization (top-down)
     * refer STRIVER
     * Intuition: the result depends only on (idx, prevIdx), and the same pair is reached many
     *   times, so save it.
     * Approach:
     *   1. Memoize the recursive function.
     *   2. dp[idx][prevIdx + 1] = length of the longest increasing subsequence that can be built
     *      from index idx onwards when the last element taken is at prevIdx.
     *   3. Initialize dp with -1 for states not computed yet.
     * Dry run: nums = [2,5,3,4]
     *   Same calls as the brute force. When a pair is asked for again it is read from dp:
     *     d(2,1) is first computed under "take 5" with nothing taken before, and stored as 0
     *     d(2,1) under "take 5" after 2 is then read from dp
     *   stored values (idx, prevIdx -> result):
     *     (3,2)=1  (3,1)=0  (3,0)=1  (3,-1)=1
     *     (2,1)=0  (2,0)=2  (2,-1)=2
     *     (1,0)=2  (1,-1)=2
     *     (0,-1)=3
     *   answer = 3
     * TC: O(n^2), about n * (n + 1) states, constant work each
     * SC: O(n^2) + O(n), dp table + recursion stack
     */
    public int lengthOfLIS(int[] nums) {
        int n = nums.length;
        int[][] dp = new int[n + 1][n + 1];
        for (int[] ar : dp) {
            Arrays.fill(ar, -1);
        }

        return dfs(nums, 0, -1, dp);
    }

    private int dfs(int[] nums, int idx, int prevIdx, int[][] dp) {
        if (idx == nums.length) {
            return 0; // no element here, so no subsequence to consider
        }

        if (dp[idx][prevIdx + 1] != -1) {
            return dp[idx][prevIdx + 1];
        }
        // not take
        int len = 0 + dfs(nums, idx + 1, prevIdx, dp);
        // take
        if (prevIdx == -1 || nums[idx] > nums[prevIdx]) {
            len = Math.max(len, 1 + dfs(nums, idx + 1, idx, dp));
        }
        return dp[idx][prevIdx + 1] = len;
    }

}

class Solution {
    /*
     * BETTER - bottom-up tabulation
     * refer STRIVER
     * Intuition: row idx of the table uses only row idx + 1, so fill it from the last index.
     * Approach:
     *   1. Same states as memoization: two variables define a state, so dp is 2D.
     *   2. dp[i][prevIdx + 1] = length of the longest increasing subsequence from index i onwards
     *      with previous index prevIdx. Row n is all 0.
     *   3. Outer loop: i from n-1 down to 0. Inner loop: prevIdx from i-1 down to -1.
     *   4. The answer is dp[0][0]: start at index 0 with no previous element.
     * Dry run: nums = [2,5,3,4]   (columns are prevIdx -1, 0, 1, 2; "_" = never used)
     *   i=4: nothing left, all 0
     *   i=3 (value 4): prev=2 (3): take 1   prev=1 (5): 0   prev=0 (2): take 1   prev=-1: take 1
     *   i=2 (value 3): prev=1 (5): 0
     *                  prev=0 (2): max(skip 1, take 1 + dp[3][3] = 2) = 2
     *                  prev=-1:    max(skip 1, take 2) = 2
     *   i=1 (value 5): prev=0 (2): max(skip 2, take 1 + dp[2][2] = 1) = 2
     *                  prev=-1:    max(skip 2, take 1) = 2
     *   i=0 (value 2): prev=-1:    max(skip 2, take 1 + dp[1][1] = 3) = 3
     *   table:      -1  0  1  2
     *         i=0    3  _  _  _
     *         i=1    2  2  _  _
     *         i=2    2  2  0  _
     *         i=3    1  1  0  1
     *         i=4    0  0  0  0
     *   answer = dp[0][0] = 3
     * TC: O(n^2), two nested loops
     * SC: O(n^2), dp table
     */
    public int lengthOfLIS(int[] nums) {
        int n = nums.length;
        int[][] dp = new int[n + 1][n + 1];

        // prevIdx is any index before i, or -1 (nothing taken yet)
        // so, loops are ->
        // i -> n-1 to 0
        // prevIdx -> i - 1 -> -1
        for (int i = n - 1; i >= 0; i--) {
            for (int prevIdx = i - 1; prevIdx >= -1; prevIdx--) {
                // not take
                int len = 0 + dp[i + 1][prevIdx + 1]; // becoz. prevIdx is stored in "+1" state
                // take
                if (prevIdx == -1 || nums[i] > nums[prevIdx]) {
                    len = Math.max(len, 1 + dp[i + 1][i + 1]);
                }
                dp[i][prevIdx + 1] = len;
            }
        }
        return dp[0][-1 + 1]; // dp[0][prevIdx+1]
    }

}

class Solution {
    /*
     * BETTER - tabulation with two rows (space optimised)
     * refer STRIVER
     * Intuition: row i needs only row i + 1, so two 1D arrays are enough.
     * Approach:
     *   1. `next` holds the results for index i+1 and `curr` the results for index i.
     *   2. Both use column prevIdx + 1, as in the 2D table.
     *   3. After each index, swap the two arrays, so `next` holds the row just filled.
     *   4. This reduces the space from O(n^2) to O(n).
     * Dry run: nums = [2,5,3,4]   (columns are prevIdx -1, 0, 1, 2, 3; shown is `next` after the
     *   swap, and entries past the columns just filled are old and never read)
     *   start:                 next = [0,0,0,0,0]
     *   i=3: fills columns 0..3, next = [1,1,0,1,0]
     *   i=2: fills columns 0..2, next = [2,2,0,0,0]
     *   i=1: fills columns 0..1, next = [2,2,0,1,0]
     *   i=0: fills column 0,     next = [3,2,0,0,0]
     *   answer = next[0] = 3
     * TC: O(n^2), two nested loops
     * SC: O(n), two arrays of size n + 1
     */
    public int lengthOfLIS(int[] nums) {
        // next[prevIdx+1] -> dp[i+1][prevIdx+1], curr[prevIdx+1] -> dp[i][prevIdx+1]

        int n = nums.length;
        int[] curr = new int[n + 1];
        int[] next = new int[n + 1];

        // prevIdx is any index before i, or -1 (nothing taken yet)
        // so, loops are ->
        // i -> n-1 to 0
        // prevIdx -> i - 1 -> -1
        for (int i = n - 1; i >= 0; i--) {
            for (int prevIdx = i - 1; prevIdx >= -1; prevIdx--) {
                // not take
                int len = 0 + next[prevIdx + 1]; // becoz. prevIdx is stored in "+1" state
                // take
                if (prevIdx == -1 || nums[i] > nums[prevIdx]) {
                    len = Math.max(len, 1 + next[i + 1]);
                }
                curr[prevIdx + 1] = len;
            }
            int[] temp = curr;
            curr = next;
            next = temp;
        }
        return next[-1 + 1]; // dp[0][prevIdx+1]
    }

}

class Solution {
    /*
     * OPTIMAL - binary search on the smallest tails
     * refer STRIVER
     * Intuition: keep, for every length, the smallest element that an increasing subsequence of
     *   that length can end with. A smaller end gives the best chance of extending it later.
     * Approach:
     *   1. `temp` holds those smallest end elements; temp[len - 1] is for length len.
     *   2. Start with nums[0].
     *   3. If the current number is greater than the last element of `temp`, it extends the longest
     *      subsequence found so far, so append it.
     *   4. Otherwise, use binary search (lower bound) to find the first element >= the number and
     *      replace it.
     *   5. The size of `temp` (`count`) is the length of the LIS.
     *   Note: `temp` is just a sorted sequence, it is not necessarily the actual subsequence. Only
     *   its length is correct.
     * Dry run 1: nums = [10,9,2,5,3,7,101,18]
     *   start:      temp = [10]                       count 1
     *   9:   replace index 0        temp = [9]
     *   2:   replace index 0        temp = [2]
     *   5:   5 > 2, append          temp = [2,5]          count 2
     *   3:   replace index 1        temp = [2,3]
     *   7:   7 > 3, append          temp = [2,3,7]        count 3
     *   101: append                 temp = [2,3,7,101]    count 4
     *   18:  lowerBound: lo=0, hi=3, mid=1: 3 < 18  -> lo=2
     *                    lo=2, hi=3, mid=2: 7 < 18  -> lo=3
     *                    lo=3, hi=3, mid=3: 101 >= 18 -> ans=3, hi=2, stop
     *        replace index 3        temp = [2,3,7,18]
     *   answer = 4
     * Dry run 2: nums = [3,4,1]
     *   [3] -> [3,4] -> [1,4]. The length 2 is right (3,4), but [1,4] is not a subsequence of
     *   nums, because 1 comes after 4.
     * TC: O(n log n), one binary search per element
     * SC: O(n), the temp list
     */
    public int lengthOfLIS(int[] nums) {
        // List to store the smallest possible end elements of increasing subsequences
        List<Integer> temp = new ArrayList<>();
        temp.add(nums[0]);  // Initialize with the first element
        int count = 1;

        for (int i = 1; i < nums.length; i++) {
            if (nums[i] > temp.get(temp.size() - 1)) {
                // If nums[i] extends the LIS, append it to temp
                temp.add(nums[i]);
                count++;
            } else {
                // If nums[i] can replace an element in temp
                // Find the first index where temp[idx] >= nums[i] (lower bound)
                int lb = lowerBound(temp, nums[i]);
                temp.set(lb, nums[i]);  // Replace it to keep the smallest possible tail
            }
        }
        return count; // Length of temp is the length of LIS
    }

    /**
     * Finds the index of the first element in arr that is >= x
     * This is essentially the "lower bound" function using binary search.
     * If no such element exists, it returns the index where x can be placed.
     */
    private int lowerBound(List<Integer> arr, int x) {
        int lo = 0, hi = arr.size() - 1;
        int ans = arr.size(); // Default to size if x is larger than all elements

        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;

            if (arr.get(mid) >= x) {
                ans = mid;  // Possible position for x
                hi = mid - 1; // Search in the left half
            } else {
                lo = mid + 1; // Search in the right half
            }
        }
        return ans;
    }
}
