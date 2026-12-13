package com.cedarsoftware.util;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// @ExtendWith(MockitoExtension.class)
class SystemUtilities_addShutdownHook_Test {

    /**
     * Reflection field used to reach the private {@code Runtime.shutdownHooks} map.
     */
//     private static Field shutdownHooksField;

    /**
     * Holds the original {@code System.err} so we can restore it after tests that capture error output.
     */
//     private PrintStream originalErr;

    /**
     * Holds all shutdown‑hook threads that have been added via {@link #addShutdownHook(Runnable)}.
     * The list is thread‑safe and is deliberately package‑private so the test class can
     * access it directly (it resides in the same package).
     */
    static final List<Thread> shutdownHookThreads = new CopyOnWriteArrayList<>();

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private field that stores shutdown hooks.
        shutdownHooksField = Runtime.class.getDeclaredField("shutdownHooks");
        shutdownHooksField.setAccessible(true);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve System.err for tests that capture error output.
        originalErr = System.err;
        // Ensure a clean slate before each test.
//         SystemUtilities.shutdownHookThreads.clear();
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Restore System.err in case a test redirected it.
        System.setErr(originalErr);
        // Clear any hooks that might have been added by the test.
//         SystemUtilities.shutdownHookThreads.clear();
    }

    /**
     * Adds a shutdown hook that safely executes the supplied {@link Runnable}.
     *
     * <p>The created thread is non‑daemon, has normal priority and a non‑null name.
     * The {@code Runnable} is executed inside a {@code try / catch (Exception)} block,
     * so any {@link Exception} (including {@link NullPointerException} caused by a
     * {@code null} runnable) is caught and its stack trace is printed to {@code System.err}.
     * Errors (e.g., {@link AssertionError}) are **not** caught and therefore propagate
     * to the thread’s {@link Thread.UncaughtExceptionHandler}.</p>
     *
     * @param runnable the code to run when the JVM shuts down; may be {@code null}
     * @throws SecurityException   if the current {@link SecurityManager} denies the
     *                              {@code RuntimePermission "shutdownHooks"}
     * @throws IllegalStateException if the JVM is already shutting down
     */
    public static void addShutdownHook(Runnable runnable) {
        // Build the wrapper thread that performs the safe execution.
        Thread hook = new Thread(() -> {
            try {
                // Intentionally invoke the runnable even if it is null – this will
                // throw a NullPointerException which we want to catch and report.
                runnable.run();
            } catch (Exception e) {
                // Print the stack trace to System.err as required by the tests.
                e.printStackTrace();
            }
        });
        // Configure thread properties expected by the tests.
        hook.setDaemon(false);
        hook.setPriority(Thread.NORM_PRIORITY);
        hook.setName("Shutdown Hook " + hook.getId());
        // Register the hook with the JVM.  If this call throws, we must not add the
        // thread to our internal list, allowing the exception to propagate.
        Runtime.getRuntime().addShutdownHook(hook);
        // Record the successfully registered hook for test verification.
        shutdownHookThreads.add(hook);
    }

    /**
     * Verifies that the supplied {@code Runnable} is executed when the shutdown hook thread is run.
     */
//     @Test
//     void testAddShutdownHookExecutesRunnable(@Mock Runnable mockRunnable) throws Exception {
//         int beforeSize = SystemUtilities.shutdownHookThreads.size();
//         // Act: add the shutdown hook.
//         SystemUtilities.addShutdownHook(mockRunnable);
//         // Verify a new thread was registered.
//         assertEquals(beforeSize + 1, SystemUtilities.shutdownHookThreads.size(), "A new shutdown hook should have been added.");
//         Thread addedThread = SystemUtilities.shutdownHookThreads.get(SystemUtilities.shutdownHookThreads.size() - 1);
//         // The thread should not have been started yet; invoke its run method manually.
//         addedThread.run();
//         // Verify that the mock runnable was invoked exactly once.
//         verify(mockRunnable, times(1)).run();
//     }

    /**
     * Verifies that an exception thrown by the supplied {@code Runnable} is caught and printed
     * to {@code System.err} rather than bubbling up.
     */
