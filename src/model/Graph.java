package model;

import java.awt.Point;
import java.util.*;

public class Graph {   // 🔥 MUST be public

    public Map<Integer, Node> nodes = new LinkedHashMap<>();
    public List<Edge> edges = new ArrayList<>();
    public int nextNodeId = 0;

    public Node addNode(Point p) {
        Node n = new Node(nextNodeId, "N" + nextNodeId, p);
        nodes.put(nextNodeId, n);
        nextNodeId++;
        return n;
    }

    public void addEdge(int u, int v, int w) {
        edges.add(new Edge(u, v, w));
    }

    public Node getNode(int id) {
        return nodes.get(id);
    }

    public List<Edge> adjEdges(int id) {
        List<Edge> out = new ArrayList<>();
        for (Edge e : edges) {
            if (e.u == id || e.v == id) out.add(e);
        }
        return out;
    }

    public Node getAnyNode() {
        if (nodes.isEmpty()) return null;
        return nodes.values().iterator().next();
    }
    public void removeNode(int id) {

        // 1️⃣ Remove all edges connected to this node
        edges.removeIf(e -> e.u == id || e.v == id);

        // 2️⃣ Remove the node itself
        nodes.remove(id);
    }

    public Edge getEdgeBetween(int a, int b) {
        for (Edge e : edges) {
            if ((e.u == a && e.v == b) || (e.u == b && e.v == a)) {
                return e;
            }
        }
        return null;
    }
    public Graph copy() {
        Graph newGraph = new Graph();

        // Copy nodes
        for (Node n : this.nodes.values()) {
            Node newNode = new Node(n.id,n.label,new Point(n.pos));
            newNode.label = n.label;
            newNode.state = n.state;
            newGraph.nodes.put(newNode.id, newNode);
        }

        // Copy edges
        for (Edge e : this.edges) {
            Edge newEdge = new Edge(e.u, e.v, e.w);
            newEdge.inMST = e.inMST;
            newGraph.edges.add(newEdge);
        }

        return newGraph;
    }
    public void removeEdge(Edge edge) {
        edges.remove(edge);
    }
}