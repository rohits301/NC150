/*
 * Design Add and Search Words: add words, then search for a word. A '.' in the searched word
 *   matches any one letter. Added words use lowercase English letters.
 * Usage:
 *   WordDictionary obj = new WordDictionary();
 *   obj.addWord(word);
 *   boolean param_2 = obj.search(word);
 * Example: after adding "bad", "dad", "mad": search("pad") -> false, search(".ad") -> true
 * children[ch - 'a'] = the next node for letter ch; `isEnd` = an added word ends at this node.
 */
/*
* Refer NEETCODE
*/
class WordDictionary {
    /*
     * OPTIMAL - trie, with DFS to handle '.'
     * Intuition: a trie matches a word one letter at a time. A '.' does not say which child to
     *   take, so try every child and backtrack if that path fails.
     * Approach:
     *   1. addWord: a normal trie insert, mark the last node with isEnd.
     *   2. search: dfsSearch(word, i, node) asks whether word from index i can be matched
     *      starting at `node`.
     *   3. A letter: go to that child only, if it exists.
     *   4. A '.': try all non-null children and stop at the first one that works.
     *   5. When i reaches the end of the word, the answer is node.isEnd.
     * Dry run: addWord("bad"), addWord("dad"), addWord("mad")      (* = isEnd)
     *     root
     *     |- b - a - d*
     *     |- d - a - d*
     *     `- m - a - d*
     *   search("pad"): root has no child 'p' -> false
     *   search("bad"): b -> a -> d, i = 3 = length, d.isEnd -> true
     *   search(".ad"): i=0 '.', try the children of root in order b, d, m
     *                    b -> 'a' exists -> 'd' exists -> isEnd -> true
     *                  d and m are never tried
     *   search("b.."): b, then '.' takes a, then '.' takes d, d.isEnd -> true
     *   search("b."):  b, then '.' takes a, i = 2 = length, a.isEnd is false -> false
     *   search("..t"): i=0 '.', try b, d, m; each has only the child 'a' for the second '.'
     *                    b -> a -> no child 't' -> false, backtrack
     *                    d -> a -> no child 't' -> false, backtrack
     *                    m -> a -> no child 't' -> false
     *                  -> false
     * TC: L = length of the word, N = number of trie nodes
     *     addWord O(L)
     *     search without '.': O(L)
     *     search with '.': worst case O(min(N, 26^L)), as each '.' branches into up to 26
     *     children but no node is visited twice (each visit loops over 26 slots, a constant).
     *     LeetCode allows at most 2 dots in a search, which limits this to O(26^2 * L).
     * SC: O(N) for the trie, each node has 26 references
     *     addWord adds at most L nodes; search uses O(L) recursion stack
     */

    // private static - restricts direct access, enforces encapsulation
    // Eliminates unnecessary outer class references (stored in the case of non-static
    // member classes), improving memory efficiency
    private static class TrieNode {
        TrieNode[] children;
        boolean isEnd;

        public TrieNode() {
            children = new TrieNode[26];
            isEnd = false;
        }
    }

    private TrieNode root;

    public WordDictionary() {
        root = new TrieNode();
    }

    public void addWord(String word) {
        // insert in trie
        TrieNode node = root;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (node.children[ch - 'a'] == null) {
                node.children[ch - 'a'] = new TrieNode();
            }
            node = node.children[ch - 'a'];
        }
        node.isEnd = true;
    }

    public boolean search(String word) {
        return dfsSearch(word, 0, root);
    }

    private boolean dfsSearch(String word, int i, TrieNode node) {
        // base case
        if (i == word.length()) {
            return node.isEnd; // If at the end of the word, check if it's a valid word
        }

        char ch = word.charAt(i);
        if (ch == '.') {
            // Check all possible children
            for (TrieNode child : node.children) {
                if (child != null && dfsSearch(word, i + 1, child)) {
                    return true; // If any path returns true, the word exists
                }
            }
            return false; // No matching path found
        } else {
            // normal search in trie
            return (node.children[ch - 'a'] != null && dfsSearch(word, i + 1, node.children[ch - 'a']));
        }
    }
}
