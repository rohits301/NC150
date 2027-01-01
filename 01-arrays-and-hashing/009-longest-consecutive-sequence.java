/*
 * Longest Consecutive Sequence: length of the longest sequence of consecutive values,
 * taken in any order from the array.
 * Example: nums = [100,4,200,1,3,2] -> 4, for 1,2,3,4
 * n = nums.length; `longest` = best length so far, `count` = length of the current sequence.
 */
// refer STRIVER's Video - all approaches
class Solution {
    /*
     * BRUTE - linear search (TLE)
     * Intuition: treat every number as a possible start and keep looking for the next one.
     * Approach: for each nums[i], search the array for x + 1, x + 2, ... until one is missing.
     * Dry run: nums = [100,4,200,1,3,2]
     *   start 100: 101 missing        -> 1, longest = 1
     *   start 4:   5 missing          -> 1
     *   start 200: 201 missing        -> 1
     *   start 1:   finds 2, 3, 4      -> 4, longest = 4
     *   start 3:   finds 4            -> 2
     *   start 2:   finds 3, 4         -> 3
     *   answer = 4
     * TC: O(n^3) in the worst case: n starting numbers, up to n searches from each,
     *     and every search reads up to n elements
     * SC: O(1)
     */
    public int longestConsecutive(int[] nums) {
        int longest = 0;
        int n = nums.length;

        for (int i = 0; i < n; i++) {
            int count = 1;
            int x = nums[i];
            while (linearSearch(nums, x + 1) == true) {
                x = x + 1;
                count = count + 1;
            }
            if (count > longest) {
                longest = count;
            }
        }
        return longest;
    }
    
    private boolean linearSearch(int[] A, int key){
        for(int ele: A){
            if(ele == key){
                return true;
            }
        }
        return false;
    }
}

class Solution {
    /*
     * BETTER - sorting
     * Intuition: sorting puts consecutive values next to each other.
     * Approach: sort, then compare each number with the one before it.
     *   - same value: skip it
     *   - one bigger: the sequence gets longer
     *   - otherwise: a new sequence starts with length 1
     * Dry run: nums = [100,4,200,1,3,2]
     *   sorted: [1,2,3,4,100,200]
     *     1   -> count = 1
     *     2   -> count = 2
     *     3   -> count = 3
     *     4   -> count = 4, longest = 4
     *     100 -> not 4 + 1, count = 1
     *     200 -> count = 1
     *   answer = 4
     *   With a duplicate, [1,2,2,3]: the second 2 is skipped -> 3
     * TC: O(n log n) for sorting, then one O(n) pass
     * SC: the sort's internal space (typically O(log n)). Note that `nums` gets reordered.
     */
    public int longestConsecutive(int[] nums) {
        Arrays.sort(nums);

        int longest = 0, count = 0;

        for (int i = 0; i < nums.length; i++) {
            // skip duplicates, they don't change the length
            if (i > 0 && nums[i] == nums[i - 1]) {
                continue;
            }
            // one more than the previous number: extend, else start again
            count = (i > 0 && nums[i] - 1 == nums[i - 1]) ? count + 1 : 1;
            longest = Math.max(longest, count);
        }
        return longest;
    }
}

class Solution {
    /*
     * OPTIMAL - HashSet
     * Intuition: a sequence begins at a number x when x - 1 is not in the array.
     *   Count upward only from such numbers, so each sequence is counted once.
     * Approach:
     *   1. Put all numbers in `set` (fast lookup, and duplicates are removed).
     *   2. For each num in `set` without num - 1, count num + 1, num + 2, ... (`x` is the offset).
     * Dry run: nums = [100,4,200,1,3,2], set = {100,4,200,1,3,2}
     *   100: 99 not in set, so start here: 101 missing -> length 1
     *   4:   3 is in set, skip
     *   200: 199 not in set: 201 missing               -> length 1
     *   1:   0 not in set: 2, 3, 4 found, 5 missing    -> length 4
     *   3:   2 is in set, skip
     *   2:   1 is in set, skip
     *   answer = 4
     * TC: O(n) average. The outer loop visits each number once, and over the whole run the
     *     inner loop also steps on each number at most once.
     * SC: O(n) for the set
     */
    public int longestConsecutive(int[] nums) {
        Set<Integer> set = new HashSet<>();
        int longest = 0;

        for(int num : nums){
            set.add(num);
        }
        
        for(int num : set){
            int x = 1, count = 1;
            if(!set.contains(num - 1)){
                while(set.contains(num + x)){
                    x += 1;
                    count += 1;
                }
                longest = Math.max(count, longest);
            }
        }
        return longest;
    }
}
