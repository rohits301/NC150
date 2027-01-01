/*
 * Binary Search: nums is sorted in ascending order and has distinct values.
 * Return the index of `target`, or -1 if it is not there.
 * Example: nums = [-1,0,3,5,9,12], target = 9 -> 4
 * n = nums.length
 */
class Solution {
    /*
     * OPTIMAL - binary search, halve the search range every step
     * Intuition: the array is sorted, so one comparison with the middle element tells us which
     *   half can still contain `target`.
     * Approach:
     *   1. `lo` and `hi` are the ends of the part that can still contain `target`.
     *   2. Look at the middle index `mid`. If nums[mid] == target, return mid.
     *   3. nums[mid] < target -> everything up to mid is too small, so lo = mid + 1.
     *      nums[mid] > target -> everything from mid is too big, so hi = mid - 1.
     *   4. If lo > hi, nothing is left, so return -1.
     *   Note: mid = lo + (hi - lo) / 2 avoids the int overflow that (lo + hi) / 2 can cause
     *     when the indices are very large.
     * Dry run: nums = [-1,0,3,5,9,12], target = 9
     *   index:   0  1  2  3  4  5
     *   value:  -1  0  3  5  9 12
     *   lo  hi  mid  nums[mid]  what next
     *    0   5   2       3      3 < 9, lo = 3
     *    3   5   4       9      found, return 4
     *
     * Dry run (target missing): nums = [-1,0,3,5,9,12], target = 2
     *   lo  hi  mid  nums[mid]  what next
     *    0   5   2       3      3 > 2,  hi = 1
     *    0   1   0      -1      -1 < 2, lo = 1
     *    1   1   1       0      0 < 2,  lo = 2
     *   Now lo (2) > hi (1), so stop and return -1.
     * TC: O(log n), the search range is halved every step
     * SC: O(1), only a few variables
     */
    public int search(int[] nums, int target) {
        int n = nums.length;
        int lo = 0, hi = n - 1;

        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (nums[mid] == target) {
                return mid;
            }
            if (nums[mid] < target) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return -1;
    }
}
