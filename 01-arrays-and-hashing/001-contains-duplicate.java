/*
 * Contains Duplicate: return true if any value appears at least twice.
 * Example: nums = [1,2,3,1] -> true
 * n = nums.length
 */
class Solution {
    /*
     * BRUTE - nested loops to find if any element is seen twice (not coded)
     * Intuition: a duplicate means two elements are equal, so compare every pair.
     * Dry run: nums = [1,2,3,1]
     *   take nums[0] = 1, compare with 2, 3, 1 -> the last one matches -> true
     * TC: O(n^2), every element is compared with all the elements after it
     * SC: O(1), no extra storage
     *
     * BETTER - sort the array and check if any two adjacent elements are equal (not coded)
     * Intuition: after sorting, equal values sit next to each other.
     * Dry run: nums = [1,2,3,1]
     *   after sorting: [1,1,2,3]
     *   compare index 0 and 1: 1 == 1 -> true
     * TC: O(n log n) for sorting, then one O(n) pass
     * SC: O(log n) used by the sort itself
     *
     * OPTIMAL - HashSet
     * Intuition: remember the values we have seen. Seeing one again means a duplicate.
     * Approach:
     *   1. `set` holds the values seen so far.
     *   2. For each number, return true if it is already in `set`, else add it.
     * Dry run: nums = [1,2,3,1]
     *   num = 1: not in {}      -> add, set = {1}
     *   num = 2: not in {1}     -> add, set = {1,2}
     *   num = 3: not in {1,2}   -> add, set = {1,2,3}
     *   num = 1: already in set -> true
     * TC: O(n) average, one pass and each set lookup is O(1) on average
     * SC: O(n), the set can hold all n values
     */
    public boolean containsDuplicate(int[] nums) {
        if(nums.length == 1){ 
            return false;
        }
        
        HashSet<Integer> set = new HashSet<>();
        for(int num : nums){
            if(!set.isEmpty() && set.contains(num)){
                return true;
            } else {
                set.add(num);
            }
        }
        return false;
    }
}
