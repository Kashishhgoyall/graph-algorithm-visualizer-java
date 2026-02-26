package ui;

import model.*;
import controller.AlgorithmController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Iterator;
import java.util.Stack;

public class GraphPanel extends JPanel {

    private Graph graph = new Graph();
    private AlgorithmController controller;

    private Node selectedNode = null;
    private Node hoveredNode = null;

    private final Stack<Graph> undoStack = new Stack<>();

    public GraphPanel() {
        setBackground(Color.WHITE);
        setFocusable(true);

        // ---------------- MOUSE ----------------
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();

                Node clickedNode = getNodeAt(e.getPoint());
                Edge clickedEdge = getEdgeAt(e.getPoint());

                // RIGHT CLICK → delete edge / node
                if (SwingUtilities.isRightMouseButton(e)) {
                    if (clickedEdge != null) {
                        confirmDeleteEdge(clickedEdge);
                        return;
                    }
                    if (clickedNode != null) {
                        confirmDeleteNode(clickedNode);
                    }
                    return;
                }

                // LEFT CLICK → add node / edge
                if (SwingUtilities.isLeftMouseButton(e)) {

                    if (clickedNode == null) {
                        saveUndo();
                        graph.addNode(e.getPoint());
                        repaint();
                        return;
                    }

                    if (selectedNode == null) {
                        selectedNode = clickedNode;
                    } else {
                        if (selectedNode != clickedNode) {
                            Integer w = askWeight();
                            if (w != null) {
                                saveUndo();
                                graph.addEdge(selectedNode.id, clickedNode.id, w);
                            }
                        }
                        selectedNode = null;
                        repaint();
                    }
                }
            }
        });

        // ---------------- HOVER ----------------
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoveredNode = getNodeAt(e.getPoint());
                repaint();
            }
        });

        // ---------------- KEYBOARD ----------------
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_Z) {
                    undo();
                }
            }
        });
    }

    public void setController(AlgorithmController controller) {
        this.controller = controller;
    }

    // ---------------- DELETE ----------------

    private void confirmDeleteNode(Node node) {
        if (JOptionPane.showConfirmDialog(
                this, "Delete node?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {

            saveUndo();
            graph.removeNode(node.id);
            selectedNode = null;
            hoveredNode = null;
            repaint();
        }
    }

    private void confirmDeleteEdge(Edge edge) {
        if (JOptionPane.showConfirmDialog(
                this, "Delete edge?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {

            saveUndo();
            graph.edges.remove(edge);
            repaint();
        }
    }

    // ---------------- UNDO ----------------

    private void saveUndo() {
        undoStack.push(graph.copy());
    }

    private void undo() {
        if (!undoStack.isEmpty()) {
            graph = undoStack.pop();
            selectedNode = null;
            hoveredNode = null;
            repaint();
        }
    }

    // ---------------- DRAW ----------------

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;

        for (Edge e : graph.edges) {
            Node a = graph.getNode(e.u);
            Node b = graph.getNode(e.v);
            if (a != null && b != null) {
                g.setColor(e.inMST ? Color.GREEN : Color.GRAY);
                g.drawLine(a.pos.x, a.pos.y, b.pos.x, b.pos.y);

                // weight
                int mx = (a.pos.x + b.pos.x) / 2;
                int my = (a.pos.y + b.pos.y) / 2;
                g.drawString(String.valueOf(e.w), mx, my);
            }
        }

        for (Node n : graph.nodes.values()) {
            drawNode(g, n);
        }
    }

    private void drawNode(Graphics2D g, Node n) {
        g.setColor(Color.CYAN);
        g.fillOval(n.pos.x - Node.R, n.pos.y - Node.R, Node.R * 2, Node.R * 2);
        g.setColor(Color.BLACK);
        g.drawOval(n.pos.x - Node.R, n.pos.y - Node.R, Node.R * 2, Node.R * 2);
        g.drawString(n.label, n.pos.x - 10, n.pos.y + 5);

        if (n == selectedNode) {
            g.setColor(Color.RED);
            g.drawOval(n.pos.x - Node.R - 3, n.pos.y - Node.R - 3,
                    Node.R * 2 + 6, Node.R * 2 + 6);
        }
    }

    // ---------------- HELPERS ----------------

    private Node getNodeAt(Point p) {
        for (Node n : graph.nodes.values()) {
            if (p.distance(n.pos) <= Node.R) return n;
        }
        return null;
    }

    private Edge getEdgeAt(Point p) {
        for (Edge e : graph.edges) {
            Node a = graph.getNode(e.u);
            Node b = graph.getNode(e.v);
            if (a == null || b == null) continue;

            double d = ptSegDist(a.pos.x, a.pos.y, b.pos.x, b.pos.y, p.x, p.y);
            if (d <= 5) return e;
        }
        return null;
    }

    private double ptSegDist(double x1, double y1, double x2, double y2,
                             double px, double py) {

        double dx = x2 - x1;
        double dy = y2 - y1;
        if (dx == 0 && dy == 0)
            return Point.distance(px, py, x1, y1);

        double t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
        t = Math.max(0, Math.min(1, t));

        return Point.distance(px, py, x1 + t * dx, y1 + t * dy);
    }

    private Integer askWeight() {
        String s = JOptionPane.showInputDialog(this, "Enter edge weight:", "1");
        if (s == null) return null;
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    // ---------------- PUBLIC API ----------------

    public Graph getGraph() {
        return graph;
    }

    public void clearGraph() {
        if (controller != null) controller.stop();
        graph = new Graph();
        undoStack.clear();
        selectedNode = null;
        hoveredNode = null;
        repaint();
    }
}