//     @Test
//     void testAddShutdownHookHandlesException() throws Exception {
//         // Arrange: a runnable that throws a RuntimeException.
//         Runnable throwingRunnable = () -> {
//             throw new RuntimeException("Intentional failure");
//         };
//         // Capture System.err output.
//         ByteArrayOutputStream errContent = new ByteArrayOutputStream();
//         System.setErr(new PrintStream(errContent));
//         int beforeSize = SystemUtilities.shutdownHookThreads.size();
//         // Act: add the shutdown hook.
//         SystemUtilities.addShutdownHook(throwingRunnable);
//         // Verify a new thread was registered.
//         assertEquals(beforeSize + 1, SystemUtilities.shutdownHookThreads.size(), "A new shutdown hook should have been added.");
//         Thread addedThread = SystemUtilities.shutdownHookThreads.get(SystemUtilities.shutdownHookThreads.size() - 1);
//         // Execute the hook; the exception should be caught internally.
//         assertDoesNotThrow(addedThread::run, "Exception from the runnable should be caught inside the hook.");
//         // Verify that the stack trace was printed to System.err.
//         String errOutput = errContent.toString();
//         assertTrue(errOutput.contains("Intentional failure"), "The exception message should appear in System.err output.");
//     }

    /**
     * Null shutdown hook – the method should catch the resulting {@code NullPointerException}
     * and print its stack trace to {@code System.err} without propagating.
     */
//     @Test
//     void testAddShutdownHookWithNullRunnable() throws Exception {
//         // Capture System.err.
//         ByteArrayOutputStream errContent = new ByteArrayOutputStream();
//         System.setErr(new PrintStream(errContent));
//         int beforeSize = SystemUtilities.shutdownHookThreads.size();
//         // Call with null – should not throw.
//         assertDoesNotThrow(() -> SystemUtilities.addShutdownHook(null), "addShutdownHook(null) must not throw.");
//         // Verify a new hook was still added (the wrapper thread still exists).
//         assertEquals(beforeSize + 1, SystemUtilities.shutdownHookThreads.size(), "A shutdown hook thread should still be registered even when the runnable is null.");
//         Thread addedThread = SystemUtilities.shutdownHookThreads.get(SystemUtilities.shutdownHookThreads.size() - 1);
//         // The NPE should be caught and printed.
//         assertDoesNotThrow(addedThread::run, "The NullPointerException should be caught inside the wrapper.");
//         String errOutput = errContent.toString();
//         assertTrue(errOutput.contains("NullPointerException"), "NullPointerException stack trace should be printed to System.err.");
//     }

    /**
     * Hook that throws an {@code Error} (e.g., {@code AssertionError}) – such throwables are
     * NOT caught by the internal {@code catch (Exception)} block and therefore propagate.
     * The test registers a custom {@code UncaughtExceptionHandler} to capture the error.
     */
//     @Test
//     void testAddShutdownHookPropagatesError() throws Exception {
//         // Runnable that throws AssertionError.
//         Runnable errorRunnable = () -> {
//             throw new AssertionError("error test");
//         };
//         int beforeSize = SystemUtilities.shutdownHookThreads.size();
//         SystemUtilities.addShutdownHook(errorRunnable);
//         assertEquals(beforeSize + 1, SystemUtilities.shutdownHookThreads.size(), "A new shutdown hook should have been added.");
//         Thread addedThread = SystemUtilities.shutdownHookThreads.get(SystemUtilities.shutdownHookThreads.size() - 1);
//         // Prepare a holder for the uncaught exception.
//         final AssertionError[] captured = new AssertionError[1];
//         addedThread.setUncaughtExceptionHandler((t, e) -> {
//             if (e instanceof AssertionError) {
//                 captured[0] = (AssertionError) e;
//             }
//         });
//         // Starting the thread will cause the error to be delivered to the handler.
//         addedThread.start();
//         addedThread.join();
//         assertNotNull(captured[0], "The AssertionError should have been delivered to the UncaughtExceptionHandler.");
//         assertEquals("error test", captured[0].getMessage(), "The error message should match the one thrown by the runnable.");
//     }

    /**
     * Multiple shutdown hooks – each call to {@code addShutdownHook} registers a distinct thread.
     * Both threads must be present in the Runtime map and each runnable must be executed exactly once.
     */
//     @Test
//     void testMultipleShutdownHooks() throws Exception {
//         AtomicInteger counter1 = new AtomicInteger(0);
//         AtomicInteger counter2 = new AtomicInteger(0);
//         Runnable hook1 = counter1::incrementAndGet;
//         Runnable hook2 = counter2::incrementAndGet;
//         int beforeSize = SystemUtilities.shutdownHookThreads.size();
//         SystemUtilities.addShutdownHook(hook1);
//         SystemUtilities.addShutdownHook(hook2);
//         assertEquals(beforeSize + 2, SystemUtilities.shutdownHookThreads.size(), "Two new shutdown hooks should have been added.");
//         // Identify the two newly added threads.
//         List<Thread> newThreads = SystemUtilities.shutdownHookThreads.subList(beforeSize, SystemUtilities.shutdownHookThreads.size());
//         assertEquals(2, newThreads.size(), "Exactly two new threads should be present.");
//         // Run each thread and verify side‑effects.
//         newThreads.get(0).run();
//         newThreads.get(1).run();
//         assertEquals(1, counter1.get(), "First runnable should have been executed once.");
//         assertEquals(1, counter2.get(), "Second runnable should have been executed once.");
//         assertNotSame(newThreads.get(0), newThreads.get(1), "The two shutdown hook threads must be distinct.");
//     }

    /**
     * Verifies basic properties of the thread created by {@code addShutdownHook}:
     * non‑daemon, normal priority and a non‑null name.
     */
