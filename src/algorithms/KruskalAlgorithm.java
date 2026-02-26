package algorithms;

import model.*;

import java.util.*;

public class KruskalAlgorithm implements GraphAlgorithm {

    @Override
    public String name() {
        return "Kruskal";
    }

    @Override
    public void run(Graph graph, AlgorithmContext ctx) throws InterruptedException {
        if (graph.edges.isEmpty()) return;

        List<Edge> edges = new ArrayList<>(graph.edges);
        edges.sort(Comparator.comparingInt(e -> e.w));

        DisjointSet ds = new DisjointSet(graph.nextNodeId + 5);

        for (Edge e : edges) {
            if (!ctx.running.get()) return;

            e.highlight = true;
            ctx.repaint.run();
            ctx.pausePoint();

            int uRoot = ds.find(e.u);
            int vRoot = ds.find(e.v);

            if (uRoot != vRoot) {
                ds.union(uRoot, vRoot);
                e.inMST = true;

                ctx.repaint.run();
                ctx.pausePoint();
            }

            e.highlight = false;
            ctx.repaint.run();
            ctx.pausePoint();
        }
    }
}