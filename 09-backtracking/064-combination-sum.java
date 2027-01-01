/*
 * Combination Sum: candidates holds distinct positive numbers. Return all unique combinations
 * that add up to target. A number can be picked any number of times.
 * Example: candidates = [2,3,6,7], target = 7 -> [[2,2,3], [7]]
 * N = number of candidates, M = smallest candidate.
 */
// refer STRIVER
class Solution {
    /*
     * OPTIMAL - recursion with backtracking: pick or not pick
     * (one solution, so it is the brute, better and optimal)
     * Intuition:
     *   We can pick a number multiple times, and we want to reach the target.
     *   Try all possible ways, so think recursion.
     * Approach:
     *   1. We start with index, `i = 0` of the `candidates` array.
     *   2. At every index, we have two choices, either pick it or not pick it.
     *      pick => consider the `candidates[i]`.
     *   3. Pick: reduce the target by `candidates[i]`, but stay at the index as this can be
     *      considered again. We can pick only if `candidates[i] <= target`.
     *   4. Not pick: target remains same, move to next index, `i+1`.
     *   5. We need a data structure to store the generated combination, so we consider an
     *      arraylist (`list`). In every pick, add, and while backtracking remove the last added
     *      value to restore the state of the recursion.
     *   6. Base case: the recursion stops when we reach the end of the array. If `target == 0`
     *      here, then add a copy of the list to `ans`.
     *   7. `return;` is executed after the inner `if` for target, because whenever we hit the
     *      base case, we want the recursion to stop regardless of whether the target is achieved
     *      or not, as this path has nothing left to explore.
     *
     *   NOTE: Memoization is not a suitable or practical optimization for this specific problem,
     *   even though it has overlapping subproblems. The reason is we have to constantly create
     *   new list objects, copy combinations from sub-solutions into them, and merge them before
     *   storing them in the cache. And that is a memory intensive process.
     *
     * Dry run: candidates = [2,3,7], target = 7
     *   Each line is one call: index i, target t still needed, and `list`.
     *   Under a call, the pick branch comes first (if allowed), then the not pick branch.
     *
     *   i=0 t=7 []
     *   | i=0 t=5 [2]
     *   | | i=0 t=3 [2,2]
     *   | | | i=0 t=1 [2,2,2]          2 > 1, cannot pick
     *   | | | | i=1 t=1 [2,2,2]        3 > 1
     *   | | | | | i=2 t=1 [2,2,2]      7 > 1
     *   | | | | | | i=3 t=1 [2,2,2]    end, t != 0
     *   | | | i=1 t=3 [2,2]
     *   | | | | i=1 t=0 [2,2,3]        3 > 0
     *   | | | | | i=2 t=0 [2,2,3]      7 > 0
     *   | | | | | | i=3 t=0 [2,2,3]    end, t == 0 -> ADD [2,2,3]
     *   | | | | i=2 t=3 [2,2]          7 > 3
     *   | | | | | i=3 t=3 [2,2]        end
     *   | | i=1 t=5 [2]
     *   | | | i=1 t=2 [2,3]            3 > 2
     *   | | | | i=2 t=2 [2,3]          7 > 2
     *   | | | | | i=3 t=2 [2,3]        end
     *   | | | i=2 t=5 [2]              7 > 5
     *   | | | | i=3 t=5 [2]            end
     *   | i=1 t=7 []
     *   | | i=1 t=4 [3]
     *   | | | i=1 t=1 [3,3]            3 > 1
     *   | | | | i=2 t=1 [3,3]          7 > 1
     *   | | | | | i=3 t=1 [3,3]        end
     *   | | | i=2 t=4 [3]              7 > 4
     *   | | | | i=3 t=4 [3]            end
     *   | | i=2 t=7 []
     *   | | | i=2 t=0 [7]              7 > 0
     *   | | | | i=3 t=0 [7]            end, t == 0 -> ADD [7]
     *   | | | i=3 t=7 []               end
     *   ans = [[2,2,3], [7]]
     *
     * TC: O(2^(D + N) * D), where D = target / M is the most picks one path can have
     *     (target = 7, M = 2 -> at most 3 picks). EXPONENTIAL.
     *     A path has at most D picks and N "not picks", and every call branches at most twice,
     *     so there are O(2^(D + N)) calls. Saving a combination copies up to D numbers.
     *     The shorter O(N^D) is not a safe bound: for N = 1 it says O(1), but the recursion
     *     is D deep.
     * SC: O(D + N) for the recursion stack and `list`, plus O(k * x) for the answer
     *     (x = number of combinations, k = average combination length)
     */
    public List<List<Integer>> combinationSum(int[] candidates, int target) {
        List<List<Integer>> ans = new ArrayList<>();
        dfs(candidates, 0, target, ans, new ArrayList<>());
        return ans;
    }

    private void dfs(int[] arr, int i, int target, List<List<Integer>> ans, List<Integer> list) {
        if (i == arr.length) {
            if (target == 0) {
                ans.add(new ArrayList<>(list));
            }
            return;
        }

        // pick
        if (arr[i] <= target) {
            list.add(arr[i]);
            dfs(arr, i, target - arr[i], ans, list);
            list.remove(list.size() - 1);
        }
        // not pick
        dfs(arr, i + 1, target, ans, list);
    }
}
