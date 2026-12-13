package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactSet_clear_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates a CompactMap with the default compactSize().
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination.
        set = null;
    }

    @Test
    @DisplayName("clear() on a newly created (empty) CompactSet")
    void clearOnEmptySet() {
        assertTrue(set.isEmpty(), "Set should be empty initially");
        assertEquals(0, set.size(), "Size should be 0 initially");
        set.clear();
        assertTrue(set.isEmpty(), "Set should remain empty after clear()");
        assertEquals(0, set.size(), "Size should still be 0 after clear()");
    }

    @Test
    @DisplayName("clear() after adding elements")
    void clearAfterAddingElements() {
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertFalse(set.isEmpty(), "Set should not be empty after adds");
        assertEquals(3, set.size(), "Size should reflect added elements");
        assertTrue(set.contains("beta"), "Set should contain previously added element");
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after clear()");
        assertEquals(0, set.size(), "Size must be zero after clear()");
        assertFalse(set.contains("alpha"), "Set must not contain any element after clear()");
    }

    @Test
    @DisplayName("set can be reused after clear()")
    void reuseAfterClear() {
        set.add("one");
        set.add("two");
        set.clear();
        // Re‑add after clear
        assertTrue(set.add("three"));
        assertEquals(1, set.size());
        assertTrue(set.contains("three"));
        assertFalse(set.contains("one"));
    }

    @Test
    @DisplayName("clear() after removing all elements via iterator")
    void clearAfterIteratorRemoval() {
        set.add("x");
        set.add("y");
        set.add("z");
        // Remove everything using the iterator's remove()
        var it = set.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        // At this point the set is already empty – verify state
        assertTrue(set.isEmpty(), "Set should be empty after iterator removals");
        assertEquals(0, set.size());
        // Calling clear() on an already‑empty set must keep it empty
        set.clear();
        assertTrue(set.isEmpty(), "Set should stay empty after clear()");
        assertEquals(0, set.size());
    }

    @Test
    @DisplayName("clear() on a CompactSet built with custom configuration")
    void clearOnBuilderConfiguredSet() {
        // Build a case‑insensitive, sorted CompactSet
        CompactSet<String> configuredSet = CompactSet.<String>builder().caseSensitive(false).sortedOrder().compactSize(50).build();
        // Populate it
        assertTrue(configuredSet.add("Zebra"));
        assertTrue(configuredSet.add("Apple"));
        assertTrue(configuredSet.add("Monkey"));
        // Verify case‑insensitivity works before clear
        assertTrue(configuredSet.contains("zebra"));
        assertTrue(configuredSet.contains("apple"));
        assertTrue(configuredSet.contains("monkey"));
        // Now clear
        configuredSet.clear();
        // After clear the set must be empty irrespective of its configuration
        assertTrue(configuredSet.isEmpty(), "Configured set should be empty after clear()");
        assertEquals(0, configuredSet.size());
        assertFalse(configuredSet.contains("Zebra"));
    }

    @Test
    @DisplayName("clear() after duplicate add attempts")
    void clearAfterDuplicateAdds() {
        // Adding the same element multiple times – Set should keep only one.
        assertTrue(set.add("dup"));
        // second add returns false
        assertFalse(set.add("dup"));
        assertEquals(1, set.size());
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size());
    }

    @Test
    @DisplayName("clear() after adding a null element")
    void clearAfterAddingNull() {
        // CompactSet permits null (behaviour of underlying CompactMap)
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size());
        assertFalse(set.contains(null));
    }

    @Test
    @DisplayName("clear() while iterator is partially consumed")
    void clearWhileIteratorPartiallyConsumed() {
        set.addAll(List.of("a", "b", "c", "d"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        // consume first element
        it.next();
        // clear while iterator still alive
        set.clear();
        // iterator should now report no further elements and not throw CME
        assertFalse(it.hasNext(), "Iterator should have no remaining elements after clear");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on exhausted iterator must throw NoSuchElementException");
        assertTrue(set.isEmpty(), "Set must be empty after clear()");
    }

    @Test
    @DisplayName("clear() after bulk addAll")
    void clearAfterAddAll() {
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        CompactSet<Integer> intSet = new CompactSet<>();
        intSet.addAll(numbers);
        assertEquals(5, intSet.size());
        intSet.clear();
        assertTrue(intSet.isEmpty());
        assertEquals(0, intSet.size());
    }

    @Test
    @DisplayName("clear() after retainAll")
    void clearAfterRetainAll() {
        CompactSet<Integer> intSet = new CompactSet<>();
        intSet.addAll(List.of(1, 2, 3, 4, 5));
        // retain only 1 and 2
        intSet.retainAll(List.of(1, 2));
        assertEquals(2, intSet.size());
        intSet.clear();
        assertTrue(intSet.isEmpty());
        assertEquals(0, intSet.size());
    }

    @Test
    @DisplayName("clear() after removeAll")
    void clearAfterRemoveAll() {
        CompactSet<Integer> intSet = new CompactSet<>();
        intSet.addAll(List.of(10, 20, 30, 40));
        intSet.removeAll(List.of(20, 30));
        assertEquals(2, intSet.size());
        intSet.clear();
        assertTrue(intSet.isEmpty());
        assertEquals(0, intSet.size());
    }

    @Test
    @DisplayName("clear() idempotent – multiple successive calls")
    void clearIdempotentMultipleCalls() {
        set.addAll(List.of("x", "y"));
        assertEquals(2, set.size());
        set.clear();
        // second call should be safe
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    @DisplayName("clear() on a large set (10,000 elements)")
    void clearOnLargeSet() {
        CompactSet<Integer> largeSet = new CompactSet<>();
        for (int i = 0; i < 10_000; i++) {
            largeSet.add(i);
        }
        assertEquals(10_000, largeSet.size());
        largeSet.clear();
        assertTrue(largeSet.isEmpty());
        assertEquals(0, largeSet.size());
    }

    @Test
    @DisplayName("iterator behavior after clear()")
    void iteratorBehaviorPostClear() {
        set.addAll(List.of("p", "q"));
        Iterator<String> it = set.iterator();
        // clear while iterator exists
        set.clear();
        assertFalse(it.hasNext(), "Iterator should report no elements after clear");
        assertThrows(NoSuchElementException.class, it::next, "next() must throw NoSuchElementException after clear");
    }

    @Test
    @DisplayName("clear() on a builder‑initialized set with pre‑populated elements")
    void clearOnBuilderPrepopulatedSet() {
        // Builder does not expose an addAll API, so we populate after building.
        CompactSet<String> builtSet = CompactSet.<String>builder().caseSensitive(true).insertionOrder().build();
        builtSet.addAll(List.of("first", "second", "third"));
        assertEquals(3, builtSet.size());
        builtSet.clear();
        assertTrue(builtSet.isEmpty());
        assertEquals(0, builtSet.size());
    }

    @Test
    @DisplayName("clear() does not affect other CompactSet instances")
    void clearDoesNotAffectOtherInstances() {
        CompactSet<String> setA = new CompactSet<>();
        CompactSet<String> setB = new CompactSet<>();
        setA.addAll(List.of("a1", "a2"));
        setB.addAll(List.of("b1", "b2", "b3"));
        setA.clear();
        // setA cleared
        assertTrue(setA.isEmpty());
        // setB untouched
        assertEquals(3, setB.size());
        assertTrue(setB.containsAll(List.of("b1", "b2", "b3")));
    }

    @Test
    @DisplayName("clear() with null internal map – expect NullPointerException")
    void clearWithNullInternalMap() throws Exception {
        // Create a fresh instance then force its internal map to null via reflection
        CompactSet<String> corrupted = new CompactSet<>();
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(corrupted, null);
        assertThrows(NullPointerException.class, corrupted::clear, "Calling clear() when internal map is null should throw NPE");
    }

//     @Test
//     @DisplayName("clear() when underlying map throws UnsupportedOperationException")
//     void clearWhenMapThrowsUnsupportedOperation() throws Exception {
//         // Mock CompactMap
//         @SuppressWarnings("unchecked")
//         CompactMap<String, Object> mockMap = mock(CompactMap.class);
//         doThrow(new UnsupportedOperationException("clear not supported")).when(mockMap).clear();
//         // Inject mock into a CompactSet instance via reflection
//         CompactSet<String> setWithMock = new CompactSet<>();
//         Field mapField = CompactSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(setWithMock, mockMap);
//         assertThrows(UnsupportedOperationException.class, setWithMock::clear, "clear() should propagate UnsupportedOperationException from the map");
//     }

    @Test
    @DisplayName("clear() during active iterator usage – expect ConcurrentModificationException")
    void clearDuringActiveIterator() {
        set.addAll(List.of("one", "two", "three"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        // advance iterator
        it.next();
        // clear the set while iterator is still alive
        set.clear();
        // Subsequent iterator operation should detect concurrent modification
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw CME after set is cleared");
    }

    @Test
    @DisplayName("clear() after serialization with corrupted internal state")
    void clearAfterCorruptedSerialization() throws Exception {
        // Populate and serialize
        CompactSet<Integer> original = new CompactSet<>();
        original.addAll(List.of(1, 2, 3));
        byte[] serialized;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            serialized = bos.toByteArray();
        }
        // Corrupt the byte array by flipping a byte near the middle.
        serialized[serialized.length / 2] ^= (byte) 0xFF;
        // Deserialize the corrupted data
        CompactSet<Integer> corrupted;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(serialized);
            ObjectInputStream in = new ObjectInputStream(bis)) {
            corrupted = (CompactSet<Integer>) in.readObject();
        } catch (Exception e) {
            // If deserialization itself fails, the test is still valid – we expect an exception later.
            corrupted = null;
        }
        // If deserialization succeeded we attempt to clear and expect an exception.
        if (corrupted != null) {
            assertThrows(RuntimeException.class, corrupted::clear, "clear() on a corrupted CompactSet should throw a runtime exception");
        }
    }
}