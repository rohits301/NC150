/*
 * Happy Number: replace n by the sum of the squares of its digits, again and again.
 * n is happy if this reaches 1. Otherwise it goes round a cycle that does not contain 1.
 * Example: n = 19 -> true:  19 -> 82 -> 68 -> 100 -> 1
 *          n = 2  -> false: 2 -> 4 -> 16 -> 37 -> 58 -> 89 -> 145 -> 42 -> 20 -> 4 (cycle)
 * n = the input number. sumOfSquares(n) = sum of the squares of its digits (base 10).
 *
 * Why log n in the bounds: one sumOfSquares(n) call loops once per digit, O(log n).
 * For an int it returns at most 730 (for 1999999999), so all later calls work on small
 * numbers and there are only a few of them.
 */
// refer NEETCODE
class Solution {
    /*
     * BRUTE - remember every number in a HashSet
     * Intuition: either we reach 1, or some number comes back and we are in a cycle.
     * Approach:
     *   1. Similar to LinkedList cycle detection, we use a hashset.
     *   2. It keeps track of visited numbers; if a number is visited again, it indicates a cycle.
     *   3. If `temp == 1`, then it is a Happy Number.
     * Dry run: n = 19
     *   temp=19:  visited {19}             -> next 1+81 = 82
     *   temp=82:  visited {19,82}          -> next 64+4 = 68
     *   temp=68:  visited {19,82,68}       -> next 36+64 = 100
     *   temp=100: visited {19,82,68,100}   -> next 1 -> return true
     * Dry run: n = 2
     *   temp takes 2, 4, 16, 37, 58, 89, 145, 42, 20, each added to visited
     *   visited {2,4,16,37,58,89,145,42,20}, temp=20 -> next 4
     *   4 is already in visited: stop the loop, return false
     * TC: O(log n), the first digit sum costs O(log n), the rest is a small bounded number of steps
     * SC: O(log n) as an upper bound. For an int input the set never holds more than about
     *     20 numbers, so it is effectively O(1).
     */
    public boolean isHappy(int n) {
        Set<Integer> visited = new HashSet<>();
        int temp = n;

        while(!visited.contains(temp)){
            visited.add(temp);
            temp = sumOfSquares(temp);
            if(temp == 1){
                return true;
            }
        } 
        return false;
    }

    private int sumOfSquares(int n){
        int sum = 0;

        while(n > 0){
            int digit = n % 10;
            sum += (digit) * (digit);
            n = n / 10;
        }
        return sum;
    }
}

class Solution {
    /*
     * BETTER - Floyd's cycle detection (Tortoise and Hare)
     * Intuition: the numbers form a linked list, so we can find the cycle without a set.
     * Approach:
     *   1. Similar to LinkedList cycle detection, we can optimize by using Floyd cycle detection.
     *   2. Hence, when `slow == fast`, this means a cycle.
     *   3. Here, the linked list nodes are n, n1=sumOfSquares(n), n2=sumOfSquares(n1) ...
     *   4. We generate the list as we go and move slow and fast using Floyd's Tortoise and Hare
     *      algorithm: slow by one step, fast by two.
     *   5. Code - always exit when `slow == fast`.
     *   6. But it can happen that both are equal to 1, indicating a happy number (1 -> 1 is a
     *      cycle of length one). Hence, before returning whether happy, we check if `fast == 1`.
     *   NOTE: we start with `fast = sumOfSquares(n)` because if slow and fast were initially
     *   equal, the loop would not run at all.
     * Dry run: n = 19    list: 19 -> 82 -> 68 -> 100 -> 1 -> 1 -> ...
     *   start:  slow=19,  fast=82
     *   step 1: slow=82,  fast=100
     *   step 2: slow=68,  fast=1
     *   step 3: slow=100, fast=1
     *   step 4: slow=1,   fast=1    -> slow == fast, fast == 1 -> true
     * Dry run: n = 2     list: 2 -> 4 -> 16 -> 37 -> 58 -> 89 -> 145 -> 42 -> 20
     *                               ^                                        |
     *                               +----------------------------------------+
     *   start:  slow=2,   fast=4
     *   step 1: slow=4,   fast=37
     *   step 2: slow=16,  fast=89
     *   step 3: slow=37,  fast=42
     *   step 4: slow=58,  fast=4
     *   step 5: slow=89,  fast=37
     *   step 6: slow=145, fast=89
     *   step 7: slow=42,  fast=42   -> slow == fast, fast != 1 -> false
     * TC: O(log n), the first digit sum costs O(log n), the rest is a small bounded number of steps
     * SC: O(1), no need of a set
     */
    public boolean isHappy(int n) {
        int slow = n, fast = sumOfSquares(n);

        while(slow != fast){
            fast = sumOfSquares(fast);
            fast = sumOfSquares(fast);
            slow = sumOfSquares(slow);
        } 
        return (fast == 1);
    }

