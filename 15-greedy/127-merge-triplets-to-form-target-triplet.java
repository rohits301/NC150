/*
 * Merge Triplets to Form Target Triplet: merging two triplets takes the maximum at each of the
 * three positions. Can some merges produce `target`?
 * Example: triplets = [[2,5,3],[1,8,4],[1,7,5]], target = [2,7,5] -> true
 * N = number of triplets.
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - greedy, use only triplets that do not overshoot
     * Intuition: a merge takes maximums, so a value can never go down. A triplet with any value
     *   larger than the target can never be used. All other triplets can be merged safely, so we
     *   only need each target value to appear, at its own position, in one of them.
     *   Note: we must track positions, not values. A set of matched values would not work when
     *   target = [5,5,5], because it would only ever hold one element. (A set of the positions
     *   0, 1, 2 does work.) Here three booleans do that job.
     * Approach:
     *   1. Skip a triplet if any of its values is larger than the target value.
     *   2. For the others, mark each position whose value equals the target.
     *   3. Return true once all three positions are marked.
     * Dry run: triplets = [[2,5,3],[1,8,4],[1,7,5]], target = [2,7,5]
     *   triplet   too large?    found0  found1  found2
     *   [2,5,3]   no              T       F       F
     *   [1,8,4]   yes (8 > 7)     T       F       F      skipped
     *   [1,7,5]   no              T       T       T      -> return true
     *
     *   triplets = [[3,4,5],[4,5,6]], target = [3,2,5]
     *   [3,4,5]: 4 > 2, skip.  [4,5,6]: 4 > 3, skip.  nothing marked -> false
     * TC: O(N), one pass over the triplets
     * SC: O(1), three booleans
     */
    public boolean mergeTriplets(int[][] triplets, int[] target) {
        // Flags to track if we found a valid triplet that can contribute
        // to matching each component of the target.
        boolean foundTarget0 = false;
        boolean foundTarget1 = false;
        boolean foundTarget2 = false;

        //triplet[0] is equivalent to triplets[i][0]
        for (int[] triplet : triplets) {
            // Check if this triplet is "valid" - i.e., none of its components
            // exceed the corresponding target component.
            if (triplet[0] > target[0] ||
                triplet[1] > target[1] ||
                triplet[2] > target[2]) {
                continue; // This triplet cannot be used, skip it.
            }

            // If the triplet is valid, check if its components match target components.
            // If a component matches, we mark that target component as "achievable".
            if (triplet[0] == target[0]) {
                foundTarget0 = true;
            }
            if (triplet[1] == target[1]) {
                foundTarget1 = true;
            }
            if (triplet[2] == target[2]) {
                foundTarget2 = true;
            }

            // Optimization: if all target components are found to be achievable,
            // we can stop early.
            if (foundTarget0 && foundTarget1 && foundTarget2) {
                return true;
            }
        }

        // Return true only if all three target components were found to be achievable
        // from the set of valid triplets.
        return foundTarget0 && foundTarget1 && foundTarget2;
    }
}
