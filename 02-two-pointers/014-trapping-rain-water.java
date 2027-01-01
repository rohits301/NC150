/*
 * Trapping Rain Water: height[i] is the height of a bar of width 1. How much water stays
 * between the bars after rain?
 * Example: height = [2,0,4,1,3] -> 4
 * n = height.length; `ans` = total water.
 * Water above bar i = min(highest bar on its left, highest bar on its right) - height[i],
 * where both sides include bar i itself.
 */
// refer STRIVER video and NEETCODE code
class Solution {
    /*
     * BRUTE - scan both sides for every bar
     * Intuition: water can only be trapped if there are taller bars on both sides.
     * Approach:
     *   1. For each index, find the maximum height to the left and right.
     *   2. The water trapped at that index is decided by the shorter of the two maximums.
     * Dry run: height = [2,0,4,1,3]
     *   i=0: leftMax 2, rightMax 4, water = 2 - 2 = 0
     *   i=1: leftMax 2, rightMax 4, water = 2 - 0 = 2
     *   i=2: leftMax 4, rightMax 4, water = 4 - 4 = 0
     *   i=3: leftMax 4, rightMax 3, water = 3 - 1 = 2
     *   i=4: leftMax 4, rightMax 3, water = 3 - 3 = 0
     *   ans = 4
     * TC: O(n^2), for each index we scan the whole array to find the two maximums
     * SC: O(1)
     */
    public int trap(int[] height) {
        int n = height.length; 
        int ans = 0; 

        for (int i = 0; i < n; i++) {
            int leftMax = height[i]; // Maximum height on the left of index 'i' (including itself)
            int rightMax = height[i]; // Maximum height on the right of index 'i' (including itself)

            // Find the maximum height to the left of index 'i'
            for (int j = 0; j < i; j++) {
                leftMax = Math.max(leftMax, height[j]);
            }

            // Find the maximum height to the right of index 'i'
            for (int j = i + 1; j < n; j++) {
                rightMax = Math.max(rightMax, height[j]);
            }

            /**
             * The amount of water stored at index 'i' is determined by:
             *  - The minimum of the highest bars to the left and right.
             *  - Subtracting the height of the current bar.
             */
            ans += Math.min(leftMax, rightMax) - height[i];
        }

        return ans; 
    }
}

class Solution {
    /*
     * BETTER - precompute the left and right maximums
     * Intuition: the brute force finds the same maximums again and again, so store them once.
     * Approach:
     *   1. Create two arrays leftMax (prefix array) and rightMax (suffix array).
     *   2. leftMax[i] is the maximum height from index 0 to i.
     *   3. rightMax[i] is the maximum height from index i to n - 1.
     *   4. The water trapped at index i is min(leftMax[i], rightMax[i]) - height[i].
     * Dry run: height = [2,0,4,1,3]
     *   leftMax  (left to right) = [2,2,4,4,4]
     *   rightMax (right to left) = [4,4,4,3,3]
     *   water per index          = [0,2,0,2,0] -> ans = 4
     * TC: O(n), three passes: leftMax, rightMax, and adding up the water
     * SC: O(n), two arrays of size n
     */
    public int trap(int[] height) {
        int n = height.length; 
        int ans = 0; 
        int[] leftMax = new int[n];  
        int[] rightMax = new int[n]; 

        leftMax[0] = height[0];
        for (int i = 1; i < n; i++) {
            leftMax[i] = Math.max(leftMax[i - 1], height[i]);
        }

        rightMax[n - 1] = height[n - 1];
        for (int i = n - 2; i >= 0; i--) {
            rightMax[i] = Math.max(rightMax[i + 1], height[i]);
        }

        for (int i = 0; i < n; i++) {
            ans += Math.min(leftMax[i], rightMax[i]) - height[i];
        }

        return ans; 
    }
}

class Solution {
    /*
     * OPTIMAL - two pointers
     * Intuition: to know the water on a bar we only need the shorter of its two maximums,
     *   not both.
     * Approach:
     *   1. For storing water, I need a left boundary and a right boundary.
     *   2. If `height[left] <= height[right]`, I have a right boundary in place.
     *   3. So, check whether it is possible to trap water on the left.
     *   4. This depends on whether `leftMax` is larger than the current height.
     *   5. If `height[left] >= leftMax`, water can't be trapped, so update `leftMax`.
     *      Else the bar is lower than `leftMax`, and both boundaries exist.
     *   6. The condition `height[left] <= height[right]` is the key. It means there is a wall on
     *      the right at least as tall as `leftMax`, so `leftMax` is the shorter side and the
     *      water here is leftMax - height[left].
     *      (Why: the taller of the two current bars is always at least as tall as every bar
     *      already passed, on either side.)
     *   7. The same logic applies, mirrored, when we process the right pointer.
     *   8. So we never need to calculate min(leftMax, rightMax): we move the shorter side.
     * Dry run: height = [2,0,4,1,3]
     *   start: left=0, right=4, leftMax=0, rightMax=0, ans=0
     *   left=0 (2) <= right=4 (3): 2 >= leftMax 0  -> leftMax = 2,  left=1
     *   left=1 (0) <= right=4 (3): 0 <  leftMax 2  -> ans = 0 + 2,  left=2
     *   left=2 (4) >  right=4 (3): 3 >= rightMax 0 -> rightMax = 3, right=3
     *   left=2 (4) >  right=3 (1): 1 <  rightMax 3 -> ans = 2 + 2,  right=2
     *   left=2 (4) <= right=2 (4): 4 >= leftMax 2  -> leftMax = 4,  left=3
     *   left > right: stop -> ans = 4
     * TC: O(n), every step moves one pointer
     * SC: O(1)
     */
    public int trap(int[] height) {
        int n = height.length; 

        int left = 0, right = n - 1;
        int leftMax = 0, rightMax = 0; 
        int ans = 0; 

        while (left <= right) { 

            if (height[left] <= height[right]) { 
                if (height[left] >= leftMax) { 
                    // If the current left building's height is greater than or equal to the maximum height seen so far from the left.
                    leftMax = Math.max(leftMax, height[left]); // Update the maximum height seen from the left.
                } else {
                    // If the current left building is shorter than the leftMax, water can be trapped.
                    // The amount of water trapped is the difference between the leftMax (the limiting boundary) and the current building's height.
                    ans += leftMax - height[left];
                }
                left++;
            } else { 
                if (height[right] >= rightMax) { 
                    // If the current right building's height is greater than or equal to the maximum height seen so far from the right.
                    rightMax = Math.max(rightMax, height[right]); // Update the maximum height seen from the right.
                } else {
                    // If the current right building is shorter than the rightMax, water can be trapped.
                    // The amount of water trapped is the difference between the rightMax (the limiting boundary) and the current building's height.
                    ans += rightMax - height[right];
                }
                right--; 
            }
        }

        return ans; 
    }
}
