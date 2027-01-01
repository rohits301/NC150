/*
 * Subsets II: nums may contain duplicates. Return all subsets without repeating a subset.
 * Example: nums = [1,2,2] -> [[],[1],[1,2],[1,2,2],[2],[2,2]]
 * n = nums.length; `ds` = the subset being built; `ans` = subsets found.
 * Both solutions sort `nums`, so the caller's array is reordered.
 */
// refer STRIVER - Subset Sum II
class Solution {
    /*
     * BRUTE - pick or not pick, and a HashSet to drop duplicates
     * Intuition: building upon the Subsets recursion.
     * Approach:
     *   1. To avoid duplicates leading to repetition in subsets, we use a Set to store the
     *      subsets. This is then converted to List<List<Integer>>.
     *   2. But this is not enough. [1,2] and [2,1] are the same subset, yet they are different
     *      lists, so the numbers inside a subset also need to be in a fixed order.
     *      Hence, we sort the input array beforehand.
     * Dry run: nums = [1,2,2]
     *   Each line is one call: index i and `ds`. Pick branch first, then not pick.
     *
     *   i=0 []
     *   | i=1 [1]
     *   | | i=2 [1,2]
     *   | | | i=3 [1,2,2]    ADD
     *   | | | i=3 [1,2]      ADD
     *   | | i=2 [1]
     *   | | | i=3 [1,2]      already in set
     *   | | | i=3 [1]        ADD
     *   | i=1 []
     *   | | i=2 [2]
     *   | | | i=3 [2,2]      ADD
     *   | | | i=3 [2]        ADD
     *   | | i=2 []
     *   | | | i=3 [2]        already in set
     *   | | | i=3 []         ADD
     *   The set holds 6 subsets. A HashSet has no fixed order, so the order of `ans` can differ.
     * TC: O(n * 2^n) on average: 2^n leaves, each copies and hashes a subset of up to n
     *     numbers. Sorting, O(n log n), is smaller.
     * SC: O(n) auxiliary for `ds` and the recursion stack; O(n * 2^n) for the set and answer
     */
    public List<List<Integer>> subsetsWithDup(int[] nums) {
        Arrays.sort(nums);
        Set<List<Integer>> ans = new HashSet<>();

        dfs(0, nums, new ArrayList<>(), ans);
        return new ArrayList<>(ans);
    }

    private void dfs(int i, int[] nums, List<Integer> ds, Set<List<Integer>> ans){
        if(i == nums.length){
            ans.add(new ArrayList<>(ds));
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

// refer STRIVER - Subset Sum II
class Solution {
    /*
     * OPTIMAL - skip duplicates at each level, no set needed
     * Intuition: a duplicate is considering the same value again at the same level.
     * Approach:
     *   1. Since there are duplicates, we sort the array first to get all duplicates adjacent
     *      to each other.
     *   2. At every level, if there is another occurrence of an element already tried on that
     *      level, we skip it.
     *   3. Logic in code: if `i > start`, that is, this is not the first element in this
     *      recursion call, and it is a duplicate, that is, `nums[i] == nums[i-1]` -> continue.
     *   4. In case of subsets, the answer is generated in every dfs call, i.e., every invocation
     *      is a valid subset. Hence, we add `ds` to `ans` every time we enter `dfs()`.
     *   5. In the recursion tree, at level 0, the start, we have 0-length subsets,
     *      at level 1 we have 1-length subsets, at level 2 we have 2-length subsets, and so on.
     *   6. The reason for skipping at the same level is that the state of `ds` is the same
     *      there, hence the decisions that branch out of an equal value are also going to look
     *      alike. Therefore, to avoid that, we skip.
     *   7. We do not need a base case, because we loop over the array: when `start` is n, the
     *      loop does not run.
     * Dry run: nums = [1,2,2]   (indices 0,1,2)
     *
     *   []                                  ADD   (start=0)
     *   | i=0 -> [1]                        ADD   (start=1)
     *   | | i=1 -> [1,2]                    ADD   (start=2)
     *   | | | i=2 -> [1,2,2]                ADD   (start=3)
     *   | | i=2: i > start=1 and nums[2] == nums[1] -> skip
     *   | i=1 -> [2]                        ADD   (start=2)
     *   | | i=2 -> [2,2]                    ADD   (i == start, so not skipped)
     *   | i=2: i > start=0 and nums[2] == nums[1] -> skip
     *   ans = [[],[1],[1,2],[1,2,2],[2],[2,2]]
     *
     * TC: O(n * 2^n) in the worst case (all distinct): O(n log n) for sorting + O(2^n) subsets
     *     with O(n) to copy each one to `ans`
     * SC: O(n) auxiliary for `ds` and the recursion stack;
     *     O(k * 2^n) for the answer (k = average subset length, at most n)
     */
    public List<List<Integer>> subsetsWithDup(int[] nums) {
        Arrays.sort(nums);
        List<List<Integer>> ans = new ArrayList<>();

        dfs(0, nums, new ArrayList<>(), ans);
        return ans;
    }

    private void dfs(int start, int[] nums, List<Integer> ds, List<List<Integer>> ans){
        ans.add(new ArrayList<>(ds));

        for(int i = start; i < nums.length; i++){
            // skip duplicates if not the first time in the recursion call
            if(i > start && nums[i] == nums[i - 1]){
                continue;
            }

            ds.add(nums[i]);
            dfs(i + 1, nums, ds, ans);
            ds.remove(ds.size() - 1);
        }
    }
}
