// refer STRIVER Word Ladder - I
// T: O(26 * N * L^2) = O(N * L^2); N = words in wordList, L = word length
//    - each word is queued at most once (it is removed from the set when queued)
//    - for each queued word we try L positions * 26 letters = 26 * L new words
//    - building and hashing each new word costs O(L), so 26 * L * L per queued word
// S: O(N * L); the set and queue hold up to N words of length L
// BFS
// trying all 26 characters for all positions of the word
// if they exist in the set
// set works as visited array for word strings
class Solution {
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
