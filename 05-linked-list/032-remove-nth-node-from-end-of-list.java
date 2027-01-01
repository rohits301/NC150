/*
 * Remove Nth Node From End of List: remove the n-th node counted from the end, return the head.
 * Example: head = 1 -> 2 -> 3 -> 4 -> 5, n = 2  ->  1 -> 2 -> 3 -> 5
 * len = number of nodes, 1 <= n <= len.
 */
/**
 * Definition for singly-linked list.
 * public class ListNode {
 * int val;
 * ListNode next;
 * ListNode() {}
 * ListNode(int val) { this.val = val; }
 * ListNode(int val, ListNode next) { this.val = val; this.next = next; }
 * }
 */
class Solution {
    /*
     * BRUTE - count the length first
     * Intuition: the n-th node from the end is node number len - n + 1 from the start, so we
     *   need the node just before it, number len - n.
     * Approach:
     *   1. Find the length of the linked list.
     *   2. If n is equal to the length, return head.next (deleting the head).
     *   3. Traverse to the (len - n)th node and adjust pointers to skip the nth node from the
     *      end.
     *   4. Return the modified head.
     * Dry run: head = 1 -> 2 -> 3 -> 4 -> 5, n = 2
     *   len = 5, n != len, counter = 5 - 2 = 3
     *   temp=1: counter = 2
     *   temp=2: counter = 1
     *   temp=3: counter = 0 -> stop here
     *   3.next = 5  ->  1 -> 2 -> 3 -> 5
     * Dry run (remove the head): same list, n = 5
     *   len = 5 = n -> return head.next = 2 -> 3 -> 4 -> 5
     * TC: O(len), one pass to count and at most one more to reach the node
     * SC: O(1)
     */
    public ListNode removeNthFromEnd(ListNode head, int n) {
        int len = 0;
        ListNode temp = head;
        while (temp != null) {
            len++;
            temp = temp.next;
        }
        // deletion of head - case
        if (len == n) {
            ListNode newHead = head.next;
            return newHead;
        }

        int counter = len - n;
        temp = head;
        while (temp != null) {
            counter--;
            if (counter == 0) {
                break;
            }
            temp = temp.next;
        }
        temp.next = temp.next.next;
        return head;
    }
}

class Solution {
    /*
     * OPTIMAL - two pointers n nodes apart, one pass
     * refer STRIVER, both STRIVER and Neetcode have similar approach
     * Intuition:
     *   Maintain a gap of n nodes between the fast and slow pointers.
     *   When the fast pointer reaches the last node, the slow pointer is at the node just
     *   before the one we want to remove.
     * Approach:
     *   1. Use two pointers, fast and slow.
     *   2. Move the fast pointer n steps ahead.
     *   3. If fast is null after moving, it means we need to remove the head.
     *   4. Move both pointers until fast reaches the last node of the list.
     *   5. Adjust the slow pointer's next to skip the nth node from the end.
     *   6. Return the modified head.
     * Dry run: head = 1 -> 2 -> 3 -> 4 -> 5, n = 2
     *   move fast 2 steps: slow=1, fast=3
     *   fast.next=4:       slow=2, fast=4
     *   fast.next=5:       slow=3, fast=5
     *   fast.next is null -> stop
     *   slow.next = 5  ->  1 -> 2 -> 3 -> 5
     * Dry run (remove the head): same list, n = 5
     *   move fast 5 steps: fast = null -> return head.next = 2 -> 3 -> 4 -> 5
     * TC: O(len), `fast` walks the list once and `slow` follows behind
     * SC: O(1), two pointers
     */
    public ListNode removeNthFromEnd(ListNode head, int n) {
        ListNode fast = head;
        ListNode slow = head;
        for (int i = 0; i < n; i++) {
            fast = fast.next;
        }

        if (fast == null) {
            return head.next;
        }

        while (fast.next != null) {
            slow = slow.next;
            fast = fast.next;
        }
        slow.next = slow.next.next;
        return head;
    }
}
