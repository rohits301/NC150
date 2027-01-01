class Solution {
    // refer NEETCODE
    // BRUTE FORCE - RECURSION
    // T: O(n * 2^n); 2^n subsets, and copying each one takes up to n
    // S: O(n) extra for the recursion stack and `ds`; O(n * 2^n) including the output
    /*
     * Example: nums = [1,2,3]
     *   ->  [[],[1],[2],[1,2],[3],[1,3],[2,3],[1,2,3]] (any order is accepted)
     *
     * Intuition:
     * - Every number is either in a subset or not. Two choices per number -> 2^n subsets.
     *
     * Approach:
     * - `i` is the index of the number we are deciding on.
     * - `ds` stores the subset being built right now.
     * - `ans` stores every finished subset.
     * - Pick nums[i]: add it to `ds`, go to i + 1.
     * - Remember to remove it from `ds` while backtracking. `ds` is shared by all calls,
     *   so leaving nums[i] in it would carry it into the "not pick" subsets.
     * - Not pick: go to i + 1 with `ds` unchanged.
     * - i == n: all numbers are decided, so save a copy of `ds`.
     *
     * Dry run (each level decides one number, left = pick, right = not pick):
     *
     *                              []
     *   1?                 /                \
     *                   [1]                  []
     *   2?            /     \              /    \
     *             [1,2]      [1]        [2]      []
     *   3?        /   \     /   \      /   \    /  \
     *       [1,2,3] [1,2] [1,3] [1] [2,3] [2] [3]  []
     *
     * The bottom row, left to right, is the order in which subsets are added to `ans`.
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

class Solution {
    // refer STRIVER
    // OPTIMAL - without the stack space
    // T: O(n * 2^n); 2^n values of `i`, and n bits checked for each
    // S: O(1) extra; O(n * 2^n) including the output
    // BIT - MANIPULATION SOLUTION
    /*
     * Example: nums = [1,2,3]  ->  [[],[1],[2],[1,2],[3],[1,3],[2,3],[1,2,3]]
     *
     * Intuition:
     * - "Pick or not pick" is one bit: 1 or 0. So each number from 0 to 2^n - 1
     *   describes exactly one subset.
     *
     * Approach:
     * - `i` runs from 0 to (1 << n) - 1, i.e. 2^n values. Each `i` builds one subset.
     * - `idx` is the position in nums, and also the bit of `i` being checked.
     * - `bit` = (1 << idx) has only that one bit set.
     * - (i & bit) > 0 means the bit is on, so add nums[idx] to `ds`.
     *
     * Dry run (rightmost bit is for nums[0] = 1):
     *    i   bits   ds
     *    0   000    []
     *    1   001    [1]
     *    2   010    [2]
     *    3   011    [1,2]
     *    4   100    [3]
     *    5   101    [1,3]
     *    6   110    [2,3]
     *    7   111    [1,2,3]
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
