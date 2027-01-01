/*
 * Gas Station: stations are in a circle. gas[i] = the gas you get at station `i`, cost[i] = the
 * gas spent travelling from `i` to `i+1`. Starting with an empty tank, return the station from
 * which you can complete one full circle, or -1. If an answer exists, it is guaranteed unique.
 * Example: gas = [5,1,2,3,4], cost = [4,4,1,5,1] -> 4
 * n = gas.length; diff[i] = gas[i] - cost[i], the change in the tank over one step.
 */
// refer NEETCODE for code and expln.
class Solution {
    /*
     * BRUTE - try every starting station (TLE)
     * Intuition: we want to know whether there is any `i` from which we can start and come back to
     *   `i`, so try them all.
     * Approach:
     *   1. Try all indices as the start, using nested loops.
     *   2. If diff[i] < 0, we cannot even reach the next station from `i`, so skip it.
     *   3. Keep travelling while the tank does not go negative. If `j` gets back to `i`, return `i`.
     *      Else try the next start. If no start works, return -1.
     *   4. To go around the array again after n-1, we need the next index to be 0.
     *      `(j+1) % n` does the trick.
     * Dry run: gas = [5,1,2,3,4], cost = [4,4,1,5,1], diff = [1,-3,1,-2,3]
     *   i=0: tank 1.  j=1: tank -2 -> break
     *   i=1: diff -3 -> skip
     *   i=2: tank 1.  j=3: tank -1 -> break
     *   i=3: diff -2 -> skip
     *   i=4: tank 3.  j=0: 4, j=1: 1, j=2: 2, j=3: 0.  j=4 = i -> return 4
     * TC: O(n^2), each of the n starts may travel almost the whole circle before failing
     * SC: O(1)
     */
    public int canCompleteCircuit(int[] gas, int[] cost) {
        int n = gas.length;

        for (int i = 0; i < n; i++) {
            int tank = gas[i] - cost[i];

            if (tank < 0) {
                continue;
            }

            int j = (i + 1) % n;
            while (j != i) {
                tank += gas[j] - cost[j];
                if (tank < 0) {
                    tank = 0;
                    break;
                }
                j = (j + 1) % n;
            }

            if (j == i) {
                return i;
            }
        }
        return -1;
    }
}

// refer NEETCODE for code and expln.
// CodeStorywithmik also has a simple explanation
class Solution {
    /*
     * OPTIMAL - greedy
     * Intuition:
     *   1. We can only start at an index where the tank does not go negative, i.e. diff[start] >= 0.
     *   2. If sum(gas) - sum(cost) < 0, there is not enough gas to get around, so there is no answer.
     *   3. If we start at `start` and the tank first goes negative at `i`, no station from `start`
     *      to `i` can be the answer: we reached each of them with 0 or more gas, so starting there
     *      with an empty tank cannot do better. The next candidate is i+1.
     * Approach:
     *   1. Return -1 if the total gas is less than the total cost.
     *   2. Keep `totalGasRemaining`, the tank since `start`.
     *   3. If it goes negative, reset it to 0 and set start = i + 1.
     *   4. The `start` left at the end is the answer. We do not need to go around the array again to
     *      check it: the total is >= 0, so the gas left over from `start` to n-1 covers the
     *      shortfall of the part before it.
     * Dry run: gas = [5,1,2,3,4], cost = [4,4,1,5,1], diff = [1,-3,1,-2,3]
     *   totalGas = 15, totalCost = 15 -> 15 - 15 = 0, not < 0, so an answer exists
     *   i  diff  totalGasRemaining  start
     *   0    1          1             0
     *   1   -3         -2 -> 0        2
     *   2    1          1             2
     *   3   -2         -1 -> 0        4
     *   4    3          3             4
     *   return 4
     *
     *   gas = [2,3,4], cost = [3,4,3]: totalGas 9 < totalCost 10 -> return -1
     * TC: O(n), one pass each for total gas, total cost and finding `start`
     * SC: O(1)
     */
    public int canCompleteCircuit(int[] gas, int[] cost) {
        int n = gas.length;

        int totalGas = 0, totalCost = 0;
        for (int i = 0; i < n; i++) {
            totalGas += gas[i];
        }
        for (int i = 0; i < n; i++) {
            totalCost += cost[i];
        }
        if (totalGas - totalCost < 0) {
            return -1;
        }

        int totalGasRemaining = 0;
        int start = 0;
        for (int i = 0; i < n; i++) {
            totalGasRemaining += gas[i] - cost[i];

            if (totalGasRemaining < 0) {
                totalGasRemaining = 0;
                start = i + 1;
            }
        }

        return start;
    }
}
