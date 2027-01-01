/*
 * K Closest Points to Origin: return the k points nearest to (0, 0), in any order.
 * Example: points = [[1,3],[-2,2],[5,8],[0,1]], k = 2 -> [[0,1],[-2,2]]
 * n = points.length.
 * We don't actually need square root (sqrt). Because, if `v1 < v2`, then `sqrt(v1) < sqrt(v2)`.
 * So all approaches compare d = x*x + y*y.
 */
class Solution {
    // refer NEETCODE
    /*
     * BRUTE - sort all points by distance
     * Intuition: after sorting by distance, the answer is the first k points.
     * Approach:
     *   1. Sort the array based on Euclidean Distance.
     *   2. We can directly sort the array based on the squares of distance from origin.
     *   3. Copy first k-elements to result and return.
     * Dry run: points = [[1,3],[-2,2],[5,8],[0,1]], k = 2
     *   point   [1,3]  [-2,2]  [5,8]  [0,1]
     *   d       10     8       89     1
     *   sorted by d: [0,1](1)  [-2,2](8)  [1,3](10)  [5,8](89)
     *   first 2 -> [[0,1],[-2,2]]
     * TC: O(n log n) for the sort, plus O(k) to copy.
     *     Each point is an int[] (an object), so Arrays.sort uses TimSort, a stable merge sort:
     *     O(n log n) worst case, O(n) if already sorted.
     *     (Primitive arrays like int[] use dual-pivot quicksort instead.)
     * SC: O(n) for the sort (up to n/2 temporary references), plus O(k) for the result
     */
    public int[][] kClosest(int[][] points, int k) {

        Arrays.sort(points, (a, b) -> (a[0] * a[0] + a[1] * a[1]) - (b[0] * b[0] + b[1] * b[1]));

        int[][] res = new int[k][2];
        for (int i = 0; i < k; i++) {
            int x = points[i][0];
            int y = points[i][1];
            res[i] = new int[]{ x, y };
        }
        return res;
    }
}

class Solution {
    // refer NEETCODE
    /*
     * BETTER - max heap of size k
     * Intuition: K-closest = K-smallest points. Smallest in terms of their euclidean distance.
     *   Hence, MAX HEAP: its top is the farthest of the points kept, the one to drop first.
     * Approach:
     *   1. Create a max heap and maintain size as k.
     *   2. With this, the k-smallest remain in heap every time and the largest are polled.
     *   3. Copy the k-elements to result and return.
     * Dry run: points = [[1,3],[-2,2],[5,8],[0,1]], k = 2   (heap shown as d values, top first)
     *   offer [1,3]  (d=10) -> {10}
     *   offer [-2,2] (d=8)  -> {10,8}
     *   offer [5,8]  (d=89) -> {89,10,8}, size 3 > 2 -> poll 89 -> {10,8}
     *   offer [0,1]  (d=1)  -> {10,8,1},  size 3 > 2 -> poll 10 -> {8,1}
     *   empty the heap, farthest first -> res = [[-2,2],[0,1]]
     * TC: O(n log k). n offer() and at most n - k poll() calls while scanning, then k poll()
     *     calls to empty the heap, O(log k) each.
     * SC: O(k), the heap holds at most k + 1 points
     */
    public int[][] kClosest(int[][] points, int k) {
        PriorityQueue<int[]> maxHeap = new PriorityQueue<>(
                (a, b) -> Integer.compare((b[0] * b[0] + b[1] * b[1]), (a[0] * a[0] + a[1] * a[1])));

        for (int i = 0; i < points.length; i++) {
            maxHeap.offer(points[i]);
            if (maxHeap.size() > k) {
                maxHeap.poll();
            }
        }

        int[][] res = new int[k][2];
        int i = 0;
        while (!maxHeap.isEmpty()) {
            res[i++] = maxHeap.poll();
        }
        return res;
    }
}

/*
 * OPTIMAL - QUICK SELECT   (described only, not coded)
 * Intuition: we don't need the points in order, only the k closest moved to the front. One
 *   partition step of quicksort puts a pivot in its final position, and then only the side
 *   containing position k - 1 has to be processed further.
 * Approach:
 *   1. target = k - 1, and [l, r] is the whole array.
 *   2. Partition [l, r] around a pivot: points with d <= pivot's d go to the left, and the pivot
 *      lands at position p.
 *   3. p < target -> l = p + 1. p > target -> r = p - 1. p == target -> stop.
 *   4. The answer is the first k points.
 * Dry run: points = [[1,3],[-2,2],[5,8],[0,1]], k = 2, target = 1. Pivot = last element here.
 *   d by index:              [10, 8, 89, 1]
 *   l=0, r=3, pivot d=1:     nothing else is <= 1, swap pivot to index 0
 *                            [1, 8, 89, 10]    p=0 < 1 -> l=1
 *   l=1, r=3, pivot d=10:    8 <= 10 stays at index 1, 89 does not, pivot goes to index 2
 *                            [1, 8, 10, 89]    p=2 > 1 -> r=1
 *   l=1, r=1, pivot d=8:     p=1 == target -> stop
 *   first 2 points have d = 1, 8 -> [[0,1],[-2,2]]
 * TC: O(n) on average, because the part still searched is on average a constant fraction
 *     smaller each time (n + n/2 + n/4 + ... <= 2n). O(n^2) worst case, when pivots are
 *     always the smallest or largest. A random pivot makes that unlikely; many equal distances
 *     also need a three-way partition.
 * SC: O(1) with a loop, plus O(k) for the result. It reorders the input array.
 */
