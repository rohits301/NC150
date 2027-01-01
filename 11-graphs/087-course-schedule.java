/*
 * Course Schedule: there are numCourses courses, and [ai, bi] means bi must be completed
 * before ai. Can all the courses be finished?
 * Example: numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]] -> true
 * V = numCourses, E = prerequisites.length.
 * `adj.get(x)` lists the courses that need x; `indegree[x]` counts the prerequisites of x that
 * are not completed yet; `q` holds the courses that can be taken now.
 */
class Solution {
    // refer STRIVER
    /*
     * OPTIMAL - BFS topological sort (Kahn's algorithm)
     * Intuition: a course with no pending prerequisite can be taken. Taking it may free other
     *   courses. Courses on a cycle wait for each other and are never freed.
     * Approach:
     *   1. Take an edge from bi to ai, because bi must be completed before ai, and build the
     *      adjacency list.
     *   2. Count the indegree of every course.
     *   3. Queue every course with indegree 0.
     *   4. Poll a course, count it, and reduce the indegree of each course that depends on it.
     *      Queue a course when its indegree reaches 0.
     *   5. All courses can be finished only if the count equals numCourses.
     *   THIS CAN BE USED FOR CYCLE-DETECTION IN A DIRECTED GRAPH
     * Dry run: numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]]
     *   adjacency list ->
     *     0 -> 1,2   (0 must be completed before 1 and 2)
     *     1 -> 3
     *     2 -> 3
     *     3 -> []
     *   indegree[0] = 0, as there is no incoming edge to 0
     *   indegree[1] = 1, indegree[2] = 1, indegree[3] = 2
     *   Since the indegree of 0 is 0, it is processed first, before its neighbors.
     *
     *   step      indegree [0,1,2,3]   queue    count
     *   start     [0,1,1,2]            [0]      0
     *   poll 0    [0,0,0,2]            [1,2]    1
     *   poll 1    [0,0,0,1]            [2]      2
     *   poll 2    [0,0,0,0]            [3]      3
     *   poll 3    [0,0,0,0]            []       4
     *   count = 4 = numCourses -> true   (order taken: 0,1,2,3)
     *
     *   With a cycle: numCourses = 3, prerequisites = [[1,0],[2,1],[1,2]]
     *     edges 0->1, 1->2, 2->1
     *     start     indegree [0,2,1]   queue [0]   count 0
     *     poll 0    indegree [0,1,1]   queue []    count 1
     *     count = 1 != 3 -> false, courses 1 and 2 wait for each other
     * TC: O(V + E), building the graph, then each course is polled once and each edge is used
     *     once
     * SC: O(V + E), the adjacency list holds E edges; `indegree` and the queue are O(V)
     */
    public boolean canFinish(int numCourses, int[][] prerequisites) {
        // If there are no prerequisites, all courses can be completed
        if (prerequisites.length == 0) {
            return true;
        }

        // Step 1: Build the graph (adjacency list) and compute indegrees
        List<List<Integer>> adj = new ArrayList<>();
        int v = numCourses;
        for (int i = 0; i < v; i++) {
            adj.add(new ArrayList<>());
        }

        // Build the graph based on prerequisites
        for (int i = 0; i < prerequisites.length; i++) {
            int ai = prerequisites[i][0];  // course to be taken
            int bi = prerequisites[i][1];  // course to complete before ai
            adj.get(bi).add(ai); // bi must be completed before ai, so we add the edge bi -> ai
        }

        // Step 2: Initialize indegree array (number of prerequisites for each course)
        int[] indegree = new int[v];
        for (int i = 0; i < v; i++) {
            for (int nbr : adj.get(i)) {
                indegree[nbr]++; // Each neighbor (course) gets one additional prerequisite
            }
        }

        // Step 3: Initialize the queue with all courses that have no prerequisites (indegree = 0)
        Queue<Integer> q = new LinkedList<>();
        for (int i = 0; i < v; i++) {
            if (indegree[i] == 0) {
                q.offer(i);  // Add course to queue if it has no prerequisites
            }
        }

        // Step 4: Process courses and update indegree for dependent courses
        int count = 0; // To keep track of the number of courses processed
        while (!q.isEmpty()) {
            int val = q.poll();  // Process course
            count++;  // Increment count of completed courses

            // Process each course that depends on the current course
            for (int nbr : adj.get(val)) {
                indegree[nbr]--; // Reduce indegree as we process the current course
                if (indegree[nbr] == 0) {
                    q.offer(nbr);  // Add the course to queue if it can now be processed (indegree = 0)
                }
            }
        }

        // Step 5: If all courses are processed, return true, else return false (cycle detected)
        // If count equals numCourses, all courses can be finished.
        // If a cycle exists, some courses will always have indegree > 0,
        // preventing them from being added to the queue.
        return (count == v); 
    }
}
