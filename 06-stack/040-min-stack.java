/*
 * Min Stack: a stack with push, pop, top and getMin, each in O(1).
 * Example: push(5), push(3), getMin() -> 3, pop(), getMin() -> 5
 * pop, top and getMin are only called on a non-empty stack.
 * n = number of elements in the stack.
 */
// refer STRIVER
class MinStack {
    /*
     * OPTIMAL - one stack, storing a modified value when the minimum changes
     * INTUITION
     * The trick is to store a "modified value" in the stack when the current value
     * is smaller than the current minimum. This helps us track the minimum efficiently.
     * The formula `2 * val - min` ensures that modified values are distinguishable.
     * When a modified value is popped, we can retrieve the previous minimum.
     *
     * Why it works:
     *   - If val < min, then 2 * val - min = val - (min - val) < val. So the stored value is
     *     smaller than the new minimum (val). A normal value is never smaller than the minimum.
     *     So "stored < min" means "this entry is modified".
     *   - For a modified entry, the real value is `min` itself.
     *   - The previous minimum is 2 * min - stored, because 2 * val - (2 * val - oldMin) = oldMin.
     *
     * Approach:
     *   - `st` holds the real or modified values, `min` holds the current minimum.
     *   - push: if val < min, push 2 * val - min and set min = val. Else push val.
     *   - pop: if the top is modified, restore the previous minimum, then pop.
     *   - top: if the top is modified, return min. Else return the top.
     *   - getMin: return min.
     *   Why long: 2 * val - min can fall outside the int range,
     *   e.g. val = -2147483648 and min = 2147483647.
     *
     * Dry run: (stack written bottom -> top)
     *   call        stored / action                              stack          min    returns
     *   push(5)     stack empty: store 5                         [5]            5
     *   push(3)     3 < 5: store 2*3 - 5 = 1                     [5,1]          3
     *   push(7)     7 >= 3: store 7                              [5,1,7]        3
     *   push(2)     2 < 3: store 2*2 - 3 = 1                     [5,1,7,1]      2
     *   getMin()                                                 [5,1,7,1]      2      2
     *   top()       1 < 2: modified, real value is min           [5,1,7,1]      2      2
     *   pop()       1 < 2: modified, min = 2*2 - 1 = 3           [5,1,7]        3
     *   top()       7 >= 3: normal                               [5,1,7]        3      7
     *   pop()       7 >= 3: normal, min stays                    [5,1]          3
     *   top()       1 < 3: modified, real value is min           [5,1]          3      3
     *   pop()       1 < 3: modified, min = 2*3 - 1 = 5           [5]            5
     *   getMin()                                                 [5]            5      5
     *
     * TC: O(1) for every operation (push is amortized O(1), as the Stack's array sometimes grows)
     * SC: O(n), one stored value per element, plus one variable for the minimum
     */
    private Stack<Long> st;
    private long min;

    public MinStack() {
        st = new Stack<>();
        min = Long.MAX_VALUE;
    }

    public void push(int val) {
        if (st.isEmpty()) {
            min = val;
            st.push((long) val);
        } else {
            if (val < min) {
                // update min
                // insert a smaller val
                // point to note: the value `pushVal` is smaller than both current `min` and `val`
                long pushVal = (2L * val - min);
                min = val;
                st.push(pushVal);
            } else {
                st.push((long) val);
            }
        }
    }

    public void pop() {
        // update min
        if (st.peek() < min) {
            // the value is modified, hence min will change
            min = 2 * min - st.peek(); // st.peek() is pushVal, `min` is the val pushed then, result is the old min
        }
        st.pop();
    }

    public int top() {
        long top = st.peek();
        if (top < min) {
            return (int) min;
        } else {
            return (int) top;
        }
    }

    public int getMin() {
        return (int) min;
    }
}

/**
 * Your MinStack object will be instantiated and called as such:
 * MinStack obj = new MinStack();
 * obj.push(val);
 * obj.pop();
 * int param_3 = obj.top();
 * int param_4 = obj.getMin();
 */
