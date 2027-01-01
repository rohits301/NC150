/*
 * Task Scheduler: each task takes 1 unit of time. Two runs of the same letter need at least n
 * other units between them (other tasks or idle). Return the least total time.
 * Example: tasks = [A,A,A,B,B,C], n = 3 -> 9  (A B C idle A B idle idle A)
 * m = tasks.length, n = cooldown. Task letters are 'A' to 'Z', so at most 26 different ones.
 */
class Solution {
    // refer codestorywithMIK + ChatGPT o3
    // can be done with Greedy as well.
    /*
     * BETTER - simulate the CPU with a max heap
     * Intuition: If we pick the maximum frequency task first everytime, then overall time will
     *   reduce as CPU will remain less idle. So, we need to greedily choose the highest frequency
     *   task in every iteration.
     * Variables: freq[] = how many times each letter appears; maxHeap = remaining counts of the
     *   tasks; temp = counts used in this cycle, waiting for the next one; cycle = units left in
     *   this cycle.
     * Approach:
     *   1. In every cycle of cpu, we are processing for `n+1` time units.
     *   2. Because, after processing a task for 1 unit, we have to wait for `n` to process it
     *      again. Hence, we process another task if available in that time.
     *   3. Add all non-zero frequencies to the heap initially.
     *   4. Loop over the heap and process the non-zero freq. elements.
     *   5. Process the elements in a cycle of length n+1, until the cycle is complete or the heap
     *      is empty. Poll element, reduce its frequency and add the non-zero frequency elements
     *      to a list.
     *   6. After the cycle, add the elements from the list to the heap for processing in next
     *      cycle.
     *   7. If there are no tasks left, then heap is empty, so break.
     *   8. Otherwise, add the remaining cycle to the total time because it indicates the idle
     *      time.
     * Dry run: tasks = [A,A,A,B,B,C], n = 3, so each cycle is 4 units
     *   freq: A=3, B=2, C=1  -> maxHeap {3,2,1}
     *   cycle 1: poll 3 (A), 2 (B), 1 (C) -> time=3, temp=[2,1], cycle left=1
     *            heap {2,1} not empty -> 1 idle -> time=4        A B C idle
     *   cycle 2: poll 2 (A), 1 (B)        -> time=6, temp=[1],   cycle left=2
     *            heap {1} not empty -> 2 idle -> time=8          A B idle idle
     *   cycle 3: poll 1 (A)               -> time=9, temp=[],    cycle left=3
     *            heap empty -> break, no idle is added           A
     *   answer = 9
     *   (The heap stores only counts; the letters are shown to make it readable.)
     * TC: O(m). Each of the m tasks is polled once and offered back at most once, O(log 26) each.
     *     Counting is O(m) and the first 26 offers are O(26 log 26), a constant. Idle time is
     *     added in one step, so n does not matter.
     * SC: O(26) = O(1), freq, heap and temp hold at most 26 entries
     */
    public int leastInterval(char[] tasks, int n) {
        int[] freq = new int[26];
        for (char task : tasks) {
            freq[task - 'A']++;
        }

        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());

        for (int f : freq) {
            if (f > 0) {
                maxHeap.offer(f);
            }
        }

        int time = 0;
        while (!maxHeap.isEmpty()) {
            int cycle = n + 1;
            List<Integer> temp = new ArrayList<>();

            while (cycle > 0 && !maxHeap.isEmpty()) {
                int count = maxHeap.poll();
                // execute task
                time++;
                cycle--;
                count--;

                if (count > 0) {
                    temp.add(count);
                }
            }

            for (int val : temp) {
                maxHeap.offer(val);
            }

            if (maxHeap.isEmpty()) {
                break;
            }
            time += cycle; // idle count
        }
        return time;
    }
}

/*
 * OPTIMAL - MATH solution for this   (described only, not coded)
 * Intuition: the most frequent task fixes the frame. If it appears maxF times, there are
 *   maxF - 1 blocks of n + 1 units that each start with it, and one last part containing every
 *   task that also appears maxF times (countMax of them). Other tasks fill the idle places. If
 *   there are more tasks than places, there is no idle time at all.
 * Approach:
 *   1. Count the frequencies. Find maxF and countMax.
 *   2. answer = max(m, (maxF - 1) * (n + 1) + countMax)
 * Dry run: tasks = [A,A,A,B,B,C], n = 3, m = 6
 *   freq: A=3, B=2, C=1 -> maxF = 3, countMax = 1
 *   | A B C _ | A B _ _ | A |
 *   (3 - 1) * (3 + 1) + 1 = 9, answer = max(6, 9) = 9
 * Dry run: tasks = [A,A,A,B,B,B,C,C,C,D,D,D], n = 1, m = 12
 *   maxF = 3, countMax = 4
 *   (3 - 1) * (1 + 1) + 4 = 8, answer = max(12, 8) = 12   (e.g. ABCD ABCD ABCD, no idle)
 * TC: O(m) to count, plus O(26) to find maxF and countMax
 * SC: O(26) = O(1), the counts
 */
