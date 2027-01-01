/*
 * Reverse Nodes in k-Group: reverse the nodes of the list k at a time. A last group with fewer
 * than k nodes stays as it is.
 * Example: head = 1 -> 2 -> 3 -> 4 -> 5, k = 2  ->  2 -> 1 -> 4 -> 3 -> 5
 * n = number of nodes, 1 <= k <= n.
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
    /*
     * OPTIMAL - cut out one group at a time, reverse it, link it back
     * Intuition: each group is a small list, so it can be reversed with the usual iterative
     *   reversal. We only have to join the reversed groups.
     * Approach:
     *   1. `temp` is the first node of the current group. Find the `kthNode` from it.
     *   2. Save `nextNode`, cut the group after `kthNode`, and reverse it.
     *   3. `kthNode` is the new head of the group and `temp` is its new tail.
     *   4. `prevNode` is the tail of the previous reversed group, so it links with the new head,
     *      that is `kthNode`. For the first group there is no previous tail, so `head` becomes
     *      `kthNode`.
     *   5. If there is no `kthNode`, link the remaining nodes as they are and stop.
     *   Check for size = 0, 1, n.
     * Dry run: head = 1 -> 2 -> 3 -> 4 -> 5, k = 2
     *   temp=1: kthNode=2, nextNode=3, group 1->2 becomes 2->1
     *           temp == head -> head = 2
     *           prevNode=1, temp=3          list: 2->1   (3->4->5 not yet linked)
     *   temp=3: kthNode=4, nextNode=5, group 3->4 becomes 4->3
     *           prevNode.next: 1.next = 4
     *           prevNode=3, temp=5          list: 2->1->4->3   (5 not yet linked)
     *   temp=5: kthNode=null (only 1 node left) -> 3.next = 5, stop
     *   result = 2 -> 1 -> 4 -> 3 -> 5
     * TC: O(n). Finding the kth nodes walks at most n nodes in total, and reversing the groups
     *     walks at most n, so about 2n steps.
     * SC: O(1), only pointers
     */
    public ListNode reverseKGroup(ListNode head, int k) {
        ListNode temp = head;
        ListNode prevNode = null;

        while (temp != null){
            ListNode kthNode = getKthNode(temp, k);

            if(kthNode == null){
                // when there are less than `k` nodes in the list
                if(prevNode != null){
                    // `prevNode` will be null for the very first case
                    // when the initial list itself is less than `k`
                    prevNode.next = temp;
                }
                break;
            }

            ListNode nextNode = kthNode.next;
            kthNode.next = null; // break the connection
            reverse(temp); // returns `head`, but not required as the final `head` is same as `kth Node` in first iteration

            if(temp == head){
                // `temp = head` indicates this is the first iteration
                head = kthNode;
            } else {
                prevNode.next = kthNode;
            }

            prevNode = temp;
            temp = nextNode;
        }

        return head;
    }

    private ListNode getKthNode(ListNode temp, int k){
        k -= 1; // necessary
        while (temp != null && k > 0){
            temp = temp.next;
            k--;
        }
        return temp;
    }

    private ListNode reverse(ListNode head){
        ListNode curr = head, prev = null, temp = null;

        while(curr != null){
            temp = curr.next;
            curr.next = prev;
            prev = curr;
            curr = temp;
        }
        return prev; // new head
    }
}
