package algorithms;

import model.*;
import java.util.*;

public class BFSAlgorithm implements GraphAlgorithm {

    @Override
    public String name() {
        return "BFS";
    }

    @Override
    public void run(Graph graph, AlgorithmContext ctx) throws InterruptedException {

        if (graph.nodes.isEmpty()) return;

        Node start = graph.getAnyNode();
        Queue<Node> q = new LinkedList<>();

        start.state = Node.State.IN_PROGRESS;
        ctx.record(start.id, "START");
        q.add(start);
        ctx.repaint.run();
        ctx.pausePoint();

        while (!q.isEmpty() && ctx.running.get()) {
            Node u = q.poll();

            u.state = Node.State.VISITED;
            ctx.record(u.id, "VISITED");
            ctx.repaint.run();
            ctx.pausePoint();

            for (Edge e : graph.adjEdges(u.id)) {
                Node v = graph.getNode(e.other(u.id));
                if (v.state == Node.State.UNVISITED) {
                    v.state = Node.State.IN_PROGRESS;
                    ctx.record(v.id, "ENQUEUED");
                    ctx.repaint.run();
                    ctx.pausePoint();
                    q.add(v);
                }
            }
        }
    }
}