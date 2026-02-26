package model;

public class Edge {
    public int u, v, w;
    public boolean highlight = false;
    public boolean inMST = false;

    public Edge(int u, int v, int w) {
        this.u = u;
        this.v = v;
        this.w = w;
    }
    public Edge copy() {
        Edge e = new Edge(this.u, this.v, this.w);
        e.inMST = this.inMST;
        e.highlight = this.highlight;
        return e;
    }
    public int other(int id) {
        return id == u ? v : u;
    }
}