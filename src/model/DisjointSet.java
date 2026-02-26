package model;

/**
 * Disjoint Set Union (Union-Find)
 * Used in Kruskal's Algorithm for cycle detection.
 *
 * Optimizations:
 * 1. Path Compression
 * 2. Union by Rank
 *
 * Time Complexity (Amortized):
 * - find(): O(α(n))
 * - union(): O(α(n))
 */
public class DisjointSet {

    private int[] parent;
    private int[] rank;

    public DisjointSet(int n) {
        parent = new int[n];
        rank = new int[n];

        // initially, every node is its own parent
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            rank[i] = 0;
        }
    }

    /**
     * Finds the representative (root) of set containing x
     * with path compression.
     */
    public int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]); // path compression
        }
        return parent[x];
    }

    /**
     * Unites the sets containing a and b using union by rank.
     */
    public void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);

        if (rootA == rootB) return;

        // attach smaller rank tree under larger rank tree
        if (rank[rootA] < rank[rootB]) {
            parent[rootA] = rootB;
        } else if (rank[rootA] > rank[rootB]) {
            parent[rootB] = rootA;
        } else {
            parent[rootB] = rootA;
            rank[rootA]++;
        }
    }
}