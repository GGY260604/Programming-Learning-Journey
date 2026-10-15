// Package declaration mirroring our src/ directory structure
package CH10_Multithreading_and_Concurrency.L01_Threads_and_Executors;

/**
 * File Name: F01_RunnableAndThreadCreation.java
 * Class Name: F01_RunnableAndThreadCreation
 * Purpose: Demonstrates multithreading in Java via the Thread class and
 * the Runnable functional interface.
 */

// 1. Implementing the Runnable Interface (Preferred approach)
class WorkerTask implements Runnable {
    private final String taskName;

    public WorkerTask(String taskName) {
        this.taskName = taskName;
    }

    @Override
    public void run() {
        System.out.println("[TASK START] " + taskName + " running on thread: " + Thread.currentThread().getName());
        try {
            // Simulating background work delay
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            System.out.println(taskName + " was interrupted.");
        }
        System.out.println("[TASK COMPLETE] " + taskName + " finished execution.");
    }
}

// 2. Extending the Thread Class (Alternative approach)
class CustomThreadWorker extends Thread {
    @Override
    public void run() {
        System.out.println("[CUSTOM THREAD] Executing background job on thread: " + Thread.currentThread().getName());
    }
}

/**
 * Main Executable Class matching the filename
 * F01_RunnableAndThreadCreation.java
 */
public class F01_RunnableAndThreadCreation {

    public static void main(String[] args) {
        System.out.println("=== Main Thread Started: " + Thread.currentThread().getName() + " ===");

        System.out.println("\n=== 1. Creating and Starting Threads via Runnable ===");
        Runnable task1 = new WorkerTask("Data-Sync-Job");
        Runnable task2 = new WorkerTask("Email-Dispatch-Job");

        Thread thread1 = new Thread(task1);
        Thread thread2 = new Thread(task2);

        thread1.start(); // Spawns a new OS-level thread and executes run()
        thread2.start();

        System.out.println("\n=== 2. Creating and Starting Custom Thread ===");
        CustomThreadWorker customThread = new CustomThreadWorker();
        customThread.start();

        // Waiting for background worker threads to finish before exiting main
        try {
            thread1.join();
            thread2.join();
            customThread.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted during join.");
        }

        System.out.println("\n=== Main Thread Completed Successfully. ===");
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Runnable vs. Extending Thread:
 * - **Implementing `Runnable`** is the standard best practice because Java
 * supports multiple interface
 * implementation, keeping your class free to extend other base classes.
 * - **Extending `Thread`** binds your class permanently to the thread
 * hierarchy, limiting flexibility.
 * 
 * 2. Thread Lifecycle States:
 * - New -> Runnable -> Running -> Blocked/Waiting -> Terminated.
 * Calling `.start()` moves a thread from New to Runnable, whereas calling
 * `.run()` directly
 * would execute it synchronously on the current thread without creating a new
 * one.
 * 
 * 3. Why this matters for Spring Framework:
 * - Modern Spring applications rely on asynchronous execution (`@Async`),
 * scheduled tasks (`@Scheduled`),
 * and reactive server runtimes (Netty/Tomcat thread pools) to handle thousands
 * of concurrent client requests efficiently.
 * =============================================================================
 * ===
 */