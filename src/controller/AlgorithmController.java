package controller;

import algorithms.*;
import model.Graph;
import model.TraversalStep;

import javax.swing.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class AlgorithmController {

    private Thread worker;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final StepController stepController = new StepController();

    // 🔥 traversal storage
    private final List<TraversalStep> traversal = new ArrayList<>();

    public void runAlgorithm(Graph graph,
                             GraphAlgorithm algorithm,
                             int delay,
                             Runnable repaint) {

        if (running.get()) return;

        running.set(true);
        traversal.clear();   // clear previous traversal

        worker = new Thread(() -> {
            try {
                AlgorithmContext ctx = new AlgorithmContext();
                ctx.running = running;
                ctx.delay = delay;
                ctx.repaint = () -> SwingUtilities.invokeLater(repaint);
                ctx.stepController = stepController;

                // 🔥 CONNECT traversal recording
                ctx.recordStep = (nodeId, action) -> {
                    traversal.add(new TraversalStep(nodeId, action));
                };

                algorithm.run(graph, ctx);

            } catch (InterruptedException ignored) {
            } finally {
                running.set(false);
            }
        });

        worker.start();
    }

    public void stop() {
        running.set(false);
        if (worker != null) worker.interrupt();
    }

    public StepController getStepController() {
        return stepController;
    }

    // 🔥 FIX FOR LINE 72
    public List<TraversalStep> getTraversal() {
        return traversal;
    }
}