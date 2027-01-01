/*
 * 3Sum: return all unique triplets that add up to 0. The three indices must be different.
 * Example: nums = [-1,0,1,2,-1,-4] -> [[-1,-1,2], [-1,0,1]]
 * n = nums.length, t = number of unique triplets in the answer.
 */
// refer STRIVER video solution for Brute, Better and Optimal
class Solution {
    /*
     * BRUTE - three nested loops
     * Intuition: check every group of three, and use a set to drop repeated triplets.
     * Approach:
     *   1. To handle duplicate triplets (e.g., [-1,0,1] and [0,1,-1]), sort each valid triplet
     *      before adding it to a HashSet.
     *   2. Lists with the same sorted order are then counted only once. This works because a
     *      Java List compares its contents in equals() and hashCode().
     *   3. In the end, create a List from the Set.
     *   Note: sorting changes the order inside a triplet, but that doesn't affect the answer.
     * Dry run: nums = [-1,0,1,2,-1,-4]   (only the triples with sum 0 are shown)
     *   i=0,j=1,k=2: -1 + 0 + 1  = 0 -> sorted [-1,0,1]  -> set = {[-1,0,1]}
     *   i=0,j=3,k=4: -1 + 2 - 1  = 0 -> sorted [-1,-1,2] -> set = {[-1,0,1], [-1,-1,2]}
     *   i=1,j=2,k=4:  0 + 1 - 1  = 0 -> sorted [-1,0,1]  -> already in set
     *   answer = [[-1,0,1], [-1,-1,2]]
     * TC: O(n^3), three nested loops. Sorting 3 numbers is constant work.
     * SC: O(t), the set and the answer list hold the t unique triplets
     */
    public List<List<Integer>> threeSum(int[] nums) {
        List<List<Integer>> ans = new ArrayList<>();
        Set<List<Integer>> set = new HashSet();

        int n = nums.length;
        for (int i = 0; i < n - 2; i++) {
            for (int j = i + 1; j < n - 1; j++) {
                for (int k = j + 1; k < n; k++) {

                    if (nums[i] + nums[j] + nums[k] == 0) {
                        List<Integer> temp = new ArrayList<>();
                        Collections.addAll(temp, nums[i], nums[j], nums[k]);
                        Collections.sort(temp);
                        set.add(temp);
                    }
                }
            }
        }

        for (List<Integer> list : set) {
            ans.add(list);
        }
        return ans;
    }
}

class Solution {
    /*
     * BETTER - fix two numbers, look up the third in a HashSet
     * Intuition: once nums[i] and nums[j] are fixed, the third must be -(nums[i] + nums[j]).
     *   A HashSet finds it in O(1) on average, so one loop goes away.
     * Approach:
     *   1. For each `i`, start a new `hashset` of the numbers seen between i and j.
     *   2. `third = -(nums[i] + nums[j])`. If it is in `hashset`, we have a triplet.
     *   3. Add nums[j] to `hashset`, because we have visited it and it can be a third later.
     *   4. Sort each triplet and keep it in `set`, which drops duplicates.
     * Dry run: nums = [-1,0,1,2,-1,-4]
     *   i=0 (nums[i] = -1)
     *     j=1: num 0,  third 1,  hashset {}        -> not found
     *     j=2: num 1,  third 0,  hashset {0}       -> found [-1,0,1]
     *     j=3: num 2,  third -1, hashset {0,1}     -> not found
     *     j=4: num -1, third 2,  hashset {0,1,2}   -> found [-1,-1,2]
     *     j=5: num -4, third 5,  hashset {0,1,2,-1} -> not found
     *   i=1 (nums[i] = 0), new hashset
     *     j=2: num 1,  third -1, hashset {}        -> not found
     *     j=3: num 2,  third -2, hashset {1}       -> not found
     *     j=4: num -1, third 1,  hashset {1,2}     -> found [-1,0,1], already in set
     *     j=5: num -4, third 4,  hashset {1,2,-1}  -> not found
     *   i=2, 3, 4: no new triplet
     *   answer = [-1,0,1] and [-1,-1,2]
     * TC: O(n^2) on average, two loops with O(1) set operations
     * SC: O(n + t), `hashset` holds up to n numbers, `set` and the answer hold t triplets
     */
    public List<List<Integer>> threeSum(int[] nums) {
        int n = nums.length;
        Set<List<Integer>> set = new HashSet<>();

        for (int i = 0; i < n - 1; i++) {
            Set<Integer> hashset = new HashSet<>();
            for (int j = i + 1; j < n; j++) {

                int third = -(nums[i] + nums[j]);
                if (hashset.contains(third)) {
                    List<Integer> temp = new ArrayList<>();
                    Collections.addAll(temp, nums[i], nums[j], third);
                    Collections.sort(temp);
                    set.add(temp);
                }
                hashset.add(nums[j]); // why? because we have visited it and it can form a triplet later
            }
        }
        return new ArrayList<>(set); // the answer list
    }
}

