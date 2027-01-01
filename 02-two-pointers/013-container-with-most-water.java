/*
 * Container With Most Water: pick two lines that, with the x-axis, hold the most water.
 * Example: height = [1,8,6,2,5,4,8,3,7] -> 49
 * n = height.length. Area of lines i and j = min(height[i], height[j]) * (j - i).
 */
// refer NEETCODE - all approaches
class Solution {
    /*
     * BRUTE - try every pair of lines (TLE)
     * Intuition: the shorter line decides how high the water can go, so measure every pair.
     * Approach:
     *   1. Use two nested loops to consider all pairs of lines.
     *   2. For each pair, calculate the area formed by the lines and the x-axis.
     *   3. Keep track of the maximum area found in `max`.
     * Dry run: height = [1,8,6,2]
     *   (0,1): min(1,8) * 1 = 1    max = 1
     *   (0,2): min(1,6) * 2 = 2    max = 2
     *   (0,3): min(1,2) * 3 = 3    max = 3
     *   (1,2): min(8,6) * 1 = 6    max = 6
     *   (1,3): min(8,2) * 2 = 4    max = 6
     *   (2,3): min(6,2) * 1 = 2    max = 6  -> 6
     * TC: O(n^2), about n*n/2 pairs
     * SC: O(1)
     */
    public int maxArea(int[] height) {
        int n = height.length;
        int max = 0;

        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                int area = Math.min(height[i], height[j]) * (j - i);
                max = Math.max(max, area);
            }
        }
        return max;
    }
}

class Solution {
    /*
     * OPTIMAL - two pointers from both ends
     * Intuition: start with the widest container. Every move makes it narrower, so it can only
     *   get bigger if the height goes up.
     * Approach (logic for shifting indices):
     *   1. For equal heights (height[i] == height[j]), either index can be shifted.
     *   2. For unequal heights, shift the index with the smaller height to maximize the chance
     *      of finding a larger area.
     *   3. This is because a taller height at the new index could increase the area, even with
     *      reduced width.
     *   4. Shifting the larger height reduces the width without improving the limiting height,
     *      so the area can't get bigger.
     * Dry run: height = [1,8,6,2,5,4,8,3,7]
     *   i=0 (1), j=8 (7): area 1*8 = 8,  max = 8   -> left is shorter, i++
     *   i=1 (8), j=8 (7): area 7*7 = 49, max = 49  -> right is shorter, j--
     *   i=1 (8), j=7 (3): area 3*6 = 18            -> j--
     *   i=1 (8), j=6 (8): area 8*5 = 40            -> equal, j--
     *   i=1 (8), j=5 (4): area 4*4 = 16            -> j--
     *   i=1 (8), j=4 (5): area 5*3 = 15            -> j--
     *   i=1 (8), j=3 (2): area 2*2 = 4             -> j--
     *   i=1 (8), j=2 (6): area 6*1 = 6             -> j--
     *   i=1, j=1: stop -> 49
     * TC: O(n), every step moves one pointer
     * SC: O(1)
     */
    public int maxArea(int[] height) {
        int n = height.length;
        int max = 0;
        int i = 0, j = n - 1;

        while (i < j) {
            int area = Math.min(height[i], height[j]) * (j - i);
            max = Math.max(max, area);

            // by shifting the idx with smaller height, there is greater possibility of getting maximum area container
            if (height[i] < height[j]) {
                i++;
            } else {
                j--;
            }
        }
        return max;
    }
}
