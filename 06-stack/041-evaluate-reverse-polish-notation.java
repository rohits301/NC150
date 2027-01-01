/*
 * Evaluate Reverse Polish Notation: tokens is an arithmetic expression in postfix form, with
 * + - * / and integers. Return its value. Division truncates toward zero.
 * Example: ["2","1","+","3","*"] -> (2 + 1) * 3 = 9
 * n = tokens.length.
 */
// refer code with Alisha
class Solution {
    /*
     * OPTIMAL - use a STACK
     * Reverse Polish Notation = POSTFIX
     * Intuition: an operator always applies to the two most recent values that are not used
     *   yet, so a stack gives them in O(1).
     * Approach:
     *   1. A number is pushed on `st`.
     *   2. For an operator, pop `a` (the right operand), then `b` (the left operand), and push
     *      b (operator) a. The order matters for - and /.
     *   According to the question, the expression is always valid, so there is no need to check
     *   that the stack is non-empty before popping.
     *   Note: "-11" is a number. equals("-") is true only for the single character "-".
     *   Java note: / on ints already truncates toward zero (-7 / 2 = -3).
     * Dry run: tokens = ["10","6","9","3","+","-11","*","/","*","17","+","5","+"]
     *   token    a      b      pushed              stack (bottom -> top)
     *   "10"     -      -      10                  [10]
     *   "6"      -      -      6                   [10,6]
     *   "9"      -      -      9                   [10,6,9]
     *   "3"      -      -      3                   [10,6,9,3]
     *   "+"      3      9      9 + 3 = 12          [10,6,12]
     *   "-11"    -      -      -11                 [10,6,12,-11]
     *   "*"      -11    12     12 * -11 = -132     [10,6,-132]
     *   "/"      -132   6      6 / -132 = 0        [10,0]
     *   "*"      0      10     10 * 0 = 0          [0]
     *   "17"     -      -      17                  [0,17]
     *   "+"      17     0      0 + 17 = 17         [17]
     *   "5"      -      -      5                   [17,5]
     *   "+"      5      17     17 + 5 = 22         [22]
     *   return 22
     * TC: O(n), each token is handled once. Parsing is constant work, since the numbers in
     *   the input are short (-200 to 200).
     * SC: O(n), the stack holds the values not used yet
     */
    public int evalRPN(String[] tokens) {
        Stack<Integer> st = new Stack<>();

        for (String token : tokens) {
            if (token.equals("+")) {
                int a = st.pop();
                int b = st.pop();
                st.push(b + a);
            } else if (token.equals("-")) {
                int a = st.pop();
                int b = st.pop();
                st.push(b - a);
            } else if (token.equals("*")) {
                int a = st.pop();
                int b = st.pop();
                st.push(b * a);
            } else if (token.equals("/")) {
                int a = st.pop();
                int b = st.pop();
                st.push(b / a);
            } else {
                // it is a number
                st.push(Integer.parseInt(token));
            }
        }
        return st.pop(); // stack will have answer in the end
    }
}
