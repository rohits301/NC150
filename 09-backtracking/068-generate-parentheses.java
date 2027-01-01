/*
 * Generate Parentheses: return all well-formed strings made of n pairs of parentheses.
 * Example: n = 3 -> ["((()))","(()())","(())()","()(())","()()()"]
 */
// refer NEETCODE
class Solution {
    /*
     * OPTIMAL - backtracking, only ever build valid prefixes
     * Intuition: to generate all parentheses, think recursion, particularly backtracking, as
     *   after going over one decision we come back and explore other options from the same node.
     * Approach:
     *   1. `open` = count of open parentheses, `closed` = count of closed parentheses.
     *   2. We can add '(' provided `open < n`. So the string always starts with '('.
     *   3. We can add ')' only if `closed < open`. Otherwise there is no '(' for it to close,
     *      and the string can never become balanced.
     *   4. When open = closed = n, we hit the base case and stop.
     *   5. Use a StringBuilder (`sb`) to manage append and delete in strings. Since we are
     *      generating strings, we come back and remove the character we added, so deletion
     *      happens during backtracking.
     * Dry run: n = 3   (each line is `sb`, then open,closed; '(' is tried before ')')
     *
     *   ""                     0,0
     *   | (                    1,0
     *   | | ((                 2,0
     *   | | | (((              3,0
     *   | | | | ((()           3,1
     *   | | | | | ((())        3,2
     *   | | | | | | ((()))     3,3  ADD
     *   | | | (()              2,1
     *   | | | | (()(           3,1
     *   | | | | | (()()        3,2
     *   | | | | | | (()())     3,3  ADD
     *   | | | | (())           2,2
     *   | | | | | (())(        3,2
     *   | | | | | | (())()     3,3  ADD
     *   | | ()                 1,1
     *   | | | ()(              2,1
     *   | | | | ()((           3,1
     *   | | | | | ()(()        3,2
     *   | | | | | | ()(())     3,3  ADD
     *   | | | | ()()           2,2
     *   | | | | | ()()(        3,2
     *   | | | | | | ()()()     3,3  ADD
     *
     * TC: O(4^n / sqrt(n)). The number of valid strings is the nth Catalan number, about
     *     4^n / (n * sqrt(n)), and each has length 2n. Building the prefixes is within the
     *     same bound.
     * SC: O(n) for `sb` and the recursion stack (depth 2n); O(4^n / sqrt(n)) for the answer
     */
    public List<String> generateParenthesis(int n) {
        List<String> res = new ArrayList<>();
        dfs(0, 0, n, new StringBuilder(), res);
        return res;
    }

    private void dfs(int open, int closed, int n, StringBuilder sb, List<String> res){
        if(open == closed && open == n){
            res.add(sb.toString());
            return;
        }

        if(open < n){
            sb.append("(");
            dfs(open + 1, closed, n, sb, res);
            sb.deleteCharAt(sb.length() - 1); // backtrack
        }

        if(closed < open){
            sb.append(")");
            dfs(open, closed + 1, n, sb, res);
            sb.deleteCharAt(sb.length() - 1); // backtrack
        }
    }
}
