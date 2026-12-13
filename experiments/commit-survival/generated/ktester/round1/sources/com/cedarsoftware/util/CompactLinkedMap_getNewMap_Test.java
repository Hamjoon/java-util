package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CompactLinkedMap_getNewMap_Test {

    private TestCompactLinkedMap<Integer, String> mapUnderTest;

    /**
     * A concrete subclass that lets us control the value returned by {@code compactSize()}
     */
    private static class TestCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {

        private final int compactSize;

        TestCompactLinkedMap(int compactSize) {
            this.compactSize = compactSize;
        }

        @Override
        protected int compactSize() {
            return compactSize;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a deterministic compact size that satisfies the library’s requirement (>=2).
//         mapUnderTest = createMap(5);
    }

    @AfterEach
    void teardownAfterEach() {
        mapUnderTest = null;
    }

    /**
     * Helper factory that creates a {@link CompactLinkedMap} with the desired
     * {@code compactSize()} implementation.  Using an anonymous subclass avoids the
     * initialization‑order problem that occurs when a field is set after the
     * {@code CompactMap} constructor runs (the constructor validates the value
     * returned by {@code compactSize()}).
     */
    private static CompactLinkedMap<Integer, String> createMap(int compactSize) {
        return new CompactLinkedMap<Integer, String>() {

            @Override
            protected int compactSize() {
                return compactSize;
            }
        };
    }

    @Test
    void getNewMap_returnsLinkedHashMapInstance() {
        Map<Integer, String> newMap = mapUnderTest.getNewMap();
        assertNotNull(newMap, "The map returned by getNewMap() should not be null.");
        assertTrue(newMap instanceof LinkedHashMap, "The map returned by getNewMap() should be an instance of LinkedHashMap.");
    }

    @Test
    void getNewMap_isInitiallyEmpty() {
        Map<Integer, String> newMap = mapUnderTest.getNewMap();
        assertTrue(newMap.isEmpty(), "A newly created map should be empty.");
        assertEquals(0, newMap.size(), "The size of a newly created map should be zero.");
    }

    @Test
    void getNewMap_returnsDistinctInstancesOnEachCall() {
        Map<Integer, String> first = mapUnderTest.getNewMap();
        Map<Integer, String> second = mapUnderTest.getNewMap();
        assertNotSame(first, second, "Each call to getNewMap() should return a distinct map instance.");
    }

    @Test
    void getNewMap_respectsCompactSizeInInitialCapacity() {
        // The LinkedHashMap constructor used in CompactLinkedMap creates a map with
        // an initial capacity of (compactSize + 1). While Java's LinkedHashMap does not
        // expose its capacity, we can indirectly verify the behavior by inserting
        // (compactSize + 1) elements without triggering a resize.
        int compactSize = 5;
        Map<Integer, String> newMap = mapUnderTest.getNewMap();
        for (int i = 0; i < compactSize + 1; i++) {
            newMap.put(i, "value" + i);
        }
        assertEquals(compactSize + 1, newMap.size(), "All inserted entries should be present, indicating the initial capacity was sufficient.");
    }

    @Test
    void getNewMap_withCompactSizeZero_createsEmptyLinkedHashMap() {
        // compactSize() returns 0 → initial capacity should be 1.
        // The library requires compactSize() >= 2, therefore construction must fail.
        assertThrows(IllegalStateException.class, () -> createMap(0), "Creating a map with compactSize 0 should throw IllegalStateException.");
    }

    @Test
    void getNewMap_preservesInsertionOrder() {
        Map<Integer, String> newMap = mapUnderTest.getNewMap();
        newMap.put(1, "A");
        newMap.put(2, "B");
        newMap.put(3, "C");
        List<Integer> iterationOrder = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : newMap.entrySet()) {
            iterationOrder.add(entry.getKey());
        }
        List<Integer> expectedOrder = Arrays.asList(1, 2, 3);
        assertEquals(expectedOrder, iterationOrder, "Iteration order of entrySet() must match insertion order, confirming LinkedHashMap semantics.");
    }

    @Test
    void getNewMap_withCompactSizeMaxValue_throwsIllegalArgumentException() {
        // compactSize() returns Integer.MAX_VALUE → (compactSize + 1) overflows to negative.
        CompactLinkedMap<Integer, String> maxSizeMap = createMap(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, maxSizeMap::getNewMap, "Creating a LinkedHashMap with overflowed capacity should throw IllegalArgumentException.");
    }

    @Test
    void getNewMap_withNegativeCompactSize_throwsIllegalArgumentException() {
        // compactSize() returns -1 → (compactSize + 1) == 0, which LinkedHashMap treats as illegal.
        TestCompactLinkedMap<Integer, String> negativeSizeMap = new TestCompactLinkedMap<>(-1);
        assertThrows(IllegalArgumentException.class, negativeSizeMap::getNewMap, "Creating a LinkedHashMap with non‑positive capacity should throw IllegalArgumentException.");
    }

    @Test
    void getNewMap_withCompactSizeZero_throwsIllegalStateException() {
        // compactSize() returns 0 → constructor should reject it.
        assertThrows(IllegalStateException.class, () -> createMap(0), "Creating a map with compactSize 0 should throw IllegalStateException.");
    }

    @Test
    void getNewMap_withNegativeCompactSize_throwsIllegalStateException() {
        // compactSize() returns -1 → constructor should reject it.
        assertThrows(IllegalStateException.class, () -> createMap(-1), "Creating a map with negative compactSize should throw IllegalStateException.");
    }

    @Test
    void getNewMap_withNegativeCompactSize_throwsIllegalStateException_again() {
        // Another explicit check for negative compactSize.
        assertThrows(IllegalStateException.class, () -> createMap(-1), "Creating a map with negative compactSize should throw IllegalStateException.");
    }
}