package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactCILinkedMap_getNewMap_Test {

    private TestableCompactCILinkedMap<String, Integer> mapUnderTest;

    /**
     * Simple subclass that makes {@code getNewMap()} publicly accessible for testing.
     */
    private static class TestableCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {

        /**
         * Exposes the protected {@code getNewMap()} method.
         */
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that forces a small initial capacity (5) to test insertion beyond that size.
     */
    private static class CompactSizeFiveMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return 5;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns a negative size – used to provoke IllegalArgumentException.
     */
    private static class NegativeCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return -2;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns {@link Integer#MAX_VALUE} – causes overflow when +1 is applied.
     */
    private static class OverflowCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return Integer.MAX_VALUE;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns a very large size – may trigger IllegalArgumentException or OOM.
     *  The test is disabled because it can be environment‑dependent.
     */
    @Disabled("Running this test may exhaust heap memory on some CI environments")
    private static class VeryLargeCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            // 1 billion
            return 1_000_000_000;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mapUnderTest = new TestableCompactCILinkedMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        mapUnderTest = null;
    }

    @Test
    void getNewMap_returnsCaseInsensitiveMap() {
        Map<String, Integer> newMap = mapUnderTest.exposeGetNewMap();
        // The concrete type should be CaseInsensitiveMap.
        assertTrue(newMap instanceof CaseInsensitiveMap, "getNewMap() should return an instance of CaseInsensitiveMap");
        // The map should be initially empty.
        assertTrue(newMap.isEmpty(), "Newly created map must be empty");
    }

    @Test
    void getNewMap_isCaseInsensitiveForStringKeys() {
        Map<String, Integer> newMap = mapUnderTest.exposeGetNewMap();
        // Put a value with mixed‑case key.
        newMap.put("KeyOne", 1);
        // Retrieve using a different case – should return the same value.
        Integer retrieved = newMap.get("keyone");
        assertEquals(1, retrieved, "Map should treat keys case‑insensitively");
        // Ensure that a different key (different letters) is not found.
        assertNull(newMap.get("anotherKey"), "Unrelated key should not be present");
    }

    @Test
    void getNewMap_usesLinkedHashMapAsDelegate() {
        Map<String, Integer> newMap = mapUnderTest.exposeGetNewMap();
        // The delegate map is not directly accessible, but we can infer its type
        // by checking the iteration order after inserting several entries.
        newMap.put("first", 1);
        newMap.put("second", 2);
        newMap.put("third", 3);
        // Collect keys via iterator – should preserve insertion order.
        String[] expectedOrder = { "first", "second", "third" };
        int idx = 0;
        for (String key : newMap.keySet()) {
            assertEquals(expectedOrder[idx++], key, "Underlying map should preserve insertion order (LinkedHashMap behavior)");
        }
        // Additionally, verify that the concrete class of the delegate is LinkedHashMap.
        // CaseInsensitiveMap provides a protected method getMap() – we can reach it via reflection.
        // This is safe for testing purposes and does not break encapsulation of production code.
        try {
            java.lang.reflect.Field delegateField = CaseInsensitiveMap.class.getDeclaredField("map");
            delegateField.setAccessible(true);
            Object delegate = delegateField.get(newMap);
            assertTrue(delegate instanceof LinkedHashMap, "Delegate map inside CaseInsensitiveMap should be a LinkedHashMap");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect the delegate map of CaseInsensitiveMap", e);
        }
    }

    @Test
    void getNewMap_allowsInsertionBeyondInitialCapacity() {
        CompactSizeFiveMap customMap = new CompactSizeFiveMap();
        Map<String, Integer> map = customMap.exposeGetNewMap();
        // Insert 6 entries – one more than the overridden initial capacity (5+1).
        for (int i = 0; i < 6; i++) {
            map.put("k" + i, i);
        }
        assertEquals(6, map.size(), "Map should accept 6 entries when compactSize() is overridden to 5");
    }

    @Test
    void getNewMap_returnsDistinctInstancesOnSuccessiveCalls() {
        Map<String, Integer> first = mapUnderTest.exposeGetNewMap();
        Map<String, Integer> second = mapUnderTest.exposeGetNewMap();
        assertNotSame(first, second, "Each call to getNewMap() must return a new map instance");
    }

    @Test
    void getNewMap_throwsIllegalArgumentExceptionForNegativeInitialCapacity() {
        NegativeCompactSizeMap negativeMap = new NegativeCompactSizeMap();
        assertThrows(IllegalArgumentException.class, negativeMap::exposeGetNewMap, "Negative initial capacity should cause IllegalArgumentException");
    }

    @Test
    void getNewMap_throwsIllegalArgumentExceptionWhenCapacityOverflows() {
        OverflowCompactSizeMap overflowMap = new OverflowCompactSizeMap();
        assertThrows(IllegalArgumentException.class, overflowMap::exposeGetNewMap, "Overflowing initial capacity (Integer.MAX_VALUE + 1) should cause IllegalArgumentException");
    }

    @Test
    @Disabled("Running this test may exhaust heap memory on some CI environments")
    void getNewMap_mayThrowForExcessivelyLargeInitialCapacity() {
        VeryLargeCompactSizeMap hugeMap = new VeryLargeCompactSizeMap();
        // The constructor of LinkedHashMap may throw IllegalArgumentException
        // or, on some JVMs, an OutOfMemoryError. We accept either.
        Throwable thrown = assertThrows(Throwable.class, hugeMap::exposeGetNewMap, "Creating a map with a gigantic initial capacity should fail");
        assertTrue(thrown instanceof IllegalArgumentException || thrown instanceof OutOfMemoryError, "Expected IllegalArgumentException or OutOfMemoryError, but got: " + thrown);
    }
}
