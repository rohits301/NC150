/*
 * Implement Trie (Prefix Tree): insert a word, search for a whole word, and check whether any
 *   inserted word starts with a given prefix. Words use lowercase English letters.
 * Usage Example:
 *   Trie obj = new Trie();
 *   obj.insert("apple");
 *   boolean param_2 = obj.search("apple");   // Returns true
 *   boolean param_3 = obj.startsWith("app"); // Returns true
 *   boolean param_4 = obj.search("appl");    // Returns false
 * `node` = the trie node reached so far; children[ch - 'a'] = the next node for letter ch;
 * `isEndOfWord` = an inserted word ends at this node.
 */
// refer STRIVER for understanding and NEETCODE for code
class Trie {
    /*
     * OPTIMAL - trie: words with the same prefix share the same path of nodes
     * Intuition: walk one node per letter. Then insert, search and startsWith depend only on
     *   the length of the given word, not on how many words are stored.
     * Approach:
     *   1. insert: follow the letters from the root, create the nodes that are missing, and
     *      mark the last node as the end of a word.
     *   2. search: follow the letters. A missing node -> false. At the end return isEndOfWord.
     *   3. startsWith: the same walk, but reaching the end is enough.
     * Dry run: insert("apple"), insert("app"), insert("ape")      (* = isEndOfWord)
     *   insert("apple"): all 5 nodes a, p, p, l, e are new, e is marked
     *     root - a - p - p - l - e*
     *   search("app") now: the path a, p, p exists, but that p is not marked -> false
     *   insert("app"): a, p, p already exist, nothing is created, the second p is marked
     *     root - a - p - p* - l - e*
     *   insert("ape"): a, p are reused, only e is new under the first p
     *     root
     *     `- a                  root.children[0]    ('a' - 'a' = 0)
     *        `- p               a.children[15]      ('p' - 'a' = 15)
     *           |- e*           p.children[4]       ('e' - 'a' = 4), from "ape"
     *           `- p*           p.children[15]
     *              `- l         p.children[11]      ('l' - 'a' = 11)
     *                 `- e*     l.children[4]
     *   search("apple"):    a, p, p, l, e exist, e is marked       -> true
     *   search("app"):      a, p, p exist, p is marked             -> true
     *   search("appl"):     a, p, p, l exist, l is not marked      -> false
     *   search("apt"):      a, p exist, p has no child 't'         -> false
     *   startsWith("app"):  a, p, p exist                          -> true
     *   startsWith("appl"): a, p, p, l exist                       -> true
     *   startsWith("b"):    root has no child 'b'                  -> false
     * TC: O(n) for each of insert, search and startsWith, n = length of the word or prefix.
     *     One step per letter, and each step is an array lookup.
     * SC: insert - O(n), worst case every letter needs a new node (each node has 26 references)
     *     search, startsWith - O(n) for the copy made by toCharArray(), no new nodes
     *     whole trie - O(N), N = number of nodes, at most 1 + total letters inserted
     */

    /**
     * The TrieNode class represents individual nodes in the Trie.
     * 
     * Why `private static`?
     * ✅ `private` - Ensures encapsulation; the TrieNode is only accessible within Trie.
     * ✅ `static`  - Ensures each TrieNode instance does NOT store an implicit reference to the outer Trie class.
     *                - Without `static`, each TrieNode would hold a reference to the parent Trie, wasting memory.
     *                - This allows efficient memory usage when creating multiple TrieNodes.
     *                - Since JDK 21, javac leaves out this reference when the inner class never
     *                  uses it. `static` still states the intent and works on every version.
     */
    private static class TrieNode {
        // Array to store references to child nodes (26 for lowercase English letters)
        TrieNode[] children; //default-access, package-private
        boolean isEndOfWord;
    
        public TrieNode(){
            children = new TrieNode[26]; // Initializes an array for children nodes
            isEndOfWord = false; // By default, a node is not the end of a word
        }
    }
    
    private TrieNode root; // Root node of the Trie

    public Trie() {
        root = new TrieNode(); // Initializes Trie with an empty root node
    }

    public void insert(String word) {
        TrieNode node = root;
        for (char ch : word.toCharArray()) {
            // If there is no child node for the current character, create one
            if (node.children[ch - 'a'] == null) {
                node.children[ch-'a'] = new TrieNode();
            }
            // Move to the next node
            node = node.children[ch - 'a']; 
        }
        node.isEndOfWord = true; // Marks the last node as the end of the word
    }

    public boolean search(String word) {
        TrieNode node = root;
        for (char ch : word.toCharArray()) {
            // If the character node doesn't exist, word is not present
            if (node.children[ch - 'a'] == null) {
                return false;
            } 
            // Move to the next node
            node = node.children[ch - 'a'];
        }
        // Return true only if this node marks the end of a word
        return node.isEndOfWord;
    }

    // Checks if there is any word in the Trie that starts with the given prefix
    public boolean startsWith(String prefix) {
        TrieNode node = root;
        for (char ch : prefix.toCharArray()) {
            // If the character node doesn't exist, prefix is not present
            if (node.children[ch - 'a'] == null) {
                return false;
            }
            // Move to the next node
            node = node.children[ch - 'a'];
        }
        return true; // If we reached here, prefix exists in the Trie
    }
}