class Solution {
    /*
     * OPTIMAL - sort, then two pointers
     * Intuition: after sorting, equal numbers are next to each other, so duplicates can be
     *   skipped without a set, and the other two numbers can be found with two pointers.
     * Approach:
     *   1. Sort the entire array in the beginning.
     *   2. Fix `i`, then move `j` (from i + 1) and `k` (from the end), so that i < j < k.
     *   3. Sum < 0 -> j++. Sum > 0 -> k--. Sum == 0 -> save the triplet and move both.
     *   4. Skip duplicates: a repeated nums[i], and after a triplet, repeated nums[j] and nums[k].
     * Dry run: nums = [-1,0,1,2,-1,-4]
     *   sorted: index 0:-4  1:-1  2:-1  3:0  4:1  5:2
     *   i=0 (-4): j=1,k=5: sum -3 -> j++
     *             j=2,k=5: sum -3 -> j++
     *             j=3,k=5: sum -2 -> j++
     *             j=4,k=5: sum -1 -> j++, now j = k, stop
     *   i=1 (-1): j=2,k=5: sum 0 -> save [-1,-1,2], j=3, k=4
     *             j=3,k=4: sum 0 -> save [-1,0,1],  j=4, k=3, stop
     *   i=2 (-1): same as nums[1] -> skip
     *   i=3 (0):  j=4,k=5: sum 3 -> k--, now j = k, stop
     *   i=4, 5:   fewer than two numbers left
     *   answer = [[-1,-1,2], [-1,0,1]]
     *
     *   Skipping repeated j: nums = [-2,0,0,2,2], i=0: j=1,k=4 gives [-2,0,2]; then j=2, k=3,
     *   and nums[2] == nums[1], so j moves to 3 and the loop stops. The triplet is saved once.
     * TC: O(n^2). Sorting is O(n log n), then for each of n values of `i` the two pointers
     *     together take at most n steps. n^2 is the larger term.
     * SC: besides the answer (t triplets), only the sort's internal space (typically O(log n))
     */
    public List<List<Integer>> threeSum(int[] nums) {
        List<List<Integer>> ans = new ArrayList<>();
        int n = nums.length;

        // 1. Sort the array 
        Arrays.sort(nums);
        for (int i = 0; i < n; i++) {
            // to avoid duplicate i
            if (i > 0 && nums[i] == nums[i - 1]) {
                continue;
            }

            // 2. two-pointer on j and k
            // for a given i, find j and k such that all sum to zero
            int j = i + 1, k = n - 1;
            while (j < k) {
                int sum = nums[i] + nums[j] + nums[k];
                if(sum < 0){
                    j++;
                } else if(sum > 0){
                    k--;
                } else {
                    // sum == 0, found the triplet
                    List<Integer> list = new ArrayList<>();
                    Collections.addAll(list, nums[i], nums[j], nums[k]);
                    ans.add(list);
                    j++;
                    k--;

                    // to avoid duplicate j and duplicate k
                    while(j < k && nums[j] == nums[j-1]) {
                        j++;
                    }
                    // for k, the previous element is k+1
                    while(j < k && nums[k] == nums[k+1]) {
                        k--;
                    }
                }
            }
        }
        return ans;
    }
}
