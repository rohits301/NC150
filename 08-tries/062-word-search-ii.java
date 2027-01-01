/*
 * Word Search II: return every word from `words` that can be spelled on the board by moving
 *   up, down, left or right, using each cell at most once in a word.
 * Example: board = [["o","a","a"],["e","t","h"]], words = ["oat","oath","ate","pea"]
 *   -> ["oat","oath","ate"]
 * m x n = board size.
 * A visited cell is overwritten with '#' and restored while backtracking.
 */
class Solution {
    // refer NEETCODE
    /*
     * BRUTE - search the board once for every word (TLE)
     * Intuition: solve Word Search I separately for each word.
     * Approach:
     *   1. For each word, start a DFS from every cell that holds its first letter.
     *   2. `idx` = the letter of the word we are matching. Stop with false when out of bounds
     *      or the letter differs, and with true when idx reaches the end of the word.
     *   3. Mark the cell '#', try the 4 neighbours, then restore it.
     *   4. Use a set to avoid returning a word more than once when the board has it in several
     *      places, e.g. words ["oa","oaa"] in the board
     *      [["o","a","b","n"],["o","t","a","e"],["a","h","k","r"],["a","f","l","v"]]:
     *      "oa" is found from (0,0) and again from (1,0).
     * Dry run: words = ["oat","oath","ate","pea"]
     *          c0 c1 c2
     *     r0   o  a  a
     *     r1   e  t  h
     *   neighbours are tried in the order up, left, down, right
     *   "oat": only (0,0) has 'o'
     *     (0,0) 'o'   up, left out; down 'e' != 'a'; right (0,1) matches 'a'
     *     (0,1) 'a'   up out; left is '#'; down (1,1) matches 't'
     *     (1,1) 't'   board is  # # a / e # h
     *                 next call has idx = 3 = length -> true      set = {oat}
     *   "oath": same path (0,0) -> (0,1) -> (1,1)
     *     (1,1) 't'   up is '#'; left 'e' != 'h'; down out; right (1,2) matches 'h'
     *     (1,2) 'h'   next call has idx = 4 = length -> true      set = {oat, oath}
     *   "ate": (0,1) and (0,2) have 'a'
     *     from (0,1): up out; left 'o' != 't'; down (1,1) matches 't'
     *                 (1,1): up is '#'; left (1,0) matches 'e' -> true
     *     from (0,2): up out; left 'a' != 't'; down 'h' != 't'; right out -> false
     *                                                             set = {oat, oath, ate}
     *   "pea": no cell has 'p', dfs is never called
     *   answer = oat, oath, ate (a HashSet gives no fixed order)
     * TC: O(w * m*n * 4^L): w = number of words, m*n start cells, L = length of the longest
     *     word, up to 4 choices for each letter.
     *     After the first step the previous cell is '#', so a tighter bound is
     *     O(w * m*n * 3^L).
     * SC: O(L) - recursion stack space, plus O(w) for the set and the answer list
     */
    public List<String> findWords(char[][] board, String[] words) {
        Set<String> set = new HashSet<>();

        for (String word : words) {
            for (int i = 0; i < board.length; i++) {
                for (int j = 0; j < board[0].length; j++) {
                    if (board[i][j] == word.charAt(0) &&
                        dfs(board, i, j, word, 0)) {
                        set.add(word);
                    }
                }
            }
        }
        return new ArrayList<>(set);
    }

    private boolean dfs(char[][] board, int i, int j, String word, int idx) {
        if (idx == word.length()) {
            return true;
        }
        if (i < 0 || j < 0 || i >= board.length || j >= board[0].length
            || board[i][j] != word.charAt(idx)) {
            return false;
        }
        
        boolean res = false;
        char temp = board[i][j];
        board[i][j] = '#';

        res = dfs(board, i - 1, j, word, idx + 1) ||
              dfs(board, i, j - 1, word, idx + 1) ||
              dfs(board, i + 1, j, word, idx + 1) ||
              dfs(board, i, j + 1, word, idx + 1);

        board[i][j] = temp;
        return res;
    }
}

