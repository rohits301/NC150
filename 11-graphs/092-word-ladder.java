/*
 * Word Ladder: change beginWord into endWord one letter at a time, where every new word must be
 * in wordList. Return the number of words in the shortest such sequence, or 0 if none exists.
 * Example: "hit" -> "cog", wordList = [hot,dot,dog,lot,log,cog] -> 5 (hit hot dot dog cog)
 * N = number of words in wordList, L = word length.
 * `set` holds the words not used yet; `q` holds pairs (word, number of words up to it).
 */
// refer STRIVER Word Ladder - I
class Solution {
    /*
     * OPTIMAL - BFS over words
     * Intuition: words are nodes, and two words are joined if they differ in one letter. BFS
     *   reaches endWord first by the shortest sequence.
     * Approach:
     *   1. Put the words of wordList in a set and start the queue with (beginWord, 1).
     *   2. Poll a word. If it is endWord, return its count.
     *   3. Try all 26 characters for all positions of the word.
     *   4. If the new word exists in the set, queue it and remove it from the set. The set
     *      works as the visited array for word strings.
     *   5. If the queue empties, return 0.
     * Dry run: beginWord = "hit", endWord = "cog", wordList = [hot,dot,dog,lot,log,cog]
     *   set = {hot,dot,dog,lot,log,cog}, queue [(hit,1)]
     *
     *   poll       words found in the set     queue after                set after
     *   (hit,1)    hot                        [(hot,2)]                  {dot,dog,lot,log,cog}
     *   (hot,2)    dot, lot                   [(dot,3),(lot,3)]          {dog,log,cog}
     *   (dot,3)    dog                        [(lot,3),(dog,4)]          {log,cog}
     *   (lot,3)    log                        [(dog,4),(log,4)]          {cog}
     *   (dog,4)    cog                        [(log,4),(cog,5)]          {}
     *   (log,4)    none                       [(cog,5)]                  {}
     *   (cog,5)    equals endWord -> return 5
     * TC: O(26 * N * L^2) = O(N * L^2)
     *     - each word is queued at most once (it is removed from the set when queued)
     *     - for each queued word we try L positions * 26 letters = 26 * L new words
     *     - building and hashing each new word costs O(L), so 26 * L * L per queued word
     * SC: O(N * L), the set and queue hold up to N words of length L
     */
    public class Pair {
        String first;
        int second;

        Pair(String first, int second) {
            this.first = first;
            this.second = second;
        }
    }

    public int ladderLength(String beginWord, String endWord, List<String> wordList) {
        Set<String> set = new HashSet<>();
        for (String word : wordList) {
            set.add(word);
        }

        Queue<Pair> q = new LinkedList<>();
        q.offer(new Pair(beginWord, 1));

        if (set.contains(beginWord)) {
            set.remove(beginWord);
        }

        while (!q.isEmpty()) {
            Pair p = q.poll();
            String word = p.first;
            int count = p.second;

            if (word.equals(endWord)) {
                return count;
            }

            for (int i = 0; i < word.length(); i++) {
                for (char ch = 'a'; ch <= 'z'; ch++) {
                    char[] wordArray = word.toCharArray();
                    wordArray[i] = ch;
                    String modifiedString = new String(wordArray);
                    if (set.contains(modifiedString)) {
                        q.offer(new Pair(modifiedString, count + 1));
                        set.remove(modifiedString);
                    }
                }
            }
        }
        return 0;
    }
}
