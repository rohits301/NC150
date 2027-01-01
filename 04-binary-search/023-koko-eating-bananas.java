/*
 * Koko Eating Bananas: there are piles of bananas and `h` hours. Koko eats at speed k bananas
 * per hour, from one pile per hour. If the pile has fewer than k, she finishes it and waits for
 * the next hour. Return the smallest k that finishes all piles within `h` hours (h >= n).
 * Example: piles = [3,6,7,11], h = 8 -> 4
 * n = number of piles, m = max pile (11 in the example)
 *
 * A pile takes ceil(pile / k) hours, written in the code as (pile + k - 1) / k:
 * - A leftover smaller than k still takes a full hour, so we must round up.
 * - Integer division rounds down. Adding k - 1 first makes it round up.
 * - e.g. k = 4, pile = 9:  (9 + 4 - 1) / 4 = 12 / 4 = 3
 *        k = 4, pile = 11: (11 + 4 - 1) / 4 = 14 / 4 = 3
 *        k = 4, pile = 8:  (8 + 4 - 1) / 4 = 11 / 4 = 2 (exact, so no extra hour)
 */
class Solution {
    /*
     * BRUTE - try every speed from 1 upwards
     * Intuition: the first speed that is fast enough is the smallest one.
     * Approach:
     *   1. Try speeds k = 1, 2, 3, ...
     *   2. Add up the hours for all piles at speed k.
     *   3. Return the first k that finishes within `h` hours.
     *   Note: this is too slow for the largest inputs (m up to 10^9, n up to 10^4).
     * Dry run: piles = [3,6,7,11], h = 8
     *   k   hours for [3,6,7,11]     total   within 8?
     *   1   3 + 6 + 7 + 11            27     no
     *   2   2 + 3 + 4 + 6             15     no
     *   3   1 + 2 + 3 + 4             10     no
     *   4   1 + 2 + 2 + 3              8     yes, return 4
     * TC: O(m * n). The answer is at most m (because h >= n), and each speed checks n piles.
     * SC: O(1)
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
    /*
     * OPTIMAL - binary search on the eating speed, not on the array
     * Intuition: if a speed is fast enough, every faster speed is too. If it is too slow, every
     *   slower speed is too. So the speeds can be binary searched.
     * Approach:
     *   1. The slowest speed is 1 banana per hour. The fastest worth trying is the largest pile:
     *      every pile then takes 1 hour, so going faster saves nothing.
     *      `lo` and `hi` start at these two limits.
     *   2. Try the middle speed `mid`. `time` is the total hours for all piles at that speed.
     *   3. time <= h: `mid` is fast enough. Save it in `ans`, then check if a slower speed also
     *      works (hi = mid - 1).
     *   4. time > h: `mid` is too slow. Only faster speeds can work (lo = mid + 1).
     *   5. When lo > hi, there is nothing left to try. `ans` is the slowest speed that worked.
     *   Note: eatBananas stops adding once time > h. Without this the int total could overflow
     *     (10^4 piles of 10^9 at speed 1). With it, `time` stays within int for the problem limits.
     * Dry run: piles = [3,6,7,11], h = 8   (max = 11)
     *   lo  hi  mid   hours for [3,6,7,11]    what next
     *    1  11   6    1 + 1 + 2 + 2 =  6      fast enough, ans = 6, hi = 5
     *    1   5   3    1 + 2 + 3 + 4 = 10      too slow, lo = 4
     *    4   5   4    1 + 2 + 2 + 3 =  8      fast enough, ans = 4, hi = 3
     *   Now lo (4) > hi (3), so stop and return ans = 4.
     * TC: O(n log m). Finding the max is O(n). The binary search over speeds 1 to m takes
     *   O(log m) steps, and each step checks up to n piles.
     * SC: O(1)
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