class Solution {
    // refer CodingDecoded and LeetCode discuss
    /*
     * OPTIMAL - put all words in a trie and search the board once
     * Intuition: many words share prefixes. With a trie, one DFS from a cell matches all words
     *   at once, and it stops as soon as no word starts with the letters on the path.
     * Approach:
     *   1. Build a trie of the words. The node where a word ends stores the whole `word`, so
     *      the path does not have to be rebuilt when a word is found.
     *   2. Start a DFS from every cell, with `node` = the trie root.
     *   3. Return if out of bounds, the cell is visited, or `node` has no child for the letter.
     *   4. Move to the child. If it holds a word, add it to `res` and set node.word to null,
     *      so the same word is not added again.
     *   5. Mark the cell '#', explore the 4 neighbours, then restore the letter.
     * Dry run: words = ["oat","oath","ate","pea"]
     *          c0 c1 c2
     *     r0   o  a  a
     *     r1   e  t  h
     *   trie:  root
     *          |- a - t - e (word="ate")
     *          |- o - a - t (word="oat") - h (word="oath")
     *          `- p - e - a (word="pea")
     *   neighbours are tried in the order up, down, left, right
     *   start (0,0) 'o': root has child o
     *     (0,1) 'a': node "oa"
     *       (1,1) 't': node "oat", holds "oat" -> add it, word = null        res = [oat]
     *                  board is  # # a / e # h
     *         left (1,0) 'e': "oat" has no child e -> return
     *         right (1,2) 'h': node "oath", holds "oath" -> add it      res = [oat, oath]
     *       right (0,2) 'a': "oa" has no child a -> return
     *     down (1,0) 'e': "o" has no child e -> return (tried before (0,1))
     *   start (0,1) 'a': root has child a
     *     (1,1) 't': node "at"
     *       (1,0) 'e': node "ate", holds "ate" -> add it          res = [oat, oath, ate]
     *   start (0,2) 'a': neighbours 'h' and 'a' are not children of "a" -> nothing
     *   start (1,0) 'e', (1,1) 't', (1,2) 'h': root has no such child -> return at once
     *   answer = [oat, oath, ate]
     *   Same word twice: board [["a","a"]], words ["a"]. (0,0) adds "a" and clears node.word,
     *   so (0,1) reaches the same node and adds nothing.
     * TC: O(S + m*n * 4^L). w = number of words, L = length of the longest word,
     *     S = total letters in all words (S <= w * L). O(S) is for building the trie.
     *     From each cell the DFS goes at most L deep with up to 4 choices per step. As the
     *     previous cell is '#', a tighter bound for the search is O(m*n * 3^L).
     * SC: O(S) for the trie (each node has 26 references), O(L) recursion stack,
     *     plus the answer list (at most w words)
     */
    private class TrieNode {
        private TrieNode[] children;
        private String word;

        public TrieNode() {
            children = new TrieNode[26];
            // word = null; // not required as this is default for String
        }
    }

    public TrieNode buildTrie(String[] words) {
        TrieNode root = new TrieNode();

        for (String word : words) {
            TrieNode node = root;
            for (char ch : word.toCharArray()) {
                if (node.children[ch - 'a'] == null) {
                    node.children[ch - 'a'] = new TrieNode();
                }
                node = node.children[ch - 'a'];
            }
            node.word = word;
        }
        return root;
    }

    public List<String> findWords(char[][] board, String[] words) {
        TrieNode root = buildTrie(words);
        List<String> res = new ArrayList<>();

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                dfs(i, j, board, root, res);
            }
        }
        return res;
    }
    
    private void dfs(int i, int j, char[][] board, TrieNode node, List<String> res) {
        // Base conditions: Check bounds and visited cells
        if (i < 0 || j < 0 || i >= board.length || j >= board[0].length || board[i][j] == '#') {
            return;
        }

        char ch = board[i][j];
        if (node.children[ch - 'a'] == null){
            return;
        }
        node = node.children[ch - 'a'];

        // If we found a word, add it to result
        if (node.word != null) {
            res.add(node.word);
            node.word = null; // Remove duplicate words
        }

        // Mark as visited
        board[i][j] = '#';

        // Explore in all 4 directions
        dfs(i - 1, j, board, node, res); // Up
        dfs(i + 1, j, board, node, res); // Down
        dfs(i, j - 1, board, node, res); // Left
        dfs(i, j + 1, board, node, res); // Right

        // Restore the board for backtracking
        board[i][j] = ch;
    }
}
