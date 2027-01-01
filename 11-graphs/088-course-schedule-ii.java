/*
 * Course Schedule II: [ai, bi] means bi must be completed before ai. Return an order in which
 * all numCourses courses can be taken, or an empty array if there is none.
 * Example: numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]] -> [0,1,2,3]
 * V = numCourses, E = prerequisites.length.
 * `adj.get(x)` lists the courses that need x; `indegree[x]` counts the prerequisites of x that
 * are not completed yet; `q` holds the courses that can be taken now; `topo` is the order and
 * `idx` the number of courses placed in it.
 */
class Solution {
    // Similar to Course Schedule I
    /*
     * OPTIMAL - BFS topological sort (Kahn's algorithm)
     * Intuition: the order in which Kahn's algorithm polls the courses is a valid order to
     *   take them.
     * Approach:
     *   1. Build the edges bi -> ai and count the indegrees.
     *   2. Queue every course with indegree 0.
     *   3. Poll a course, write it into `topo`, and reduce the indegree of each course that
     *      depends on it. Queue a course when its indegree reaches 0.
     *   4. If not every course was placed, there is a cycle.
     *   NOTE: the code automatically handles an empty prerequisites array. In that case the
     *   indegree of all nodes is 0.
     * Dry run: numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]]
     *   0 -> 1,2     1 -> 3     2 -> 3
     *
     *   step      indegree [0,1,2,3]   queue    topo
     *   start     [0,1,1,2]            [0]      []
     *   poll 0    [0,0,0,2]            [1,2]    [0]
     *   poll 1    [0,0,0,1]            [2]      [0,1]
     *   poll 2    [0,0,0,0]            [3]      [0,1,2]
     *   poll 3    [0,0,0,0]            []       [0,1,2,3]
     *   idx = 4 = V -> return [0,1,2,3]
     *
     *   With a cycle: numCourses = 3, prerequisites = [[1,0],[2,1],[1,2]]
     *     poll 0 -> indegree [0,1,1], queue [], topo [0]
     *     idx = 1 != 3 -> return []
     * TC: O(V + E), each course is polled once and each edge is used once
     * SC: O(V + E), the adjacency list; `indegree`, `topo` and the queue are O(V)
     */

    public int[] findOrder(int numCourses, int[][] prerequisites) {
        List<List<Integer>> adj = new ArrayList<>();
        int v = numCourses;

        // Create adjacency list for each course (node)
        for(int i = 0; i < v; i++) {
            adj.add(new ArrayList<>());
        }

        for(int i = 0; i < prerequisites.length; i++) {
            int ai = prerequisites[i][0];
            int bi = prerequisites[i][1];
            adj.get(bi).add(ai); // bi must be completed before ai
        }

        // Array to store in-degrees (number of prerequisites for each course)
        int[] indegree = new int[v];
        for(int i = 0; i < v; i++) {
            for(int nbr: adj.get(i)) {
                indegree[nbr]++; // Increment indegree for all neighbors
            }
        }

        // Array to store the topological order of courses
        int[] topo = new int[v];
        int idx = 0;

        // Queue for BFS traversal to process courses with no prerequisites (indegree = 0)
        Queue<Integer> q = new LinkedList<>();
        for(int i = 0; i < v; i++) {
            if(indegree[i] == 0) {
                q.offer(i); // Add course to the queue if it has no prerequisites
            }
        }

        // BFS to determine topological order
        while(!q.isEmpty()) {
            int val = q.poll();
            topo[idx++] = val; // Add course to topological order

            // Process all neighbors of the current course
            for(int nbr: adj.get(val)) {
                indegree[nbr]--; // Reduce indegree for each neighbor
                if(indegree[nbr] == 0) {
                    q.offer(nbr); // If indegree becomes 0, it can be processed
                }
            }
        }

        // If we have processed all courses (idx == v), return the topological order
        // If there's a cycle (not all courses were processed), return an empty array
        return (idx == v) ? topo : new int[]{};
    }
}
