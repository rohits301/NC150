// refer STRIVER old videos for examples and expln.
/*
 * LRU Cache: a key-value cache of fixed capacity with get(key) and put(key, value). When a new
 * key does not fit, remove the least recently used (LRU) key.
 * Example (capacity 2): put(1,1), put(2,2), get(1) -> 1, put(3,3) removes key 2, get(2) -> -1
 *
 * Requirement -
 *   - maintain the order of use
 *   - at the time of access (get call), the cache order is updated
 *   - a data structure to store key-value pairs => HashMap
 *   - to insert and remove frequently, we need access to the nodes in O(1),
 *     hence a Doubly Linked List
 *   - dummy head and tail nodes are maintained to ease the handling of 0 and 1 length cases
 */
class LRUCache {
    /*
     * OPTIMAL - HashMap + doubly linked list
     * Intuition: a map finds a key's node at once, and a doubly linked list lets us take that
     *   node out and move it to the front without walking the list.
     * Approach:
     *   1. We need a data structure to insert and delete in O(1) and preserve the order of
     *      elements.
     *   2. Another data structure to find the given key in the cache.
     *      Hence, a Map (key -> node) for lookup and a doubly linked list for keeping order,
     *      with insertion and deletion in O(1).
     *   3. The `Node class` is static because it's a self-contained data structure with no
     *      dependency on LRUCache instances, improving memory efficiency and clarity. It avoids
     *      unnecessary links to the outer class.
     *   4. The LRU Cache `map, capacity, head and tail` are set as final.
     *      Final makes sure the references `map, head and tail` cannot be reassigned. So for the
     *      map, `put()` and `remove()` are possible but `new HashMap<>()` cannot be done again;
     *      similarly, `next` and `prev` can be changed for head and tail,
     *      and the value of `capacity` cannot be changed once assigned.
     *   5. Initialize the list with `head` and `tail` as two dummy nodes linked to each other.
     *   6. Insertions happen at `head`, so most recently used is at `head.next` and LRU is at
     *      `tail.prev`.
     *   7. get() -> if key is present, find the node from map, remove it and insert it, as it is
     *      now the most recently used node, so it goes right after `head`.
     *      If key is absent, return -1.
     *   8. put() -> if map has the key, then it is an update operation. Remove the existing node;
     *      a new node replaces it as the most recently used.
     *      Else, if map size has reached the capacity, remove the LRU, it is at `tail.prev`.
     *      Now, insert the new node in the map as well as in the DLL.
     *   9. insert() -> put the (key, Node) pair in map and insert at `head.next`.
     *   10. remove() -> remove the key from map and link the node's previous to the node's next.
     *   Note: a node stores its key as well, so that removing `tail.prev` can also remove the
     *   key from the map.
     * Dry run: LRUCache(2)   (list is shown between head H and tail T, as key=value)
     *   call         list                    map keys   returns
     *   start        H <-> T                 {}
     *   put(1,1)     H <-> 1=1 <-> T         {1}
     *   put(2,2)     H <-> 2=2 <-> 1=1 <-> T {1,2}
     *   get(1)       H <-> 1=1 <-> 2=2 <-> T {1,2}      1
     *   put(3,3)     H <-> 3=3 <-> 1=1 <-> T {1,3}      (full: removed LRU key 2)
     *   get(2)       unchanged               {1,3}      -1
     *   put(4,4)     H <-> 4=4 <-> 3=3 <-> T {3,4}      (full: removed LRU key 1)
     *   get(1)       unchanged               {3,4}      -1
     *   get(3)       H <-> 3=3 <-> 4=4 <-> T {3,4}      3
     *   put(4,40)    H <-> 4=40 <-> 3=3 <-> T {3,4}     (update: nothing else removed)
     *   get(4)       unchanged               {3,4}      40
     * TC: O(1) on average for get, put, insert and remove (a HashMap operation plus a fixed
     *     number of pointer updates). The constructor is O(1).
     * SC: O(capacity), the map and the list hold at most `capacity` entries (plus 2 dummies)
     */
    private static class Node {
        int key;
        int value;
        Node prev;
        Node next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
            this.prev = null;
            this.next = null;
        }
    }

    private final Map<Integer, Node> map;
    private final int capacity;
    private final Node head;
    private final Node tail;

    public LRUCache(int capacity) {
        map = new HashMap<>();
        this.capacity = capacity;
        head = new Node(0, 0); // dummy node
        tail = new Node(0, 0); // dummy node
        head.next = tail;
        tail.prev = head;
    }

    public int get(int key) {
        if (map.containsKey(key)) {
            Node node = map.get(key);
            remove(node);
            insert(node);
            return node.value;
        }
        return -1;
    }

    public void put(int key, int value) {
        if (map.containsKey(key)) {
            remove(map.get(key)); // in case of update
        }

        if (map.size() == capacity) {
            remove(tail.prev); // LRU
        }

        insert(new Node(key, value));
    }

    private void insert(Node node) {
        map.put(node.key, node);
        Node headNext = head.next;
        head.next = node;
        node.next = headNext;
        node.prev = head;
        headNext.prev = node;
    }

    private void remove(Node node) {
        map.remove(node.key);
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }
}

/**
 * Your LRUCache object will be instantiated and called as such:
 * LRUCache obj = new LRUCache(capacity);
 * int param_1 = obj.get(key);
 * obj.put(key,value);
 */
