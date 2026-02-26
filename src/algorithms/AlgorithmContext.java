package algorithms;

import controller.StepController;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;

public class AlgorithmContext {


    public AtomicBoolean running;
    public int delay;
    public Runnable repaint;


    public StepController stepController;


    public BiConsumer<Integer, String> recordStep;


    public void pausePoint() throws InterruptedException {
        stepController.waitIfPaused();

        if (!running.get()) {
            throw new InterruptedException();
        }

        if (delay > 0) {
            Thread.sleep(delay);
        }
    }


    public void record(int nodeId, String action) {
        if (recordStep != null) {
            recordStep.accept(nodeId, action);
        }
    }
}