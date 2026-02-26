package algorithms;

import model.*;

public class DFSAlgorithm implements GraphAlgorithm {

    @Override
    public String name() {
        return "DFS";
    }

    @Override
    public void run(Graph graph, AlgorithmContext ctx) throws InterruptedException {
        if (graph.nodes.isEmpty()) return;

        Node start = graph.getAnyNode();
        dfs(start, graph, ctx);
    }

    private void dfs(Node u, Graph graph, AlgorithmContext ctx) throws InterruptedException {
        if (!ctx.running.get()) return;

        u.state = Node.State.IN_PROGRESS;
        ctx.record(u.id, "ENTER");
        ctx.repaint.run();
        ctx.pausePoint();

        for (Edge e : graph.adjEdges(u.id)) {
            Node v = graph.getNode(e.other(u.id));
            if (v.state == Node.State.UNVISITED) {
                e.highlight = true;
                ctx.record(v.id, "DFS_EDGE");
                ctx.repaint.run();
                ctx.pausePoint();

                dfs(v, graph, ctx);

                e.highlight = false;
            }
        }

        u.state = Node.State.VISITED;
        ctx.record(u.id, "EXIT");
        ctx.repaint.run();
        ctx.pausePoint();
    }
}