package algorithms;

import model.Graph;

public interface GraphAlgorithm {
    String name();
    void run(Graph graph, AlgorithmContext ctx) throws InterruptedException;
}