/*
 * Merge Intervals: merge all overlapping intervals. Intervals that only touch
 *   (e.g. [8,9] and [9,12]) are merged too.
 * Example: intervals = [[1,3],[2,6],[8,10],[15,18]] -> [[1,6],[8,10],[15,18]]
 * n = intervals.length; intervals[i] = {start, end}; `res` = merged intervals found so far.
 * After sorting by start, the intervals that merge together are next to each other.
 */
class Solution {
    /*
     * BRUTE - from each new start, look ahead and collect everything that overlaps
     * refer STRIVER
     * Intuition: after sorting by start, one merged interval is a block of neighbours.
     *   Take its first interval and keep extending the end while the next one overlaps.
     * Approach:
     *   1. Sort the array on starting index.
     *   2. If the end of intervals[i] is <= the end of the last interval in `res`,
     *      continue, because intervals[i] is already in that merged range.
     *   3. Else, go through j = i+1 onwards: while intervals[j] overlaps (its start <= end),
     *      update the end index. Stop at the first one that doesn't.
     *   4. Add the start and the new end to `res`.
     * Dry run: intervals = [[1,3],[2,6],[8,9],[9,12],[8,10],[2,4],[15,18],[16,17]]
     *   sorted by start: index 0:[1,3] 1:[2,6] 2:[2,4] 3:[8,9] 4:[8,10] 5:[9,12]
     *                          6:[15,18] 7:[16,17]
     *   i=0 [1,3]: `res` is empty
     *       j=1: 2 <= 3 -> end = 6
     *       j=2: 2 <= 6 -> end = max(6,4) = 6
     *       j=3: 8 <= 6 is false -> stop            res = [[1,6]]
     *   i=1 [2,6]:   6 <= 6 -> already inside, skip
     *   i=2 [2,4]:   4 <= 6 -> already inside, skip
     *   i=3 [8,9]:   9 <= 6 is false
     *       j=4: 8 <= 9  -> end = 10
     *       j=5: 9 <= 10 -> end = 12
     *       j=6: 15 <= 12 is false -> stop          res = [[1,6],[8,12]]
     *   i=4 [8,10]:  10 <= 12 -> skip
     *   i=5 [9,12]:  12 <= 12 -> skip
     *   i=6 [15,18]: 18 <= 12 is false
     *       j=7: 16 <= 18 -> end = 18, no more       res = [[1,6],[8,12],[15,18]]
     *   i=7 [16,17]: 17 <= 18 -> skip
     *   answer = [[1,6],[8,12],[15,18]]
     * TC: O(n log n) + O(2n) = O(n log n). Sorting, then the loops. Every element is visited
     *     at most about twice: once by the outer loop to decide whether it is already
     *     contained in a merged interval, and once when merging the intervals (the inner
     *     loop only starts at the first interval of a block, and covers just that block
     *     plus one more).
     * SC: O(n), the answer, plus the sort (each interval is an int[] object, so Arrays.sort
     *     uses TimSort, which can need up to n/2 temporary references)
     */
    public int[][] merge(int[][] intervals) {
        int n = intervals.length;
        List<int[]> res = new ArrayList<>();

        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
        for (int i = 0; i < n; i++) {
            int start = intervals[i][0];
            int end = intervals[i][1];

            // already contained in the interval
            // current end idx <= end idx of last element in result
            // 4 <= 6
            if (!res.isEmpty() && end <= res.get(res.size() - 1)[1]) {
                continue;
            }

            for (int j = i + 1; j < n; j++) {
                // the merged interval will have the end index as max of both end and intervals[j][1]
                if (intervals[j][0] <= end) {
                    end = Math.max(end, intervals[j][1]);
                } else {
                    break;
                }
            }
            res.add(new int[] { start, end });
        }
        return res.toArray(new int[res.size()][]);
    }
}

class Solution { 
    /*
     * OPTIMAL - sort, then merge into the last answer interval in a single pass
     * refer STRIVER
     * Intuition: after sorting by start, the current interval can only overlap the last
     *   interval in `res`. So one comparison per interval is enough.
     * Approach:
     *   1. Sort by start; if the starts are the same, by end.
     *   2. If `res` is empty, or the current start is greater than the last end in `res`,
     *      there is no overlap: add the interval.
     *   3. Else merge: only the end of the last interval has to be updated.
     * Dry run: intervals = [[1,3],[2,6],[8,9],[9,12],[8,10],[2,4],[15,18],[16,17]]
     *   sorted: [1,3] [2,4] [2,6] [8,9] [8,10] [9,12] [15,18] [16,17]
     *   [1,3]:   `res` empty   -> add        res = [[1,3]]
     *   [2,4]:   2 <= 3        -> end 4      res = [[1,4]]
     *   [2,6]:   2 <= 4        -> end 6      res = [[1,6]]
     *   [8,9]:   8 >  6        -> add        res = [[1,6],[8,9]]
     *   [8,10]:  8 <= 9        -> end 10     res = [[1,6],[8,10]]
     *   [9,12]:  9 <= 10       -> end 12     res = [[1,6],[8,12]]
     *   [15,18]: 15 > 12       -> add        res = [[1,6],[8,12],[15,18]]
     *   [16,17]: 16 <= 18      -> end stays 18 (max of 18 and 17)
     *   answer = [[1,6],[8,12],[15,18]]
     * TC: O(n log n), sorting is O(n log n) and the pass after it is O(n)
     * SC: O(n), the answer, plus the sort (TimSort, as explained above)
     */
    public int[][] merge(int[][] intervals) {
        int n = intervals.length;
        List<int[]> res = new ArrayList<>();
        
        // STEP 1: Sort the array on starting index, 
        // if the start is same, sort by end index in ascending order
        Arrays.sort(intervals, (a, b) -> {
            int compareStart = Integer.compare(a[0], b[0]);
            if(compareStart == 0) {
                return Integer.compare(a[1], b[1]); // Ascending order for end index
            }
            return compareStart;
        });

        // STEP 2: Iterate through intervals
        for (int i = 0; i < n; i++) {
            int start = intervals[i][0];
            int end = intervals[i][1];

            // Check if result list is empty or if current interval does not overlap with the last one
            if (res.isEmpty() || start > res.get(res.size() - 1)[1]) {
                // No overlap, so add the interval to result
                res.add(intervals[i]);
            } else {
                // Overlapping interval, so merge by updating the end
                // update only end as start is already updated, because sorted on start times
                int lastEnd = res.get(res.size() - 1)[1];
                res.get(res.size() - 1)[1] = Math.max(lastEnd, end);
            }
        }

        return res.toArray(new int[res.size()][]); // Convert list to array
    }
}

