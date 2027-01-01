/*
 * Copy List with Random Pointer: every node has `next` and `random` (any node or null). Return a
 * deep copy: new nodes, linked the same way among themselves.
 * Example: A(7) -> B(13) -> C(11), with A.random = null, B.random = A, C.random = C
 *          -> A'(7) -> B'(13) -> C'(11), with A'.random = null, B'.random = A', C'.random = C'
 * n = number of nodes. A' means the copy of A.
 */
/*
// Definition for a Node.
class Node {
    int val;
    Node next;
    Node random;

    public Node(int val) {
        this.val = val;
        this.next = null;
        this.random = null;
    }
}
*/

class Solution {
    // refer NEETCODE
    /*
     * BRUTE - recursion with a map (described only, not coded)
     * Intuition: copying a node means copying whatever its `next` and `random` point to. A map
     *   (old -> new) makes sure each node is copied only once.
     * Approach:
     *   1. copy(null) is null. If the node is already in the map, return its copy.
     *   2. Else create the copy and put it in the map before recursing, so that a `random`
     *      pointing backwards (or to itself) finds it.
     *   3. copy.next = copy(node.next), then copy.random = copy(node.random).
     * Dry run: A -> B -> C, A.random = null, B.random = A, C.random = C
     *   copy(A): create A', map = {A:A'}
     *     copy(B): create B', map = {A:A', B:B'}
     *       copy(C): create C', map = {A:A', B:B', C:C'}
     *         C'.next = copy(null) = null
     *         C'.random = copy(C) = C' (from the map)
     *       B'.next = C'
     *       B'.random = copy(A) = A' (from the map)
     *     A'.next = B'
     *     A'.random = copy(null) = null
     *   return A'
     * TC: O(n) on average, each node is created once and map lookups are O(1) on average
     * SC: O(n), the map plus the recursion stack
     */
    /*
     * BETTER - iterative, two passes with a HashMap
     * Intuition: if all the new nodes exist first, every `next` and `random` can be looked up.
     * Approach:
     *   1. First pass: create all new nodes and the mapping hashmap: old -> new.
     *   2. Second pass: link next and random pointers for the new nodes.
     *   3. Head of new list = map.get(head).
     *   We insert (null, null) to handle when either `next` or `random` pointers are null for a
     *   node.
     * Dry run: A -> B -> C, A.random = null, B.random = A, C.random = C
     *   first pass: map = {null:null, A:A', B:B', C:C'}
     *   second pass:
     *     temp=A: A'.next = get(B) = B',      A'.random = get(null) = null
     *     temp=B: B'.next = get(C) = C',      B'.random = get(A) = A'
     *     temp=C: C'.next = get(null) = null, C'.random = get(C) = C'
     *   return get(A) = A'
     * TC: O(n) on average, two passes (2n steps) with O(1) average map operations
     * SC: O(n), hashmap of old and new nodes
     */
    public Node copyRandomList(Node head) {
        Map<Node, Node> oldToNew = new HashMap<>();
        oldToNew.put(null, null);

        Node temp = head;
        while(temp != null){
            Node copy = new Node(temp.val);
            oldToNew.put(temp, copy);
            temp = temp.next;
        }

        temp = head;
        while(temp != null){
            Node copy = oldToNew.get(temp);
            copy.next = oldToNew.get(temp.next);
            copy.random = oldToNew.get(temp.random);

            temp = temp.next;
        }
        return oldToNew.get(head);
    }
}

class Solution {
    // Subhesh Bhai code
    /*
     * OPTIMAL - three passes, the copies sit between the original nodes
     * Intuition: if each copy is placed right after its original, then `old.next` is the copy,
     *   and no map is needed.
     * Approach:
     *   1. First pass: make `copy` nodes.
     *      pattern: `old.next = copy` & `copy.next = (original) old.next`
     *   2. Second pass: link the random pointers.
     *      pattern: `copy.random = old.random`'s copy
     *      and `copy = old.next` so,
     *      `old.next.random = old.random.next` (linking)
     *   3. Third pass: separate the old and copy lists, which restores the original.
     * Dry run: A -> B -> C, A.random = null, B.random = A, C.random = C
     *   first pass:  A -> A' -> B -> B' -> C -> C'
     *   second pass:
     *     temp=A: A.random is null  -> A'.random = null
     *     temp=B: B.random = A      -> B'.random = A.next = A'
     *     temp=C: C.random = C      -> C'.random = C.next = C'
     *   third pass (copy list is built after a dummy node):
     *     temp=A: forward=B,    dummy -> A',  A.next = B
     *     temp=B: forward=C,    A' -> B',     B.next = C
     *     temp=C: forward=null, B' -> C',     C.next = null
     *   original: A -> B -> C,  copy: A' -> B' -> C' -> return A'
     * TC: O(n), three passes (3n steps)
     * SC: O(1) extra space, not counting the copied list itself
     */
    public Node copyRandomList(Node head) {
        if(head == null){
            return head;
        }

        // 1. make copy nodes and link in-between the original nodes
        Node temp = head;
        while(temp != null){
            Node forward = temp.next;

            Node copy = new Node(temp.val);
            temp.next = copy;
            copy.next = forward;

            temp = forward;
        }

        // 2. assigning the random ptrs to copy nodes
        temp = head;
        while(temp != null){
            // copy is temp.next
            temp.next.random = (temp.random != null)? temp.random.next : null;

            temp = temp.next.next;
        }

        // 3. restore original list and extract copy list
        temp = head;
        Node dummy = new Node(-1);
        Node copy = dummy;
        while(temp != null){
            Node forward = temp.next.next;

            // for copy list
            copy.next = temp.next;
            copy = copy.next;

            // for original list
            temp.next = forward;
            temp = forward;
        }

        return dummy.next; // new head
    }
}
