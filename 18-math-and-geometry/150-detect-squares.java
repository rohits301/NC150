/*
 * Detect Squares: add(point) stores a point (duplicates count separately). count(point)
 * returns the number of ways to pick 3 stored points that make, with the query point, an
 * axis-aligned square with positive area.
 * Example: add [3,10], [11,2], [3,2];  count([11,10]) -> 1;  count([14,8]) -> 0;
 *          add [11,2];                 count([11,10]) -> 2
 *
 * Shared idea: let (px, py) be the query point and (x, y) a stored point.
 *
 *     (x, py) +-----------+ (px, py)   <- query
 *             |           |
 *             |           |
 *      (x, y) +-----------+ (px, y)
 *     diagonal
 *
 *   - For (px, py) and (x, y) to form a diagonal:
 *       a) |px - x| == |py - y|  (equal sides)
 *       b) x != px && y != py    (not same row/col)
 *   - The other 2 points must be (x, py) and (px, y).
 *   - Total # of such squares = freq(x, y) * freq(x, py) * freq(px, y).
 *     We multiply the three frequencies because each occurrence of the diagonal point can form
 *     a square with every occurrence of the two adjacent points (Cartesian product of the three
 *     sets of points).
 *   - We don't multiply by freq(px, py) because the query point is fixed and not chosen from
 *     the data structure.
 *
 * Shared names: `pointsCount` = map (point -> how many times it was added).
 * Duplicates are handled by storing this frequency.
 * Point is a custom class with equals() and hashCode(), so it can be a map key. A key must not
 * change while it is in the map. (An int[] would be compared by reference.)
 */
// refer NEETCODE
class DetectSquares {
    /*
     * BETTER - keep a list of points and a frequency map
     * Intuition: every square has exactly one corner diagonal to the query, so try every stored
     *   point as that corner and look up the other two.
     * Approach:
     *   1. Maintain both a `pointsList` and a `pointsCount` map.
     *   2. pointsList -> stores all points (including duplicates).
     *   3. pointsCount -> hashmap with key = Point, value = frequency.
     *   add(point): insert the point into both list and map, update its frequency.
     *   count(point): iterate over pointsList to find valid diagonals. freq(x, y) is covered
     *     because a point added k times is visited k times.
     * Dry run: add [3,10], [11,2], [3,2]
     *   pointsList  = [(3,10), (11,2), (3,2)]
     *   pointsCount = {(3,10):1, (11,2):1, (3,2):1}
     *   count([11,10]):
     *     (3,10): |dx|=8, |dy|=0   -> not a diagonal
     *     (11,2): |dx|=0, |dy|=8   -> not a diagonal
     *     (3,2):  |dx|=8, |dy|=8   -> diagonal: freq(11,2)=1 * freq(3,10)=1 -> res = 1
     *     return 1
     *   count([14,8]):
     *     (3,10): 11 and 2, (11,2): 3 and 6, (3,2): 11 and 6 -> no diagonal, return 0
     *   add [11,2]: pointsList = [(3,10), (11,2), (3,2), (11,2)], (11,2):2
     *   count([11,10]): only (3,2) is a diagonal: freq(11,2)=2 * freq(3,10)=1 -> return 2
     * TC: add() O(1) amortized on average, count() O(N) on average; N = number of add() calls,
     *     each step does two map lookups
     * SC: O(N), the list holds every added point and the map every distinct point
     */
    Map<Point, Integer> pointsCount;
    List<Point> pointsList;

    public static class Point {
        private int x;
        private int y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int getX() { return x; }
        public int getY() { return y; }

        public int hashCode() {
            int prime = 31;
            int result = 1;
            result = prime * result + x;
            result = prime * result + y;
            return result;
        }

        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Point)) return false;
            Point other = (Point) obj;
            return x == other.x && y == other.y;
        }
    }

    public DetectSquares() {
        pointsCount = new HashMap<>();
        pointsList = new ArrayList<>();
    }

    public void add(int[] point) {
        Point pt = new Point(point[0], point[1]);
        pointsList.add(pt);
        pointsCount.put(pt, pointsCount.getOrDefault(pt, 0) + 1);
    }

    public int count(int[] point) {
        int res = 0;
        int px = point[0], py = point[1];

        for (Point pt : pointsList) {
            int x = pt.getX(), y = pt.getY();

            // check diagonal condition
            if (Math.abs(px - x) != Math.abs(py - y) ||
                (x == px) || 
                (y == py)) {
                continue;
            }

            // freq(x, y) is implicitly handled by iteration over list
            res += (pointsCount.getOrDefault(new Point(px, y), 0) *
                    pointsCount.getOrDefault(new Point(x, py), 0));
        }
        return res;
    }
}

// refer NEETCODE
class DetectSquares {
    /*
     * OPTIMAL - frequency map only
     * Intuition: we don't need pointsList, since pointsCount already tracks frequencies.
     * Approach:
     *   add(point): insert the point into the map and update its frequency.
     *   count(point): same diagonal logic as above, but iterate over the keys of pointsCount
     *     and multiply by freq(x, y) from the map (since the list is gone):
     *       res += freq(x, y) * freq(x, py) * freq(px, y)
     * Benefit:
     *   - Saves space (no list).
     *   - Iterating over the map visits a repeated point only once.
     * Dry run: add [3,10], [11,2], [3,2], [11,2], [3,2]
     *   pointsCount = {(3,10):1, (11,2):2, (3,2):2}
     *   count([11,10]):   (the order of the keys does not matter)
     *     (3,10): |dx|=8, |dy|=0 -> skip
     *     (11,2): |dx|=0, |dy|=8 -> skip
     *     (3,2):  |dx|=8, |dy|=8 -> countPt = 2
     *             count1 = freq(3,10) = 1      (x, py)
     *             count2 = freq(11,2) = 2      (px, y)
     *             res += 2 * (1 * 2) = 4
     *     return 4
     * TC: add() O(1) on average, count() O(P) on average; P = number of distinct points
     * SC: O(P), only the map is used
     */
    Map<Point, Integer> pointsCount;

    public static class Point {
        private int x;
        private int y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int getX() { return x; }
        public int getY() { return y; }

        public int hashCode() {
            int prime = 31;
            int result = 1;
            result = prime * result + x;
            result = prime * result + y;
            return result;
        }

        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Point)) return false;
            Point other = (Point) obj;
            return x == other.x && y == other.y;
        }
    }

    public DetectSquares() {
        pointsCount = new HashMap<>();
    }

    public void add(int[] point) {
        Point pt = new Point(point[0], point[1]);
        pointsCount.put(pt, pointsCount.getOrDefault(pt, 0) + 1);
    }

    public int count(int[] point) {
        int res = 0;
        int px = point[0], py = point[1];

        for (Point key : pointsCount.keySet()) {
            int x = key.getX(), y = key.getY();
            int countPt = pointsCount.get(key);

            // check diagonal condition
            if (Math.abs(px - x) != Math.abs(py - y) ||
                (x == px) || (y == py)) {
                continue;
            }

            int count1 = pointsCount.getOrDefault(new Point(x, py), 0);
            int count2 = pointsCount.getOrDefault(new Point(px, y), 0);

            res += (countPt) * (count1 * count2);
        }
        return res;
    }
}

/**
 * Your DetectSquares object will be instantiated and called as such:
 * DetectSquares obj = new DetectSquares();
 * obj.add(point);
 * int param_2 = obj.count(point);
 */
