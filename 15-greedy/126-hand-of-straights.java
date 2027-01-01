/*
 * Hand of Straights: can the cards in hand[] be split into groups of `groupSize` consecutive
 * values? e.g. groupSize 3: {1,2,3}.
 * Example: hand = [1,2,3,6,2,3,4,7,8], groupSize = 3 -> true: {1,2,3}, {2,3,4}, {6,7,8}
 * n = hand.length, k = groupSize, m = number of distinct card values.
 * If n is not divisible by k, groups cannot be made, so both solutions return false at once.
 * The map is (card -> how many copies are left), which handles duplicates.
 */
// refer LeetCode Editorial
class Solution {
    /*
     * BETTER - greedy with a TreeMap
     * Intuition: the smallest card left can only be the first card of its group. So a group must
     *   start there. Groups need consecutive values, so we want the cards in sorted order, and
     *   duplicates need counting. A TreeMap does both.
     * Approach:
     *   1. Prepare the sorted frequency map: key = hand[i], value = frequency.
     *   2. Until the map is empty, take the smallest card, `currentCard = firstKey()`.
     *   3. Check that currentCard, currentCard + 1, ..., currentCard + k - 1 all exist
     *      (`nextCard = currentCard + i`). If one is missing, return false.
     *   4. Reduce the frequency of each `nextCard` by 1. A card whose frequency becomes 0 is used
     *      up, so remove it from the map.
     *   Notes:
     *   a) TreeMap implements the SortedMap interface. We could declare the variable as SortedMap,
     *      but LC wants me to import it then, so the reference type is TreeMap. This also gives us
     *      `firstKey()` to find the smallest key.
     *   b) Removing is safe because we query the map again on every turn of the while loop. If we
     *      looped over its entries (Map.Entry<>) and removed inside that loop, we would get a
     *      `ConcurrentModificationException`.
     * Dry run: hand = [1,2,3,6,2,3,4,7,8], k = 3
     *   map = {1:1, 2:2, 3:2, 4:1, 6:1, 7:1, 8:1}
     *   firstKey 1: take 1,2,3 -> {2:1, 3:1, 4:1, 6:1, 7:1, 8:1}
     *   firstKey 2: take 2,3,4 -> {6:1, 7:1, 8:1}
     *   firstKey 6: take 6,7,8 -> {}
     *   map is empty -> true
     *
     *   hand = [1,2,2,4], k = 2: map = {1:1, 2:2, 4:1}
     *   firstKey 1: take 1,2 -> {2:1, 4:1}
     *   firstKey 2: take 2, then 3 is missing -> false
     * TC: O(n log m).
     *     Building the map: n inserts, O(log m) each.
     *     firstKey(): called n/k times, O(log m) each.
     *     containsKey, get, put: called for each of the n cards, O(log m) each.
     *     remove: once per distinct value, O(log m).
     *     In the worst case m = n.
     * SC: O(m), the map (O(n) in the worst case)
     */
    public boolean isNStraightHand(int[] hand, int groupSize) {
        int n = hand.length;
        if (n % groupSize != 0) {
            return false;
        }

        TreeMap<Integer, Integer> freqMap = new TreeMap<>();
        for (int ele : hand) {
            freqMap.put(ele, freqMap.getOrDefault(ele, 0) + 1);
        }

        while (!freqMap.isEmpty()) {
            int currentCard = freqMap.firstKey();

            for (int i = 0; i < groupSize; i++) {
                int nextCard = currentCard + i;
                if (!freqMap.containsKey(nextCard)) {
                    return false;
                }

                freqMap.put(nextCard, freqMap.get(nextCard) - 1);

                if (freqMap.get(nextCard) == 0) {
                    freqMap.remove(nextCard);
                }
            }
        }
        return true;
    }
}

