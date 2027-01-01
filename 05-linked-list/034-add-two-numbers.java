/*
 * Add Two Numbers: two numbers are stored as linked lists, one digit per node, ones digit first.
 * Return their sum in the same form.
 * Example: l1 = 2 -> 4 -> 3 (342), l2 = 5 -> 6 -> 4 (465)  ->  7 -> 0 -> 8 (807)
 * n = length of l1, m = length of l2.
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
    // refer STRIVER
    /**
     * OPTIMAL - add digit by digit with a carry (brute, better and optimal are the same here)
     * Intuition: the lists start at the ones digit, which is the order we add by hand.
     * Approach:
     *   1. Initialize a dummy node to help build the result linked list.
     *   2. Maintain a carry variable to handle sums greater than 9.
     *   3. In each iteration, sum the values of the current nodes of l1 and l2 along with the
     *      carry.
     *   4. Create a new node with the value of `sum % 10` and add it to the result linked list.
     *   5. Update the carry to be `sum / 10`.
     *   6. Move the pointers of l1 and l2 to their next nodes.
     *   7. Continue until both linked lists are fully traversed.
     *   8. If there's any carry left after the last addition, create a new node with that carry
     *      value.
     *   9. Return the next node of the dummy node, which is the head of the result linked list.
     * Dry run: l1 = 2 -> 4 -> 3, l2 = 5 -> 6 -> 4
     *   t1=2, t2=5, carry=0: sum 7  -> node 7, carry 0   result 7
     *   t1=4, t2=6, carry=0: sum 10 -> node 0, carry 1   result 7 -> 0
     *   t1=3, t2=4, carry=1: sum 8  -> node 8, carry 0   result 7 -> 0 -> 8
     *   both null, carry 0 -> 807
     * Dry run (different lengths, last carry): l1 = 9 -> 9 (99), l2 = 1 (1)
     *   t1=9, t2=1,    carry=0: sum 10 -> node 0, carry 1
     *   t1=9, t2=null, carry=1: sum 10 -> node 0, carry 1
     *   both null, carry 1 -> node 1
     *   result 0 -> 0 -> 1 = 100
     * TC: O(max(n, m)), one step per digit of the longer number
     * SC: O(max(n, m)) for the answer list (at most max(n, m) + 1 nodes), O(1) extra
     */
    public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        ListNode dummy = new ListNode(-1);
        ListNode curr = dummy;
        ListNode t1 = l1, t2 = l2; // best practice to avoid changing given pointers
        int carry = 0;

        // traverse until both are empty
        while(t1 != null || t2 != null){
            int sum = carry;

            if(t1 != null){
                sum += t1.val;
                t1 = t1.next;
            }
            if(t2 != null){
                sum += t2.val;
                t2 = t2.next;
            }   

            carry = sum / 10;

            ListNode node = new ListNode(sum % 10);
            curr.next = node;
            curr = curr.next;
        }

        if(carry > 0){
            ListNode node = new ListNode(carry);
            curr.next = node;
            curr = curr.next;
        }

        return dummy.next;
    }
}
