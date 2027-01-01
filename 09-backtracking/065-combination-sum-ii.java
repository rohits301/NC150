/*
 * Combination Sum II: candidates may contain duplicates. Return all unique combinations that
 * add up to target. Each element (index) can be used at most once.
 * Example: candidates = [10,1,2,7,6,1,5], target = 8 -> [[1,1,6], [1,2,5], [1,7], [2,6]]
 * n = candidates.length; `ds` = the combination being built; `ans` = combinations found.
 * Both solutions sort `candidates`, so the caller's array is reordered.
 */
// refer STRIVER
class Solution {
    /*
     * BRUTE - pick or not pick, and a HashSet to drop duplicates (TLE)
     * Intuition: building upon Combination Sum, try every way and keep only unique results.
     * Approach:
     *   1. This time, we cannot pick the same element twice, so `i+1` in both calls.
     *   2. Observe that each combination in the answer is in sorted order, hence we sort the
     *      array beforehand.
     *   3. Also, since we want to avoid duplicate combinations, we take a HashSet.
     *   NOTE: If we don't sort the array beforehand, then [1,2] and [2,1] can both be generated
     *   and are considered different, because List equality (used by HashSet to find
     *   duplicates) considers order.
     * Dry run: candidates = [2,1,2], target = 3   -> sorted [1,2,2]
     *   Each line is one call: index i, target t still needed, and `ds`.
     *   Under a call, the pick branch comes first (if allowed), then the not pick branch.
     *
     *   i=0 t=3 []
     *   | i=1 t=2 [1]
     *   | | i=2 t=0 [1,2]            2 > 0, cannot pick
     *   | | | i=3 t=0 [1,2]          t == 0 -> set = {[1,2]}
     *   | | i=2 t=2 [1]
     *   | | | i=3 t=0 [1,2]          t == 0 -> already in set
     *   | | | i=3 t=2 [1]            t != 0
     *   | i=1 t=3 []
     *   | | i=2 t=1 [2]              2 > 1
     *   | | | i=3 t=1 [2]            t != 0
     *   | | i=2 t=3 []
     *   | | | i=3 t=1 [2]            t != 0
     *   | | | i=3 t=3 []             t != 0
     *   ans = [[1,2]]
     *
     * TC: O(2^n * n) on average, O(2^n) possibilities and O(n) to copy and hash a combination.
     *     Sorting, O(n log n), is smaller. With n up to 100 this is too slow.
     * SC: O(n) auxiliary for the recursion stack and `ds`; O(2^n * n) for the set and answer
     */
    public List<List<Integer>> combinationSum2(int[] candidates, int target) {

        Arrays.sort(candidates);
        Set<List<Integer>> ans = new HashSet<>();
        dfs(0, candidates, target, new ArrayList<>(), ans);
        return new ArrayList<>(ans);
    }

    private void dfs(int i, int[] candidates, int target, List<Integer> ds, Set<List<Integer>> ans){

        if(i == candidates.length){
            if(target == 0){
                ans.add(new ArrayList<>(ds));   
            }
            return;
        }

        // pick
        if(target - candidates[i] >= 0){
            ds.add(candidates[i]);
            dfs(i + 1, candidates, target - candidates[i], ds, ans);
            ds.remove(ds.size() - 1);
        }
        // not pick
        dfs(i + 1, candidates, target, ds, ans);
    }
}

// refer STRIVER
class Solution {
    /*
     * OPTIMAL - skip duplicates at each level, no set needed
     * (worst case complexity is the same, but it is much faster in practice)
     * Intuition: similar to Subsets II, here we need to avoid duplicates at each level.
     * Approach:
     *   1. We sort the array in the beginning, so that all duplicates are adjacent to each other.
     *   2. At every level, we consider only the first occurrence of each value and ignore its
     *      duplicates.
     *   3. Logic to ignore duplicates: `if (i > start && candidates[i] == candidates[i-1])`
     *      -> continue.
     *   4. In the recursion call, we pick `candidates[i]` and call for `i + 1`. This is for
     *      generating combinations: we cannot pick the same index twice, hence we invoke
     *      `dfs()` only for further indices.
     *   5. If `candidates[i] > target`, break: the array is sorted, so all later ones are
     *      too big as well.
     *   6. Base case: when `target == 0`.
     *   7. Since the recursion is inside a loop, we do not need the `i == candidates.length`
     *      check.
     * Dry run: candidates = [1,1,1,2,2], target = 4
     *   index:                0 1 2 3 4
     *   start at top level = 0, t = target still needed. Indented lines are the next level.
     *
     *   i=0 pick 1 -> [1] t=3
     *   |   i=1 pick 1 -> [1,1] t=2
     *   |   |   i=2 pick 1 -> [1,1,1] t=1
     *   |   |   |   i=3 (2) > t=1, break
     *   |   |   i=3 pick 2 -> [1,1,2] t=0 -> ADD [1,1,2]
     *   |   |   i=4 (2) skip, same as index 3
     *   |   i=2 (1) skip, same as index 1
     *   |   i=3 pick 2 -> [1,2] t=1
     *   |   |   i=4 (2) > t=1, break
     *   |   i=4 (2) skip, same as index 3
     *   i=1 (1) skip, same as index 0
     *   i=2 (1) skip, same as index 1
     *   i=3 pick 2 -> [2] t=2
     *   |   i=4 pick 2 -> [2,2] t=0 -> ADD [2,2]
     *   i=4 (2) skip, same as index 3
     *   ans = [[1,1,2], [2,2]]
     *
     *   Note i=1 under [1]: it is allowed, because i == start there. The same value may be
     *   used at a deeper level, just not twice as a choice at one level.
     *
     * TC: O(2^n * n) in the worst case, O(2^n) subsequences and O(n) to copy each one
     * SC: O(n) auxiliary for the recursion stack and `ds`; O(2^n * n) for the answer
     */
    public List<List<Integer>> combinationSum2(int[] candidates, int target) {
        List<List<Integer>> ans = new ArrayList<>();

        Arrays.sort(candidates);
        dfs(0, candidates, target, new ArrayList<>(), ans);
        return ans;
    }

    private void dfs(int start, int[] candidates, int target, List<Integer> ds, List<List<Integer>> ans){
        if(target == 0){
            ans.add(new ArrayList<>(ds));   
            return;
        }

        for(int i = start; i < candidates.length; i++){
            if(i > start && candidates[i] == candidates[i - 1]){
                continue;
            }

            if(candidates[i] > target){
                break;
            }

            ds.add(candidates[i]);
            dfs(i + 1, candidates, target - candidates[i], ds, ans);
            ds.remove(ds.size() - 1);
        }
    }
}
