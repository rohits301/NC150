/*
 * Non-overlapping Intervals: return the minimum number of intervals to remove so that the
 *   rest don't overlap. Intervals that only touch (e.g. [1,2] and [2,3]) don't overlap.
 * Example: intervals = [[1,2],[2,3],[3,4],[1,3]] -> 1 (remove [1,3])
 * n = intervals.length; intervals[i] = {start, end}; `lastEndTime` = end of the last kept one.
 * Both solutions are the same GREEDY idea: sort on end time, because by keeping the earlier
 * ending interval first, we can maximize the number of intervals we can accommodate without
 * overlapping.
 */
class Solution {
    /*
     * OPTIMAL - greedy on end time, count the intervals to remove
     * Intuition: of two overlapping intervals, drop the one that ends later. The one that
     *   ends earlier leaves more room for what comes next.
     * Approach:
     *   1. Sort the intervals on end time.
     *   2. Initialize `lastEndTime` with the end of the first interval.
     *   3. For each interval from the 2nd onwards:
     *      a. If start >= lastEndTime, there is NO overlap:
     *         - we can safely keep this interval.
     *         - update lastEndTime to this interval's end.
     *      b. Else, there is an overlap:
     *         - increment the removal count.
     *         - we do not update lastEndTime, so we effectively keep the previous interval
     *           (with the earlier end).
     *   4. At the end, the number of overlaps we found = the number of intervals to remove.
     * Dry run: intervals = [[1,4],[2,3],[3,5],[4,6],[5,7]]
     *   sorted on end: [2,3] [1,4] [3,5] [4,6] [5,7]
     *
     *     value    1  2  3  4  5  6  7
     *     [2,3]       [--]               keep
     *     [1,4]    [--------]            remove
     *     [3,5]          [-----]         keep
     *     [4,6]             [-----]      remove
     *     [5,7]                [-----]   keep
     *
     *   start: lastEndTime = 3 (from [2,3]), overlaps = 0
     *   [1,4]: 1 >= 3 is false -> overlaps = 1
     *   [3,5]: 3 >= 3          -> keep, lastEndTime = 5
     *   [4,6]: 4 >= 5 is false -> overlaps = 2
     *   [5,7]: 5 >= 5          -> keep, lastEndTime = 7
     *   answer = 2
     * TC: O(n log n), sorting O(n log n) + one pass O(n)
     * SC: O(n) for the sort.
     *     Each interval is an int[] (an object), so Arrays.sort uses TimSort, a stable merge
     *     sort: O(n log n) worst case, O(n) if already sorted, and up to n/2 temporary
     *     references. (Primitive arrays like int[] use dual-pivot quicksort instead.)
     */
    public int eraseOverlapIntervals(int[][] intervals) {
        if(intervals.length == 0){
            return 0;
        }

        Arrays.sort(intervals, (a, b) -> a[1] - b[1]);
        int lastEndTime = intervals[0][1];
        int i = 1;
        int overlaps = 0;

        while (i < intervals.length) {
            if (intervals[i][0] >= lastEndTime) {
                lastEndTime = intervals[i][1];
            } else {
                overlaps++;
            }
            i++;
        }
        return overlaps;
    }
}


class Solution {
    /*
     * OPTIMAL - greedy on end time, count the intervals we keep
     * refer STRIVER; similar to GFG - [N meetings in one room]
     * Intuition: the answer is just the inverse of that problem. Find the maximum number of
     *   meetings we can have, and remove all the others.
     * Approach:
     *   1. Sort the intervals on end time.
     *   2. If the start of an interval is >= `lastEndTime`, we can have this meeting: increment
     *      `count` and change `lastEndTime` to its end. Start == lastEndTime is allowed,
     *      because intervals that only touch don't overlap here.
     *   3. Max. meetings we can have = `count`, so the min. number of intervals to remove
     *      is n - count.
     * Dry run: intervals = [[1,4],[2,3],[3,5],[4,6],[5,7]]
     *   sorted on end: [2,3] [1,4] [3,5] [4,6] [5,7]
     *   start: lastEndTime = 3 (from [2,3]), count = 1
     *   [1,4]: 1 >= 3 is false -> skip
     *   [3,5]: 3 >= 3          -> count = 2, lastEndTime = 5
     *   [4,6]: 4 >= 5 is false -> skip
     *   [5,7]: 5 >= 5          -> count = 3, lastEndTime = 7
     *   answer = n - count = 5 - 3 = 2
     * TC: O(n log n), sorting O(n log n) + iteration O(n)
     * SC: O(n) for the sort (TimSort, as explained above)
     */
    public int eraseOverlapIntervals(int[][] intervals) {
        int n = intervals.length;
        // 1. sort the intervals on end time in asc. order
        Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]));

        // 2. if intervals[i][0] (start time) >= lastEndTime, then we can have the
        // current meeting
        // 3. so increment count and change lastEndTime to the end of this

        int count = 1;
        int lastEndTime = intervals[0][1];
        for (int i = 1; i < n; i++) {
            if (intervals[i][0] >= lastEndTime) {
                count++;
                lastEndTime = intervals[i][1];
            }
        }
        // max. meetings we can have = count
        // so the min. number of intervals to remove so as to have max meetings
        // is (n - count)
        return (n - count);
    }
}
