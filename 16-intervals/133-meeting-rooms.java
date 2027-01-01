/*
 * Meeting Rooms: given meeting time intervals, determine if a person can attend all meetings.
 *   A meeting may start exactly when another one ends.
 * Example: intervals = [(0,30),(5,10),(15,20)] -> false
 * n = intervals.size(); each interval has a `start` and an `end`.
 * submit on NEETCODE; refer STRIVER for pre-requisite questions
 */

/**
 * Definition of Interval:
 * public class Interval {
 *     public int start, end;
 *     public Interval(int start, int end) {
 *         this.start = start;
 *         this.end = end;
 *     }
 * }
 */

 class Solution {
    /*
     * OPTIMAL - greedy on end time: can all n meetings be picked?
     * Similar to GFG - [N meetings in one room]
     * Intuition: find the maximum number of meetings one person can attend. If it equals n,
     *   they can attend all of them.
     * Approach:
     *   1. Sort the meetings on end time.
     *   2. Take the first one. Then take each meeting that starts at or after `lastEndTime`,
     *      the end of the last one taken, and count it.
     *   3. Return n == count.
     * Dry run: intervals = [(9,15),(0,8),(8,10)]
     *   sorted on end: (0,8) (8,10) (9,15)
     *   start: count = 1, lastEndTime = 8
     *   (8,10): 8 >= 8           -> count = 2, lastEndTime = 10
     *   (9,15): 9 >= 10 is false -> not counted
     *   n = 3, count = 2 -> false
     * TC: O(n log n), sorting O(n log n) + iteration O(n)
     * SC: O(n) in the worst case for the sort (objects are sorted with TimSort, which can
     *     need up to n/2 temporary references); O(1) besides the sort
     */
    public boolean canAttendMeetings(List<Interval> intervals) {
        int n = intervals.size();
        if(n == 0){
            return true; // no meeting, so can attend
        }
        intervals.sort((a,b)->Integer.compare(a.end, b.end));
        
        int count = 1;
        int lastEndTime = intervals.get(0).end;
        for(int i=1; i<intervals.size(); i++){
            if(intervals.get(i).start >= lastEndTime){
                count++;
                lastEndTime = intervals.get(i).end;
            }
        }
        return (n == count); // if the maximum meetings == total meetings, then true
    }

}

class Solution {
    /*
     * OPTIMAL - sort on start time, compare neighbours
     * Intuition: after sorting by start, if any two meetings overlap, then some meeting
     *   overlaps the one right before it. So checking neighbours is enough.
     * Approach:
     *   1. Sort the intervals by their start time.
     *   2. Iterate through the sorted list and check if a meeting overlaps with the previous
     *      one (start of current < end of previous).
     *   3. If an overlap is found, return false.
     *   4. Otherwise, return true (no overlaps).
     * Dry run: intervals = [(9,15),(0,8),(8,10)]
     *   sorted on start: (0,8) (8,10) (9,15)
     *   i=1: start 8 < previous end 8  is false -> continue
     *   i=2: start 9 < previous end 10 is true  -> return false
     * TC: O(n log n), sorting dominates the O(n) check
     * SC: O(n) in the worst case for the sort; O(1) besides it
     */
    public boolean canAttendMeetings(List<Interval> intervals) {
        if (intervals.isEmpty()) {
            return true;
        }

        // Sort intervals by start time
        intervals.sort((a, b) -> Integer.compare(a.start, b.start));

        // Check for overlapping meetings
        for (int i = 1; i < intervals.size(); i++) {
            if (intervals.get(i).start < intervals.get(i - 1).end) {
                return false; // Overlapping meeting found
            }
        }

        return true; // No overlaps
    }
}
