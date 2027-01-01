/*
 * Kth Largest Element in an Array: return the kth largest value in sorted order (duplicates count
 * separately, so it is not the kth distinct value).
 * Example: nums = [3,2,1,5,6,4], k = 2 -> 5
 * n = nums.length.
 */
class Solution {
    /*
     * BRUTE - sort the array
     * Intuition: in ascending order, the kth largest is at index n - k.
     * Approach:
     *   1. Sort nums (this changes the input array).
     *   2. Return nums[n - k].
     * Dry run: nums = [3,2,1,5,6,4], k = 2
     *   sorted = [1,2,3,4,5,6]
     *   index n - k = 6 - 2 = 4 -> nums[4] = 5
     * TC: O(n log n), the sort
     * SC: extra space used inside Arrays.sort. For int[] it is a dual-pivot quicksort: typically
     *     O(log n) stack, but up to O(n) when a large array is made of a few long sorted
     *     stretches, which it merges using a buffer.
     */
    public int findKthLargest(int[] nums, int k) {
        Arrays.sort(nums);
        return nums[nums.length - k];
    }
}

class Solution {
    // refer NEETCODE
    /*
     * BETTER - min heap of size k
     * Intuition: only the k largest numbers matter, and the smallest of them is the answer.
     * Approach:
     *   1. k-largest -> use Min heap. Because if we maintain heap of size k, only k largest will
     *      be remaining in the end, and rest all will be polled.
     *   2. Min heap ensures smallest is at peek.
     *   3. Hence, when heap has only k elements, then the peek is the smallest of them.
     * Dry run: nums = [3,2,1,5,6,4], k = 2   (heap contents listed smallest first)
     *   offer 3 -> {3}
     *   offer 2 -> {2,3}
     *   offer 1 -> {1,2,3}, size 3 > 2 -> poll 1 -> {2,3}
     *   offer 5 -> {2,3,5},             -> poll 2 -> {3,5}
     *   offer 6 -> {3,5,6},             -> poll 3 -> {5,6}
     *   offer 4 -> {4,5,6},             -> poll 4 -> {5,6}
     *   peek = 5
     * TC: O(n log k), each of the n numbers costs one offer() and at most one poll()
     * SC: O(k), the heap holds at most k + 1 numbers
     */
    public int findKthLargest(int[] nums, int k) {
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();

        for (int i = 0; i < nums.length; i++) {
            minHeap.offer(nums[i]);
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }

        return minHeap.peek();
    }
}

/*
 * OPTIMAL - QUICK SELECT SOLUTION   (described only, not coded)
 * Intuition: the kth largest is the value that would be at index n - k after sorting. One
 *   partition step of quicksort puts a pivot in its final position, so we only keep working on
 *   the side that contains index n - k.
 * Approach:
 *   1. target = n - k, and [l, r] is the whole array.
 *   2. Partition [l, r] around a pivot: values <= pivot go to the left, and the pivot lands at
 *      index p.
 *   3. p < target -> l = p + 1. p > target -> r = p - 1. p == target -> return nums[p].
 * Dry run: nums = [3,2,1,5,6,4], k = 2, target = 4. Pivot = last element here.
 *   l=0, r=5, pivot 4: 3, 2, 1 are <= 4, then 4 is swapped in after them
 *                      [3,2,1,4,6,5]    p=3 < 4 -> l=4
 *   l=4, r=5, pivot 5: 6 is not <= 5, swap the pivot to index 4
 *                      [3,2,1,4,5,6]    p=4 == target -> return 5
 * TC: O(n) on average, because the part still searched is on average a constant fraction
 *     smaller each time (n + n/2 + n/4 + ... <= 2n). O(n^2) worst case, when pivots are
 *     always the smallest or largest. A random pivot makes that unlikely; many equal values
 *     also need a three-way partition.
 * SC: O(1) with a loop. It reorders the input array.
 */
