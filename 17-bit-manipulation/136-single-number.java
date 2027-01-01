/*
 * Single Number: every number in nums appears twice except one. Find that one.
 * Example: nums = [4,1,2,1,2] -> 4
 * n = nums.length; `res` = xor of the numbers read so far.
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - xor all the numbers
     * Intuition: The `xor` operation will cancel out all numbers that appear twice,
     *   leaving only the number that appears once.
     * Approach: Use XOR operation
     *   1. `xor` of same numbers is 0
     *   2. 0 is the identity of `xor` i.e., `x^0 = x`
     *   3. The order of `xor` does not matter, so the two copies need not be next to each other.
     * Dry run: nums = [4,1,2,1,2]   (numbers shown in 3 bits)
     *   start: res = 000 (0)
     *   num = 4 (100): 000 ^ 100 = 100 -> res = 4
     *   num = 1 (001): 100 ^ 001 = 101 -> res = 5
     *   num = 2 (010): 101 ^ 010 = 111 -> res = 7
     *   num = 1 (001): 111 ^ 001 = 110 -> res = 6   (the two 1s have cancelled)
     *   num = 2 (010): 110 ^ 010 = 100 -> res = 4   (the two 2s have cancelled)
     *   answer = 4
     * TC: O(n), one pass over nums
     * SC: O(1), only `res`
     */
    public int singleNumber(int[] nums) {
        int res = 0;
        for(int num: nums){
            res ^= num;
        }
        return res;
    }
}
