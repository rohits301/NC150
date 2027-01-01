/*
 * Insert Interval: `intervals` is sorted by start and no two of them overlap. Insert
 *   `newInterval`, merging where needed, so the result is still sorted and non-overlapping.
 *   Intervals that only touch (e.g. [1,3] and [3,5]) are merged.
 * Example: intervals = [[1,3],[6,9]], newInterval = [2,5] -> [[1,5],[6,9]]
 * n = intervals.length; intervals[i] = {start, end}; `res` = the answer being built.
 */
class Solution {
    /*
     * OPTIMAL - linear search: left part, overlapping part, right part
     * refer STRIVER video and NC code
     * Intuition: because the intervals are sorted and don't overlap, the ones that overlap
     *   `newInterval` sit next to each other. So the array splits into three parts.
     * Approach:
     *   1. Left part: intervals that end before `newInterval` starts. Add them as they are.
     *   2. Middle part: intervals that start at or before the end of `newInterval`. They
     *      overlap it, so grow `newInterval` to cover them (min start, max end).
     *   3. Add the merged `newInterval` once.
     *   4. Right part: the rest start after `newInterval` ends. Add them as they are.
     * Dry run: intervals = [[1,2],[3,5],[6,7],[8,10],[12,16]], newInterval = [4,8]
     *
     *     value         1  2  3  4  5  6  7  8  9  10 11 12 ... 16
     *     intervals     [--]  [-----]  [--]  [-----]     [--------]
     *     newInterval            [-----------]
     *
     *   left part (end < 4):
     *     i=0 [1,2]:   2 < 4  -> add,             res = [[1,2]]
     *     i=1 [3,5]:   5 < 4 is false             -> left part ends
     *   middle part (start <= newInterval end):
     *     i=1 [3,5]:   3 <= 8  -> merge,          newInterval = [3,8]
     *     i=2 [6,7]:   6 <= 8  -> merge,          newInterval = [3,8]
     *     i=3 [8,10]:  8 <= 8  -> merge,          newInterval = [3,10]
     *     i=4 [12,16]: 12 <= 10 is false          -> middle part ends
     *   add newInterval:                          res = [[1,2],[3,10]]
     *   right part:
     *     i=4 [12,16]: add,                       res = [[1,2],[3,10],[12,16]]
     *   answer = [[1,2],[3,10],[12,16]]
     * TC: O(n), `i` only moves forward, so each interval is handled once
     * SC: O(n) for `res` and the returned array (up to n + 1 intervals). That is the answer
     *     itself, which the question allows; besides it, the extra space is O(1).
     *
     * BETTER - binary search to find the position (described only, not coded)
     * refer LC editorial
     * Intuition: can use binary search to find the index, but we still have to do O(n) work
     *   to merge the intervals and build the answer.
     * Approach:
     *   1. Starts and ends are both in increasing order, so we can binary search on them.
     *   2. `first` = first index with end >= newInterval start.
     *   3. `after` = first index with start > newInterval end.
     *   4. Indices first .. after-1 overlap. If there are any, merged start =
     *      min(newInterval start, start of `first`) and merged end =
     *      max(newInterval end, end of `after - 1`). If there are none, keep `newInterval`.
     *   5. Answer = intervals before `first`, then the merged one, then from `after` onwards.
     * Dry run: intervals = [[1,2],[3,5],[6,7],[8,10],[12,16]], newInterval = [4,8]
     *   index    0   1   2   3   4
     *   start    1   3   6   8   12
     *   end      2   5   7   10  16
     *   find `first` (end >= 4), search range [lo,hi) = [0,5):
     *     mid=2: end 7 >= 4 -> hi=2
     *     mid=1: end 5 >= 4 -> hi=1
     *     mid=0: end 2 <  4 -> lo=1      -> first = 1
     *   find `after` (start > 8), search range [0,5):
     *     mid=2: start 6  <= 8 -> lo=3
     *     mid=4: start 12 >  8 -> hi=4
     *     mid=3: start 8  <= 8 -> lo=4   -> after = 4
     *   indices 1..3 overlap -> merged = [min(4,3), max(8,10)] = [3,10]
     *   answer = [[1,2]] + [3,10] + [[12,16]]
     * TC: O(log n + n) = O(n), two binary searches, then copying up to n intervals
     * SC: O(n) for the answer, O(1) besides it
     */
    public int[][] insert(int[][] intervals, int[] newInterval) {
        int n = intervals.length;
        List<int[]> res = new ArrayList<>();

        int i = 0;
        // left portion
        // end of arr[i] < newInterval start
        while(i < n && intervals[i][1] < newInterval[0]){
            res.add(intervals[i]);
            i++;
        }
        // middle portion (might overlap with new Interval)
        // start of arr[i] <= newInterval end
        while(i < n && intervals[i][0] <= newInterval[1]){
            // for merging
            newInterval[0] = Math.min(newInterval[0], intervals[i][0]); // min start
            newInterval[1] = Math.max(newInterval[1], intervals[i][1]); // max end
            i++;
        }
        res.add(newInterval);
        // right portion
        // rest of the array items after merging
        // here the start of arr[i] > end of newInterval 
        while(i < n){
            res.add(intervals[i]);
            i++;
        }
        return res.toArray(new int[res.size()][]);
    }
}
