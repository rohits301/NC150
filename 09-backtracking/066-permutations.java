/*
 * Permutations: nums holds distinct numbers. Return all its orderings.
 * Example: nums = [1,2,3] -> [[1,2,3],[1,3,2],[2,1,3],[2,3,1],[3,1,2],[3,2,1]]
 * n = nums.length; `ans` = permutations found; `ds` = the permutation being built.
 */
// refer STRIVER
class Solution {
    /*
     * BRUTE / BETTER - backtracking with a visited array
     * Intuition: for permutations, we have all non-visited options available at every level.
     *   i.e., if 2 was chosen, it is marked in the `visited` array and will not take part in
     *   further decisions in that branch of the decision tree.
     * Approach:
     *   1. We need a data structure to store the result.
     *   2. Loop over all indices, and for each one not visited: mark it, add it to `ds`, recurse.
     *   3. When we are done exploring, we remove the value from `ds` and unmark it as well.
     *      So, while backtracking, removal happens.
     *   4. The base case is when `ds.size() == n`, as this indicates we have used all numbers.
     * Dry run: nums = [1,2,3]   (`visited` as T/F for indices 0,1,2)
     *   ds=[]  FFF
     *   | pick 1 -> [1]  TFF
     *   | | pick 2 -> [1,2]  TTF
     *   | | | pick 3 -> [1,2,3]  TTT  ADD
     *   | | pick 3 -> [1,3]  TFT
     *   | | | pick 2 -> [1,3,2]  TTT  ADD
     *   | pick 2 -> [2]  FTF
     *   | | pick 1 -> [2,1]  TTF
     *   | | | pick 3 -> [2,1,3]  TTT  ADD
     *   | | pick 3 -> [2,3]  FTT
     *   | | | pick 1 -> [2,3,1]  TTT  ADD
     *   | pick 3 -> [3]  FFT
     *   | | pick 1 -> [3,1]  TFT
     *   | | | pick 2 -> [3,1,2]  TTT  ADD
     *   | | pick 2 -> [3,2]  FTT
     *   | | | pick 1 -> [3,2,1]  TTT  ADD
     * TC: O(n! * n), there are O(n!) calls (fewer than 3 * n!), each loops over all n indices,
     *     and each of the n! permutations is copied in O(n)
     * SC: O(n) for `ds`, `visited` and the recursion stack; O(n! * n) for the answer
     */
    public List<List<Integer>> permute(int[] nums) {
        int n = nums.length;
        List<List<Integer>> ans = new ArrayList<>();
        boolean[] visited = new boolean[n];

        dfs(nums, new ArrayList<>(), n, visited, ans);
        return ans;
    }

    private void dfs(int[] nums, List<Integer> ds, int n, boolean[] visited, List<List<Integer>> ans){
        if(ds.size() == n){
            ans.add(new ArrayList<>(ds)); // cannot store directly, need to make copy as otherwise it will just store the reference
            return;
        }

        for(int i=0; i<n; i++){

            if(!visited[i]){
                visited[i] = true;
                ds.add(nums[i]);
                dfs(nums, ds, n, visited, ans);
                ds.remove(ds.size() - 1);
                visited[i] = false;
            }
        }
    }
}

// refer NEETCODE FOR BIT-MANIPULATION CODE
class Solution {
    /*
     * BETTER - bit mask instead of the visited array
     * Intuition: the logic is the same, we remove the extra array by using a bit mask.
     * Approach:
     *   1. We create a `mask` in which the ith bit is on if nums[i] is already used.
     *   2. `(mask & (1 << i)) == 0` means the ith number is not used yet.
     *      This works because every index has its own bit.
     *   3. Go to the next level with `mask | (1 << i)`. That is a new number passed to the
     *      call, so our own `mask` is unchanged and there is nothing to unmark.
     *   4. `ds` is shared, so it still needs the remove while backtracking.
     * Dry run: nums = [1,2,3]   (`mask` bits, the rightmost bit is for nums[0])
     *   ds=[]  mask=000
     *   | [1]  001
     *   | | [1,2]  011
     *   | | | [1,2,3]  111  ADD
     *   | | [1,3]  101
     *   | | | [1,3,2]  111  ADD
     *   | [2]  010
     *   | | [2,1]  011
     *   | | | [2,1,3]  111  ADD
     *   | | [2,3]  110
     *   | | | [2,3,1]  111  ADD
     *   | [3]  100
     *   | | [3,1]  101
     *   | | | [3,1,2]  111  ADD
     *   | | [3,2]  110
     *   | | | [3,2,1]  111  ADD
     * TC: O(n! * n), same tree as with the visited array: every call loops over all n indices,
     *     and each permutation is copied in O(n)
     * SC: O(n) for `ds` and the recursion stack (`mask` is one int per call);
     *     O(n! * n) for the answer
     */
    public List<List<Integer>> permute(int[] nums) {
        int n = nums.length;
        List<List<Integer>> ans = new ArrayList<>();

        dfs(nums, new ArrayList<>(), n, 0, ans);
        return ans;
    }

