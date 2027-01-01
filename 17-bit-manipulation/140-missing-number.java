/*
 * Missing Number: nums holds n different numbers from the range 0..n. Find the one number of
 * that range which is not in nums.
 * Example: nums = [3,0,1] -> 2
 * n = nums.length.
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - XOR APPROACH
     * Intuition: xor all the numbers of the range 0..n together with all the numbers of nums.
     *   Every number that is present appears twice and cancels, leaving the missing one.
     *     1. xor of two numbers that are same = 0
     *     2. order in xor doesn't matter
     *     3. identity in xor = 0, i.e., x ^ 0 = x
     * Approach:
     *   1. The indices give 0..n-1. Start `res` with n to complete the range 0..n.
     *   2. For each i, xor `res` with both i and nums[i].
     * Dry run: nums = [3,0,1], n = 3   (numbers shown in 2 bits)
     *   start: res = 11 (3)
     *   i=0: nums[0]=3 (11): res = 11 ^ (00 ^ 11) = 11 ^ 11 = 00 (0)
     *   i=1: nums[1]=0 (00): res = 00 ^ (01 ^ 00) = 00 ^ 01 = 01 (1)
     *   i=2: nums[2]=1 (01): res = 01 ^ (10 ^ 01) = 01 ^ 11 = 10 (2)
     *   answer = 2
     * TC: O(n), one pass over nums
     * SC: O(1)
     *
     * OPTIMAL (follow-up, not coded) - MATH OPERATION, SIMPLEST
     * Intuition: the numbers 0..n add up to n * (n + 1) / 2, so what the sum of nums lacks is
     *   the missing number.
     * Approach:
     *   1. Compute expected = n * (n + 1) / 2.
     *   2. Subtract every number of nums from it. What is left is the answer.
     * Dry run: nums = [3,0,1], n = 3
     *   expected = 3 * 4 / 2 = 6
     *   subtract 3 -> 3
     *   subtract 0 -> 3
     *   subtract 1 -> 2
     *   answer = 2
     * TC: O(n), one pass over nums
     * SC: O(1)
     * With n <= 10^4, n * (n + 1) fits in an int.
     */
    public int missingNumber(int[] nums) {
        int res = nums.length; // n is in the range 0..n but is never an index, so add it here
        for(int i = 0; i < nums.length; i++){
            res ^= (i ^ nums[i]);
        }
        return res;
    }
}
