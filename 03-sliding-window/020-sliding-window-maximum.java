/*
 * Sliding Window Maximum: a window of size k moves over nums from left to right, one step at a
 * time. Return the maximum of every window.
 * Example: nums = [1,3,-1,-3,5,3,6,7], k = 3  ->  [3,3,5,5,6,7]
 * n = nums.length. There are n - k + 1 windows; `ans` holds one maximum for each.
 */
class Solution {
    // refer STRIVER
    /*
     * BRUTE - scan every window
     * Intuition: for every window of length k we need the maximum, so just look at all k elements.
     * Approach:
     *   1. Outer loop over the start `i` of the window. There are `n-k+1` windows.
     *   2. Inner loop to find the max of the `k` elements.
     *   3. Store it in ans[i].
     * Dry run: nums = [1,3,-1,-3,5,3,6,7], k = 3
     *   i=0: [1,3,-1]  -> 3
     *   i=1: [3,-1,-3] -> 3
     *   i=2: [-1,-3,5] -> 5
     *   i=3: [-3,5,3]  -> 5
     *   i=4: [5,3,6]   -> 6
     *   i=5: [3,6,7]   -> 7
     *   ans = [3,3,5,5,6,7]
     * TC: O((n - k + 1) * k), which is O(n * k) in the worst case
     * SC: O(1) besides the answer array of size n - k + 1
     */
    public int[] maxSlidingWindow(int[] nums, int k) {
        int n = nums.length;
        int[] ans = new int[n - k + 1];
        for (int i = 0; i < (n - k + 1); i++) {
            ans[i] = nums[i];
            for (int j = i; j < i + k; j++) {
                ans[i] = Math.max(ans[i], nums[j]);
            }
        }

        return ans;
    }
}

class Solution {
    // refer GEMINI
    /*
     * BETTER - max-heap with lazy removal (sub-optimal)
     * Intuition: a heap gives the maximum quickly, but it has no cheap way to remove the element
     *   that falls off the back of the window (nums[i-k]).
     *   - A standard heap (PriorityQueue) does not support efficient removal of an arbitrary
     *     element. Finding and removing it is O(heap size), which is O(k) even if the heap holds
     *     only the window, so the total would become O(n*k).
     *   - "Lazy removal": instead of paying that cost, leave the old element in the heap. An
     *     out-of-window ("stale") element only matters if it reaches the top. We remove it then,
     *     with the efficient `poll()`.
     * Variables:
     *   heap: max-heap of [value, index] pairs. The index tells whether the top element is stale.
     * Approach:
     *   1. Initialize the heap with the first `k` elements.
     *   2. The top of the heap is the maximum of the first window. Add it to the results.
     *   3. Slide the window from `i = k` to the end. For each new element:
     *      a. Add `[nums[i], i]` to the heap.
     *      b. While the top element is outside the window (`index <= i - k`), it is stale: poll it.
     *      c. The top element is now the maximum of the current window. Add it to the results.
     * Dry run 1: nums = [1,3,-1,-3,5,3,6,7], k = 3   (heap written as value@index, largest first)
     *   first window  heap = {3@1, 1@0, -1@2}                              -> 3
     *   i=3: add -3@3  heap = {3@1, 1@0, -1@2, -3@3},          top index 1 > 0  -> 3
     *   i=4: add  5@4  heap = {5@4, 3@1, 1@0, -1@2, -3@3},     top index 4 > 1  -> 5
     *   i=5: add  3@5  heap = {5@4, 3@5, 3@1, ...},            top index 4 > 2  -> 5
     *   i=6: add  6@6  heap = {6@6, 5@4, 3@5, ...},            top index 6 > 3  -> 6
     *   i=7: add  7@7  heap = {7@7, 6@6, 5@4, ...},            top index 7 > 4  -> 7
     *   ans = [3,3,5,5,6,7]. Nothing was polled here, so the heap grew to all 8 elements.
     *   (Two equal values such as 3@1 and 3@5 may come out in either order.)
     *
     * Dry run 2 (a stale top): nums = [5,3,4,1,2], k = 3
     *   first window  heap = {5@0, 4@2, 3@1}                                    -> 5
     *   i=3: add 1@3   heap = {5@0, 4@2, 3@1, 1@3}, 5@0 is stale (0 <= 0), poll -> 4
     *   i=4: add 2@4   heap = {4@2, 3@1, 2@4, 1@3}, top index 2 > 1             -> 4
     *                  (3@1 is stale too, but it is not on top, so it stays)
     *   ans = [5,4,4]
     * TC: O(n log n) in the worst case. Each of the n elements is offered once and polled at most
     *     once, and the heap can grow to n elements (for example when nums is increasing, where
     *     stale elements never reach the top).
     * SC: O(n) for the heap in that worst case (the answer array is not counted)
     */
    public int[] maxSlidingWindow(int[] nums, int k) {
        int n = nums.length;
        int[] ans = new int[n - k + 1];
        
        // Max-heap storing pairs of [value, index]
        // We sort in descending order of value.
        PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> b[0] - a[0]);