    private void dfs(int[] nums, List<Integer> ds, int n, int mask, List<List<Integer>> ans) {

        if (ds.size() == n) {
            ans.add(new ArrayList<>(ds)); // cannot store directly, need to make copy as otherwise it will just store the reference
            return;
        }

        for (int i = 0; i < n; i++) {

            if ((mask & (1 << i)) == 0) {
                ds.add(nums[i]);
                dfs(nums, ds, n, (mask | (1 << i)), ans);
                ds.remove(ds.size() - 1);
            }
        }
    }
}

// refer STRIVER
class Solution {
    /*
     * OPTIMAL - swap inside the array, no `visited` and no shared `ds`
     * Intuition: to generate permutations, all elements of the array should get a chance to be
     *   at every index. So, for nums = [1,2,3], we want each of 1, 2, 3 to be at 0th position
     *   and rearrange the remaining numbers. Similarly, all of the remaining ones at 1st
     *   position and the rest of the array rearranged. This can be achieved by swapping.
     * Approach:
     *   1. At `idx`, swap it first with itself, then with each position after it.
     *      E.g. at idx = 0, swap with 0, then with 1, then with 2.
     *   2. Recurse on idx + 1.
     *   3. Backtracking: restore the state of the array by swapping again in post order.
     *   4. Base case: when idx == n, we have reached the end of the array and have a final
     *      permutation. Copy the array into a list.
     * Dry run: nums = [1,2,3]   (the array is shown after each swap)
     *   idx=0 [1,2,3]
     *   | swap(0,0) [1,2,3]
     *   | | swap(1,1) [1,2,3] -> idx=2 -> ADD [1,2,3]
     *   | | swap(2,1) [1,3,2] -> idx=2 -> ADD [1,3,2], swap back [1,2,3]
     *   | swap back [1,2,3]
     *   | swap(1,0) [2,1,3]
     *   | | swap(1,1) [2,1,3] -> idx=2 -> ADD [2,1,3]
     *   | | swap(2,1) [2,3,1] -> idx=2 -> ADD [2,3,1], swap back [2,1,3]
     *   | swap back [1,2,3]
     *   | swap(2,0) [3,2,1]
     *   | | swap(1,1) [3,2,1] -> idx=2 -> ADD [3,2,1]
     *   | | swap(2,1) [3,1,2] -> idx=2 -> ADD [3,1,2], swap back [3,2,1]
     *   | swap back [1,2,3]
     *   At idx=2 the only swap is swap(2,2), which changes nothing; then idx=3 saves the array.
     * TC: O(n! * n), there are n! permutations and each is copied in O(n). The swaps add up
     *     to O(n!) because there are fewer than 3 * n! calls.
     * SC: O(n) for the recursion stack and the temporary list; O(n! * n) for the answer.
     *     `nums` is changed during the recursion but is back to its original order at the end.
     */
    public List<List<Integer>> permute(int[] nums) {
        List<List<Integer>> ans = new ArrayList<>();
        dfs(nums, 0, ans);
        return ans;
    }

    private void dfs(int[] nums, int idx, List<List<Integer>> ans) {
        if (idx == nums.length) {
            // copy the array to list and store in ans
            List<Integer> ds = new ArrayList<>();
            for(int num: nums){
                ds.add(num);
            }
            ans.add(new ArrayList<>(ds));
            return;
        }

        for (int i = idx; i < nums.length; i++) {
            swap(i, idx, nums);
            dfs(nums, idx + 1, ans);
            swap(i, idx, nums); //swapping again restores the state
        }
    }

    private void swap(int i, int j, int[] arr){
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}
