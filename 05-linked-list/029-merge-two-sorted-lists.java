/*
 * Merge Two Sorted Lists: merge two sorted linked lists into one sorted list.
 * Example: list1 = 1 -> 2 -> 4, list2 = 1 -> 3 -> 4  ->  1 -> 1 -> 2 -> 3 -> 4 -> 4
 * n1, n2 = number of nodes in list1 and list2.
 * A dummy node is placed before the result, so the first node needs no special case. `temp` is
 * the last node of the result so far.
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
     * BETTER - build a new list with copies of the values
     * refer STRIVER video -> Merge Two Sorted Lists | Microsoft | Yahoo | Amazon
     * Intuition: both lists are sorted, so the next smallest value is at the front of one of
     *   them.
     * Approach:
     *   1. Compare the two front values, add a new node with the smaller one (on a tie, take it
     *      from list2), and move forward in that list.
     *   2. When one list is finished, copy the rest of the other one.
     *   3. Return dummy.next. The input lists are not changed.
     * Dry run: list1 = 1 -> 2 -> 4, list2 = 1 -> 3 -> 4
     *   list1     list2     compare          result
     *   1,2,4     1,3,4     1 < 1 no  -> 1   1
     *   1,2,4     3,4       1 < 3 yes -> 1   1,1
     *   2,4       3,4       2 < 3 yes -> 2   1,1,2
     *   4         3,4       4 < 3 no  -> 3   1,1,2,3
     *   4         4         4 < 4 no  -> 4   1,1,2,3,4
     *   4         empty     copy the rest    1,1,2,3,4,4
     * TC: O(n1 + n2), each input node is visited once
     * SC: O(n1 + n2), a new node for every value
     */
    public ListNode mergeTwoLists(ListNode list1, ListNode list2) {
        ListNode dummy = new ListNode(-1); // this handles edge cases
        ListNode temp = dummy;

        while (list1 != null && list2 != null) {
            if (list1.val < list2.val) {
                ListNode node = new ListNode(list1.val);
                temp.next = node;
                temp = temp.next;
                list1 = list1.next;
            } else {
                ListNode node = new ListNode(list2.val);
                temp.next = node;
                temp = temp.next;
                list2 = list2.next;
            }
        }

        while (list1 != null) {
            ListNode node = new ListNode(list1.val);
            temp.next = node;
            temp = temp.next;
            list1 = list1.next;
        }
        while (list2 != null) {
            ListNode node = new ListNode(list2.val);
            temp.next = node;
            temp = temp.next;
            list2 = list2.next;
        }

        return dummy.next;
    }
}

class Solution {
    /*
     * OPTIMAL - relink the existing nodes
     * Intuition: the nodes already exist, so only the `next` pointers have to change.
     * Approach:
     *   1. Link `temp` to the smaller front node (on a tie, the list2 node) and move forward in
     *      that list.
     *   2. When one list is finished, link the whole rest of the other one in one step.
     * Dry run: list1 = a1 -> a2 -> a4, list2 = b1 -> b3 -> b4   (the digit is the value)
     *   compare a1, b1: take b1   result: dummy -> b1
     *   compare a1, b3: take a1   result: dummy -> b1 -> a1
     *   compare a2, b3: take a2   result: dummy -> b1 -> a1 -> a2
     *   compare a4, b3: take b3   result: dummy -> b1 -> a1 -> a2 -> b3
     *   compare a4, b4: take b4   result: dummy -> b1 -> a1 -> a2 -> b3 -> b4
     *   list2 is empty: b4.next = a4
     *   result = 1 -> 1 -> 2 -> 3 -> 4 -> 4
     * TC: O(n1 + n2), each step takes one node
     * SC: O(1), only the dummy node and pointers
     */
    public ListNode mergeTwoLists(ListNode list1, ListNode list2) {
        ListNode dummyNode = new ListNode(-1);
        ListNode temp = dummyNode;

        while (list1 != null && list2 != null) {
            if (list1.val < list2.val) {
                temp.next = list1;
                temp = list1;
                list1 = list1.next;
            } else {
                temp.next = list2;
                temp = list2;
                list2 = list2.next;
            }
        }

        if (list1 != null) {
            temp.next = list1;
        } else {
            temp.next = list2;
        }
        return dummyNode.next;
    }
}
