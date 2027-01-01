/*
 * Last Stone Weight: repeatedly smash the two heaviest stones. Equal stones are both destroyed,
 * otherwise a stone weighing their difference goes back. Return the last stone, or 0 if none.
 * Example: stones = [2,7,4,1,8,1] -> 1
 * n = stones.length, W = heaviest stone.
 */
class Solution {
    /*
     * BRUTE - sort the list before every smash
     * Intuition: after sorting, the two heaviest stones are the last two.
     * Approach:
     *   1. Copy array to list.
     *   2. Sort list everytime to get first and second elements.
     *   3. We sort in asc. order and get the last two elements.
     *   4. If diff != 0, add to list, else don't.
     *   5. In the end, if list has elements then return, else return 0.
     * Dry run: stones = [2,7,4,1,8,1]
     *   sorted list      first  second  diff   list after
     *   [1,1,2,4,7,8]    8      7       1      [1,1,2,4,1]
     *   [1,1,1,2,4]      4      2       2      [1,1,1,2]
     *   [1,1,1,2]        2      1       1      [1,1,1]
     *   [1,1,1]          1      1       0      [1]
     *   one stone left -> 1
     * TC: O(n^2). There are at most n - 1 smashes, each with one sort. The first sort is
     *     O(n log n). After that the list is sorted except for at most one value at the end,
     *     and TimSort (used by Collections.sort) handles that in O(n).
     * SC: O(n), the list, plus the temporary space of the sort
     */
    public int lastStoneWeight(int[] stones) {
        List<Integer> list = new ArrayList<>();
        for(int stone : stones ){
            list.add(stone);
        }

        while(list.size() > 1){
            Collections.sort(list);
            int first = list.remove(list.size() - 1);
            int second = list.remove(list.size() - 1);
            int diff = first - second;

            if(diff != 0){
                list.add(diff);
            }
        }

        return list.size() == 0? 0 : list.get(0);
    }
}

class Solution {
    /*
     * BETTER - max heap
     * Intuition: we only ever need the two heaviest stones, and a max heap gives them without
     *   sorting everything again.
     * Approach:
     *   1. Maintain a Max heap. This makes sure we have largest at peek.
     *   2. Poll the first and second elements to get largest and second largest.
     *   3. If diff != 0, add to heap.
     *   4. In the end, if heap has elements then return, else return 0.
     * Dry run: stones = [2,7,4,1,8,1]
     *   heap after adding all stones:
     *             8
     *           /   \
     *          7     4
     *         / \   /
     *        1   2 1
     *   heap (heaviest first)   first  second  diff   heap after
     *   {8,7,4,2,1,1}           8      7       1      {4,2,1,1,1}
     *   {4,2,1,1,1}             4      2       2      {2,1,1,1}
     *   {2,1,1,1}               2      1       1      {1,1,1}
     *   {1,1,1}                 1      1       0      {1}
     *   one stone left -> 1
     * TC: O(n log n). n offers to build the heap, then at most n - 1 smashes, each with two
     *     poll() and at most one offer(), O(log n) each.
     * SC: O(n), the heap
     */
    public int lastStoneWeight(int[] stones) {
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder()); // max heap in java
        for(int stone : stones ){
            maxHeap.offer(stone);
        }

        while(maxHeap.size() > 1){
            
            int first = maxHeap.poll();
            int second = maxHeap.poll();
            int diff = first - second;

            if(diff != 0){
                maxHeap.offer(diff);
            }
        }

        return maxHeap.size() == 0? 0 : maxHeap.poll();
    }
}

/*
 * OPTIMAL (for small weights) - BUCKET SORT WAY   (described only, not coded)
 * Intuition: weights are small integers (at most 1000 here), so count the stones of each weight
 *   and walk from the heaviest weight downwards. No sorting or heap is needed.
 * Approach:
 *   1. bucket[w] = number of stones of weight w. Set first = W and second = W.
 *   2. If bucket[first] is even, those stones destroy each other in pairs: first--.
 *   3. If it is odd, one stone of weight `first` is left over. Find the next heaviest stone j,
 *      searching down from min(first - 1, second). If there is none, the answer is `first`.
 *   4. Smash the two: bucket[first]--, bucket[j]--, bucket[first - j]++. Set second = j and
 *      first = max(first - j, j). Repeat from step 2 while first > 0, else return 0.
 * Dry run: stones = [2,7,4,1,8,1], W = 8
 *   weight:  1  2  3  4  5  6  7  8
 *   bucket:  2  1  0  1  0  0  1  1
 *   first=8 (1 stone, odd):  next is j=7 -> diff 1
 *            bucket:  3  1  0  1  0  0  0  0    first = max(1,7) = 7
 *   first=7, 6, 5: 0 stones, even -> first--
 *   first=4 (1 stone, odd):  next is j=2 -> diff 2
 *            bucket:  3  1  0  0  0  0  0  0    first = max(2,2) = 2
 *   first=2 (1 stone, odd):  next is j=1 -> diff 1
 *            bucket:  3  0  0  0  0  0  0  0    first = max(1,1) = 1
 *   first=1 (3 stones, odd): no weight below 1 has a stone -> answer 1
 * TC: O(n + W). O(n) to fill the buckets, then `first` and `second` only move down (O(W) steps)
 *     and there are at most n - 1 smashes.
 * SC: O(W), the buckets
 */
