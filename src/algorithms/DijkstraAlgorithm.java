package algorithms;

import model.*;
import java.util.*;

public class DijkstraAlgorithm implements GraphAlgorithm {

    @Override
    public String name() {
        return "Dijkstra";
    }

    @Override
    public void run(Graph graph, AlgorithmContext ctx) throws InterruptedException {
        if (graph.nodes.isEmpty()) return;

        Map<Integer, Integer> dist = new HashMap<>();
        Map<Integer, Integer> parent = new HashMap<>();

        for (Node n : graph.nodes.values()) {
            dist.put(n.id, Integer.MAX_VALUE);
            parent.put(n.id, -1);
        }

        Node src = graph.getAnyNode();
        dist.put(src.id, 0);

        ctx.record(src.id, "SOURCE");

        PriorityQueue<int[]> pq =
                new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));

        pq.add(new int[]{0, src.id});

        while (!pq.isEmpty() && ctx.running.get()) {

            int[] top = pq.poll();
            int uId = top[1];
            Node u = graph.getNode(uId);

            if (u.state == Node.State.VISITED) continue;

            u.state = Node.State.IN_PROGRESS;
            ctx.record(uId, "PROCESS");
            ctx.repaint.run();
            ctx.pausePoint();

            for (Edge e : graph.adjEdges(uId)) {
                int vId = e.other(uId);
                int newDist = dist.get(uId) + e.w;

                if (newDist < dist.get(vId)) {
                    dist.put(vId, newDist);
                    parent.put(vId, uId);
                    pq.add(new int[]{newDist, vId});

                    ctx.record(vId, "RELAXED via " + uId);

                    e.highlight = true;
                    ctx.repaint.run();
                    ctx.pausePoint();
                    e.highlight = false;
                }
            }

            u.state = Node.State.VISITED;
            ctx.record(uId, "FINALIZED");
            ctx.repaint.run();
            ctx.pausePoint();
        }

        // highlight shortest path tree
        for (Map.Entry<Integer, Integer> entry : parent.entrySet()) {
            int v = entry.getKey();
            int p = entry.getValue();
            if (p != -1) {
                Edge e = graph.getEdgeBetween(p, v);
                if (e != null) e.inMST = true;
            }
        }

        ctx.repaint.run();
    }
}