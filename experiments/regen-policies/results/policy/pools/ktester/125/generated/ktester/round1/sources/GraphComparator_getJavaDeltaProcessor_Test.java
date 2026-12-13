package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

class GraphComparator_getJavaDeltaProcessor_Test {

    @Test
    void getJavaDeltaProcessor_ShouldReturnNonNullInstance() {
        // WHEN
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();
        // THEN
        assertNotNull(processor, "The returned DeltaProcessor must not be null");
    }

    @Test
    void getJavaDeltaProcessor_ShouldReturnInstanceOfJavaDeltaProcessor() {
        // WHEN
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();
        // THEN
        // JavaDeltaProcessor is a private inner class, so we cannot refer to it directly.
        // Instead we verify the concrete class name.
        assertEquals("JavaDeltaProcessor", processor.getClass().getSimpleName(), "The returned processor should be an instance of GraphComparator.JavaDeltaProcessor");
    }

    @Test
    void getJavaDeltaProcessor_ShouldReturnNewInstanceOnEachCall() {
        // WHEN
        GraphComparator.DeltaProcessor first = GraphComparator.getJavaDeltaProcessor();
        GraphComparator.DeltaProcessor second = GraphComparator.getJavaDeltaProcessor();
        // THEN
        assertNotSame(first, second, "Each call should produce a distinct JavaDeltaProcessor instance");
    }

    @Test
    void getJavaDeltaProcessor_ShouldBeAssignableToDeltaProcessorInterface() {
        // WHEN
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();
        // THEN
        // The cast is implicit in the variable type; if it fails, a ClassCastException would be thrown.
        assertDoesNotThrow(() -> {
            GraphComparator.DeltaProcessor casted = (GraphComparator.DeltaProcessor) processor;
        }, "Returned object must be castable to DeltaProcessor without exception");
    }

    /**
     * Verify that concurrent invocations of the factory each receive a distinct instance.
     * This also implicitly checks that no exception is thrown during the concurrent calls.
     */
    @Test
    // guard against dead‑locks or hangs
    @Timeout(5)
    void getJavaDeltaProcessor_ConcurrentCalls_ShouldReturnDistinctInstances() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            // A thread‑safe list to collect the processors produced by each task.
            List<GraphComparator.DeltaProcessor> processors = Collections.synchronizedList(new ArrayList<>());
            // Submit tasks that simply obtain a processor and store it.
            List<Callable<Void>> tasks = new ArrayList<>();
            for (int i = 0; i < THREAD_COUNT; i++) {
                tasks.add(() -> {
                    GraphComparator.DeltaProcessor p = GraphComparator.getJavaDeltaProcessor();
                    // Ensure the instance is not null before adding.
                    assertNotNull(p, "Processor obtained in thread must not be null");
                    processors.add(p);
                    return null;
                });
            }
            // Execute all tasks and wait for completion.
            List<Future<Void>> futures = executor.invokeAll(tasks);
            for (Future<Void> f : futures) {
                // Propagate any exception that occurred inside a task.
                f.get();
            }
            // Verify we received exactly THREAD_COUNT instances.
            assertEquals(THREAD_COUNT, processors.size(), "Exactly " + THREAD_COUNT + " processors should have been collected");
            // Verify all instances are distinct (object identity inequality).
            Set<Integer> identityHashCodes = new HashSet<>();
            for (GraphComparator.DeltaProcessor p : processors) {
                identityHashCodes.add(System.identityHashCode(p));
            }
            assertEquals(THREAD_COUNT, identityHashCodes.size(), "All processors returned from concurrent calls must be distinct");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Ensure that calling the factory from multiple threads does not throw any unexpected exception.
     * The previous test already checks for exceptions via Future#get(), but this test isolates the
     * concern and provides a clearer failure message.
     */
    @Test
    @Timeout(5)
    void getJavaDeltaProcessor_ConcurrentCalls_ShouldNotThrowException() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            List<Callable<GraphComparator.DeltaProcessor>> tasks = new ArrayList<>();
            for (int i = 0; i < THREAD_COUNT; i++) {
                tasks.add(GraphComparator::getJavaDeltaProcessor);
            }
            // invokeAll will rethrow ExecutionException if any task throws.
            List<Future<GraphComparator.DeltaProcessor>> results = executor.invokeAll(tasks);
            for (Future<GraphComparator.DeltaProcessor> f : results) {
                // Use an Executable lambda to avoid the ambiguous overload.
                assertDoesNotThrow(() -> f.get(), "Concurrent call to getJavaDeltaProcessor() should not throw");
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
