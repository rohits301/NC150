/*
 * Search in Rotated Sorted Array: a sorted array of distinct values may have been rotated.
 * Return the index of `target`, or -1 if it is not there.
 * Example: nums = [4,5,6,7,0,1,2], target = 0 -> 4
 * n = nums.length
 */
class Solution {
    /*
     * BRUTE - linear search
     * Intuition: rotation does not matter if we look at every element.
     * Approach:
     *   1. Scan from left to right and stop at the first element equal to `target`.
     *   2. If none matches, `ans` stays -1.
     * Dry run: nums = [4,5,6,7,0,1,2], target = 0
     *   i=0: 4, no
     *   i=1: 5, no
     *   i=2: 6, no
     *   i=3: 7, no
     *   i=4: 0, yes -> ans = 4, stop
     * TC: O(n), in the worst case every element is checked
     * SC: O(1)
     */
    public int search(int[] nums, int target) {
        int ans = -1;

        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == target) {
                ans = i;
                break;
            }
        }
        return ans;
    }
}

class Solution {
    // refer Neetcode's video
    /*
     * OPTIMAL - binary search, using the half that is sorted
     * Intuition: a rotated array has only one break point, so at `mid` at least one half is
     *   sorted. In the sorted half, its two end values tell us if `target` is inside it.
     * Approach:
     *   1. `lo` and `hi` are the ends of the part that can still contain target.
     *   2. If nums[mid] == target, return mid.
     *   3. Find the sorted half: nums[lo] <= nums[mid] means the left half is sorted,
     *      else the right half is.
     *   4. `target` inside the sorted half -> search that half. Outside -> search the other one.
     *   5. If lo > hi, return -1.
     *
     * Why is the left half [lo, mid], with `<=`?
     * - mid = (lo + hi) / 2 rounds down, so with 2 elements left, lo == mid.
     * - A one-element left half is sorted, and `<=` says so. With `<` it fails.
     * - e.g. [3,1], target 1: lo = mid = 0. `<=` treats [3] as sorted, 1 is not in it,
     *   so go right and find it. `<` would assume the right side is sorted and return -1.
     *
     * Dry run: nums = [4,5,6,7,0,1,2], target = 0
     *   lo  hi  mid  nums[mid]  sorted half       what next
     *    0   6   3       7      left  [4,5,6,7]   0 is not inside it, lo = 4
     *    4   6   5       1      left  [0,1]       0 is inside it, hi = 4
     *    4   4   4       0      -                 found, return 4
     *
     * Dry run (right half sorted): nums = [6,7,0,1,2,4,5], target = 4
     *   lo  hi  mid  nums[mid]  sorted half       what next
     *    0   6   3       1      right [1,2,4,5]   4 is inside it, lo = 4
     *    4   6   5       4      -                 found, return 5
     *
     * Dry run (target missing): nums = [4,5,6,7,0,1,2], target = 3
     *   lo  hi  mid  nums[mid]  sorted half       what next
     *    0   6   3       7      left [4,5,6,7]    3 is not inside it, lo = 4
     *    4   6   5       1      left [0,1]        3 is not inside it, lo = 6
     *    6   6   6       2      left [2]          3 is not inside it, lo = 7
     *   Now lo (7) > hi (6), so stop and return -1.
     * TC: O(log n), the search range is halved every step
     * SC: O(1)
     */
    public int search(int[] nums, int target) {
        int lo = 0, hi = nums.length - 1;

        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (nums[mid] == target) {
                return mid;
            }

            // left sorted half
            if (nums[lo] <= nums[mid]) {
                if (target < nums[lo] || target > nums[mid]) {
                    lo = mid + 1;
                } else {
                    hi = mid - 1;
                }
            } else {
                // right sorted half
                if (target > nums[hi] || target < nums[mid]) {
                    hi = mid - 1;
                } else {
                    lo = mid + 1;
                }
            }
        }
        return -1;
    }
}
