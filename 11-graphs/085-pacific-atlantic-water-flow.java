/*
 * Pacific Atlantic Water Flow: water flows from a cell to a neighbour of the same or lower
 * height. The Pacific touches the top and left edges, the Atlantic the bottom and right edges.
 * Return the cells from which water can reach both.
 * Example: heights = [[1,2,3],[8,9,4],[7,6,5]] -> every cell except (0,0) and (0,1)
 * m = number of rows, n = number of columns.
 * `pac[i][j]` / `atl[i][j]` = water from (i,j) can reach the Pacific / Atlantic.
 */
class Solution {
    private final int[][] directions = { { -1, 0 }, { 0, 1 }, { 1, 0 }, { 0, -1 } };
    
    // refer NEETCODE
    /*
     * OPTIMAL - DFS from each ocean, walking uphill
     * Intuition: instead of following water down from every cell, start at the ocean edges and
     *   go backwards. The first row and first column reach the Pacific; the last row and last
     *   column reach the Atlantic. A cell found from both sides is in the answer.
     * Approach:
     *   1. Run dfs from every top and left cell, marking `pac`.
     *   2. Run dfs from every bottom and right cell, marking `atl`.
     *   3. The dfs moves to a neighbor only if it is not marked and not lower.
     *   4. Collect the cells marked in both.
     * Dry run: heights =  row 0:  1 2 3
     *                     row 1:  8 9 4
     *                     row 2:  7 6 5
     *   Pacific, from the top row and left column (P = marked):
     *     (1,0)=8, (2,0)=7, and the top row 1, 2, 3 are starting cells
     *     from 8: up to 9. From 3: down to 4 -> 5 -> 6
     *        P P P
     *        P P P
     *        P P P
     *   Atlantic, from the bottom row and right column (A = marked):
     *     (2,0)=7, (2,1)=6, (2,2)=5, (1,2)=4, (0,2)=3 are starting cells
     *     from 7: up to 8 -> 9
     *     from (0,2)=3: left neighbour is 2 < 3, so water at 2 cannot flow to 3 -> stop
     *        . . A
     *        A A A
     *        A A A
     *   both -> [0,2], [1,0], [1,1], [1,2], [2,0], [2,1], [2,2]
     * TC: O(m*n), each cell is marked at most once per ocean
     * SC: O(m*n), `pac`, `atl` and the recursion stack
     */
    public List<List<Integer>> pacificAtlantic(int[][] heights) {
        List<List<Integer>> ans = new ArrayList<>();
        int m = heights.length;
        int n = heights[0].length;

        boolean[][] pac = new boolean[m][n];
        boolean[][] atl = new boolean[m][n];
        // top and left = pac
        // bottom and right = atl

        for (int i = 0; i < m; i++) {
            dfs(i, 0, heights, pac); // left
            dfs(i, n - 1, heights, atl); // right
        }

        for (int j = 0; j < n; j++) {
            dfs(0, j, heights, pac); // top
            dfs(m - 1, j, heights, atl); // bottom
        }

        // for (int i = 0; i < m; i++) {
        //     for (int j = 0; j < n; j++) {
        //         System.out.print(pac[i][j] ? "P  " : ".  ");
        //     }
        //     System.out.println();
        // }

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (pac[i][j] && atl[i][j]) {
                    ans.add(Arrays.asList(i, j));
                }
            }
        }

        return ans;
    }

    private void dfs(int r, int c, int[][] heights, boolean[][] vis) {
        vis[r][c] = true;

        for (int[] d : directions) {
            int nr = r + d[0]; // new row
            int nc = c + d[1]; // new col

            if (nr >= 0 && nr < heights.length && 
                nc >= 0 && nc < heights[0].length && 
                vis[nr][nc] != true && 
                heights[nr][nc] >= heights[r][c]) {
                    // water flows downhill
                    // so height(nr, nc) should be >= height(r,c)
                    dfs(nr, nc, heights, vis);
            }
        }
    }
}
