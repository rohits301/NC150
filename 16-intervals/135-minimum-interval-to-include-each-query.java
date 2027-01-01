/*
 * Minimum Interval to Include Each Query: intervals[i] = [left, right], both ends included,
 *   with size right - left + 1. For each query, return the size of the smallest interval
 *   that contains it, or -1 if none does.
 * Example: intervals = [[1,4],[2,4],[3,6],[4,4]], queries = [2,3,4,5] -> [3,3,1,4]
 * n = intervals.length; m = queries.length; ans[j] = answer for queries[j].
 */
class Solution {
    /*
     * BRUTE - check every interval for every query (TLE)
     * Intuition: try them all and keep the smallest size that contains the query.
     * Approach:
     *   1. For each query, go through all the intervals.
     *   2. If left <= query <= right, take the minimum of the sizes.
     *   3. If nothing contained the query, the answer is -1.
     * Dry run: intervals = [[1,4],[2,4],[3,6],[4,4]], queries = [2,6,4,5,7]
     *   sizes:               4     3     4     1
     *   query   [1,4]  [2,4]  [3,6]  [4,4]    min
     *     2      4      3      -      -        3
     *     6      -      -      4      -        4
     *     4      4      3      4      1        1
     *     5      -      -      4      -        4
     *     7      -      -      -      -       -1
     *   ("-" means the interval does not contain the query)
     *   answer = [3,4,1,4,-1]
     * TC: O(n * m), n intervals are checked for each of the m queries
     * SC: O(1) besides the answer array
     */
    public int[] minInterval(int[][] intervals, int[] queries) {
        int n = intervals.length;
        int m = queries.length;
        int[] ans = new int[m];

        for (int j = 0; j < m; j++) {
            int min = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                int left = intervals[i][0];
                int right = intervals[i][1];
              
                if (queries[j] >= left && queries[j] <= right) {
                    min = Math.min(min, right - left + 1);
                }
            }
            ans[j] = (min == Integer.MAX_VALUE) ? -1 : min;
        }
        return ans;
    }
}

class Solution {
    /*
     * OPTIMAL - sort intervals and queries, keep a min-heap of interval sizes
     * refer NEETCODE
     * Intuition: sort the intervals on starting point and the queries in asc. order. A small
     *   query only needs the intervals at the start of the array, and a larger query needs
     *   those plus some more. So each interval is added only once.
     * Approach:
     *   1. The order of `queries[]` determines the order of `ans[]`. Sorting will change
     *      that, hence we need a mapping to get back the original order after sorting.
     *   2. We can use a HashMap or a 2D array (faster): `qindices[][]`, where each row is
     *      {qVal, qIdx}. `qVal` is the value used for comparison, `qIdx` its original index.
     *   3. Sort `qindices` in asc. order of `qVal`.
     *   4. For each query, push every interval with left <= qVal into `minHeap` as
     *      {length of interval, right}, so the top is the smallest length.
     *   5. While the top has `right < qVal`, remove it: it ends before this query, and so
     *      before all later ones too. `right` is stored for this check. Expired intervals
     *      lower down can stay until they reach the top.
     *   6. The top is the answer. If the heap is empty, there is no valid interval: -1.
     * Dry run: intervals = [[1,4],[2,4],[3,6],[4,4]], queries = [2,6,4,5,7]
     *   intervals sorted on left: [1,4] [2,4] [3,6] [4,4]
     *   qindices sorted on qVal:  {2,0} {4,2} {5,3} {6,1} {7,4}
     *   heap entries are {size, right}, listed by size
     *
     *   qVal=2: push [1,4], [2,4]   heap {3,4} {4,4}
     *           top right 4 >= 2                                  ans[0] = 3
     *   qVal=4: push [3,6], [4,4]   heap {1,4} {3,4} {4,4} {4,6}
     *           top right 4 >= 4                                  ans[2] = 1
     *   qVal=5: poll {1,4}, then {3,4} (right 4 < 5)   heap {4,4} {4,6}
     *           top is {4,6}, right 6 >= 5                        ans[3] = 4
     *           ({4,4} has the same size, so it stays behind the top even though it expired)
     *   qVal=6: top {4,6}, right 6 >= 6                           ans[1] = 4
     *   qVal=7: poll {4,6}, then {4,4}; heap empty                ans[4] = -1
     *
     *   ans = [3,4,1,4,-1]
     * TC: O(n log n + m log m). Sorting the intervals and the queries. Each interval is
     *     offered once and polled at most once, O(log n) each; peek is O(1) per query.
     * SC: O(n + m), the heap of intervals and `qindices` (the sorts need no more than this)
     */
    public int[] minInterval(int[][] intervals, int[] queries) {
        int[][] qindices = new int[queries.length][2];
        for (int i = 0; i < queries.length; i++) {
            qindices[i][0] = queries[i];
            qindices[i][1] = i;
        }

        Arrays.sort(intervals, (i1, i2) -> i1[0] - i2[0]);
        Arrays.sort(qindices, (q1, q2) -> q1[0] - q2[0]);

        PriorityQueue<int[]> minHeap = new PriorityQueue<>((a, b) -> a[0] - b[0]);

        int[] ans = new int[queries.length];
        int i = 0;

        for (int[] q : qindices) {
            int qVal = q[0];
            int qIdx = q[1]; 

            while (i < intervals.length && intervals[i][0] <= qVal) {
                int left = intervals[i][0];
                int right = intervals[i][1];

                minHeap.offer(new int[] { right - left + 1, right });
                i++;
            }

            while (!minHeap.isEmpty() && minHeap.peek()[1] < qVal) {
                minHeap.poll();
            }

            ans[qIdx] = (minHeap.isEmpty()) ? -1 : minHeap.peek()[0];
        }

        return ans;
    }
}
