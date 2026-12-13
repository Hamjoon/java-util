package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_isCaseInsensitive_Test {

    /**
     * Instance under test – a concrete subclass that makes the protected method public.
     */
    private TestCompactMap<String, String> map;

    /**
     * Simple concrete subclass used only for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        /**
         * Expose the protected method for verification.
         */
        public boolean publicIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }

        /**
         * Required override – the default compact size in production is 70,
         *  but the constructor only checks that it is >= 2.
         */
        @Override
        protected int compactSize() {
            return 3;
        }

        /**
         * Required override – provide a backing map for the “legacy constructed”
         *  path (not exercised in these tests).
         */
        @Override
        protected Map<K, V> getNewMap() {
            return new HashMap<>();
        }

        /**
         * Required override – not used in this test suite.
         * The method returns the special key used for the single‑value optimisation.
         * For the purposes of these tests we simply return {@code null}.
         */
        @Override
        protected K getSingleValueKey() {
            return null;
        }

        /**
         * Required override – not used in this test suite.
         */
        @Override
        protected String getOrdering() {
            return null;
        }

        /**
         * Required override – not used in this test suite.
         */
        @Override
        protected LogicalValueType getLogicalValueType() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        map = new TestCompactMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary.
        map = null;
    }

    @Test
    @DisplayName("Default implementation of isCaseInsensitive() returns false")
    void testIsCaseInsensitiveReturnsFalse() {
        // The default configuration is case‑sensitive, therefore the method
        // should return false.
        assertFalse(map.publicIsCaseInsensitive(), "CompactMap should report case‑insensitive = false by default");
    }

    @Test
    @DisplayName("Subclass overriding isCaseInsensitive() can change the result")
    void testSubclassCanOverrideIsCaseInsensitive() {
        // Create an anonymous subclass that forces case‑insensitivity.
        CompactMap<String, String> customMap = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return null;
            }

            @Override
            protected String getOrdering() {
                return null;
            }

            @Override
            protected LogicalValueType getLogicalValueType() {
                return null;
            }

            // Override to simulate a case‑insensitive configuration.
            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }
        };
        // Verify that the overridden method is indeed used.
        assertTrue(customMap.isCaseInsensitive(), "Overridden isCaseInsensitive() should return true");
    }

    @Test
    @DisplayName("Multiple consecutive calls return the same deterministic result")
    void testMultipleCallsDeterministic() {
        // Call the method twice on the same instance and verify both results match.
        boolean first = map.publicIsCaseInsensitive();
        boolean second = map.publicIsCaseInsensitive();
        assertAll(() -> assertFalse(first, "First call should return false"), () -> assertFalse(second, "Second call should also return false"), () -> assertEquals(first, second, "Both calls must return the same value"));
    }

    @Test
    @DisplayName("Concurrent invocations of isCaseInsensitive() are thread‑safe")
    void testThreadSafety() throws InterruptedException, ExecutionException {
        // Shared instance for all threads.
        TestCompactMap<String, String> sharedMap = new TestCompactMap<>();
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Callable<Boolean> task = sharedMap::publicIsCaseInsensitive;
        // Submit a batch of tasks.
        var futures = IntStream.range(0, threadCount).mapToObj(i -> executor.submit(task)).toList();
        // Wait for all tasks and collect results.
        for (Future<Boolean> f : futures) {
            assertFalse(f.get(), "All concurrent calls must return false");
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(1, TimeUnit.SECONDS), "Executor should terminate cleanly");
    }

    @Test
    @DisplayName("Reflection can modify DEFAULT_CASE_SENSITIVE and affect the result")
    void testReflectionModifyDefaultCaseSensitive() throws Exception {
        // Preserve original value so we can restore it after the test.
        Field flagField = CompactMap.class.getDeclaredField("DEFAULT_CASE_SENSITIVE");
        flagField.setAccessible(true);
        // Remove the final modifier (required for JDK <= 15; newer JDKs may allow setAccessible alone).
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(flagField, flagField.getModifiers() & ~Modifier.FINAL);
        boolean original = flagField.getBoolean(null);
        try {
            // Flip the flag to false (making the map case‑insensitive).
            flagField.setBoolean(null, false);
            // New instance after the flag change.
            TestCompactMap<String, String> modifiedMap = new TestCompactMap<>();
            assertTrue(modifiedMap.publicIsCaseInsensitive(), "After setting DEFAULT_CASE_SENSITIVE to false, isCaseInsensitive() should return true");
        } finally {
            // Restore the original static flag to avoid side effects on other tests.
            flagField.setBoolean(null, original);
        }
    }
}