        // Initialize the first window
        for (int i = 0; i < k; i++) {
            heap.offer(new int[]{nums[i], i});
        }

        // The max of the first window is at the top
        ans[0] = heap.peek()[0];

        // Slide the window for the rest of the array
        for (int i = k; i < n; i++) {
            // Add the new element to the heap
            heap.offer(new int[]{nums[i], i});
            
            // "Lazy Removal": Remove stale elements if they surface on the top of the heap.
            // A stale element is one whose index is outside the current window [i - k + 1, i].
            while (heap.peek()[1] <= i - k) {
                heap.poll();
            }

            // The top of the heap is now the max for the current window
            ans[i - k + 1] = heap.peek()[0];
        }
        
        return ans;
    }
}

class Solution {
    // refer STRIVER - old video
    /*
     * OPTIMAL - monotonic deque
     * Intuition: keep only the elements that can still be a maximum. When nums[i] arrives, any
     *   smaller element before it can never be the maximum of a later window, because that window
     *   also includes nums[i]. So discard it.
     * Variables:
     *   q: Deque (double ended queue) of indices. Their values never increase from front to back
     *      (equal values are both kept), so q.peekFirst() is the index of the window's maximum.
     * Approach: iterate through the array with index `i`:
     *   1. Clean the front: remove the index that has left the window. An index `j` is outside the
     *      window [i-k+1, i] if `j <= i-k`.
     *   2. Keep the order: remove from the back all indices whose values are smaller than nums[i].
     *   3. Add `i` to the back.
     *   4. Once the window is full (`i >= k-1`), its maximum is nums[q.peekFirst()].
     * Dry run: nums = [1,3,-1,-3,5,3,6,7], k = 3   (q shown as indices, then their values)
     *   i  nums[i]  front removed  back removed  q        values       ans gets
     *   0     1           -             -        [0]      [1]             -
     *   1     3           -             0        [1]      [3]             -
     *   2    -1           -             -        [1,2]    [3,-1]          3
     *   3    -3           -             -        [1,2,3]  [3,-1,-3]       3
     *   4     5           1          3, 2        [4]      [5]             5
     *   5     3           -             -        [4,5]    [5,3]           5
     *   6     6           -          5, 4        [6]      [6]             6
     *   7     7           -             6        [7]      [7]             7
     *   ans = [3,3,5,5,6,7]
     * TC: O(n). Each index is offered once and polled at most once (at most 2n deque operations),
     *     so the work is amortized O(1) per element.
     * SC: O(k), the deque never holds more than k indices (the answer array is not counted)
     */
    public int[] maxSlidingWindow(int[] nums, int k) {
        if(nums == null || nums.length == 0 || nums.length < k){
            return new int[0];
        }
        int n = nums.length;
        int[] ans = new int[n - k + 1];

        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!q.isEmpty() && q.peekFirst() == (i - k)) {
                q.pollFirst(); // default poll is pollFirst()
            }

            while (!q.isEmpty() && nums[q.peekLast()] < nums[i]) {
                q.pollLast();
            }

            q.offerLast(i); // default offer is offerLast()

            if (i >= k - 1) {
                // k elements are discovered
                // add to array
                ans[i - k + 1] = nums[q.peekFirst()];
            }
        }
        return ans;
    }
}
