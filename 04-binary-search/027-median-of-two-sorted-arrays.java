/*
 * Median of Two Sorted Arrays: return the median of all the values of nums1 and nums2.
 * Example: nums1 = [1,3,4,7,10,12], nums2 = [2,3,6,15] -> 5.0
 *          merged = [1,2,3,3,4,6,7,10,12,15], median = (4 + 6) / 2
 * m = nums1.length, n = nums2.length, total = m + n (at least 1)
 */
class Solution {
    /*
     * BRUTE - merge both arrays, then read the middle
     * Intuition: in one sorted array the median is simply the middle.
     * Approach:
     *   1. Merge the two sorted arrays.
     *   2. Find the median from the merged array.
     *   3. For even total x, the median is the average of merged[x/2 - 1] and merged[x/2].
     *   4. For odd, the median is merged[x/2].
     * Dry run: nums1 = [1,3,4,7,10,12], nums2 = [2,3,6,15]
     *   i -> nums1, j -> nums2, take the smaller (on a tie, take from nums2)
     *   compare     take   merged
     *   1 vs 2        1    [1]
     *   3 vs 2        2    [1,2]
     *   3 vs 3        3    [1,2,3]                (from nums2)
     *   3 vs 6        3    [1,2,3,3]
     *   4 vs 6        4    [1,2,3,3,4]
     *   7 vs 6        6    [1,2,3,3,4,6]
     *   7 vs 15       7    [1,2,3,3,4,6,7]
     *   10 vs 15     10    [1,2,3,3,4,6,7,10]
     *   12 vs 15     12    [1,2,3,3,4,6,7,10,12]
     *   nums1 done   15    [1,2,3,3,4,6,7,10,12,15]
     *   x = 10 is even -> (merged[4] + merged[5]) / 2.0 = (4 + 6) / 2.0 = 5.0
     * TC: O(m + n), every element is copied once
     * SC: O(m + n), the merged array
     */
    public double findMedianSortedArrays(int[] nums1, int[] nums2) {
        int m = nums1.length;
        int n = nums2.length;
        int x = m + n;

        int[] merged = mergeTwoSortedArrays(nums1, nums2);

        if (x % 2 == 0) {
            return (merged[x / 2 - 1] + merged[x / 2]) / 2.0;
        }
        return merged[x / 2] * 1.0;
    }

    private int[] mergeTwoSortedArrays(int[] a, int[] b) {
        int m = a.length, n = b.length;
        int x = m + n;
        int[] merged = new int[x];
        int i = 0, j = 0, k = 0;
        
      while (i < m && j < n) {
            if (a[i] < b[j]) {
                merged[k++] = a[i++];
            } else {
                merged[k++] = b[j++];
            }
        }

        while (i < m) {
            merged[k++] = a[i++];
        }
        while (j < n) {
            merged[k++] = b[j++];
        }

        return merged;
    }
}

class Solution {
    // refer GEMINI
    /*
     * BETTER - merge only up to the middle, without building the array
     * Intuition: building upon the brute force solution, the core idea is to simulate the merge
     *   process just enough to find the middle element(s).
     * Approach:
     *   1. We only need the element at index total / 2 and, if total is even, the one before it at
     *      (total / 2) - 1.
     *   2. We use two pointers, `i` and `j`, to traverse nums1 and nums2.
     *   3. `m1` holds the element at the current merged position, and `m2` holds the element just
     *      before it.
     *   4. The loop runs total / 2 + 1 times (count = 0 to total / 2).
     *   5. In each iteration, save `m1` into `m2`, then take the smaller of the two front elements
     *      into `m1` and advance its pointer, just like in a standard merge.
     *   6. After the loop, `m1` is the element at merged index total / 2.
     *   7. If total is odd, the median is m1. If even, it is the average of m1 and m2.
     *   NOTE: In the `if` condition, we need to ensure that we are not accessing out of bounds.
     * Dry run: nums1 = [1,3,4,7,10,12], nums2 = [2,3,6,15]   (total = 10, count = 0 to 5)
     *   on a tie, take from nums1. m1 and m2 start at -1
     *   count  compare   take from   i  j   m2   m1
     *     0    1 vs 2    nums1       1  0   -1    1
     *     1    3 vs 2    nums2       1  1    1    2
     *     2    3 vs 3    nums1       2  1    2    3
     *     3    4 vs 3    nums2       2  2    3    3
     *     4    4 vs 6    nums1       3  2    3    4
     *     5    7 vs 6    nums2       3  3    4    6
     *   total is even -> (6 + 4) / 2.0 = 5.0
     *
     * Dry run (odd total): nums1 = [1,3], nums2 = [2]   (total = 3, count = 0 to 1)
     *   count  compare   take from   i  j   m2   m1
     *     0    1 vs 2    nums1       1  0   -1    1
     *     1    3 vs 2    nums2       1  1    1    2
     *   total is odd -> m1 = 2.0
     * TC: O(m + n), about (m + n) / 2 steps
     * SC: O(1)
     */
    public double findMedianSortedArrays(int[] nums1, int[] nums2) {
        int m = nums1.length;
        int n = nums2.length;
        int totalLen = m + n;

        int i = 0;
        int j = 0;

        int m1 = -1, m2 = -1;

        for (int count = 0; count <= totalLen / 2; count++) {
            m2 = m1;
            if (i < m && (j >= n || nums1[i] <= nums2[j])) {
                m1 = nums1[i];
                i++;
            } else if (j < n) {
                m1 = nums2[j];
                j++;
            }
        }

        if (totalLen % 2 == 0) {
            return (m1 + m2) / 2.0;
        } else {
            return (double) m1;
        }
    }
}

