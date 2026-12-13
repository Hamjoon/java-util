package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LockingLRUCacheStrategy_hashCode_Test {

    private LockingLRUCacheStrategy<String, Integer> cache;

    /* ---------------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final String description;

        final Runnable setup;

        final int expected;

        ArgumentsHolder(String description, Runnable setup, int expected) {
            this.description = description;
            this.setup = setup;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Key with a deterministic negative hashCode.
     */
    private static final class BadKey {

        @Override
        public int hashCode() {
            return -12345;
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Value with a deterministic negative hashCode.
     */
    private static final class BadValue {

        @Override
        public int hashCode() {
            return -54321;
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Key whose hashCode() deliberately throws a RuntimeException.
     */
    private static final class ThrowingKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("Key hashCode failure");
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Value whose hashCode() deliberately throws a RuntimeException.
     */
    private static final class ThrowingValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("Value hashCode failure");
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // capacity 10 is more than enough for the test data
        cache = new LockingLRUCacheStrategy<>(10);
    }

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    /* ---------------------------------------------------------------------- */
    private int computeExpectedHashCode(Map<String, Integer> map) {
        int hash = 1;
        for (Map.Entry<?, ?> e : map.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            hash = 31 * hash + (key == null ? 0 : key.hashCode());
            hash = 31 * hash + (value == null ? 0 : value.hashCode());
        }
        return hash;
    }

//     private static Stream<ArgumentsHolder> hashCodeScenarios() {
//         return hashCodeScenariosHolder().map(holder -> Arguments.of(holder.description, holder.setup, holder.expected));
//     }

    // Bridge method for MethodSource – JUnit expects a Stream of arguments
//     private static Stream<org.junit.jupiter.params.provider.Arguments> hashCodeScenarios() {
//         return hashCodeScenarios().map(holder -> org.junit.jupiter.params.provider.Arguments.of(holder.description, holder.setup, holder.expected));
//     }

    /**
     * Bridge method that transforms the holder objects into JUnit‑compatible arguments.
     */
    private static Stream<Arguments> hashCodeScenariosProvider() {
        return new LockingLRUCacheStrategy_hashCode_Test().hashCodeScenarios().map(holder -> Arguments.of(holder.description, holder.setup, holder.expected));
    }

    /**
     * Holds the raw scenario data; used by the non‑static {@code hashCodeScenarios()}
     * method to produce JUnit {@link Arguments}.
     */
//     private Stream<ArgumentsHolder> hashCodeScenariosHolder() {
//         return Stream.of(new ArgumentsHolder("Empty cache", () -> {
//         }, 1), new ArgumentsHolder("Single entry with non‑null key and value", () -> cache.put("a", "b"), 4066), new ArgumentsHolder("Entry with null key", () -> cache.put(null, "b"), 1059), new ArgumentsHolder("Entry with null value", () -> cache.put("a", null), 3968), new ArgumentsHolder("Entry with both key and value null", () -> cache.put(null, null), 961), new ArgumentsHolder("Multiple entries with mixed nulls", () -> {
//             cache.put("a", "b");
//             cache.put(null, "c");
//             cache.put("d", null);
//         }, -539832671), new ArgumentsHolder("Two entries order A then B", () -> {
//             cache.put("a", "b");
//             cache.put("c", "d");
//         }, 3910595), new ArgumentsHolder("Two entries order B then A", () -> {
//             cache.put("c", "d");
//             cache.put("a", "b");
//         }, 3972035), new ArgumentsHolder("Key with negative hashCode", () -> {
//             cache.put(new BadKey(), "v");
//         }, -381616), new ArgumentsHolder("Value with negative hashCode", () -> {
//             cache.put("k", new BadValue());
//         }, -50043), new ArgumentsHolder("Multiple entries (five) causing overflow", () -> {
//             cache.put("a", "b");
//             cache.put("c", "d");
//             cache.put("e", "f");
//             cache.put("g", "h");
//             cache.put("i", "j");
//         }, 902698278), new ArgumentsHolder("Key and value are the same object", () -> {
//             String same = "same";
//             cache.put(same, same);
//         }, 112726145), new ArgumentsHolder("Duplicate key replacement", () -> {
//             cache.put("a", "b");
//             cache.put("a", "c");
//         }, 4067));
//     }

    @Test
    void hashCode_emptyCache_returnsOne() {
        int actual = cache.hashCode();
        assertEquals(1, actual, "hashCode of an empty cache should be the initial seed value 1");
    }

    @Test
    void hashCode_singleEntry_matchesManualComputation() {
        cache.put("one", 1);
        int actual = cache.hashCode();
        int expected = computeExpectedHashCode(cache);
        assertEquals(expected, actual, "hashCode should match manual computation for a single entry");
    }

    @Test
    void hashCode_multipleEntries_matchManualComputation() {
        cache.put("first", 10);
        cache.put("second", 20);
        cache.put("third", 30);
        int actual = cache.hashCode();
        int expected = computeExpectedHashCode(cache);
        assertEquals(expected, actual, "hashCode should match manual computation for multiple entries");
    }

    @Test
    void hashCode_isConsistentAcrossCalls_whenCacheUnchanged() {
        cache.put("alpha", 100);
        cache.put("beta", 200);
        int first = cache.hashCode();
        int second = cache.hashCode();
        assertEquals(first, second, "hashCode should be stable across multiple invocations when the cache is not modified");
    }

    @Test
    void hashCode_changesWhenCacheIsModified() {
        cache.put("key1", 1);
        int before = cache.hashCode();
        cache.put("key2", 2);
        int afterPut = cache.hashCode();
        assertNotEquals(before, afterPut, "hashCode must change after adding a new entry");
        cache.remove("key1");
        int afterRemove = cache.hashCode();
        assertNotEquals(afterPut, afterRemove, "hashCode must change after removing an entry");
    }

    @Test
    void hashCode_handlesNullKeyAndValue() {
        cache.put(null, null);
        cache.put("present", null);
        cache.put(null, 123);
        int actual = cache.hashCode();
        int expected = computeExpectedHashCode(cache);
        assertEquals(expected, actual, "hashCode should correctly handle null keys and values");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("hashCodeScenarios")
    void hashCode_variousScenarios(String description, Runnable setup, int expected) {
        setup.run();
        int actual = cache.hashCode();
        assertEquals(expected, actual, description);
    }

    @Test
    void hashCode_nullHeadPointer_throwsNullPointerException() throws Exception {
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.hashCode(), "When internal head is null, hashCode() should throw NullPointerException");
    }

    @Test
    void hashCode_corruptedLinkedList_throwsNullPointerException() throws Exception {
        cache.put("x", 1);
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headNode = headField.get(cache);
        Class<?> nodeClass = headNode.getClass();
        Field nextField = nodeClass.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(headNode, null);
        assertThrows(NullPointerException.class, () -> cache.hashCode(), "Corrupted linked list should cause NullPointerException during hashCode()");
    }

//     @Test
//     void hashCode_keyObjectThrowsException_propagatesRuntimeException() {
//         cache.put(new ThrowingKey(), "value");
//         assertThrows(RuntimeException.class, () -> cache.hashCode(), "Exception thrown from key.hashCode() must propagate");
//     }

//     @Test
//     void hashCode_valueObjectThrowsException_propagatesRuntimeException() {
//         cache.put("key", new ThrowingValue());
//         assertThrows(RuntimeException.class, () -> cache.hashCode(), "Exception thrown from value.hashCode() must propagate");
//     }
}