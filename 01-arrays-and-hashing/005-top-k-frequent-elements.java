/*
 * Top K Frequent Elements: return the k values that appear most often, in any order.
 * Example: nums = [1,1,1,2,2,3], k = 2 -> [1,2]
 * n = nums.length, u = number of distinct values (u <= n)
 * Every approach first builds `map`: value -> how often it appears, here {1:3, 2:2, 3:1}.
 */
class Solution {
    /*
     * BRUTE - repeated maximum
     * Intuition: pick the most frequent value, remove it, and repeat k times.
     * Approach: each round scans `map` for the largest count (`maxVal`) and its value (`maxKey`).
     * Dry run:
     *   round 1: max is value 1 (3 times) -> take it, remove it
     *   round 2: max is value 2 (2 times) -> take it -> [1,2]
     * TC: O(n + k * u)
     * SC: O(u + k)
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
     * Intuition: once sorted by count, the first k entries are the answer.
     * Approach: copy the map entries to `entryList`, sort by count descending, take k.
     * Dry run: entryList sorted = [(1,3), (2,2), (3,1)] -> first 2 values -> [1,2]
     * TC: O(n + u log u)
     * SC: O(u + k)
     */
    public int[] topKFrequent(int[] nums, int k) {
        int[] ans = new int[k];

        Map<Integer, Integer> map = new HashMap<>();
        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        List<Map.Entry<Integer, Integer>> entryList = new ArrayList<>(map.entrySet());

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
     * Intuition: keep only the k best so far; the weakest of them is the one to drop.
     * Approach:
     *   1. `minHeap` holds values, ordered so the lowest count is on top.
     *   2. Add each distinct value; if the size goes above k, remove the top.
     *   3. The k values left are the answer.
     * Dry run (heap listed lowest count first):
     *   add 1 -> [1]
     *   add 2 -> [2,1]
     *   add 3 -> [3,2,1], size > 2, remove 3 -> [2,1]
     *   result = [2,1]
     * TC: O(n + u log k)
     * SC: O(u + k)
     */
    public int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> map = new HashMap<>();

        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        PriorityQueue<Integer> minHeap = new PriorityQueue<>((a, b) -> map.get(a) - map.get(b));

        for (int key : map.keySet()) {
            minHeap.offer(key);
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }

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
     * Intuition: a count can never exceed n, so the count itself can be an array index.
     * Approach:
     *   1. `freq[i]` lists the values that appear exactly i times (size n + 1).
     *   2. Read the buckets from the highest count down until k values are collected in `res`.
     *      `idx` is the next free position in `res`.
     * Dry run: freq[1] = [3], freq[2] = [2], freq[3] = [1], others empty
     *   i = 6, 5, 4: empty
     *   i = 3: take 1
     *   i = 2: take 2, idx = k -> return [1,2]
     * TC: O(n)
     * SC: O(n)
     */
    public int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> map = new HashMap<>();
        List<Integer>[] freq = new List[nums.length + 1];

        for (int i = 0; i < freq.length; i++) {
            freq[i] = new ArrayList<>();
        }

        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            freq[entry.getValue()].add(entry.getKey());
        }

        int[] res = new int[k];
        int idx = 0;
        
        for (int i = freq.length - 1; i > 0 && idx < k; i--) {
            for (int f : freq[i]) {
                res[idx++] = f;
                if (idx == k) {
                    return res;
                }
            }
        }

        return res;
    }
}
