/*
 * Largest Rectangle in Histogram: heights[i] is the height of a bar of width 1. Return the area
 * of the largest rectangle that fits inside the bars.
 * Example: heights = [2,1,5,6,2,3] -> 10 (height 5 over indices 2 and 3)
 *   6 |          #
 *   5 |       #  #
 *   4 |       #  #
 *   3 |       #  #     #
 *   2 | #     #  #  #  #
 *   1 | #  #  #  #  #  #
 *     +------------------
 *       0  1  2  3  4  5   index
 * n = heights.length.
 * For bar i, the widest rectangle of height heights[i] reaches from just after the first smaller
 * bar on its left to just before the first smaller bar on its right.
 */
class Solution {
    /*
     * BRUTE - find both boundaries by scanning, TLE
     * Intuition: the best rectangle has the height of some bar, so try every bar as the height.
     * Approach:
     *   1. For every element, the rectangle can be formed by finding the left and right boundary.
     *   2. The left boundary is the index of the first element on the left of `i` that is
     *      smaller than heights[i].
     *   3. The right boundary is the index of the first element on the right of `i` that is
     *      smaller than heights[i].
     *   4. If there is no such element on the left, set `leftSmaller = -1`. Similarly, for the
     *      right, `rightSmaller = n`. This says we didn't find any smaller element inside the
     *      bounds of the array.
     *   5. So, `width = rightSmaller - leftSmaller - 1`.
     *   6. `Area = width * heights[i]`.
     * Dry run: heights = [2,1,5,6,2,3]
     *    i  height  leftSmaller  rightSmaller  width        area          best
     *    0    2        -1             1        1+1-1 = 1    1 * 2 = 2       2
     *    1    1        -1             6        6+1-1 = 6    6 * 1 = 6       6
     *    2    5         1             4        4-1-1 = 2    2 * 5 = 10     10
     *    3    6         2             4        4-2-1 = 1    1 * 6 = 6      10
     *    4    2         1             6        6-1-1 = 4    4 * 2 = 8      10
     *    5    3         4             6        6-4-1 = 1    1 * 3 = 3      10
     *   answer = 10
     * TC: O(n^2). Worst case: a sorted array or an array with all same heights, where at least
     *   one of the two scans goes all the way to the end of the array.
     * SC: O(1)
     */
    public int largestRectangleArea(int[] heights) {
        int n = heights.length;
        int area = 0;

        for (int i = 0; i < n; i++) {
            int leftSmaller = i;
            for (int j = i - 1; j >= 0; j--) {
                if (heights[j] < heights[leftSmaller]) {
                    leftSmaller = j;
                    break;
                }
            }
            leftSmaller = (leftSmaller == i) ? -1 : leftSmaller;

            int rightSmaller = i;
            for (int j = i + 1; j < n; j++) {
                if (heights[j] < heights[rightSmaller]) {
                    rightSmaller = j;
                    break;
                }
            }
            rightSmaller = (rightSmaller == i)? n : rightSmaller;

            int width = (rightSmaller - leftSmaller - 1);
            area = Math.max(area, width * heights[i]);
        }
        return area;
    }
}

// refer Subhesh Bhaiya approach - similar to Striver Old Video - 1
class Solution {
    /*
     * BETTER - precompute both boundaries with a stack, three passes
     * Intuition:
     *   1. For any bar, the rectangle is (the distance between its left and right boundary) *
     *      (its height).
     *   2. Left boundary = first bar on the left of `heights[i]` that is less than `heights[i]`.
     *   3. Right boundary = first bar on the right of `heights[i]` that is less than `heights[i]`.
     *   4. So, this becomes Next Smaller on Left (NSE Left) and Next Smaller on Right (NSE Right).
     *   5. NSE can be found with a variation of NGE (next greater element).
     * Approach:
     *   1. Idea of NSE - for every `heights[i]`, find the index of the nearest smaller value
     *      on its left.
     *   2. We keep a MONOTONIC INCREASING STACK, so that the top is the only entry we need to
     *      compare with. `st` stores indices.
     *   3. Traversing from the left, while `heights[st.peek()] >= heights[i]`, the top is not
     *      smaller than the current element, so `pop` it.
     *   4. Then, if the stack is empty, no smaller element exists on the left, so `ls[i] = -1`.
     *      Else `ls[i] = st.peek()`, the index of a value smaller than `heights[i]`.
     *   5. Push `i` every time, because `heights[i]` can be the NSE left of a later element.
     *   6. SIMILARLY, we calculate NSE on the right into `rs[i]`, traversing from the right.
     *      If the stack is empty, `rs[i] = n`.
     *   7. The rectangle lies between the two smaller bars, excluding both `ls[i]` and `rs[i]`.
     *      So, `width = rs[i] - ls[i] - 1`.
     *   8. Calculate the area and take the max.
     * Dry run: heights = [2,1,5,6,2,3]
     *   (stack holds indices, written bottom -> top as index:height)
     *
     *   NSE Left, left to right:
     *    i  height  popped          ls[i]    stack after
     *    0    2     -               -1       [0:2]
     *    1    1     0:2             -1       [1:1]
     *    2    5     -                1       [1:1, 2:5]
     *    3    6     -                2       [1:1, 2:5, 3:6]
     *    4    2     3:6, 2:5         1       [1:1, 4:2]
     *    5    3     -                4       [1:1, 4:2, 5:3]
     *
     *   NSE Right, right to left (stack cleared first):
     *    i  height  popped          rs[i]    stack after
     *    5    3     -                6       [5:3]
     *    4    2     5:3              6       [4:2]
     *    3    6     -                4       [4:2, 3:6]
     *    2    5     3:6              4       [4:2, 2:5]
     *    1    1     2:5, 4:2         6       [1:1]
     *    0    2     -                1       [1:1, 0:2]
     *
     *   Areas:
     *    i               0     1     2     3     4     5
     *    heights[i]      2     1     5     6     2     3
     *    ls[i]          -1    -1     1     2     1     4
     *    rs[i]           1     6     4     4     6     6
     *    width           1     6     2     1     4     1
     *    area            2     6    10     6     8     3    -> max = 10
     * TC: O(n). Three passes (ls, rs, areas), and in each stack pass every index is pushed once
     *   and popped at most once.
     * SC: O(n), the stack and two arrays of size n
     */
    public int largestRectangleArea(int[] heights) {
        int n = heights.length;
        int area = 0;
        // Next smaller on left -> ls[i]
        // Next smaller on right -> rs[i]
        // area = (rs[i] - ls[i] - 1) * heights[i]

        Stack<Integer> st = new Stack<>();
        // NSE Left
        int[] ls = new int[n];
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && heights[st.peek()] >= heights[i]) {
                st.pop();
            }

