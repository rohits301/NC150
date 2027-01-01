/*
 * Subsets: nums holds distinct numbers. Return all its subsets (any order is accepted).
 * Example: nums = [1,2,3] -> [[],[1],[2],[1,2],[3],[1,3],[2,3],[1,2,3]]
 * n = nums.length; `ans` = every finished subset; `ds` = the subset being built right now.
 */
// refer NEETCODE
class Solution {
    /*
     * BRUTE - recursion: pick or do not pick each number
     * Intuition:
     *   Every number is either in a subset or not. Two choices per number -> 2^n subsets.
     * Approach:
     *   1. `i` is the index of the number we are deciding on.
     *   2. Pick nums[i]: add it to `ds`, go to i + 1.
     *   3. Remember to remove it from `ds` while backtracking. `ds` is shared by all calls,
     *      so leaving nums[i] in it would carry it into the "not pick" subsets.
     *   4. Not pick: go to i + 1 with `ds` unchanged.
     *   5. i == n: all numbers are decided, so save a copy of `ds`.
     * Dry run: nums = [1,2,3]   (each level decides one number, left = pick, right = not pick)
     *
     *                              []
     *   1?                 /                \
     *                   [1]                  []
     *   2?            /     \              /    \
     *             [1,2]      [1]        [2]      []
     *   3?        /   \     /   \      /   \    /  \
     *       [1,2,3] [1,2] [1,3] [1] [2,3] [2] [3]  []
     *
     *   The bottom row, left to right, is the order in which subsets are added to `ans`:
     *   [[1,2,3],[1,2],[1,3],[1],[2,3],[2],[3],[]]
     * TC: O(n * 2^n), there are 2^n subsets and copying each one takes up to n
     * SC: O(n) extra for the recursion stack and `ds`; O(n * 2^n) for the answer
     */
    public List<List<Integer>> subsets(int[] nums) {
        int n = nums.length;
        List<List<Integer>> ans = new ArrayList<>();

        dfs(0, nums, new ArrayList<>(), ans);
        return ans;
    }

    private void dfs(int i, int[] nums, List<Integer> ds, List<List<Integer>> ans){
        if(i == nums.length){
            ans.add(new ArrayList<>(ds)); // copy the list to a new list
            return;
        }

        // pick
        ds.add(nums[i]);
        dfs(i + 1, nums, ds, ans);
        ds.remove(ds.size() - 1);
        
        // not pick
        dfs(i + 1, nums, ds, ans);
    }
}

// refer STRIVER
class Solution {
    /*
     * OPTIMAL - bit manipulation, no recursion stack
     * Intuition:
     *   "Pick or not pick" is one bit: 1 or 0. So each number from 0 to 2^n - 1
     *   describes exactly one subset.
     * Approach:
     *   1. `i` runs from 0 to (1 << n) - 1, i.e. 2^n values. Each `i` builds one subset.
     *   2. `idx` is the position in nums, and also the bit of `i` being checked.
     *   3. `bit` = (1 << idx) has only that one bit set.
     *   4. (i & bit) > 0 means the bit is on, so add nums[idx] to `ds`.
     * Dry run: nums = [1,2,3]   (the rightmost bit is for nums[0] = 1)
     *   i   bits   i & 001   i & 010   i & 100   ds
     *   0   000      off       off       off     []
     *   1   001      on        off       off     [1]
     *   2   010      off       on        off     [2]
     *   3   011      on        on        off     [1,2]
     *   4   100      off       off       on      [3]
     *   5   101      on        off       on      [1,3]
     *   6   110      off       on        on      [2,3]
     *   7   111      on        on        on      [1,2,3]
     * TC: O(n * 2^n), there are 2^n values of `i`, and n bits are checked for each
     * SC: O(1) extra besides the answer, which takes O(n * 2^n)
     */
    public List<List<Integer>> subsets(int[] nums) {
        int n = nums.length;
        List<List<Integer>> ans = new ArrayList<>();
        
        for (int i = 0; i < (1 << n); i++) {
            List<Integer> ds = new ArrayList<>();
            // Check each bit position to decide whether to include nums[idx]
            for (int idx = 0; idx < n; idx++) {
                // Create a bit mask with the bit at position idx set to 1.
                int bit = (1 << idx);

                // If the bit is set in i, add the corresponding element from nums.
                if ((i & bit) > 0) {
                    ds.add(nums[idx]);
                }
            }
            ans.add(ds);
        }
        return ans;
    }
}