    private int sumOfSquares(int n){
        int sum = 0;

        while(n > 0){
            int digit = n % 10;
            sum += (digit) * (digit);
            n = n / 10;
        }
        return sum;
    }
}

/*
 * using BRENT CYCLE DETECTION
 * I WILL AVOID THIS FOR INTERVIEWS BECAUSE OF COMPLEXITY (it is harder to explain)
 */
class Solution {
    /*
     * OPTIMAL - Brent's cycle detection
     * Intuition: Brent's algorithm detects cycles in sequences, like Floyd's Tortoise and Hare,
     *   but usually calls sumOfSquares fewer times. It suits problems like Happy Number, where we
     *   repeatedly transform a number and want to know if we enter a cycle (not happy) or
     *   reach 1 (happy).
     * Approach:
     *   1. Initialize two pointers: slow and fast. Slow starts at n, fast at sumOfSquares(n).
     *   2. Use two variables: `power` (how long slow waits before it moves) and `length`
     *      (number of steps fast has taken since slow last moved).
     *   3. When length equals power, move slow to fast, double power, and reset length.
     *   4. Move fast forward one step, incrementing length.
     *   5. If slow meets fast, a cycle is detected.
     *   6. A happy number reaches 1, and 1 -> 1 is a cycle, so return `fast == 1`.
     * When to use:
     *   - Use Brent's algorithm when you want O(1) space and potentially fewer steps than Floyd's.
     *   - Useful for cycle detection in functional graphs or repeated transformations.
     * Why it works:
     *   - Slow stays still while fast walks up to `power` steps. Once slow is inside the cycle
     *     and `power` is at least the cycle length, fast comes back to slow.
     * Dry run: n = 19    list: 19 -> 82 -> 68 -> 100 -> 1 -> 1 -> ...
     *   start: slow=19, fast=82, power=1, length=1
     *   length == power: slow=82, power=2, length=0
     *     fast=68  (length 1), fast=100 (length 2)
     *   length == power: slow=100, power=4, length=0
     *     fast=1, 1, 1, 1 (length 1 to 4), none equals slow=100
     *   length == power: slow=1, power=8, length=0
     *     fast=1   (length 1) -> slow == fast == 1 -> true
     *   8 sumOfSquares calls in total (Floyd needs 13 here)
     * Dry run: n = 2     cycle: 4,16,37,58,89,145,42,20 (length 8)
     *   start: slow=2, fast=4, power=1, length=1
     *   length == power: slow=4,  power=2, length=0:  fast=16, 37
     *   length == power: slow=37, power=4, length=0:  fast=58, 89, 145, 42
     *   length == power: slow=42, power=8, length=0:  fast=20, 4, 16, 37, 58, 89, 145, 42
     *   slow == fast == 42, fast != 1 -> false
     *   15 sumOfSquares calls in total (Floyd needs 22 here)
     * TC: O(log n), the first digit sum costs O(log n), the rest is a small bounded number of steps
     * SC: O(1)
     */
    public boolean isHappy(int n) {
        int power = 1, length = 1;
        int slow = n, fast = sumOfSquares(n);

        while (slow != fast) {
            if (power == length) {
                slow = fast;
                power <<= 1; // double the power
                length = 0;
            }
            fast = sumOfSquares(fast);
            length++;
        }
        return fast == 1;
    }

    private int sumOfSquares(int n) {
        int sum = 0;
        while (n > 0) {
            int digit = n % 10;
            sum += digit * digit;
            n /= 10;
        }
        return sum;
    }
}
