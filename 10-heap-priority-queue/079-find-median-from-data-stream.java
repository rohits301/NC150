/*
 * Find Median from Data Stream: addNum(num) adds a number, findMedian() returns the median of all
 * numbers added so far (the middle value, or the average of the two middle values).
 * Example: add 5 -> median 5.0, add 15 -> 10.0, add 1 -> 5.0, add 3 -> 4.0
 * n = number of elements added so far.
 */
class MedianFinder {
    /*
     * BRUTE - keep a sorted list   (by NEETCODE)
     * Intuition: if the list is always sorted, the median is in the middle.
     * Approach:
     *   1. addNum: find the first element larger than num and insert num before it.
     *   2. findMedian: return the middle element, or the average of the two middle ones.
     * Dry run:
     *   call        list           findMedian()
     *   addNum(5)   [5]            5.0
     *   addNum(15)  [5,15]         (5 + 15) / 2 = 10.0
     *   addNum(1)   [1,5,15]       5.0
     *   addNum(3)   [1,3,5,15]     (3 + 5) / 2 = 4.0
     *   addNum(20)  [1,3,5,15,20]  5.0
     * TC: addNum O(n), a linear search and then shifting elements. findMedian O(1).
     *     It can get TLE on large inputs.
     * SC: O(n), the list
     */
    private ArrayList<Integer> list;

    public MedianFinder() {
        list = new ArrayList<>();
    }

    public void addNum(int num) {
        int i = 0;
        while (i < list.size() && num >= list.get(i)) {
            i++;
        }

        // add(index, num) -> takes O(n) time, shifts current element at the index to
        // the right
        list.add(i, num);
    }

    public double findMedian() {
        int n = list.size();
        if (n % 2 == 0) {
            return ((double) list.get((n / 2) - 1) + (double) list.get(n / 2)) / 2;
        }
        return (double) list.get(n / 2);
    }
}

class MedianFinder {
    // refer NEETCODE
    /*
     * OPTIMAL - two heaps
     * Intuition: the median only depends on the largest of the smaller half and the smallest of
     *   the larger half. Two heaps keep exactly these two values on top.
     * Variables: maxHeap = smaller half, minHeap = larger half. Their sizes differ by at most 1.
     * Approach:
     *   1. Offer num to maxHeap.
     *   2. If the top of maxHeap is larger than the top of minHeap, move it to minHeap.
     *   3. If one heap has 2 more elements than the other, move its top across.
     *   4. The median is the top of the bigger heap, or the average of both tops.
     * Dry run: heaps listed top first
     *   call        what happens                               maxHeap   minHeap    median
     *   addNum(5)   offer, minHeap empty                       {5}       {}         5.0
     *   addNum(15)  offer -> {15,5}; sizes 2,0 -> move 15      {5}       {15}       10.0
     *   addNum(1)   offer -> {5,1}; 5 <= 15, sizes 2,1 fine    {5,1}     {15}       5.0
     *   addNum(3)   offer -> {5,3,1}; sizes 3,1 -> move 5      {3,1}     {5,15}     4.0
     *   addNum(20)  offer -> {20,3,1}; 20 > 5 -> move 20       {3,1}     {5,15,20}  5.0
     *               sizes 2,3 fine
     * TC: addNum O(log n), a constant number of offer() and poll() calls. findMedian O(1), only
     *     peek() calls.
     * SC: O(n), both heaps together hold all n numbers
     */
    PriorityQueue<Integer> maxHeap; // to store small numbers
    PriorityQueue<Integer> minHeap; // to store large numbers

    public MedianFinder() {
        maxHeap = new PriorityQueue<>(Collections.reverseOrder());
        minHeap = new PriorityQueue<>();
    }
    
    public void addNum(int num) {
        maxHeap.offer(num);

        // first rebalance to make sure heaps are valid
        // every element in maxHeap should be <= every element in minHeap
        if(!maxHeap.isEmpty() && !minHeap.isEmpty() && 
            maxHeap.peek() > minHeap.peek()){
            
            minHeap.offer(maxHeap.poll());
        }
        // the order of below conditions doesn't matter
        // whichever heap has more elements (difference >= 2)
        // then, rebalance 
        if(maxHeap.size() > minHeap.size() + 1){
            minHeap.offer(maxHeap.poll());
        }
        if(minHeap.size() > maxHeap.size() + 1){
            maxHeap.offer(minHeap.poll());
        }
    }
    
    public double findMedian() {
        // whichever heap has more elements has the median at its peek
        if(maxHeap.size() > minHeap.size()){
            return (double) maxHeap.peek();
        } else if(minHeap.size() > maxHeap.size()){
            return (double) minHeap.peek();
        } else {
            // equal size => even number of elements
            return ((double) maxHeap.peek() + (double) minHeap.peek()) / 2;
        }
    }
}

/**
 * Your MedianFinder object will be instantiated and called as such:
 * MedianFinder obj = new MedianFinder();
 * obj.addNum(num);
 * double param_2 = obj.findMedian();
 */
