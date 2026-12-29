class Solution {
    // BRUTE FORCE
    // Linear Search
    // T: O(n)
    // S: O(1)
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
    // OPTIMAL
    // T: O(log n)
    // S: O(1)
    /*
     * Example: nums = [4,5,6,7,0,1,2], target = 0  ->  4
     *
     * Approach:
     * - A rotated array has only one break point, so at `mid` at least one half is sorted.
     * - In the sorted half, its two end values tell us if `target` is inside it.
     * - Inside -> search that half. Outside -> search the other one.
     * - `lo` and `hi` are the ends of the part that can still contain target.
     *
     * Why is the left half [lo, mid], with `<=`?
     * - mid = (lo + hi) / 2 rounds down, so with 2 elements left, lo == mid.
     * - A one-element left half is sorted, and `<=` says so. With `<` it fails.
     * - e.g. [3,1], target 1: lo = mid = 0. `<=` treats [3] as sorted, 1 is not in it,
     *   so go right and find it. `<` would assume the right side is sorted and return -1.
     *
     * Dry run (target = 0):
     *   lo  hi  mid  nums[mid]  sorted half       what next
     *    0   6   3       7      left  [4,5,6,7]   0 is not inside it, lo = 4
     *    4   6   5       1      left  [0,1]       0 is inside it, hi = 4
     *    4   4   4       0      -                 found, return 4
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
