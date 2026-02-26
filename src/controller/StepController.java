package controller;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Controls pause / resume / step execution
 */
public class StepController {

    private final Semaphore stepSemaphore = new Semaphore(0);
    private final AtomicBoolean paused = new AtomicBoolean(false);

    // called from UI
    public void pause() {
        paused.set(true);
    }

    public void resume() {
        paused.set(false);
        stepSemaphore.release(); // unblock if waiting
    }

    public void nextStep() {
        stepSemaphore.release();
    }

    // called from algorithm thread
    public void waitIfPaused() throws InterruptedException {
        if (paused.get()) {
            stepSemaphore.acquire();
        }
    }

    public boolean isPaused() {
        return paused.get();
    }
}