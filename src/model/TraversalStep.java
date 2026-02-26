package model;

public class TraversalStep {
    public int nodeId;
    public String action;   // VISIT, ENQUEUE, RELAX, etc.

    public TraversalStep(int nodeId, String action) {
        this.nodeId = nodeId;
        this.action = action;
    }

    @Override
    public String toString() {
        return "Node " + nodeId + " : " + action;
    }
}