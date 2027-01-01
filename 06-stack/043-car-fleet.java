/*
 * Car Fleet: cars drive on one lane towards `target`. A car can't pass the car ahead; when it
 * catches up (also exactly at the target), they move on together at the slower speed, as one
 * fleet. Return the number of fleets that arrive. All start positions are different.
 * Example: target = 12, position = [10,8,0,5,3], speed = [2,4,1,1,3] -> 3
 * n = position.length.
 */
// refer NEETCODE - good explanation, stack not reqd.
class Solution {
    /*
     * OPTIMAL - sort by start position, compare arrival times (the only approach here)
     * Intuition:
     *   1. Imagine the problem in 2D - position and time.
     *   2. Equation: `y = mx + c`, where y = position at time x, m = speed, c = initial position
     *      at time 0. A car reaches the target when y = target, at time (target - c) / m.
     *   3. Plot the lines to see which of them intersect.
     *   4. Two lines that meet at or before the target are one fleet from that point on.
     *   5. If a car is closer to the target and there is a car behind it, then for them to be in
     *      one fleet, the car behind must move faster. When they meet, they move on as a single
     *      fleet at the speed of the car in front.
     * Approach:
     *   1. We need the cars in descending order of `position`, and we keep `position` and
     *      `speed` together in a pair because they are linked.
     *   2. Process the car nearest to the target first: nothing behind it can slow it down, so
     *      its arrival time is known. For cars far from the target, we don't yet know if they
     *      will be slowed down.
     *   3. `prevTime` = arrival time of the fleet just ahead. `currTime` = time this car would
     *      take alone.
     *   4. If currTime <= prevTime, it catches that fleet and joins it. Else it starts a new
     *      fleet. As per the question we only need the count of fleets, so no stack is needed.
     * Dry run: target = 12, position = [10,8,0,5,3], speed = [2,4,1,1,3]
     *   position   0        3     5        8     10    12 (target)
     *   speed      1        3     1        4     2
     *   sorted by position, descending: [10,2] [8,4] [5,1] [3,3] [0,1]
     *   [pos,speed]  currTime            prevTime before   currTime > prevTime?     fleets
     *   [10,2]       (12-10)/2 = 1.0     0.0               yes, new fleet           1
     *   [8,4]        (12-8)/4  = 1.0     1.0               no, meets it at target   1
     *   [5,1]        (12-5)/1  = 7.0     1.0               yes, new fleet           2
     *   [3,3]        (12-3)/3  = 3.0     7.0               no, joins [5,1]          2
     *   [0,1]        (12-0)/1  = 12.0    7.0               yes, new fleet           3
     *   answer = 3
     * Edge case: target = 10, position = [6,8], speed = [3,2] -> 2
     *   [8,2] takes 1.0, [6,3] takes 4/3 = 1.33, which is longer, so there are 2 fleets.
     *   The two lines do cross (at time 2, position 12), but that is past the target.
     *   With integer division both times would be 1 and we would wrongly count 1 fleet.
     * TC: O(n log n) for sorting, then one O(n) pass
     * SC: O(n), `pairs` stores n pairs. Sorting objects (here int[]) uses TimSort, which can
     *   take up to O(n) more.
     */
    public int carFleet(int target, int[] position, int[] speed) {
        int n = position.length;
        int[][] pairs = new int[n][2];
        for (int i = 0; i < n; i++) {
            pairs[i][0] = position[i];
            pairs[i][1] = speed[i];
        }

        Arrays.sort(pairs, (a, b) -> Integer.compare(b[0], a[0]));

        double prevTime = 0.0; /* NOTE: Use DOUBLE, integer division gives wrong answer. */
        int fleets = 0;

        for (int[] p : pairs) {
            double currTime = (double)(target - p[0]) / p[1];
            if (currTime > prevTime) {
                fleets++;
                prevTime = currTime;
            }
        }
        return fleets;
    }
}
