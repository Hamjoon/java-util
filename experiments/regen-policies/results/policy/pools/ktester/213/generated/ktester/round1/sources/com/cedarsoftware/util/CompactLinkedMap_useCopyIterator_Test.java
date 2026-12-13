package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.stream.IntStream;

class CompactLinkedMap_useCopyIterator_Test {

    private TestableCompactLinkedMap<String, Integer> mapUnderTest;

    /**
     * Simple subclass that makes {@code useCopyIterator()} public for direct testing.
     * It also mirrors the constructors of {@link CompactLinkedMap} so that the test
     * suite can create instances in the same ways the original class supports.
     */
    private static class TestableCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {

        /**
         * Default constructor – delegates to {@link CompactLinkedMap#CompactLinkedMap()}.
         */
        public TestableCompactLinkedMap() {
            super();
        }

        /**
         * Constructor that copies another map – delegates to
         * {@link CompactLinkedMap#CompactLinkedMap(java.util.Map)}.
         *
         * @param m the map whose mappings are to be placed in this map
         */
        public TestableCompactLinkedMap(Map<K, V> m) {
            super(m);
        }

        @Override
        public boolean useCopyIterator() {
            return super.useCopyIterator();
        }
    }

    /**
     * Subclass that overrides {@code useCopyIterator()} to return {@code true},
     * but also exposes a method that calls the super implementation.
     */
    private static class OverridingCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {

        @Override
        public boolean useCopyIterator() {
            // intentional divergence
            return true;
        }

        /**
         * Calls the original implementation in {@link CompactLinkedMap}.
         *
         * @return the result of {@code CompactLinkedMap.useCopyIterator()}
         */
        public boolean callSuperUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        mapUnderTest = new TestableCompactLinkedMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required).
        mapUnderTest = null;
    }

    @Test
    @DisplayName("useCopyIterator() should return false for a newly created map")
    void testUseCopyIteratorReturnsFalseByDefault() {
        // GIVEN a freshly constructed CompactLinkedMap (via the testable subclass)
        // WHEN the protected method is invoked
        boolean result = mapUnderTest.useCopyIterator();
        // THEN it should return false
        assertFalse(result, "useCopyIterator() is expected to return false by default");
    }

    @Test
    @DisplayName("useCopyIterator() should return false when constructed from another map")
    void testUseCopyIteratorReturnsFalseWhenCreatedFromOtherMap() {
        // GIVEN a source map with some entries
        CompactLinkedMap<String, Integer> source = new CompactLinkedMap<>();
        source.put("one", 1);
        source.put("two", 2);
        // AND a CompactLinkedMap constructed from the source map
        mapUnderTest = new TestableCompactLinkedMap<>(source);
        // WHEN the protected method is invoked
        boolean result = mapUnderTest.useCopyIterator();
        // THEN it should still return false
        assertFalse(result, "useCopyIterator() should remain false when the map is created from another map");
    }

    @Test
    @DisplayName("useCopyIterator() always returns false regardless of internal state")
    void testUseCopyIteratorAlwaysReturnsFalse() {
        // This mirrors the 'useCopyIterator_ReturnsFalse' group.
        assertFalse(mapUnderTest.useCopyIterator(), "useCopyIterator() must always return false");
    }

    @Test
    @DisplayName("useCopyIterator() returns false after adding entries")
    void testUseCopyIteratorAfterAddingEntries() {
        // Populate the map with a few entries.
        mapUnderTest.put("a", 1);
        mapUnderTest.put("b", 2);
        // Verify the constant false result.
        assertFalse(mapUnderTest.useCopyIterator(), "Even after adding entries, useCopyIterator() should return false");
    }

    @Test
    @DisplayName("useCopyIterator() returns false after clearing the map")
    void testUseCopyIteratorAfterClearingMap() {
        // Populate then clear.
        mapUnderTest.put("x", 10);
        mapUnderTest.put("y", 20);
        mapUnderTest.clear();
        // The method must still return false.
        assertFalse(mapUnderTest.useCopyIterator(), "After clearing, useCopyIterator() should still return false");
    }

    @ParameterizedTest(name = "useCopyIterator() returns false with {0} entries")
    @ValueSource(ints = { 0, 10, 100, 1000 })
    @DisplayName("useCopyIterator() returns false irrespective of map size")
    void testUseCopyIteratorWithVariousEntryCounts(int entryCount) {
        // Insert the requested number of entries.
        IntStream.range(0, entryCount).forEach(i -> mapUnderTest.put("key" + i, i));
        // Assert the constant false outcome.
        assertFalse(mapUnderTest.useCopyIterator(), "useCopyIterator() must return false for a map with " + entryCount + " entries");
    }

    @Test
    @DisplayName("useCopyIterator() accessed via reflection returns false")
    void testUseCopyIteratorReflectionAccess() throws Exception {
        // Directly instantiate the original class (no subclass needed).
        CompactLinkedMap<String, Integer> original = new CompactLinkedMap<>();
        // Obtain the protected method via reflection.
        Method method = CompactLinkedMap.class.getDeclaredMethod("useCopyIterator");
        // bypass protected visibility
        method.setAccessible(true);
        // Invoke and verify the result.
        Object result = method.invoke(original);
        assertTrue(result instanceof Boolean, "Reflection should return a Boolean");
        assertFalse((Boolean) result, "Reflection-invoked useCopyIterator() must return false");
    }

    @Test
    @DisplayName("Superclass implementation of useCopyIterator() remains false even if subclass overrides it")
    void testUseCopyIteratorSuperclassUnaffectedByOverride() {
        // Create an instance of the overriding subclass.
        OverridingCompactLinkedMap<String, Integer> overridingMap = new OverridingCompactLinkedMap<>();
        // The overridden method returns true.
        assertTrue(overridingMap.useCopyIterator(), "Overridden useCopyIterator() should return true");
        // The super call should still return false.
        assertFalse(overridingMap.callSuperUseCopyIterator(), "Calling super.useCopyIterator() must return false regardless of subclass override");
    }
}
