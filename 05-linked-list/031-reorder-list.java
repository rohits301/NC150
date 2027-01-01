/*
 * Reorder List: reorder L0, L1, ..., Ln-1 into L0, Ln-1, L1, Ln-2, ... by moving the nodes.
 * Example: 1 -> 2 -> 3 -> 4 -> 5  ->  1 -> 5 -> 2 -> 4 -> 3
 * n = number of nodes (at least 1).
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
     * BRUTE - put the nodes in a list and pick from both ends
     * Intuition:
     *   The idea is to use a list to store all the nodes of the linked list.
     *   Then we can easily reorder the list by alternating between the front
     *   and back of the list.
     * Approach:
     *   1. Traverse the linked list and store each node in a list.
     *   2. Initialize two pointers, `start` at the beginning of the list and `end` at the end.
     *   3. Create a new dummy ListNode to build the reordered list; `curr` is its last node.
     *   4. While `start` is less than or equal to `end`:
     *      a. Set the next of the current node to the node at `start`.
     *      b. Set the next of that start node to the node at `end`. This links the start and
     *         end nodes.
     *      c. Since both nodes are linked, move the current node two steps forward.
     *      d. Move `start` forward and `end` backward.
     *   5. Finally, set the next of the current node to null to terminate the list.
     * Dry run: head = 1 -> 2 -> 3 -> 4 -> 5
     *   nodes = [1,2,3,4,5], curr = dummy
     *   start=0, end=4: dummy -> 1 -> 5            curr = 5
     *   start=1, end=3: 5 -> 2 -> 4                curr = 4
     *   start=2, end=2: 4 -> 3, 3 -> 3 (itself)    curr = 3
     *   start=3 > end=1: stop
     *   curr.next = null removes the self-loop on 3
     *   result = 1 -> 5 -> 2 -> 4 -> 3
     * TC: O(n), one pass to collect the nodes and one to link them
     * SC: O(n), the list of nodes
     */
    public void reorderList(ListNode head) {
        List<ListNode> nodes = new ArrayList<>();
        ListNode temp = head;
        while (temp != null) {
            nodes.add(temp);
            temp = temp.next;
        }

        ListNode curr = new ListNode(-1);
        int start = 0, end = nodes.size() - 1;

        while (start <= end) {
            curr.next = nodes.get(start);
            curr.next.next = nodes.get(end);
            curr = curr.next.next;
            start++;
            end--;
        }
        curr.next = null;
    }
}

class Solution {
    /*
     * OPTIMAL - find the middle, reverse the second half, merge the two halves
     * refer NEETCODE
     * Intuition:
     *   The idea is to find the middle of the linked list, reverse the second half,
     *   and then merge the two halves together.
     * Approach:
     *   1. Use the slow and fast pointer technique to find the middle of the linked list.
     *   2. Reverse the second half of the linked list.
     *   3. Merge the two halves together by alternating nodes from the first half and the
     *      reversed second half.
     *   Note:
     *   a) In this approach, we modify the original linked list in place. Since `fast` starts
     *      at head.next, the second half is never longer than the first half (equal, or one
     *      node shorter), so the merge only has to run while `second` is not null.
     *   b) Edge cases: size = 1 and 2, and odd and even size lists.
     * Dry run (odd size): head = 1 -> 2 -> 3 -> 4 -> 5
     *   find mid: slow=1, fast=2
     *             slow=2, fast=4
     *             slow=3, fast=null -> stop
     *   split:    first half 1 -> 2 -> 3, second half 4 -> 5
     *   reverse:  5 -> 4
     *   merge:    first=1, second=5: 1 -> 5 -> 2
     *             first=2, second=4: 2 -> 4 -> 3
     *             first=3, second=null -> stop
     *   result = 1 -> 5 -> 2 -> 4 -> 3
     * Dry run (even size): head = 1 -> 2 -> 3 -> 4
     *   find mid: slow=1, fast=2  ->  slow=2, fast=4, fast.next is null -> stop
     *   split:    1 -> 2 and 3 -> 4; reverse: 4 -> 3
     *   merge:    first=1, second=4: 1 -> 4 -> 2
     *             first=2, second=3: 2 -> 3 -> null
     *   result = 1 -> 4 -> 2 -> 3
     *   size 1: the second half is empty, nothing changes.
     *   size 2: 1 and 2 are split and merged back as 1 -> 2.
     * TC: O(n), finding the middle, reversing and merging are each one pass
     * SC: O(1), only pointers
     */
    public void reorderList(ListNode head) {
        ListNode slow = head;
        ListNode fast = head.next;

        // find mid of list
        while(fast != null && fast.next != null){
            slow = slow.next;
            fast = fast.next.next;
        }

        ListNode curr = slow.next; // current head for second half of list
        slow.next = null; // break the list into two halves
        ListNode prev = null;

        // Reverse the second half
        while(curr != null){
            ListNode temp = curr.next;
            curr.next = prev;
            prev = curr;
            curr = temp;
        }

        // Merge the two lists
        ListNode first = head;
        ListNode second = prev;

        while(second != null){
            ListNode temp1 = first.next;
            ListNode temp2 = second.next;
            first.next = second;
            second.next = temp1;
            first = temp1;
            second = temp2;
        }
    }
}
