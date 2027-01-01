/*
 * Palindrome Partitioning: return every way to cut s into pieces that are all palindromes.
 * Example: s = "aab" -> [["a","a","b"], ["aa","b"]]
 * n = s.length(); `ds` = the pieces chosen so far; `ans` = partitions found.
 */
// refer STRIVER
class Solution {
    /*
     * OPTIMAL - backtracking over the cut positions
     * (one solution, so it is the brute, better and optimal)
     * Intuition: this is not a subset problem, because
     *   a) we are dealing with substrings, so the pieces are contiguous, and
     *   b) the partition is such that every piece is a palindrome.
     *   Choose where the first piece ends, then solve the same problem for the rest.
     * Approach:
     *   1. At every level, we can make the next cut after index j = i, i+1, ..., n-1.
     *   2. For each one, we make sure the substring `i to j` is a palindrome. We make a
     *      partition at `j` and then invoke dfs() for the rest of the string.
     *   3. That is, for "aabb", we start by taking "a"(0,0) and are left with "abb"(1,n-1);
     *      then from "abb" we take "a"(1,1) and are left with "bb"(2,n-1), and so on.
     *   4. Relation between i and j: i is the recursion index (where the next piece starts),
     *      j is the array index (where it ends). In the loop, j goes from `i` to n-1.
     *   5. Base case: if `i == s.length()`, we add a copy of the partition to the answer list.
     * Dry run: s = "aabb"   (indices 0,1,2,3)
     *
     *   i=0 []
     *   | j=0 "a" palindrome -> i=1 [a]
     *   | | j=1 "a" palindrome -> i=2 [a,a]
     *   | | | j=2 "b" palindrome -> i=3 [a,a,b]
     *   | | | | j=3 "b" palindrome -> i=4 [a,a,b,b]   ADD
     *   | | | j=3 "bb" palindrome -> i=4 [a,a,bb]     ADD
     *   | | j=2 "ab" no
     *   | | j=3 "abb" no
     *   | j=1 "aa" palindrome -> i=2 [aa]
     *   | | j=2 "b" palindrome -> i=3 [aa,b]
     *   | | | j=3 "b" palindrome -> i=4 [aa,b,b]      ADD
     *   | | j=3 "bb" palindrome -> i=4 [aa,bb]        ADD
     *   | j=2 "aab" no
     *   | j=3 "aabb" no
     *   ans = [[a,a,b,b], [a,a,bb], [aa,b,b], [aa,bb]]
     *
     * TC: O(n * 2^n). The worst case is all equal letters: each of the n-1 gaps is a cut or not,
     *     so there are 2^(n-1) partitions, and copying each takes O(n). The palindrome checks
     *     and substrings add up to O(2^n), which is smaller.
     * SC: O(n) auxiliary for `ds` and the recursion stack; O(n * 2^n) for the answer
     */
    public List<List<String>> partition(String s) {
        List<List<String>> ans = new ArrayList<>();
        dfs(0, s, new ArrayList<>(), ans);
        return ans;
    }

    private void dfs(int i, String s, List<String> ds, List<List<String>> ans) {
        if (i == s.length()) {
            ans.add(new ArrayList<>(ds));
            return;
        }

        for (int j = i; j < s.length(); j++) {

            if (isPalindrome(i, j, s)) {

                ds.add(s.substring(i, j + 1));
                dfs(j + 1, s, ds, ans);
                ds.remove(ds.size() - 1);
            }
        }
    }

    private boolean isPalindrome(int l, int r, String s) {
        while (l < r) {
            if (s.charAt(l) != s.charAt(r)) {
                return false;
            }
            l++;
            r--;
        }
        return true;
    }
}
