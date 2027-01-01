/*
 * Linked List Cycle: return true if following `next` pointers from `head` can reach some node
 * again.
 * Example: 3 -> 2 -> 0 -> -4, where -4 points back to node 2 -> true
 * n = number of nodes.
 */
/**
 * Definition for singly-linked list.
 * class ListNode {
 *     int val;
 *     ListNode next;
 *     ListNode(int x) {
 *         val = x;
 *         next = null;
 *     }
 * }
 */
public class Solution {
    /*
     * BRUTE - remember every visited node in a HashSet
     * Intuition: in a list with a cycle, we come to a node that we have already visited.
     * Approach:
     *   1. Create a HashSet of nodes, not of values, as values can be duplicate.
     *   2. Walk the list. If the node is already in the set, there is a cycle; else add it.
     *   3. Reaching null means there is no cycle.
     * Dry run: 3 -> 2 -> 0 -> -4 -> (back to 2)   (set shows nodes by their values)
     *   temp=3:  not in set -> set = {3}
     *   temp=2:  not in set -> set = {3,2}
     *   temp=0:  not in set -> set = {3,2,0}
     *   temp=-4: not in set -> set = {3,2,0,-4}
     *   temp=2:  already in set -> true
     * TC: O(n) on average, one contains and one add per node, each O(1) on average
     * SC: O(n), the set can hold all n nodes
     */
    public boolean hasCycle(ListNode head) {
        Set<ListNode> set = new HashSet<>();
        ListNode temp = head;

        while(temp != null){
            if(set.contains(temp)){
                return true;
            } else {
                set.add(temp);
                temp = temp.next;
            }
        }
        return false;
    }
}

public class Solution {
    /**
     * OPTIMAL - slow and fast pointers
     * refer STRIVER or Neetcode
     * Intuition: Floyd's Cycle-Finding Algorithm (Tortoise and Hare). Inside a cycle, a pointer
     *   moving 2 steps at a time catches up with a pointer moving 1 step at a time.
     * Approach:
     *   1. Move `slow` by 1 and `fast` by 2. If they meet, there is a cycle.
     *   2. If there is no cycle, the fast pointer will reach the end of the list.
     * Why this works:
     *   If there is a cycle, both pointers end up inside it. Each step, `fast` gets 1 node
     *   closer to `slow`, so it cannot jump over it and they must meet.
     * Dry run: 3 -> 2 -> 0 -> -4 -> (back to 2)
     *   start:  slow=3,  fast=3
     *   step 1: slow=2,  fast=0
     *   step 2: slow=0,  fast=2
     *   step 3: slow=-4, fast=-4  -> same node -> true
     * Dry run without a cycle: 1 -> 2 -> 3
     *   start:  slow=1, fast=1
     *   step 1: slow=2, fast=3
     *   fast.next is null -> stop -> false
     *
     * STARTING POINT of the cycle (follow-up, not coded here):
     *   To find the start of the cycle, you can reset one pointer to the head and move both
     *   pointers one step at a time until they meet again. Why?
     *     a = steps from head to the start of the cycle
     *     b = steps from the start of the cycle to the meeting node
     *     c = length of the cycle
     *   slow walked a + b steps (plus possibly whole loops), and fast walked twice as far. The
     *   difference, which is slow's distance, is a whole number of loops: a + b = m * c.
     *   So a = m * c - b: walking `a` steps from the meeting node ends at the start of the
     *   cycle, just like walking `a` steps from the head.
     *   Mathematical proof: Refer Gemini 2.5 Pro
     * Dry run of the follow-up: same list, a = 1, b = 2, c = 3
     *   meeting node = -4, reset slow to head: slow=3, fast=-4
     *   step 1: slow=2, fast=2 -> same node -> the cycle starts at node 2
     * TC: O(n). `slow` takes at most n steps before the pointers meet, and without a cycle
     *     `fast` reaches the end after about n / 2 steps.
     * SC: O(1), two pointers
     */
    public boolean hasCycle(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;

        while(fast != null && fast.next != null){
            slow = slow.next;
            fast = fast.next.next;

            if(slow == fast){
                return true;
            }
        }
        return false;
    }
}
