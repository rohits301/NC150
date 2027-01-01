/*
 * Two Sum: return the indices of the two numbers that add up to target.
 * Exactly one such pair exists, and the indices may be returned in any order.
 * Example: nums = [3,2,4], target = 6 -> [1,2]
 * n = nums.length; `ans` holds the two indices.
 * The "complement" of a number x is target - x, the partner it needs.
 */
class Solution {
    /*
     * BRUTE - try every pair
     * Intuition: the answer is one of the pairs, so try them all.
     * Approach: for each i, check every j after it.
     * Dry run: nums = [3,2,4], target = 6
     *   i=0, j=1: 3 + 2 = 5, no
     *   i=0, j=2: 3 + 4 = 7, no
     *   i=1, j=2: 2 + 4 = 6, yes -> [1,2]
     * TC: O(n^2), there are about n*n/2 pairs
     * SC: O(1), only the answer array
     */
    public int[] twoSum(int[] nums, int target) {
        int[] ans = new int[2];

        for (int i = 0; i < nums.length; i++) {
            for (int j = i + 1; j < nums.length; j++) {
                if (nums[i] + nums[j] == target) {
                    ans[0] = i;
                    ans[1] = j;
                    break;
                }
            }
        }
        return ans;
    }
}

class Solution {
    /*
     * BETTER - HashMap, two passes
     * Intuition: for each number we know which partner it needs.
     *   A map finds that partner in O(1) time on average.
     * Approach:
     *   1. `map` stores value -> index. The first pass fills it.
     *   2. The second pass looks up the complement of each number.
     *   3. `map.get(complement) != i` stops us from using the same index twice.
     * Dry run: nums = [3,2,4], target = 6
     *   pass 1: map (value -> index) = {3:0, 2:1, 4:2}
     *   pass 2: i=0: number 3 needs 3, found at index 0, which is i itself -> skip
     *           i=1: number 2 needs 4, found at index 2 -> [1,2]
     * TC: O(n) average, two passes with O(1) map operations
     * SC: O(n), the map can hold all n values
     */
    public int[] twoSum(int[] nums, int target) {
        int[] ans = new int[2];
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            map.put(nums[i], i);
        }

        for (int i = 0; i < nums.length; i++) {
            int complement = target - nums[i];
            if (map.containsKey(complement) && map.get(complement) != i) {
                ans[0] = i;
                ans[1] = map.get(complement);
                break;
            }
        }
        return ans;
    }
}

class Solution {
    /*
     * OPTIMAL - HashMap, one pass
     * Intuition: when we reach the second number of the pair, the first one has already been seen.
     * Approach:
     *   1. `map` stores value -> index, only for the numbers already visited.
     *   2. At index i, if the complement is in `map`, we have the pair.
     *   3. Else store nums[i]. We look up before storing, so the same index is never used twice.
     * Dry run: nums = [3,2,4], target = 6, map (value -> index)
     *   i=0: number 3 needs 3, map = {}         -> not found, store it
     *   i=1: number 2 needs 4, map = {3:0}      -> not found, store it
     *   i=2: number 4 needs 2, map = {3:0, 2:1} -> found at index 1 -> [2,1]
     * TC: O(n) average, one pass with O(1) map operations
     * SC: O(n), the map can hold up to n values
     */
    public int[] twoSum(int[] nums, int target) {
        int[] ans = new int[2];
        HashMap<Integer, Integer> map = new HashMap<>();

        for (int i = 0; i < nums.length; i++) {
            if (map.containsKey(target - nums[i])) {
                ans[0] = i;
                ans[1] = map.get(target - nums[i]);
                break;
            } else {
                map.put(nums[i], i);
            }
        }
        return ans;
    }
}