// refer LC editorial
class Solution {
    /*
     * OPTIMAL - HashMap, walk back to the start of each sequence
     * Intuition: we do not need to sort. For any card `c`, if `c-1` is still available, then `c-1`
     *   is a better place to start. Walk down from `c` to the smallest `s` such that `s-1` is not
     *   available. A group must start at `s`. This is similar to Longest Consecutive Sequence.
     * Approach:
     *   1. Build the frequency map of all cards.
     *   2. Go through hand[] in its original order. Skip a card whose count is already 0.
     *   3. Walk back: while `startCard - 1` has count > 0, decrement `startCard`.
     *   4. For each `currentProcessHead` from `startCard` up to `card`: while it has copies left,
     *      form a group of k cards starting there.
     *   5. If a required card is missing, return false.
     *   6. Cards are not removed when their count becomes 0. We check
     *      `map.getOrDefault(card, 0) > 0` to see whether a card is available.
     * Dry run: hand = [4,2,3,3,1,2], k = 3
     *   map = {1:1, 2:2, 3:2, 4:1}
     *   card 4: walk back 4 -> 3 -> 2 -> 1 (count of 0 is 0), startCard = 1
     *           head 1: group 1,2,3 -> {1:0, 2:1, 3:1, 4:1}
     *           head 2: group 2,3,4 -> {1:0, 2:0, 3:0, 4:0}
     *           head 3, head 4: count 0, nothing to do
     *   cards 2, 3, 3, 1, 2: count 0 -> skip
     *   return true
     *
     *   hand = [1,2,2,4], k = 2: map = {1:1, 2:2, 4:1}
     *   card 1: head 1: group 1,2 -> {1:0, 2:1, 4:1}
     *   card 2: walk back: 1 has count 0, startCard = 2
     *           head 2: group 2,3: take 2, then 3 is missing -> false
     * TC: O(n) on average. Each of the n cards is used in a group once, and a value that was
     *     walked over is used up in the same step, so it is not walked again. Map operations are
     *     O(1) on average; with many hash collisions Java's HashMap can take O(log m) per
     *     operation, giving O(n log m).
     * SC: O(m), the map
     */
    public boolean isNStraightHand(int[] hand, int groupSize) {
        // If the total number of cards cannot be evenly divided into groups
        // of groupSize, it's impossible to form the straights.
        if (hand.length % groupSize != 0) {
            return false;
        }

        // Use a HashMap to store the frequency of each card.
        Map<Integer, Integer> map = new HashMap<>();
        for (int card : hand) {
            map.put(card, map.getOrDefault(card, 0) + 1);
        }

        // Iterate through each card in the original (potentially unsorted) hand.
        // This loop serves to ensure that every card gets a chance to initiate
        // the process of finding and forming straights from its "true" sequence start.
        for (int card : hand) {
            // If the card we picked from 'hand' has already been completely used up by forming previous groups, we can skip it.
            if (map.getOrDefault(card, 0) == 0) {
                continue;
            }

            // For the current 'card', find the actual smallest starting card ('startCard')
            // of a potential consecutive sequence this 'card' belongs to.
            // This is done by "backtracking" from 'card' as long as 'startCard - 1' exists and is available.
            int startCard = card;
            while (map.getOrDefault(startCard - 1, 0) > 0) {
                startCard--;
            }

            // Now, 'startCard' is the smallest card of the available consecutive sequence that ends at 'card'.
            // The loop `while(currentProcessHead <= card)` iterates from this 'startCard'
            // up to the original 'card' that triggered this search.
            // For each `currentProcessHead` in this range: if it's available, it *must*
            // be the start of new straights because we've established `currentProcessHead - 1` is not available.
            int currentProcessHead = startCard;
            while (currentProcessHead <= card) {
                // As long as there are available instances of 'currentProcessHead',
                // use them to start new straights of 'groupSize'.
                while (map.getOrDefault(currentProcessHead, 0) > 0) {
                    // Attempt to form one straight of 'groupSize' cards
                    // starting from 'currentProcessHead'.
                    for (int nextCardInSequence = currentProcessHead; nextCardInSequence < currentProcessHead + groupSize; nextCardInSequence++) {
                        // Check if the required card for the current straight is available.
                        if (map.getOrDefault(nextCardInSequence, 0) == 0) {
                            // If a card needed for the straight is missing (count is 0),
                            // then we cannot form valid groups.
                            return false;
                        }
                        // Decrement the count of the used card.
                        map.put(nextCardInSequence, map.get(nextCardInSequence) - 1);
                    }
                }
                // Move to the next potential starting card in the identified block.
                currentProcessHead++;
            }
        }

        // If all cards from the hand have been processed and successfully grouped
        // (i.e., all card counts in the map effectively became zero through group formation
        // without returning false earlier), then it's a valid arrangement.
        return true;
    }
}