            if (st.isEmpty()) {
                ls[i] = -1;
            } else {
                ls[i] = st.peek();
            }
            st.push(i);
        }

        st.clear(); // remove old data to reuse stack
        // NSE Right
        int[] rs = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && heights[st.peek()] >= heights[i]) {
                st.pop();
            }

            if (st.isEmpty()) {
                rs[i] = n;
            } else {
                rs[i] = st.peek();
            }
            st.push(i);
        }

        for (int i = 0; i < n; i++) {
            int width = rs[i] - ls[i] - 1;
            area = Math.max(area, width * heights[i]);
        }
        return area;
    }
}

// refer STRIVER old videos - 1 and 2
class Solution {
    /*
     * OPTIMAL - one pass with a stack
     * Intuition: when a bar is popped from an increasing stack, both of its boundaries are
     *   known right then, so `ls[]` and `rs[]` don't have to be stored. This improves on the
     *   previous solution with fewer passes.
     * Approach:
     *   1. The stack still stores indices only. Their heights increase from bottom to top, so
     *      going from the top downwards we meet smaller and smaller heights.
     *   2. If there is no right smaller, it is `n`. If there is no left smaller, it is `-1`.
     *   3. We calculate `ls` and `rs` on the fly. Take the current index `i` as the right
     *      boundary and find the rectangles that end just before it.
     *   4. If the stack is empty, there is nothing to process, so just push `i`.
     *   5. While the stack is not empty, check if we reached the end of the array (`i == n`)
     *      with elements still unprocessed, OR `heights[i]` is smaller than or equal to the
     *      height at the top of the stack.
     *   6. If so, `i` is the right smaller of the top: the first element on its right that is
     *      smaller than or equal to it. So `rs = i`.
     *   7. Pop the top and keep its height: `h = heights[st.pop()]`.
     *   8. The left smaller is the element below the popped one, i.e. the new top: `ls = st.peek()`.
     *      If the stack is now empty, nothing on its left is smaller, so `ls = -1`.
     *   9. As before, `area = (rs - ls - 1) * h`.
     *   NOTE:
     *   a) The loop runs one extra iteration, `i = n`, to process all the elements still in the
     *      stack, which have no right smaller.
     *   b) Equal heights: the earlier bar is popped with too small a width, but the later equal
     *      bar stays and gets the full width. E.g. [2,2] gives area 2 first, then 4.
     * Dry run: heights = [2,1,5,6,2,3]
     *   (stack holds indices, written bottom -> top as index:height)
     *    i  heights[i]  stack before        pop   h   ls  rs  (rs-ls-1)*h   area  stack after
     *    0      2       []                   -                              0    [0:2]
     *    1      1       [0:2]               0:2   2   -1   1    1*2 = 2      2    [1:1]
     *    2      5       [1:1]                -                              2    [1:1, 2:5]
     *    3      6       [1:1, 2:5]           -                              2    [1:1, 2:5, 3:6]
     *    4      2       [1:1, 2:5, 3:6]     3:6   6    2   4    1*6 = 6      6
     *                                       2:5   5    1   4    2*5 = 10    10    [1:1, 4:2]
     *    5      3       [1:1, 4:2]           -                             10    [1:1, 4:2, 5:3]
     *    6     (end)    [1:1, 4:2, 5:3]     5:3   3    4   6    1*3 = 3     10
     *                                       4:2   2    1   6    4*2 = 8     10
     *                                       1:1   1   -1   6    6*1 = 6     10    [6]
     *   answer = 10
     * TC: O(n), every index is pushed once and popped at most once
     * SC: O(n), the stack
     */
    public int largestRectangleArea(int[] heights) {
        Stack<Integer> st = new Stack<>();
        int n = heights.length;
        int rs = 0, ls = 0; // rs = rightSmallerIndex and ls = leftSmallerIndex
        int area = 0;

        for (int i = 0; i <= n; i++) {
            while (!st.isEmpty() && (i == n || heights[st.peek()] >= heights[i])) {
                int h = heights[st.pop()];
                rs = i;
                
                if (st.isEmpty()) {
                    ls = -1;
                } else {
                    ls = st.peek();
                }
                
                area = Math.max(area, (rs - ls - 1) * h);
            }
            st.push(i);
        }
        return area;
    }
}
