/*
 * Valid Parentheses: s contains only ()[]{}. It is valid if every opening bracket is closed by
 * the same type of bracket, in the correct order.
 * Example: "([{}])" -> true,  "([)]" -> false
 * n = s.length().
 */
class Solution {
    /*
     * BRUTE - keep removing adjacent pairs
     * Intuition: a valid string always has at least one pair "()", "[]" or "{}" side by side.
     *   Removing it leaves a string that is still valid.
     * Approach:
     *   1. A string with an odd length can never be valid.
     *   2. We remove all pairs of valid parentheses until no more can be removed.
     *   3. If `lengthBefore` is equal to the length after the pass, nothing more can be removed.
     *   4. Else, we continue removing pairs.
     *   5. The string is valid only if it ends up empty.
     * Dry run 1: s = "([{}])", length 6 (even)
     *   pass    before     remove "()"   remove "[]"   remove "{}"   length
     *   1       "([{}])"   "([{}])"      "([{}])"      "([])"        6 -> 4, go on
     *   2       "([])"     "([])"        "()"          "()"          4 -> 2, go on
     *   3       "()"       ""            ""            ""            2 -> 0, go on
     *   4       ""         ""            ""            ""            0 -> 0, stop
     *   s is empty -> true
     * Dry run 2: s = "([)]", length 4 (even)
     *   pass 1: there is no "()", "[]" or "{}" in it, length 4 -> 4, stop
     *   s = "([)]" is not empty -> false
     * TC: O(n^2). In the worst case one pass removes only a few characters, so there are O(n)
     *   passes (e.g. "((((...))))" loses one pair per pass), and each replace() reads the
     *   whole string, O(n).
     * SC: O(n), Java strings can't be changed, so replace() builds a new string
     */
    public boolean isValid(String s) {
        // A string with an odd length can never be valid.
        if (s.length() % 2 != 0) {
            return false;
        }

        int lengthBefore;
        
        // Loop as long as we are successfully removing pairs.
        do {
            lengthBefore = s.length();
            s = s.replace("()", "");
            s = s.replace("[]", "");
            s = s.replace("{}", "");
        } while (lengthBefore != s.length());

        // If the string is empty, it means all pairs were matched and removed.
        return s.isEmpty();
    }
}

// refer NeetCode video
class Solution {
    /*
     * OPTIMAL - stack of unmatched brackets
     * Intuition: the last bracket opened must be the first one closed (last in, first out),
     *   which is what a stack does.
     * Approach:
     *   1. We use a stack `st` to keep track of opening brackets.
     *   2. For each closing bracket, we check if it matches the top of the stack.
     *      If it does, we pop the stack. If it doesn't, we push it like any other character.
     *      Nothing ever pops a closing bracket, so the stack can't become empty after that.
     *   3. If we reach the end of the string and the stack is empty, all brackets were matched.
     *   Note: if the stack is empty and the current character is a closing bracket, the string
     *   is unbalanced, so we return false at once.
     *   Java note: this check also keeps peek() from being called on an empty stack (which
     *   throws EmptyStackException). For an opening bracket, `ch == ')' && ...` is already
     *   false, so && never reaches peek().
     * Dry run 1: s = "([{}])"   (stack written bottom -> top)
     *   ch     stack before    action                     stack after
     *   '('    []              opening, push              [ ( ]
     *   '['    [ ( ]           opening, push              [ ( [ ]
     *   '{'    [ ( [ ]         opening, push              [ ( [ { ]
     *   '}'    [ ( [ { ]       matches '{', pop           [ ( [ ]
     *   ']'    [ ( [ ]         matches '[', pop           [ ( ]
     *   ')'    [ ( ]           matches '(', pop           []
     *   stack is empty -> true
     * Dry run 2: s = "([)]"
     *   ch     stack before    action                     stack after
     *   '('    []              opening, push              [ ( ]
     *   '['    [ ( ]           opening, push              [ ( [ ]
     *   ')'    [ ( [ ]         top is '[', push           [ ( [ ) ]
     *   ']'    [ ( [ ) ]       top is ')', push           [ ( [ ) ] ]
     *   stack is not empty -> false
     * Dry run 3: s = ")("
     *   ')': stack is empty and ')' is a closing bracket -> return false
     * TC: O(n), each character is pushed and popped at most once
     * SC: O(n), the stack can hold all n characters, e.g. "((((("
     */
    public boolean isValid(String s) {
        Stack<Character> st = new Stack<>();

        for (char ch : s.toCharArray()) {
            if (st.isEmpty() && (ch == ')' || ch == ']' || ch == '}')) {
                return false;
            } else {
                if (ch == ')' && st.peek() == '(' ||
                    ch == ']' && st.peek() == '[' ||
                    ch == '}' && st.peek() == '{') {
                    st.pop();
                } else {
                    st.push(ch);
                }
            }
        }
        return st.isEmpty();
    }
}