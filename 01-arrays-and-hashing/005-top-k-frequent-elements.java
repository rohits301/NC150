/*
 * Top K Frequent Elements: return the k values that appear most often, in any order.
 * Example: nums = [1,1,1,2,2,3], k = 2 -> [1,2]
 * Every approach first builds the frequency map `map`: value -> number of times it appears.
 */
class Solution {
    /*
     * BRUTE - repeated maximum
     * Intuition: find the most frequent value, take it out, and repeat this k times.
     * Approach: each round scans `map` for the largest count (`maxVal`) and its value (`maxKey`).
     * Dry run: nums = [1,1,1,2,2,3], k = 2
     *   map = {1:3, 2:2, 3:1}
     *   round 1: largest count is 3 (value 1) -> ans[0] = 1, map = {2:2, 3:1}
     *   round 2: largest count is 2 (value 2) -> ans[1] = 2, map = {3:1}
     *   answer = [1,2]
     * TC: O(n + k * u); n = nums.length, u = number of distinct values.
     *     O(n) to build the map, then each of the k rounds scans up to u entries.
     * SC: O(u + k), u entries in the map and k values in the answer
     */
    public int[] topKFrequent(int[] nums, int k) {
        HashMap<Integer, Integer> map = new HashMap<>();
        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        int[] ans = new int[k];

        for (int i = 0; i < k; i++) {
            int maxVal = -1;
            int maxKey = -1;
            
            for(Map.Entry<Integer, Integer> entry: map.entrySet()){
                if(entry.getValue() > maxVal){
                    maxVal = entry.getValue();
                    maxKey = entry.getKey();
                }
            }
            ans[i] = maxKey;
            map.remove(maxKey);
        }
        return ans;
    }
}

class Solution {
    /*
     * BETTER - sort by count (not a priority for interview revision)
     * Intuition: once the values are sorted by count, the first k are the answer.
     * Approach: copy the map entries to `entryList`, sort by count (highest first), take k.
     * Dry run: nums = [1,1,1,2,2,3], k = 2
     *   map = {1:3, 2:2, 3:1}
     *   entryList sorted = [(1,3), (2,2), (3,1)]   as (value, count)
     *   take the first 2 values -> [1,2]
     * TC: O(n + u log u); n = nums.length, u = number of distinct values.
     *     O(n) to build the map, O(u log u) to sort its u entries.
     * SC: O(u + k), u entries in the map and list, k values in the answer
     */
    public int[] topKFrequent(int[] nums, int k) {
        int[] ans = new int[k];

        Map<Integer, Integer> map = new HashMap<>();
        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        // Convert map to list of entries
        List<Map.Entry<Integer, Integer>> entryList = new ArrayList<>(map.entrySet());

        // Sort entries based on frequency in descending order
        entryList.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        for (int i = 0; i < k; i++) {
            ans[i] = entryList.get(i).getKey();
        }

        return ans;
    }
}

class Solution {
    // refer Aditya Verma
    /*
     * BETTER - min heap of size k
     * Intuition: keep only the k most frequent values seen so far. When there is one too many,
     *   remove the least frequent one, which a min heap keeps on top.
     * Approach:
     *   1. `minHeap` holds values, ordered by their count, lowest on top.
     *   2. Add each distinct value. If the size goes above k, remove the top.
     *   3. The k values left are the answer.
     * Dry run: nums = [1,1,1,2,2,3], k = 2
     *   map = {1:3, 2:2, 3:1}
     *   (the heap is written as value(count), least frequent first, i.e. the next one to be removed)
     *   add 1 -> [1(3)]
     *   add 2 -> [2(2), 1(3)]
     *   add 3 -> [3(1), 2(2), 1(3)], size is 3 > k, remove 3(1) -> [2(2), 1(3)]
     *   take them out one by one -> res = [2,1]
     * TC: O(n + u log k); n = nums.length, u = number of distinct values.
     *     - building the map: O(n)
     *     - u values go into the heap, each add or remove costs O(log k): O(u log k)
     *     - taking out the k answers: O(k log k), which is within O(u log k) since k <= u
     * SC: O(u + k)
     *     - map: O(u)
     *     - heap: O(k)
     *     - answer array: O(k)
     *
     * offer() vs add(): on a queue with a size limit that is full, offer() returns false and add()
     *   throws IllegalStateException. PriorityQueue has no size limit, so here both behave the same.
     * poll() vs remove(): on an empty queue, poll() returns null and remove() throws
     *   NoSuchElementException.
     */
    public int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> map = new HashMap<>();

        // Step 1: Build the frequency map
        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        // Step 2: Min Heap to store top k frequent elements
        PriorityQueue<Integer> minHeap = new PriorityQueue<>((a, b) -> map.get(a) - map.get(b));

        // Step 3: Add elements to the heap
        for (int key : map.keySet()) {
            minHeap.offer(key);
            if (minHeap.size() > k) {
                minHeap.poll(); // Remove the element with the lowest frequency
            }
        }

        // Step 4: Extract top k elements from the heap
        int[] res = new int[k];
        for (int i = 0; i < k; i++) {
            res[i] = minHeap.poll();
        }

        return res;
    }
}

class Solution {
    // refer NEETCODE
    /*
     * OPTIMAL - bucket sort
     * Intuition: no value can appear more than n times, so we can use the count as an array index
     *   and get the values ordered by count without sorting.
     * Approach:
     *   1. `freq[i]` is the list of values that appear exactly i times (indices 0..n).
     *   2. Go from the highest index down and copy values into `res` until it has k of them.
     *      `idx` is the next free position in `res`.
     * Dry run: nums = [1,1,1,2,2,3], k = 2, n = 6
     *   map = {1:3, 2:2, 3:1}
     *   put each value in the bucket of its count:
     *     index:   0    1    2    3    4    5    6
     *     bucket:  []  [3]  [2]  [1]  []   []   []
     *   read from the right:
     *     i=6, 5, 4: empty, idx = 0
     *     i=3: value 1 -> res[0] = 1, idx = 1
     *     i=2: value 2 -> res[1] = 2, idx = 2 = k -> return [1,2]
     * TC: O(n); n = nums.length. Building the map, filling the buckets and reading the n + 1
     *     buckets are each at most O(n).
     * SC: O(n), for the map, the n + 1 buckets and the values in them
     */
    public int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> map = new HashMap<>();
        List<Integer>[] freq = new List[nums.length + 1];

        // Initialize the bucket array with empty lists
        for (int i = 0; i < freq.length; i++) {
            freq[i] = new ArrayList<>();
        }

        // Step 1: Build the frequency map
        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        // Step 2: Populate the frequency bucket
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            freq[entry.getValue()].add(entry.getKey());
        }

        // Step 3: Collect top k frequent elements
        int[] res = new int[k];
        int idx = 0;
        
        // Iterate from highest frequency to lowest
        for (int i = freq.length - 1; i > 0 && idx < k; i--) {
            for (int f : freq[i]) {
                res[idx++] = f;
                if (idx == k) {
                    return res; // Return early if we have found k elements
                }
            }
        }

        return res;
    }
}
