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
     * Dry run: (0,1) = 5, (0,2) = 7, (1,2) = 6 -> [1,2]
     * TC: O(n^2)
     * SC: O(1)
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
     * Intuition: for each number we know the partner we need; a map finds it instantly.
     * Approach:
     *   1. `map` stores value -> index. The first pass fills it.
     *   2. The second pass looks up each complement.
     *   3. `map.get(complement) != i` stops an element pairing with itself.
     * Dry run: map = {3:0, 2:1, 4:2}
     *   i=0: need 3, found only at index 0 itself -> skip
     *   i=1: need 4, found at index 2 -> [1,2]
     * TC: O(n) average
     * SC: O(n)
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
     * Intuition: the later number of the pair can look back for the earlier one.
     * Approach:
     *   1. `map` stores value -> index of the numbers already visited.
     *   2. At index i, if the complement is in `map`, that is the pair.
     *   3. Otherwise store nums[i]. Looking up before storing avoids self-pairing.
     * Dry run:
     *   i=0: need 3, map {}    -> store 3
     *   i=1: need 4, map {3}   -> store 2
     *   i=2: need 2, at index 1 -> [2,1]
     * TC: O(n) average
     * SC: O(n)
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
