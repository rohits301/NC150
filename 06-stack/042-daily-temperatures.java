class Solution {
    // refer Code With Alisha - expln and NEETCODE for code
    // BRUTE FORCE
    // T: O(n^2)
    // S: O(1)
    /*
     * For each day, scan forward to the first warmer day.
     */
    public int[] dailyTemperatures(int[] temperatures) {
        int n = temperatures.length;
        int[] ans = new int[n];

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (temperatures[j] > temperatures[i]) {
                    ans[i] = j - i;
                    break;
                }
            }
        }
        return ans;
    }
}

class Solution {
    // refer Code With Alisha - expln and NEETCODE for code
    // BETTER
    // T: O(n)
    // S: O(n)
    /*
     * Example: [73,74,75,71,69,72,76,73]  ->  [1,1,4,2,1,1,0,0]
     *
     * Intuition:
     * - We want the next warmer day, i.e. the Next Greater Element.
     *
     * Approach (monotonic stack, right to left):
     * - `st` stores indices of future days that can still be someone's answer.
     * - Pop days that are not warmer than today: today is closer and at least as warm.
     * - The top is now the nearest warmer day, so ans[i] = top - i. Empty stack -> 0.
     * - Push today. Each index is pushed and popped at most once, hence O(n).
     *
     * Dry run (right to left, stack written bottom -> top as temperatures):
     *    i  temp  stack before       popped    ans[i]       stack after
     *    7   73   []                 -         0            [73]
     *    6   76   [73]               73        0            [76]
     *    5   72   [76]               -         6 - 5 = 1    [76,72]
     *    4   69   [76,72]            -         5 - 4 = 1    [76,72,69]
     *    3   71   [76,72,69]         69        5 - 3 = 2    [76,72,71]
     *    2   75   [76,72,71]         71, 72    6 - 2 = 4    [76,75]
     *    1   74   [76,75]            -         2 - 1 = 1    [76,75,74]
     *    0   73   [76,75,74]         -         1 - 0 = 1    [76,75,74,73]
     */
    public int[] dailyTemperatures(int[] temperatures) {
        int n = temperatures.length;
        int[] ans = new int[n];
        Stack<Integer> st = new Stack<>();

        for (int i = n - 1; i >= 0; i--) {
            if (st.isEmpty()) {
                st.push(i);
                ans[i] = 0;
            } else {

                while (!st.isEmpty() && temperatures[st.peek()] <= temperatures[i]) {
                    st.pop();
                }

                if (st.isEmpty()) {
                    ans[i] = 0;
                } else {
                    ans[i] = st.peek() - i;
                }
                st.push(i);
            }
        }

        return ans;
    }
}

class Solution {
    // refer Code With Alisha - expln and NEETCODE for code
    // OPTIMAL
    // T: O(n)
    // S: O(1) extra space (ans array is not counted)
    /*
     * Example: [73,74,75,71,69,72,76,73]  ->  [1,1,4,2,1,1,0,0]
     *
     * Approach (reuse answers instead of a stack), right to left:
     * - `ans[j]` already says how many days after j the next warmer day is.
     * - Start with `j` = tomorrow. If j is not warmer than today, jump to j + ans[j].
     *   Days in between are no warmer than j, so they cannot be the answer.
     * - If ans[j] == 0, nothing is warmer than j, so nothing is warmer than today.
     * - The last day is always 0, so start at n-2.
     *
     * Dry run (right to left):
     * - i is today. j is the later day we are comparing with today.
     * - j starts at i + 1. If day j is not warmer, j moves to j + ans[j].
     * - ans[7] = 0, since the last day has no later day.
     *
     *    i  temp[i]  values of j, with temp[j]       ans[i] = j - i
     *    6    76     7 (73) no, ans[7] = 0: stop     0
     *    5    72     6 (76) warmer                   6 - 5 = 1
     *    4    69     5 (72) warmer                   5 - 4 = 1
     *    3    71     4 (69) no -> 5 (72) warmer      5 - 3 = 2
     *    2    75     3 (71) no -> 5 (72) no -> 6 (76) warmer
     *                                                6 - 2 = 4
     *    1    74     2 (75) warmer                   2 - 1 = 1
     *    0    73     1 (74) warmer                   1 - 0 = 1
     */
    public int[] dailyTemperatures(int[] temperatures) {
        int n = temperatures.length;
        int[] ans = new int[n];
        // In java, all values in ans[] are by default 0.

        for (int i = n - 2; i >= 0; i--) {
            int j = i + 1; // next potentially warmer day
            while (j < n && temperatures[j] <= temperatures[i]) {
                if (ans[j] == 0) {
                    // no such day exist
                    j = n;
                    break;
                }
                j += ans[j]; // jump to next warmer day
            }

            if (j < n) {
                // a valid warmer day found for i
                ans[i] = j - i;
            }
        }

        return ans;
    }
}
