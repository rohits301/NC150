/*
 * Daily Temperatures: ans[i] = number of days after day i until a warmer temperature.
 * ans[i] = 0 if there is no such day.
 * Example: temperatures = [73,74,75,71,69,72,76,73] -> [1,1,4,2,1,1,0,0]
 * n = temperatures.length.
 */
// refer Code With Alisha - expln and NEETCODE for code
class Solution {
    /*
     * BRUTE - scan forward from every day
     * Intuition: the answer for day i is the first later day that is warmer.
     * Approach:
     *   1. For each day `i`, scan forward with `j`.
     *   2. At the first warmer day, set ans[i] = j - i and stop. If there is none, ans[i] stays 0.
     * Dry run: temperatures = [73,74,75,71,69,72,76,73]
     *    i  temp[i]   temp[j] for j = i+1, i+2, ...     ans[i]
     *    0    73      74 (warmer)                       1 - 0 = 1
     *    1    74      75 (warmer)                       2 - 1 = 1
     *    2    75      71, 69, 72, 76 (warmer)           6 - 2 = 4
     *    3    71      69, 72 (warmer)                   5 - 3 = 2
     *    4    69      72 (warmer)                       5 - 4 = 1
     *    5    72      76 (warmer)                       6 - 5 = 1
     *    6    76      73, end of array                  0
     *    7    73      no later day                      0
     *   ans = [1,1,4,2,1,1,0,0]
     * TC: O(n^2), worst case when no day has a warmer day after it (e.g. decreasing temperatures)
     * SC: O(1) extra space (ans array is not counted)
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

// refer Code With Alisha - expln and NEETCODE for code
class Solution {
    /*
     * BETTER - monotonic stack, right to left
     * Intuition: we want the next warmer day, i.e. the Next Greater Element.
     * Approach:
     *   1. `st` stores indices of future days that can still be someone's answer.
     *   2. Pop days that are not warmer than today: today is closer and at least as warm.
     *   3. The top is now the nearest warmer day, so ans[i] = top - i. Empty stack -> 0.
     *   4. Push today.
     * Dry run: temperatures = [73,74,75,71,69,72,76,73]
     *   (right to left, stack written bottom -> top as temperatures, it really holds indices)
     *    i  temp  stack before       popped    ans[i]       stack after
     *    7   73   []                 -         0            [73]
     *    6   76   [73]               73        0            [76]
     *    5   72   [76]               -         6 - 5 = 1    [76,72]
     *    4   69   [76,72]            -         5 - 4 = 1    [76,72,69]
     *    3   71   [76,72,69]         69        5 - 3 = 2    [76,72,71]
     *    2   75   [76,72,71]         71, 72    6 - 2 = 4    [76,75]
     *    1   74   [76,75]            -         2 - 1 = 1    [76,75,74]
     *    0   73   [76,75,74]         -         1 - 0 = 1    [76,75,74,73]
     *   ans = [1,1,4,2,1,1,0,0]
     * TC: O(n), each index is pushed once and popped at most once
     * SC: O(n), the stack can hold all n indices (e.g. increasing temperatures)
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

// refer Code With Alisha - expln and NEETCODE for code
class Solution {
    /*
     * OPTIMAL - reuse the answers already found, no stack
     * Intuition: for later days, `ans` already says where the next warmer day is, so we can
     *   jump there instead of checking day by day.
     * Approach (right to left):
     *   1. `ans[j]` already says how many days after j the next warmer day is.
     *   2. Start with `j` = tomorrow. If j is not warmer than today, jump to j + ans[j].
     *      Days in between are no warmer than j, so they cannot be the answer.
     *   3. If ans[j] == 0, nothing is warmer than j, so nothing is warmer than today.
     *   4. The last day is always 0, so start at n-2.
     * Dry run: temperatures = [73,74,75,71,69,72,76,73]
     *   - i is today. j is the later day we are comparing with today.
     *   - j starts at i + 1. If day j is not warmer, j moves to j + ans[j].
     *   - ans[7] = 0, since the last day has no later day.
     *
     *    i  temp[i]  values of j, with temp[j]                      ans[i] = j - i
     *    6    76     7 (73) no, ans[7] = 0: stop                    0
     *    5    72     6 (76) warmer                                  6 - 5 = 1
     *    4    69     5 (72) warmer                                  5 - 4 = 1
     *    3    71     4 (69) no -> 5 (72) warmer                     5 - 3 = 2
     *    2    75     3 (71) no -> 5 (72) no -> 6 (76) warmer        6 - 2 = 4
     *    1    74     2 (75) warmer                                  2 - 1 = 1
     *    0    73     1 (74) warmer                                  1 - 0 = 1
     *   ans = [1,1,4,2,1,1,0,0]
     * TC: O(n) in total. A single i can make several jumps, but once i has jumped over some
     *   days, earlier days jump from i past them, so each day is jumped over at most once.
     * SC: O(1) extra space (ans array is not counted)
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