class Solution {
    // refer Lord STRIVER
    /*
     * OPTIMAL - binary search the cut in the smaller array
     * Intuition: we need to split all the values into a left half and a right half, where every
     *   element in the left half is less than or equal to every element in the right half. The
     *   median sits at this split, so we only have to find where to cut each array.
     * Approach:
     *   1. Make nums1 the smaller array (swap the references). So from here m <= n.
     *   2. The left half holds countLeft = (m + n + 1) / 2 elements.
     *      If mid1 of them come from nums1, mid2 = countLeft - mid1 come from nums2.
     *   3. The search space for the cut in an array of size `m` is [0, m], as there are m + 1
     *      possible cuts. Binary search over these cuts.
     *   4. Define the values around the cuts:
     *        l1 | r1      (nums1: last element on the left | first element on the right)
     *        l2 | r2      (nums2)
     *      A side with no element is Integer.MIN_VALUE on the left, Integer.MAX_VALUE on the right.
     *   5. Since each array is sorted, we just need to check in cross-direction that `l1 <= r2`
     *      and `l2 <= r1`. Then the cut is correct and we return. With repeated values more than
     *      one cut can pass, but they all give the same median.
     *   6. If `l1 > r2`, we took too much from nums1. Move the cut left: `hi = mid1 - 1`.
     *      If `l2 > r1`, we took too little. Move the cut right: `lo = mid1 + 1`.
     *   7. The left half is designed to hold one extra element for odd total lengths.
     *      - For even lengths: median = (max(l1, l2) + min(r1, r2)) / 2.0
     *      - For odd lengths:  median = max(l1, l2)
     *   NOTE: Reason for dividing like this -> this way the left half is larger.
     *   This works for both even and odd length cases.
     *   `countLeft = (m + n + 1)/2;`
     *   for m = 2, n = 4 -> countLeft = 7/2 = 3, both halves have equal elements.
     *   for m = 2, n = 3 -> countLeft = 6/2 = 3, so left half here has more elements.
     *
     * Dry run: nums1 = [1,3,4,7,10,12], nums2 = [2,3,6,15]
     *   nums1 is longer, so swap: nums1 = [2,3,6,15] (m = 4), nums2 = [1,3,4,7,10,12] (n = 6)
     *   countLeft = (4 + 6 + 1) / 2 = 5
     *   lo=0, hi=4, mid1=2, mid2=3
     *     nums1:   2  3   | 6  15            l1=3, r1=6
     *     nums2:   1  3  4 | 7  10  12       l2=4, r2=7
     *     l1 <= r2 (3 <= 7) and l2 <= r1 (4 <= 6) -> correct cut
     *   total is even -> (max(3,4) + min(6,7)) / 2.0 = (4 + 6) / 2.0 = 5.0
     *
     * Dry run (moving the cut): nums1 = [1,2,3], nums2 = [4,5,6,7,8,9]   (total = 9, countLeft = 5)
     *   lo  hi  mid1  mid2   l1   r1   l2  r2   what next
     *    0   3    1     4     1    2    7   8   7 > 2, take more from nums1, lo = 2
     *    2   3    2     3     2    3    6   7   6 > 3, take more from nums1, lo = 3
     *    3   3    3     2     3   MAX   5   6   3 <= 6 and 5 <= MAX, correct cut
     *   total is odd -> max(3, 5) = 5.0
     * TC: O(log(min(m, n))), binary search over the cuts of the smaller array.
     *     If the smaller array is empty, there is only one step.
     * SC: O(1), swapping the arrays only swaps the references
     */
    public double findMedianSortedArrays(int[] nums1, int[] nums2) {
        if(nums1.length > nums2.length){
            // swap the references
            int[] temp = nums1;
            nums1 = nums2;
            nums2 = temp;
        }
        // nums1 is always the smaller array in our case
        int m = nums1.length;
        int n = nums2.length;

        int countLeft = (m + n + 1)/2;
        int lo = 0, hi = m;
        double ans = 0;
        
        while(lo <= hi){
            int mid1 = (lo + hi) >> 1; // another way for divide by 2
            int mid2 = countLeft - mid1;
            int l1 = Integer.MIN_VALUE, l2 = Integer.MIN_VALUE;
            int r1 = Integer.MAX_VALUE, r2 = Integer.MAX_VALUE;
            
            if(mid1 < m){
                r1 = nums1[mid1];
            }
            if(mid2 < n){
                r2 = nums2[mid2];
            }
            if(mid1 - 1 >= 0){
                l1 = nums1[mid1 - 1];
            }
            if(mid2 - 1 >= 0){
                l2 = nums2[mid2 - 1];
            }
            
            if(l1 <= r2 && l2 <= r1){
                if((m + n) % 2 == 1){
                    // odd
                    ans = Math.max(l1, l2) * 1.0;
                } else {
                    // even
                    ans = (Math.max(l1, l2) + Math.min(r1, r2))/ 2.0;
                }
                break;
            } else if(l1 > r2){
                hi = mid1 - 1;
            } else {
                // l2 > r1
                lo = mid1 + 1;
            }
        }
        return ans;
    }
}
