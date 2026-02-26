package model;

import java.awt.Point;

public class Node {
    public static final int R = 24;

    public enum State { UNVISITED, IN_PROGRESS, VISITED }

    public int id;
    public String label;
    public Point pos;
    public State state = State.UNVISITED;

    public Node(int id, String label, Point p) {
        this.id = id;
        this.label = label;
        this.pos = p;
    }
    public Node copy() {
        Node n = new Node(this.id, this.label, new Point(this.pos));
        n.state = this.state;
        return n;
    }

    public boolean contains(Point p) {
        double dx = p.x - pos.x, dy = p.y - pos.y;
        return dx*dx + dy*dy <= R*R;
    }
}