class Solution {
    // BRUTE FORCE
    // T: O(m*n); m = max pile, n = number of piles
    // S: O(1)
    /*
     * Try speeds k = 1, 2, 3, ... and return the first one that finishes within h hours.
     */
    public int minEatingSpeed(int[] piles, int h) {
        // Start checking for the eating speed k from 1, the smallest possible speed.
        int k = 1;

        while (true) {
            // Use 'long' for totalHours to prevent potential overflow if piles are large.
            long totalHours = 0;

            // For the current speed k, calculate the hours needed to eat all piles.
            for (int pile : piles) {
                // Calculate hours for the current pile using ceiling division.
                // The formula (pile + k - 1) / k is a common integer arithmetic
                // trick to compute ceil(pile / k).
                totalHours += (long)(pile + k - 1) / k;
            }

            // Check if the calculated hours are within the allowed time.
            if (totalHours <= h) {
                // Since we are checking k in increasing order (1, 2, 3, ...),
                // the first k that satisfies the condition is the minimum possible speed.
                return k;
            }

            // If the current speed k is too slow, increment it and try again.
            k++;
        }
    }
}

class Solution {
    // refer STRIVER
    // T: O(n log m); m = max pile
    // S: O(1)
    /*
     * Example: piles = [3,6,7,11], h = 8  ->  4
     *
     * Approach (binary search on the eating speed, not on the array):
     * - The slowest speed is 1 banana per hour. The fastest worth trying is the
     *   largest pile (11): every pile then takes 1 hour, so going faster saves nothing.
     *   `lo` and `hi` start at these two limits.
     * - Try the middle speed `mid`. A pile takes ceil(pile / mid) hours, and
     *   `time` is the total for all piles.
     * - time <= h: `mid` is fast enough. Save it in `ans`, then check if a slower
     *   speed also works (hi = mid - 1).
     * - time > h: `mid` is too slow. Only faster speeds can work (lo = mid + 1).
     * - When lo > hi, there is nothing left to try. `ans` is the slowest speed that worked.
     *
     * Why ceil(pile / mid) is written as (pile + mid - 1) / mid:
     * - A leftover smaller than `mid` still takes a full hour, so we must round up.
     * - Integer division rounds down. Adding mid - 1 first makes it round up.
     * - e.g. k = 4, val = 9:  (9 + 4 - 1) / 4 = 12 / 4 = 3
     *        k = 4, val = 11: (11 + 4 - 1) / 4 = 14 / 4 = 3
     *        k = 4, val = 8:  (8 + 4 - 1) / 4 = 11 / 4 = 2 (exact, so no extra hour)
     *
     * Dry run (h = 8):
     *   lo  hi  mid   hours for [3,6,7,11]    what next
     *    1  11   6    1 + 1 + 2 + 2 =  6      fast enough, ans = 6, hi = 5
     *    1   5   3    1 + 2 + 3 + 4 = 10      too slow, lo = 4
     *    4   5   4    1 + 2 + 2 + 3 =  8      fast enough, ans = 4, hi = 3
     *   Now lo (4) > hi (3), so stop and return ans = 4.
     */
    public int minEatingSpeed(int[] piles, int h) {
        int max = -1;
        for (int pile : piles) {
            if (pile > max) {
                max = pile;
            }
        }

        int lo = 1; // min rate of eating
        int hi = max; // max rate
        int ans = 1;

        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            int time = eatBananas(piles, mid, h);

            if (time <= h) {
                ans = mid;
                hi = mid - 1;
            } else {
                lo = mid + 1;
            }
        }

        return ans;
    }

    private int eatBananas(int[] arr, int k, int h) {
        int time = 0;
        for (int val : arr) {
            time += (val + k - 1) / k;
            if (time > h) {
                // THIS IS TO PREVENT OVERFLOW FOR LARGE NUMBERS
                // TAKING `LONG` datatype, CAN SOLVE THIS, BUT NOT IN INTERVIEW
                // COZ. THESE ARE REAL WORLD CONSTRAINTS
                break;
            }
        }

        return time;
    }
}
