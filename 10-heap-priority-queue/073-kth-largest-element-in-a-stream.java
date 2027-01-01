/*
 * Kth Largest Element in a Stream: add(val) puts a new number in the stream and returns the kth
 * largest number so far. Duplicates count separately.
 * Example: k = 3, nums = [4,5,8,2]; add 3, 5, 10, 9, 4 -> returns 4, 5, 5, 8, 8
 * n = nums.length, m = number of add() calls.
 * Acc. to question, `k <= nums.length + 1`, so no need to worry about having `< k` elements after
 * an add().
 */
// refer NEETCODE
class KthLargest {
    /*
     * BRUTE - keep a list and sort it on every add()
     * Intuition: in a list sorted from largest to smallest, the kth largest is at index k - 1.
     * Approach:
     *   1. We copy array elements to array list.
     *   2. In add, we sort array in desc. order and return the kth largest.
     * Dry run: k = 3, nums = [4,5,8,2]
     *   constructor: list = [4,5,8,2]   (not sorted yet)
     *   call     list after sorting        list[k - 1] = list[2]
     *   add(3)   [8,5,4,3,2]               4
     *   add(5)   [8,5,5,4,3,2]             5
     *   add(10)  [10,8,5,5,4,3,2]          5
     *   add(9)   [10,9,8,5,5,4,3,2]        8
     *   add(4)   [10,9,8,5,5,4,4,3,2]      8
     * TC: constructor O(n), it only copies. One add() sorts up to n + m values.
     *     Collections.sort uses TimSort. Its general bound is O((n+m) log(n+m)), but after the
     *     first sort the list is already sorted except for the new last value, and TimSort
     *     handles that in O(n+m).
     *     Total: O(n log n) for the first sort + O(m * (n+m)) for the rest.
     * SC: O(n + m), the list of all values. The first sort may also use O(n) temporary space.
     */
    List<Integer> arr;
    int k;

    public KthLargest(int k, int[] nums) {
        this.k = k;
        arr = new ArrayList<>();

        for (int i = 0; i < nums.length; i++) {
            arr.add(nums[i]);
        }
    }

    public int add(int val) {
        arr.add(val);
        Collections.sort(arr, Collections.reverseOrder());

        return arr.get(k - 1);
    }
}

// refer NEETCODE
class KthLargest {
    /*
     * OPTIMAL - min heap holding only the k largest numbers
     * Intuition: numbers smaller than the k largest can never become the kth largest, so they
     *   can be thrown away. The kth largest is the smallest of the k that we keep.
     * Approach:
     *   1. Use min heap of size k.
     *   2. In case of k-largest, we always go with min heap. Because, in a min heap of size k, the
     *      kth largest will be at peek of the heap.
     *   3. So, add everything to heap and maintain size = k.
     *   4. If size > k, poll() from heap.
     * Dry run: k = 3, nums = [4,5,8,2]   (heap contents listed smallest first)
     *   constructor
     *     offer 4 -> {4}
     *     offer 5 -> {4,5}
     *     offer 8 -> {4,5,8}
     *     offer 2 -> {2,4,5,8}, size 4 > 3 -> poll 2  -> {4,5,8}
     *   calls
     *     add(3)  -> {3,4,5,8},  poll 3 -> {4,5,8}   -> peek 4
     *     add(5)  -> {4,5,5,8},  poll 4 -> {5,5,8}   -> peek 5
     *     add(10) -> {5,5,8,10}, poll 5 -> {5,8,10}  -> peek 5
     *     add(9)  -> {5,8,9,10}, poll 5 -> {8,9,10}  -> peek 8
     *     add(4)  -> {4,8,9,10}, poll 4 -> {8,9,10}  -> peek 8
     * TC: O((n + m) * log k). Building from n numbers is O(n log k), and each of the m add()
     *     calls is one offer() and at most one poll(), O(log k) each. peek() is O(1).
     * SC: O(k), the heap holds at most k + 1 numbers
     */
    PriorityQueue<Integer> minHeap;
    int k;

    public KthLargest(int k, int[] nums) {
        this.k = k;
        minHeap = new PriorityQueue<>();

        for (int i = 0; i < nums.length; i++) {
            minHeap.offer(nums[i]);
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }
    }

    public int add(int val) {
        minHeap.offer(val);
        if (minHeap.size() > k) {
            minHeap.poll();
        }
        return minHeap.peek();
    }
}

/**
 * Your KthLargest object will be instantiated and called as such:
 * KthLargest obj = new KthLargest(k, nums);
 * int param_1 = obj.add(val);
 */
