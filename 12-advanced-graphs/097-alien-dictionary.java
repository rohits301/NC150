/*
 * Alien Dictionary: `words` is sorted by the rules of an unknown alphabet of lowercase letters.
 * Return the letters that appear in `words` in an order that fits, or "" if no order fits.
 * If several orders fit, any one of them is returned.
 * Example: words = ["z","o"] -> "zo"
 * N = total length of all words, V = number of distinct letters (at most 26),
 * E = number of edges (ordering rules), L = length of the longest word.
 */
class Solution {
    // submit on NEETCODE
    // code - NEETCODE
    // STRIVER for explaination
    /*
     * OPTIMAL - build a graph of letters, then topological sort (Kahn's algorithm)
     * Intuition: the first differing letters of two neighbouring words give one rule "a comes
     *   before b". An order that obeys all rules is a topological order. A cycle means none exists.
     * Approach:
     *   1. Add every letter to `adj` (letter -> letters that come after it) and to `indegree`
     *      (number of letters that must come before it).
     *   2. Compare each word with the next one. At the first differing letter add an edge, once.
     *   3. A longer word placed before its own prefix (e.g. "abc", "ab") is invalid -> "".
     *   4. Queue the letters with indegree 0. Take one, append it, and lower its neighbours.
     *   5. If not every letter was appended, there is a cycle -> "".
     * Dry run: words = ["wrt","wrf","er","ett","rftt"]
     *   pair           first difference   edge
     *   wrt , wrf      t / f              t -> f
     *   wrf , er       w / e              w -> e
     *   er  , ett      r / t              r -> t
     *   ett , rftt     e / r              e -> r
     *
     *   graph: w -> e -> r -> t -> f
     *   indegree: {w:0, e:1, r:1, t:1, f:1}
     *   start    q = [w]   res = ""
     *   take w   e -> 0    q = [e]   res = "w"
     *   take e   r -> 0    q = [r]   res = "we"
     *   take r   t -> 0    q = [t]   res = "wer"
     *   take t   f -> 0    q = [f]   res = "wert"
     *   take f             q = []    res = "wertf"   (all 5 letters) -> "wertf"
     *
     *   Cycle: words = ["z","x","z"] gives z -> x and x -> z. Both have indegree 1, the queue
     *   starts empty, res = "" and its length is not 2 -> "".
     * TC: O(N + V + E). Reading all letters is O(N), comparing neighbouring words is O(N),
     *     and the topological sort is O(V + E).
     * SC: O(V + E) for the graph, `indegree` and the queue, plus O(L) for the temporary
     *     substring() copies. V and E are bounded by 26 and 26 * 25.
     */
    public String foreignDictionary(String[] words) {
        Map<Character, Set<Character>> adj = new HashMap<>();
        Map<Character, Integer> indegree = new HashMap<>();

        // initialize
        // since here we don't know, V and K
        for(String w: words){
        for(char ch : w.toCharArray()){
            adj.putIfAbsent(ch, new HashSet<>());
            indegree.putIfAbsent(ch, 0);
        }
        }

        //iterate for each word and populate in graph (adj)
        for(int i=0; i<words.length-1; i++){
            String s1 = words[i];
            String s2 = words[i+1];
            int len = Math.min(s1.length(), s2.length());

            if(s1.length() > s2.length()
               && s1.substring(0, len).equals(s2.substring(0,len))){
                return ""; //invalid, a longer word cannot come before its own prefix
            }

            for(int j=0; j<len; j++){
                if(s1.charAt(j) != s2.charAt(j)){
                    if(!adj.get(s1.charAt(j)).contains(s2.charAt(j))){
                        // add edge
                        adj.get(s1.charAt(j)).add(s2.charAt(j));
                        // increase indegree of s2 as incoming edge there
                        indegree.put(s2.charAt(j), indegree.get(s2.charAt(j))+1);
                    }
                    break;
                }
            }
        }   

        // TOPO SORT
        // KAHN ALGO
        Queue<Character> q = new LinkedList<>();
        for(char ch : indegree.keySet()){
            if(indegree.get(ch) == 0){
                q.offer(ch);
            }
        }

        StringBuilder res = new StringBuilder();
        while(!q.isEmpty()){
            char ch = q.poll();
            res.append(ch);

            for(char nbr: adj.get(ch)){
                indegree.put(nbr, indegree.get(nbr)-1);

                if(indegree.get(nbr) == 0){
                    q.offer(nbr);
                }
            }
        }

        if(res.length() != indegree.size()){
            return "";
        }

        return res.toString();
    }
}