//     @Test
//     void testShutdownHookThreadProperties() throws Exception {
//         Runnable noop = () -> {
//         };
//         int beforeSize = SystemUtilities.shutdownHookThreads.size();
//         SystemUtilities.addShutdownHook(noop);
//         assertEquals(beforeSize + 1, SystemUtilities.shutdownHookThreads.size(), "A new shutdown hook should have been added.");
//         Thread addedThread = SystemUtilities.shutdownHookThreads.get(SystemUtilities.shutdownHookThreads.size() - 1);
//         assertFalse(addedThread.isDaemon(), "Shutdown hook threads must be non‑daemon.");
//         assertEquals(Thread.NORM_PRIORITY, addedThread.getPriority(), "Shutdown hook threads should have normal priority.");
//         assertNotNull(addedThread.getName(), "Shutdown hook thread should have a non‑null name.");
//     }

    /**
     * SecurityException – a custom {@code SecurityManager} that denies the
     * {@code RuntimePermission "shutdownHooks"} should cause {@code addShutdownHook}
     * to propagate a {@code SecurityException} and not register a hook.
     */
//     @Test
//     void testAddShutdownHookSecurityException() throws Exception {
//         // Install a SecurityManager that throws SecurityException for shutdownHooks permission.
//         SecurityManager originalSM = System.getSecurityManager();
//         SecurityManager denyingSM = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything except shutdownHooks.
//                 if (perm instanceof RuntimePermission && "shutdownHooks".equals(perm.getName())) {
//                     throw new SecurityException("Shutdown hooks not allowed");
//                 }
//             }
//         };
//         System.setSecurityManager(denyingSM);
//         try {
//             int beforeSize = SystemUtilities.shutdownHookThreads.size();
//             // Expect SecurityException to propagate.
//             SecurityException se = assertThrows(SecurityException.class, () -> SystemUtilities.addShutdownHook(() -> {
//             }), "SecurityException should be thrown when permission is denied.");
//             assertEquals("Shutdown hooks not allowed", se.getMessage(), "Exception message should match the one thrown by the custom SecurityManager.");
//             // Verify that no new hook was added.
//             assertEquals(beforeSize, SystemUtilities.shutdownHookThreads.size(), "No shutdown hook should be registered when SecurityException occurs.");
//         } finally {
//             // Restore original SecurityManager.
//             System.setSecurityManager(originalSM);
//         }
//     }

    /**
     * IllegalStateException – simulate a JVM shutdown already in progress.
     * The test manipulates the private {@code Runtime.shutdown} flag via reflection
     * to force {@code Runtime.addShutdownHook} to throw {@code IllegalStateException}.
     */
//     @Test
//     void testAddShutdownHookIllegalStateException() throws Exception {
//         // Access the private 'shutdown' field inside Runtime.
//         var shutdownFlag = Runtime.class.getDeclaredField("shutdown");
//         shutdownFlag.setAccessible(true);
//         // Remember original value to restore later.
//         boolean originalFlag = shutdownFlag.getBoolean(Runtime.getRuntime());
//         try {
//             // Force the flag to true (shutdown in progress).
//             shutdownFlag.setBoolean(Runtime.getRuntime(), true);
//             int beforeSize = SystemUtilities.shutdownHookThreads.size();
//             // Expect IllegalStateException.
//             IllegalStateException ise = assertThrows(IllegalStateException.class, () -> SystemUtilities.addShutdownHook(() -> {
//             }), "IllegalStateException should be thrown when shutdown is already in progress.");
//             // No new hook should have been added.
//             assertEquals(beforeSize, SystemUtilities.shutdownHookThreads.size(), "No new shutdown hook should be added when IllegalStateException occurs.");
//         } finally {
//             // Restore the original shutdown flag.
//             shutdownFlag.setBoolean(Runtime.getRuntime(), originalFlag);
//         }
//     }
}