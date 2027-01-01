/*
 * Find the Duplicate Number: nums has n + 1 integers, each in [1, n]. Only one number is
 * repeated (it may appear more than twice). Return it without changing nums, ideally with O(1)
 * extra space.
 * Example: nums = [1,3,4,2,2] -> 2
 */
public class Solution {
    /*
     * BRUTE - compare every pair
     * Intuition: the duplicate is the value found at two different indices.
     * Approach: for each i, look for nums[i] among the later indices.
     * Dry run: nums = [1,3,4,2,2]
     *   i=0 (1): compare with 3,4,2,2 -> no match
     *   i=1 (3): compare with 4,2,2   -> no match
     *   i=2 (4): compare with 2,2     -> no match
     *   i=3 (2): compare with 2       -> match -> return 2
     * TC: O(n^2), about n^2 / 2 pairs
     * SC: O(1)
     */
    public int findDuplicate(int[] nums) {
        for(int i = 0; i < nums.length; i++){
            for(int j = i + 1; j < nums.length; j++){
                if(nums[i] == nums[j]){
                    return nums[i];
                }
            }
        }
        return -1; // no duplicate found
    }
}

public class Solution {
    /*
     * BETTER - remember the numbers seen in a HashSet
     * Intuition: the first number that is already seen is the duplicate.
     * Approach:
     *   1. Use a HashSet or a frequency array[n+1] to find the duplicate. The code uses the set.
     *   2. For each number: if it is already there, return it; else add it.
     * Dry run: nums = [1,3,4,2,2]
     *   num 1: not in set -> set = {1}
     *   num 3: not in set -> set = {1,3}
     *   num 4: not in set -> set = {1,3,4}
     *   num 2: not in set -> set = {1,3,4,2}
     *   num 2: in set     -> return 2
     * Dry run with a frequency array (not coded): index = number, size n + 1 = 5
     *   start: [0,0,0,0,0]
     *   num 1: [0,1,0,0,0]
     *   num 3: [0,1,0,1,0]
     *   num 4: [0,1,0,1,1]
     *   num 2: [0,1,1,1,1]
     *   num 2: count at index 2 becomes 2 -> return 2
     * TC: O(n), one pass; O(1) per number (on average for the HashSet)
     * SC: O(n), the set or the array
     */
    public int findDuplicate(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for(int i = 0; i < nums.length; i++){
            if(set.contains(nums[i])){
                return nums[i];
            } else {
                set.add(nums[i]);
            }
        }
        return -1; // no duplicate found
    }
}

class Solution {
    // refer STRIVER
    /*
     * OPTIMAL - Tortoise-Hare algorithm (Floyd's cycle detection)
     * Intuition:
     *   We use the fact that numbers are in range [1,n], so imagine a linked list whose nodes
     *   are indices, where node i links to node nums[i]. This can be done without actually
     *   creating a linked list.
     *   This works because, according to the problem, the numbers are in the range [1,n], where
     *   length of nums is n+1. So, nums[i] will always point to a valid index in the array.
     *   No value is 0, so nothing links back to index 0: the walk from 0 has a tail and then a
     *   cycle. The node where the cycle starts has two links into it, which means two indices
     *   hold that number. So it is the duplicate.
     * Approach:
     *   1. Detect the cycle in the linked list and then find the starting point of the cycle.
     *   2. Both pointers start at nums[0]. Move `slow` by 1 and `fast` by 2 until they meet.
     *   3. Reset `fast` to nums[0] and move both by 1. Where they meet is the duplicate.
     *   Proof in Striver video (a short version is in 030-linked-list-cycle.java).
     * Dry run: nums = [1,3,4,2,2]
     *   index:    0    1    2    3    4
     *   links to: 1    3    4    2    2
     *
     *   0 -> 1 -> 3 -> 2 -> 4
     *                  ^    |
     *                  +----+
     *
     *   find the meeting point:
     *     start:  slow=1, fast=1
     *     step 1: slow=3, fast=2
     *     step 2: slow=2, fast=2 -> meet
     *   find the start of the cycle:
     *     start:  slow=2, fast=1
     *     step 1: slow=4, fast=3
     *     step 2: slow=2, fast=2 -> return 2
     * TC: O(n), each of the two loops takes at most about n steps
     * SC: O(1), two indices, and nums is not changed
     */
    public int findDuplicate(int[] nums) {
        int slow = nums[0];
        int fast = nums[0];

        // for cycle
        do {
            slow = nums[slow];
            fast = nums[nums[fast]];
        } while(slow != fast);

        // for starting point
        // reset fast and move both by 1
        // can reset any one pointer because both are at same point.
        // For the algorithm to work, we need any one pointer to start
        // from head.
        fast = nums[0];
        while(slow != fast){
            slow = nums[slow];
            fast = nums[fast];
        }

        return slow;
    }
}
