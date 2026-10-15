// Package declaration mirroring our src/ directory structure
package CH10_Multithreading_and_Concurrency.L01_Threads_and_Executors;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * File Name: F02_ExecutorServiceAndCallables.java
 * Class Name: F02_ExecutorServiceAndCallables
 * Purpose: Demonstrates thread pools via ExecutorService, asynchronous tasks
 * returning results
 * using Callable, and retrieving values via Future objects.
 */

// 1. Implementing Callable<V> (returns a result and can throw checked
// exceptions, unlike Runnable)
class ComputeTask implements Callable<Integer> {
    private final int taskId;

    public ComputeTask(int taskId) {
        this.taskId = taskId;
    }

    @Override
    public Integer call() throws Exception {
        System.out.println("[CALCULATING] Task " + taskId + " running on thread: " + Thread.currentThread().getName());
        Thread.sleep(800); // Simulate processing delay
        return taskId * 100; // Return result value
    }
}

/**
 * Main Executable Class matching the filename
 * F02_ExecutorServiceAndCallables.java
 */
public class F02_ExecutorServiceAndCallables {

    public static void main(String[] args) {
        System.out.println("=== 1. Initializing Fixed Thread Pool Executor ===");
        // Create a thread pool with 3 reusable worker threads
        ExecutorService executor = Executors.newFixedThreadPool(3);

        System.out.println("\n=== 2. Submitting Callable Tasks and Managing Futures ===");
        // Submit tasks and store their future results
        Future<Integer> future1 = executor.submit(new ComputeTask(1));
        Future<Integer> future2 = executor.submit(new ComputeTask(2));
        Future<Integer> future3 = executor.submit(new ComputeTask(3));

        try {
            // .get() blocks until the asynchronous task completes and returns its result
            System.out.println("Result from Task 1: " + future1.get());
            System.out.println("Result from Task 2: " + future2.get());
            System.out.println("Result from Task 3: " + future3.get());
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("[EXECUTION ERROR]: " + e.getMessage());
        }

        // Always gracefully shut down the executor service to release thread pool
        // resources
        executor.shutdown();
        System.out.println("\n=== Executor Service Shut Down Successfully. ===");
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Why use `ExecutorService` instead of manual `new Thread()`?
 * - Spawning a brand-new OS thread for every minor task is expensive and
 * resource-heavy.
 * Thread pools reuse a fixed set of worker threads to handle thousands of
 * incoming tasks efficiently.
 * 
 * 2. `Callable` vs. `Runnable`:
 * - `Runnable`: `run()` method returns `void` and cannot throw checked
 * exceptions.
 * - `Callable`: `call()` method returns a generic value `<V>` and can throw
 * checked exceptions.
 * 
 * 3. Why this matters for Spring Framework:
 * - Spring utilizes executor pools under the hood for asynchronous task
 * processing (`@Async`),
 * scheduled jobs, and web server connection management (e.g., Tomcat/Undertow
 * thread pools).
 * =============================================================================
 * ===
 */