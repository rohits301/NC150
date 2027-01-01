/*
 * Group Anagrams: put strings that are anagrams of each other into the same list.
 * Example: ["eat","tea","tan","ate","nat","bat"] -> [[eat,tea,ate], [tan,nat], [bat]]
 * n = strs.length, m = length of the longest string
 * `map` stores key -> strings sharing that key. Anagrams must produce the same key.
 * Strings contain only lowercase English letters.
 */
// refer NEETCODE
class Solution {
    /*
     * BETTER - sorted string as key
     * Intuition: anagrams look identical once sorted.
     * Approach: sort each string, use the result as its key, add the string to that group.
     * Dry run:
     *   "eat" -> "aet": {aet:[eat]}
     *   "tea" -> "aet": {aet:[eat,tea]}
     *   "tan" -> "ant": {aet:[eat,tea], ant:[tan]}
     *   ... and so on; the map values are the answer.
     * TC: O(n * m log m)
     * SC: O(n * m)
     */
    public List<List<String>> groupAnagrams(String[] strs) {
        HashMap<String, List<String>> map = new HashMap<>();

        for (String s : strs) {
            char[] arr = s.toCharArray();
            Arrays.sort(arr); 
            String keyStr = new String(arr);

            map.putIfAbsent(keyStr, new ArrayList<>());
            map.get(keyStr).add(s);
        }
        return new ArrayList<>(map.values());
    }
}

class Solution {
    /*
     * OPTIMAL - letter counts as key
     * Intuition: anagrams have the same count of every letter, so no sorting is needed.
     * Approach:
     *   1. `frequencyArr[0..25]` counts the letters a..z of one string.
     *   2. Turn the 26 counts into a String key. `new String(arr)` uses the contents;
     *      `arr.toString()` would give an object id such as [C@1b6d.
     *   3. Add the string to the group for that key.
     * Dry run:
     *   "eat" -> counts a=1, e=1, t=1 -> new group
     *   "tea" -> same counts          -> same group
     *   "tan" -> a=1, n=1, t=1        -> new group
     * TC: O(n * (m + 26))
     * SC: O(n * (m + 26)) for the strings and keys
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
            
            String key = new String(frequencyArr);             
            List<String> temp = map.getOrDefault(key, new ArrayList<String>());
            temp.add(str);
            map.put(key, temp);
        }
        return new ArrayList<>(map.values());
    }
}
