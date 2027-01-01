/*
 * Group Anagrams: put strings that are anagrams of each other into the same list.
 * Example: ["eat","tea","tan","ate","nat","bat"] -> [[eat,tea,ate], [tan,nat], [bat]]
 * `map` stores key -> strings with that key. Anagrams must produce the same key.
 * Strings contain only lowercase English letters.
 */
// refer NEETCODE
class Solution {
    /*
     * BETTER - sorted string as key
     * Intuition: anagrams look the same once their letters are sorted.
     * Approach: sort each string, use the result as its key, and add the string to that group.
     * Dry run: strs = ["eat","tea","tan","ate","nat","bat"]
     *   "eat" -> key "aet": {aet:[eat]}
     *   "tea" -> key "aet": {aet:[eat,tea]}
     *   "tan" -> key "ant": {aet:[eat,tea], ant:[tan]}
     *   "ate" -> key "aet": {aet:[eat,tea,ate], ant:[tan]}
     *   "nat" -> key "ant": {aet:[eat,tea,ate], ant:[tan,nat]}
     *   "bat" -> key "abt": {aet:[eat,tea,ate], ant:[tan,nat], abt:[bat]}
     *   answer = the three lists in the map (their order does not matter)
     * TC: O(n * m log m); n = number of strings, m = length of the longest one.
     *     Each of the n strings is sorted, which costs O(m log m).
     * SC: O(n * m), the map keeps up to n keys and all n strings, each of length up to m
     */
    public List<List<String>> groupAnagrams(String[] strs) {
        HashMap<String, List<String>> map = new HashMap<>();

        for (String s : strs) {
            //sorting the individual string from strs array to get unique key
            char[] arr = s.toCharArray();
            Arrays.sort(arr); 
            String keyStr = new String(arr);

            //For each key, create a new arraylist if it is absent and add string corresponding to key
            map.putIfAbsent(keyStr, new ArrayList<>());
            map.get(keyStr).add(s);
        }
        // map.values() returns a collection, so we use constructor of ArrayList class in Java to create AL with elements in the collection
        return new ArrayList<>(map.values());
    }
}

class Solution {
    /*
     * OPTIMAL - letter counts as key
     * Intuition: anagrams have the same count of every letter, so we don't need to sort.
     * Approach:
     *   1. `frequencyArr[0..25]` counts the letters a..z of one string.
     *   2. Turn the 26 counts into a String and use it as the key.
     *   3. Add the string to the group for that key.
     * Dry run: strs = ["eat","tea","tan","ate","nat","bat"]
     *   (a key is written here as the non-zero counts; the real key has all 26)
     *   "eat" -> a1 e1 t1: new group [eat]
     *   "tea" -> a1 e1 t1: [eat,tea]
     *   "tan" -> a1 n1 t1: new group [tan]
     *   "ate" -> a1 e1 t1: [eat,tea,ate]
     *   "nat" -> a1 n1 t1: [tan,nat]
     *   "bat" -> a1 b1 t1: new group [bat]
     * TC: O(n * m); n = number of strings, m = length of the longest one.
     *     Per string: O(m) to count + O(26) to build and hash the key = O(m + 26).
     *     For n strings that is O(n * (m + 26)), and 26 is a constant.
     * SC: O(n * m). The lists hold n strings of length up to m, and there are up to n keys of
     *     26 chars each: O(n * m + n * 26), and again 26 is a constant.
     */
    public List<List<String>> groupAnagrams(String[] strs) {
        if(strs == null || strs.length == 0){
            return Collections.emptyList();
        }
        Map<String, List<String>> map = new HashMap<>();
        
        for(String str: strs){
            char[] frequencyArr = new char[26];
            for(int i = 0; i < str.length(); i++){
                frequencyArr[str.charAt(i) - 'a']++;
            }
            
            // cannot use `.toString()` because `char[].toString()` calls `Object.toString()`, which returns a memory address-like format ([C@hashcode])
            String key = new String(frequencyArr);             
            List<String> temp = map.getOrDefault(key, new ArrayList<String>());
            temp.add(str);
            map.put(key, temp);
        }
        return new ArrayList<>(map.values());
    }
}
