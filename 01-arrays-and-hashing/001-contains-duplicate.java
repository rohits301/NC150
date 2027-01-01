/*
 * Contains Duplicate: return true if any value appears at least twice.
 * Example: nums = [1,2,3,1] -> true
 * n = nums.length
 */
class Solution {
    /*
     * BRUTE - nested loops to find if any element is seen twice (not coded)
     * Intuition: a duplicate is a pair of equal elements, so check every pair.
     * Dry run: 1 vs 2, 3, 1 -> match, return true.
     * TC: O(n^2)
     * SC: O(1)
     *
     * BETTER - sort the array and check if any two adjacent elements are equal (not coded)
     * Intuition: sorting puts equal values next to each other.
     * Dry run: [1,2,3,1] -> [1,1,2,3], the first two are equal -> true.
     * TC: O(n log n)
     * SC: O(log n) for the sort
     */

    /*
     * OPTIMAL - HashSet
     * Intuition: remember what we have seen; seeing it again means a duplicate.
     * Approach:
     *   1. `set` holds the values visited so far.
     *   2. For each number, return true if it is already in `set`, else add it.
     * Dry run: 1 -> {1}, 2 -> {1,2}, 3 -> {1,2,3}, 1 is present -> true.
     * TC: O(n) average
     * SC: O(n)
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
