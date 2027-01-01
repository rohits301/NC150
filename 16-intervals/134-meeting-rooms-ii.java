/*
 * Meeting Rooms II: return the minimum number of rooms needed to hold all the meetings.
 *   A meeting may start in a room exactly when the previous one there ends.
 * Example: intervals = [(0,30),(5,10),(15,20)] -> 2
 * n = intervals.size(); each interval has a `start` and an `end`.
 * The answer is the largest number of meetings going on at the same time.
 * submit on NEETCODE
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
     * OPTIMAL - two pointers on sorted start times and sorted end times
     * refer NEETCODE
     * Intuition: we don't need to know which meeting ends, only when. So walk through all the
     *   start and end times in order, and keep count of the meetings that are on.
     * Approach:
     *   1. Sort the start times and the end times in separate arrays.
     *   2. If the next start is before the next end, a meeting begins while the earlier ones
     *      have not ended, so we need one more room: count++.
     *   3. Else a meeting ends first: count--. If start[s] == end[e], we first end the
     *      previous meeting (end[e] first) and then begin the next one.
     *   4. `res` = the highest `count` seen.
     * Dry run: intervals = [(0,30),(5,10),(10,20)]
     *   start = [0,5,10]    end = [10,20,30]
     *   s=0, e=0: 0 < 10        -> s=1, count=1, res=1
     *   s=1, e=0: 5 < 10        -> s=2, count=2, res=2
     *   s=2, e=0: 10 < 10 false -> e=1, count=1, res=2   (a room is freed first)
     *   s=2, e=1: 10 < 20       -> s=3, count=2, res=2
     *   s=3 = n: stop -> answer = 2
     * TC: O(n log n), sorting two arrays, then at most 2n steps of the loop
     * SC: O(n), the `start` and `end` arrays (the sort's own space is no more than this)
     */
    public int minMeetingRooms(List<Interval> intervals) {
        int n = intervals.size();
        int[] start = new int[n];
        int[] end = new int[n];

        for(int i=0; i<n; i++){
            start[i] = intervals.get(i).start;
            end[i] = intervals.get(i).end;
        }

        Arrays.sort(start);
        Arrays.sort(end);

        int s = 0, e = 0; // start and end indices for iteration
        int res = 0, count = 0; // result and count
        while(s < n){
            if(start[s] < end[e]){
                s++;
                count++;
            } else {
                // when the start[s] is >= end[e]
                // this includes both arrays having the same value:
                // then we first end the existing meeting and then start next
                e++;
                count--;
            }
            res = Math.max(res, count); // max no. of rooms required
        }
        return res;
    }
}

class Solution {
    /*
     * OPTIMAL - min-heap of end times (INTUITIVE, PREFERRED)
     * refer ChatGPT for understanding
     * Intuition: take the meetings in order of start time. A new meeting can reuse a room if
     *   the room that frees up first is already free.
     * Approach:
     *   1. Sort the intervals on start time, so meetings are processed in chronological order.
     *   2. `minHeap` holds one end time per room, so its top is the earliest ending meeting.
     *   3. For each meeting, if that earliest end is <= the new start, remove it (reuse the
     *      room). Then add the new end time.
     *   4. At most one end is removed per meeting and one is always added, so the heap never
     *      shrinks. Its final size is the number of rooms.
     * Dry run: intervals = [(0,30),(5,10),(10,20)]   (already sorted on start)
     *   heap contents are listed smallest first
     *   (0,30):  heap empty               -> offer 30            heap {30}      1 room
     *   (5,10):  top 30 <= 5 false        -> offer 10            heap {10,30}   2 rooms
     *   (10,20): top 10 <= 10, poll 10    -> offer 20            heap {20,30}   2 rooms
     *   answer = heap size = 2
     * TC: O(n log n). Sorting is O(n log n), and each of the n meetings does at most one
     *     poll and one offer, O(log n) each (peek is O(1)).
     * SC: O(n), the heap holds at most n end times, and the sort can use O(n)
     */
    public int minMeetingRooms(List<Interval> intervals) {
        // If there are no meetings, no rooms are required
        if (intervals.isEmpty()) return 0;
        
        // Step 1: Sort intervals based on start times
        // Sorting ensures that we process meetings in chronological order
        intervals.sort((a, b) -> a.start - b.start);

        // Step 2: Min-heap to store meeting end times
        // - The heap helps track the earliest ending meeting
        // - If a new meeting can reuse an existing room, we remove the earliest ending meeting
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();

        for (Interval interval : intervals) {
            int start = interval.start;
            int end = interval.end;

            // If a room is free (i.e., the earliest ending meeting has ended before or when the new meeting starts), reuse it
            if (!minHeap.isEmpty() && minHeap.peek() <= start) {
                minHeap.poll(); // Remove the earliest meeting that has ended
            }

            // Allocate a new room (or reuse an existing one) by adding the meeting's end time to the heap
            minHeap.offer(end);
        }

        // The number of elements in the heap represents the number of meeting rooms required
        return minHeap.size();
    }
}
