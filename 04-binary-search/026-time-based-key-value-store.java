/*
 * Time Based Key-Value Store: design TimeMap.
 *   set(key, value, timestamp) stores the value for the key at that time.
 *   get(key, timestamp) returns the value with the largest stored time <= timestamp,
 *   or "" if there is none.
 * The timestamps given to set() are strictly increasing (from the problem).
 * Example: set("foo","bar",1), set("foo","bar2",4)
 *          get("foo",3) -> "bar", get("foo",5) -> "bar2", get("foo",0) -> ""
 * Both approaches keep `map` (key -> list of (timestamp, value) pairs). Timestamps only
 * increase, so every list is already sorted by timestamp.
 * n = number of set() calls in total, k = number of pairs stored for one key.
 * Hashing a key also costs O(key length), which is at most 100, so it is treated as O(1).
 */
// refer NEETCODE
class TimeMap {
    /*
     * BRUTE - linear search for the values in the list of pairs (TLE)
     * Intuition: we need pairs (timestamp, value) for each key, and get() can scan them all.
     * Approach:
     *   1. set(): append the pair to the list of the key.
     *   2. get(): go through the list, and every time a pair has time <= timestamp, save its
     *      value in `res`. The list is sorted, so the last one saved has the largest time.
     * Dry run:
     *   set("foo","bar",1)   map: foo -> [(1,bar)]
     *   set("foo","bar2",4)  map: foo -> [(1,bar), (4,bar2)]
     *   set("foo","baz",9)   map: foo -> [(1,bar), (4,bar2), (9,baz)]
     *   get("foo",5)
     *     (1,bar):  1 <= 5 yes -> res = "bar"
     *     (4,bar2): 4 <= 5 yes -> res = "bar2"
     *     (9,baz):  9 <= 5 no
     *     return "bar2"
     *   get("foo",0): no pair has time <= 0 -> return ""
     *   get("abc",5): key not in map          -> return ""
     * TC: set O(1) on average (amortised for the list append)
     *     get O(k), the whole list of the key is scanned
     * SC: O(n), every pair is stored once
     */

    Map<String, List<Pair>> map;

    public TimeMap() {
        map = new HashMap<>();
    }
    
    public void set(String key, String value, int timestamp) {
        if (!map.containsKey(key)) {
            map.put(key, new ArrayList<>());
        }
        map.get(key).add(new Pair(timestamp, value));
    }
    
    public String get(String key, int timestamp) {
        String res = "";
        if(!map.containsKey(key)){
            return res;
        }

        // Linear Search for values
        List<Pair> values = map.get(key);
        for(Pair p: values){
            if(p.getTime() <= timestamp){
                res = p.getValue();
            }
        }
        return res;
    }

    static class Pair {
        int time;
        String value;

        Pair(int time, String value){
            this.time = time;
            this.value = value;
        }

        private int getTime(){
            return this.time;
        }

        private String getValue(){
            return this.value;
        }
    }
}

class TimeMap {
    /*
     * OPTIMAL - binary search on the timestamps of the key
     * Intuition: we can binary search the value as timestamps are always strictly increasing as
     *   per the question.
     * Approach:
     *   1. We want a data structure to store a Pair object for a key. And there can be many pairs
     *      for a key, so `List<Pair>`.
     *   2. At the time of get(), for a key, its list of pairs is sorted by timestamp.
     *   3. So, we can binary search for `midPair.timestamp <= timestamp`.
     *   4. We want the floor: the largest `midPair.timestamp` that satisfies
     *      `midPair.timestamp <= timestamp`. Hence,
     *      if the condition is true, save the value in `ans` and shift to greater values that may
     *      still satisfy the condition, so shift `lo`.
     *      if the condition is false, we shift to smaller values, so shift `hi`.
     * Dry run:
     *   set("foo","bar",1), set("foo","bar2",4), set("foo","baz",9)
     *   map: foo -> index:  0        1         2
     *                       (1,bar)  (4,bar2)  (9,baz)
     *
     *   get("foo",5), ans = ""
     *     lo  hi  mid  midPair    what next
     *      0   2   1   (4,bar2)   4 <= 5, ans = "bar2", lo = 2
     *      2   2   2   (9,baz)    9 > 5,  hi = 1
     *     Now lo (2) > hi (1), return "bar2".
     *
     *   get("foo",0), ans = ""
     *     lo  hi  mid  midPair    what next
     *      0   2   1   (4,bar2)   4 > 0, hi = 0
     *      0   0   0   (1,bar)    1 > 0, hi = -1
     *     Now lo (0) > hi (-1), return "".
     *
     *   get("abc",5): key not in map -> return ""
     * TC: set O(1) on average (amortised for the list append)
     *     get O(log k), binary search over the pairs of that key
     * SC: O(n), every pair is stored once
     */

    Map<String, List<Pair>> map;

    public TimeMap() {
        map = new HashMap<>();
    }

    public void set(String key, String value, int timestamp) {
        List<Pair> pairList = map.getOrDefault(key, new ArrayList<>());
        pairList.add(new Pair(value, timestamp));
        map.put(key, pairList);
    }

    public String get(String key, int timestamp) {
        String ans = "";
        if (!map.containsKey(key)) {
            return ans;
        }
        
        // binary search the value in pairList
        List<Pair> pairList = map.get(key);
        int lo = 0, hi = pairList.size() - 1;
        // find floor for timestamp
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            Pair midPair = pairList.get(mid);
            
            if (midPair.timestamp <= timestamp) {
                ans = midPair.value;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return ans;
    }
    
    class Pair {
        String value;
        int timestamp;
    
        Pair(String value, int timestamp) {
            this.value = value;
            this.timestamp = timestamp;
        }
    }
}

/**
 * Your TimeMap object will be instantiated and called as such:
 * TimeMap obj = new TimeMap();
 * obj.set(key,value,timestamp);
 * String param_2 = obj.get(key,timestamp);
 */
