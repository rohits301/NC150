/*
 * Reverse Linked List: reverse a singly linked list and return the new head.
 * Example: 1 -> 2 -> 3 -> 4 becomes 4 -> 3 -> 2 -> 1
 * n = number of nodes; `head` = first node of the list.
 */
/**
 * Definition for singly-linked list.
 * public class ListNode {
 *     int val;
 *     ListNode next;
 *     ListNode() {}
 *     ListNode(int val) { this.val = val; }
 *     ListNode(int val, ListNode next) { this.val = val; this.next = next; }
 * }
 */
class Solution {
    /*
     * BRUTE - copy the values into a stack, then write them back
     * Intuition: a stack returns items in the opposite order to the one they were pushed in.
     * Approach:
     *   1. Walk the list and push every value.
     *   2. Walk it again and overwrite each node's value with the popped value.
     *   Note: only the values change, not the nodes.
     * Dry run: head = 1 -> 2 -> 3 -> 4
     *   push all values: stack (bottom to top) = [1,2,3,4]
     *   pop 4 -> list = 4 -> 2 -> 3 -> 4   stack [1,2,3]
     *   pop 3 -> list = 4 -> 3 -> 3 -> 4   stack [1,2]
     *   pop 2 -> list = 4 -> 3 -> 2 -> 4   stack [1]
     *   pop 1 -> list = 4 -> 3 -> 2 -> 1   stack []
     *   return head (the same first node, which now holds 4)
     * TC: O(n), two passes, and each push or pop is O(1) (push is amortized)
     * SC: O(n), the stack holds all n values
     */
    public ListNode reverseList(ListNode head) {
        Stack<Integer> st = new Stack<>();
        ListNode temp = head;

        while(temp != null){
            st.push(temp.val);
            temp = temp.next;    
        }
        temp = head;

        while(temp != null){
            temp.val = st.pop();
            temp = temp.next;
        }
        return head;
    }
}

class Solution {
    /*
     * OPTIMAL - iterative, turn the links around one by one
     * Intuition: point every node back at the node before it.
     * Approach:
     *   1. `prev` is the head of the part already reversed, `curr` is the node being handled.
     *   2. Save `curr.next` in `temp`, because the next line overwrites it.
     *   3. Set `curr.next = prev`, then move `prev` and `curr` one step forward.
     *   4. When `curr` is null, `prev` is the new head.
     * Dry run: head = 1 -> 2 -> 3 -> 4
     *   start:  prev = null,  curr = 1 -> 2 -> 3 -> 4
     *   curr=1: prev = 1 -> null,                curr = 2 -> 3 -> 4
     *   curr=2: prev = 2 -> 1 -> null,           curr = 3 -> 4
     *   curr=3: prev = 3 -> 2 -> 1 -> null,      curr = 4
     *   curr=4: prev = 4 -> 3 -> 2 -> 1 -> null, curr = null
     *   return prev = node 4
     * TC: O(n), one pass
     * SC: O(1), three pointers
     */
    public ListNode reverseList(ListNode head) {
        ListNode prev = null, temp = null;
        ListNode curr = head;

        while(curr != null){
            temp = curr.next;
            curr.next = prev;
            prev = curr;
            curr = temp;
        }
        return prev;
    }
}

class Solution {
    /*
     * BETTER - recursion
     * refer STRIVER's video
     * Intuition: if the rest of the list is already reversed, only `head` has to be added at
     *   its end.
     * Approach:
     *   1. An empty list or a single node is already reversed.
     *   2. Reverse everything after `head`. `newHead` is the old last node.
     *   3. `head.next` still points to the second node, which is now the tail of the reversed
     *      part. Make that tail point back to `head`.
     *   4. Set `head.next = null`, because `head` is the new tail.
     * Dry run: head = 1 -> 2 -> 3 -> 4
     *   going down: reverseList(1) -> reverseList(2) -> reverseList(3) -> reverseList(4)
     *   reverseList(4): 4.next is null -> return 4, this is `newHead` all the way up
     *   coming back up:
     *     head=3: 4.next = 3, 3.next = null  ->  4 -> 3         (1 -> 2 -> 3 not yet changed)
     *     head=2: 3.next = 2, 2.next = null  ->  4 -> 3 -> 2    (1 -> 2 not yet changed)
     *     head=1: 2.next = 1, 1.next = null  ->  4 -> 3 -> 2 -> 1
     *   return node 4
     * TC: O(n), one call per node
     * SC: O(n), space of the recursion stack (n calls deep)
     */
    public ListNode reverseList(ListNode head) {
        if (head == null || head.next == null) {
            return head;
        }

        ListNode newHead = reverseList(head.next);
        ListNode temp = head.next;
        temp.next = head;
        head.next = null;

        return newHead;
    }
}
