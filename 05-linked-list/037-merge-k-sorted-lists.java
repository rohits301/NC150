/*
 * Merge k Sorted Lists: merge k sorted linked lists into one sorted list.
 * Example: [1->4->5, 1->3->4, 2->6]  ->  1->1->2->3->4->4->5->6
 * k = number of lists, n = length of the longest list, so there are at most n * k nodes.
 * All three approaches relink the input nodes instead of creating new ones.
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
     * BRUTE - merge the lists into the result one by one
     * refer STRIVER's video
     * Intuition: we know how to merge two sorted lists, so repeat that k - 1 times.
     * Approach:
     *   1. Start with the first list as the result.
     *   2. Merge each following list into it (relinking nodes, as in 029).
     * Dry run: lists = [1->4->5, 1->3->4, 2->6]
     *   head = 1->4->5
     *   i=1: merge with 1->3->4 -> head = 1->1->3->4->4->5
     *   i=2: merge with 2->6    -> head = 1->1->2->3->4->4->5->6
     * TC: O(n * k^2). The result grows to 2n, 3n, ..., kn nodes, and each merge walks it, so the
     *     work is at most n * (2 + 3 + ... + k), about n * k * (k + 1) / 2.
     * SC: O(1), only pointers and a dummy node
     */
    public ListNode mergeKLists(ListNode[] lists) {
        if (lists.length == 0) {
            return null;
        }

        ListNode head = lists[0];
        for (int i = 1; i < lists.length; i++) {
            head = mergeTwoSortedLists(head, lists[i]);
        }
        return head;
    }

    private ListNode mergeTwoSortedLists(ListNode list1, ListNode list2) {
        ListNode dummy = new ListNode(-1);
        ListNode temp = dummy;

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
        return dummy.next;
    }
}

class Solution {
    /*
     * BETTER - min heap of the current front nodes
     * refer STRIVER video
     * Intuition: the next node of the answer is the smallest of the k front nodes, and a min
     *   heap gives it quickly.
     * Approach:
     *   1. Put the head of every non-empty list in the heap (ordered by value).
     *   2. Poll the smallest node, link it to the result, and add its next node to the heap.
     *   Note: the empty array is handled first, because PriorityQueue does not accept an initial
     *   capacity of 0.
     * Dry run: lists = [A: 1->4->5, B: 1->3->4, C: 2->6]
     *   (heap contents are written in sorted order; 1A = node with value 1 from list A. Nodes
     *   with equal values can come out in either order.)
     *   start: heap {1A,1B,2C}
     *   poll 1A, add 4A -> heap {1B,2C,4A}   result 1
     *   poll 1B, add 3B -> heap {2C,3B,4A}   result 1,1
     *   poll 2C, add 6C -> heap {3B,4A,6C}   result 1,1,2
     *   poll 3B, add 4B -> heap {4A,4B,6C}   result 1,1,2,3
     *   poll 4A, add 5A -> heap {4B,5A,6C}   result 1,1,2,3,4
     *   poll 4B         -> heap {5A,6C}      result 1,1,2,3,4,4
     *   poll 5A         -> heap {6C}         result 1,1,2,3,4,4,5
     *   poll 6C         -> heap {}           result 1,1,2,3,4,4,5,6
     * TC: O(n * k * log k). Adding the k heads is O(k log k), then each of the at most n * k
     *     nodes is polled once and added at most once, O(log k) each.
     * SC: O(k), the heap holds at most one node per list
     */
    public ListNode mergeKLists(ListNode[] lists) {
        if (lists.length == 0) {
            return null;
        }
        ListNode dummy = new ListNode(-1);
        ListNode temp = dummy;

        // min heap
        PriorityQueue<ListNode> pq = new PriorityQueue<>(lists.length, (a, b) -> a.val - b.val);
        for (int i = 0; i < lists.length; i++) {
            if (lists[i] != null) { // check for case when any list in the array does not have a head
                pq.add(lists[i]);
            }
        }

        while (!pq.isEmpty()) {
            ListNode node = pq.poll();
            temp.next = node;
            temp = temp.next;
            if (node.next != null) {
                pq.add(node.next);
            }
        }
        return dummy.next;
    }
}

class Solution {
    /*
     * BETTER - divide and conquer
     * Intuition: merge the lists in pairs, like merge sort, so a node takes part in about log k
     *   merges instead of up to k.
     * Approach:
     *   1. Split the range of lists [start, end] into two halves and solve each one.
     *   2. Merge the two sorted results. A range with one list is already sorted.
     * Dry run: lists = [A: 1->4->5, B: 1->3->4, C: 2->6]
     *   helper(0,2), mid=1
     *     helper(0,1), mid=0
     *       helper(0,0) = A, helper(1,1) = B
     *       merge(A, B) = 1->1->3->4->4->5
     *     helper(2,2) = C
     *     merge(1->1->3->4->4->5, 2->6) = 1->1->2->3->4->4->5->6
     * TC: O(n * k * log k). There are about log k levels of merging, and each level handles at
     *     most all n * k nodes.
     * SC: O(log k), the recursion depth; the merge itself is iterative
     */
    public ListNode mergeKLists(ListNode[] lists) {
        if (lists == null || lists.length == 0) {
            return null;
        }

        return mergeKSortedListsHelper(lists, 0, lists.length - 1);
    }

    public ListNode mergeKSortedListsHelper(ListNode[] lists, int start, int end) {
        if (start == end) {
            return lists[start];
        }

        int mid = start + (end - start) / 2;
        ListNode left = mergeKSortedListsHelper(lists, start, mid);
        ListNode right = mergeKSortedListsHelper(lists, mid + 1, end);
        return merge(left, right);
    }

    public ListNode merge(ListNode list1, ListNode list2) {
        ListNode dummy = new ListNode(-1);
        ListNode temp = dummy;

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
        return dummy.next;
    }
}
