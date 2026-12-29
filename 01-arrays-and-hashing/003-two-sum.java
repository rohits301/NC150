class Solution {
    // BRUTE FORCE
    // T: O(n^2), S: O(1)
    /*
     * Try every pair (i, j) and return the one that adds up to target.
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
    // BETTER - two pass
    // T: O(n), S: O(n)
    /*
     * Example: nums = [2,7,11,15], target = 9  ->  [0,1]
     *
     * Approach:
     * - For each number x, the partner we need is `target - x` (the complement).
     * - `map` stores value -> index, so a partner is found in O(1).
     * - Pass 1 fills the map. Pass 2 looks up each complement.
     * - `map.get(complement) != i` stops us from using the same element twice.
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
    // OPTIMAL - one pass
    // T: O(n), S: O(n)
    /*
     * Example: nums = [3,2,4], target = 6  ->  [1,2] (either order is accepted)
     *
     * Approach:
     * - `map` stores value -> index of only the numbers already visited.
     * - At index i, check if `target - nums[i]` was seen. If yes, that is the pair.
     * - If not, store nums[i] so that a later number can find it.
     * - We look up before we store, so an element never pairs with itself.
     *
     * Dry run: i=0, need 3, map {} -> store 3
     *          i=1, need 4, map {3} -> store 2
     *          i=2, need 2, found at index 1 -> done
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
