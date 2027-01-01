/*
 * Find Minimum in Rotated Sorted Array: a sorted array of distinct values was rotated some
 * number of times. Return the smallest element.
 * Example: nums = [4,5,6,7,0,1,2] -> 0
 * n = nums.length
 * The pivot is the smallest element: the place of the sharp drop (7 -> 0 in the example).
 */
class Solution {
    /*
     * BRUTE - linear scan for the drop
     * Intuition: in a rotated sorted array only one neighbour pair goes down, and the smaller
     *   element of that pair is the answer.
     * Approach:
     *   1. Find the first i with nums[i] > nums[i + 1]. The pivot is at i + 1.
     *   2. If there is no such i, the array is sorted and the smallest element is nums[0].
     * Dry run: nums = [4,5,6,7,0,1,2]
     *   i=0: 4 > 5? no
     *   i=1: 5 > 6? no
     *   i=2: 6 > 7? no
     *   i=3: 7 > 0? yes -> idx = 4, stop
     *   answer = nums[4] = 0
     *
     * Dry run (not rotated): nums = [1,2,3]
     *   i=0: 1 > 2? no
     *   i=1: 2 > 3? no
     *   idx stays 0 -> answer = nums[0] = 1
     * TC: O(n), in the worst case every neighbour pair is checked
     * SC: O(1)
     */
    public int findMin(int[] nums) {
        int n = nums.length;
        int idx = 0; // index of the smallest element, local so every call starts from 0
        for (int i = 0; i < n - 1; i++) {
            // pivot point is the answer
            if (nums[i] > nums[i + 1]) {
                idx = i + 1;
                break;
            }
        }
        // if nums is already sorted, idx=0, so smallest
        // else idx has the index of smallest element
        return nums[idx];
    }
}

class Solution {
    // refer STRIVER's video
    /*
     * OPTIMAL - binary search, using the half that is sorted
     * Intuition: since the array is sorted (then rotated), think Binary search. We search for the
     *   pivot, because the point of rotation is the smallest element of the array. This is the
     *   foundation of the rotated sorted array: the pivot is where there is a sharp drop.
     * Approach:
     *   1. If the part from `lo` to `hi` is sorted (nums[lo] <= nums[hi]), its smallest element
     *      is nums[lo]. Update `ans` and stop. For a not rotated array this happens at once.
     *   2. Else it is rotated. Divide it at `mid` and check which half is sorted.
     *   3. If the left half is sorted, update `ans` with nums[lo] and search in the right half.
     *   4. Else the right half is sorted: update `ans` with nums[mid] and search in the left half.
     * Dry run: nums = [6,7,0,1,2,4,5]   (ans starts at Integer.MAX_VALUE, shown as MAX)
     *   index:  0  1  2  3  4  5  6
     *   value:  6  7  0  1  2  4  5
     *
     *   lo  hi  mid  check                                 ans       what next
     *    0   6   3   6 <= 5 no; 6 <= 1 no -> right sorted   MAX -> 1  hi = 2
     *    0   2   1   6 <= 0 no; 6 <= 7 yes -> left sorted   1         lo = 2
     *    2   2   -   0 <= 0 yes -> sorted                   1 -> 0    stop
     *   answer = 0
     * TC: O(log n), the search range is halved every step
     * SC: O(1)
     */
    public int findMin(int[] nums) {
        int lo = 0, hi = nums.length - 1;
        int ans = Integer.MAX_VALUE;

        while (lo <= hi) {
            if (nums[lo] <= nums[hi]) {
                ans = Math.min(ans, nums[lo]);
                break;
            }

            int mid = (lo + hi) / 2;

            if (nums[lo] <= nums[mid]) {
                ans = Math.min(ans, nums[lo]);
                lo = mid + 1;
            } else {
                ans = Math.min(ans, nums[mid]);
                hi = mid - 1;
            }
        }
        return ans;
    }
}
