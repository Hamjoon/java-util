package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_size_Test {

    /**
     * Set used for most of the tests.
     */
    private CompactSet<String> stringSet;

    /**
     * Set used for the large‑scale test (integer elements).
     */
    private CompactSet<Integer> intSet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation.
        stringSet = new CompactSet<>();
        intSet = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly necessary but keeps the pattern clear.
        stringSet = null;
        intSet = null;
    }

    @Test
    void sizeIsZeroForNewSet() {
        assertTrue(stringSet.isEmpty(), "A newly created set should be empty");
        assertEquals(0, stringSet.size(), "Size of a new set must be 0");
    }

    @Test
    void sizeIncrementsOnAddAndIgnoresDuplicates() {
        assertTrue(stringSet.add("alpha"));
        assertEquals(1, stringSet.size());
        assertTrue(stringSet.add("beta"));
        assertEquals(2, stringSet.size());
        // Adding a duplicate must not change the size.
        assertFalse(stringSet.add("alpha"));
        assertEquals(2, stringSet.size());
    }

    @Test
    void sizeDecrementsOnRemove() {
        stringSet.add("one");
        stringSet.add("two");
        stringSet.add("three");
        assertEquals(3, stringSet.size());
        assertTrue(stringSet.remove("two"));
        assertEquals(2, stringSet.size());
        // Removing a non‑existent element does not affect the size.
        assertFalse(stringSet.remove("four"));
        assertEquals(2, stringSet.size());
        // Remove remaining elements.
        assertTrue(stringSet.remove("one"));
        assertTrue(stringSet.remove("three"));
        assertEquals(0, stringSet.size());
        assertTrue(stringSet.isEmpty());
    }

    @Test
    void sizeRespectsCaseInsensitiveConfiguration() {
        // Build a case‑insensitive set.
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(// case‑insensitive
        false).insertionOrder().compactSize(10).build();
        assertTrue(ciSet.add("Apple"));
        assertEquals(1, ciSet.size());
        // Adding the same word with different case must be ignored.
        assertFalse(ciSet.add("apple"));
        assertEquals(1, ciSet.size());
        // A different word still increments the size.
        assertTrue(ciSet.add("Banana"));
        assertEquals(2, ciSet.size());
    }

    @Test
    void sizeHandlesLargeNumberOfElementsBeyondCompactThreshold() {
        // The default compactSize for a freshly built CompactSet is 70 (as per library defaults).
        int threshold = intSet.compactSize();
        // go beyond the threshold
        int elementsToAdd = threshold + 15;
        for (int i = 0; i < elementsToAdd; i++) {
            assertTrue(intSet.add(i), "Add should succeed for unique element " + i);
        }
        assertEquals(elementsToAdd, intSet.size(), "Size must equal the number of distinct elements added, even after crossing the compactSize threshold");
    }

    @Test
    void sizeAfterBulkAddAllFromCollection() {
        Set<Integer> source = Set.of(1, 2, 3, 4, 5);
        assertTrue(intSet.addAll(source));
        assertEquals(source.size(), intSet.size());
        // Adding the same collection again must not change the size.
        assertFalse(intSet.addAll(source));
        assertEquals(source.size(), intSet.size());
    }

    @Test
    void sizeOnNewlyCreatedEmptySet_viaBuilder() {
        CompactSet<String> built = CompactSet.<String>builder().build();
        assertEquals(0, built.size(), "Builder‑created empty set must report size 0");
    }

    @Test
    void sizeAfterAddingDistinctElements() {
        assertTrue(stringSet.add("A"));
        assertTrue(stringSet.add("B"));
        assertTrue(stringSet.add("C"));
        assertEquals(3, stringSet.size(), "Three distinct adds must result in size 3");
    }

    @Test
    void sizeAfterAddingDuplicateElements() {
        assertTrue(stringSet.add("X"));
        // duplicate
        assertFalse(stringSet.add("X"));
        assertTrue(stringSet.add("Y"));
        assertEquals(2, stringSet.size(), "Duplicates must not increase size");
    }

    @Test
    void sizeAfterRemovingElements_existingAndNonexistent() {
        // existing element removal
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(2));
        assertTrue(intSet.add(3));
        assertTrue(intSet.remove(2));
        assertEquals(2, intSet.size());
        // removal of non‑existent element must leave size unchanged
        assertFalse(intSet.remove(99));
        assertEquals(2, intSet.size());
    }

    @Test
    void sizeAfterClear() {
        assertTrue(stringSet.add("alpha"));
        assertTrue(stringSet.add("beta"));
        stringSet.clear();
        assertEquals(0, stringSet.size(), "clear() must reset size to 0");
        assertTrue(stringSet.isEmpty());
    }

    @Test
    void sizeAfterBulkAddAllAndRemoveAll() {
        // addAll
        assertTrue(stringSet.addAll(List.of("a", "b", "c")));
        assertEquals(3, stringSet.size());
        // removeAll
        assertTrue(stringSet.removeAll(List.of("b", "c")));
        assertEquals(1, stringSet.size());
        assertTrue(stringSet.contains("a"));
    }

    @Test
    void sizeConsistencyWithIteratorTraversal() {
        assertTrue(stringSet.addAll(List.of("x", "y", "z")));
        int initialSize = stringSet.size();
        // Full traversal – should not modify the set.
        Iterator<String> it = stringSet.iterator();
        while (it.hasNext()) {
            it.next();
        }
        assertEquals(initialSize, stringSet.size(), "Iterating over the set must not change its size");
    }

    @Test
    void sizeAfterAddingNullElement() {
        assertTrue(stringSet.add(null));
        assertEquals(1, stringSet.size());
        // Adding null again must be ignored.
        assertFalse(stringSet.add(null));
        assertEquals(1, stringSet.size());
    }

    @Test
    void sizeAfterAddAllWithDuplicateElements() {
        assertTrue(stringSet.addAll(List.of("a", "b", "a", "c", "b")));
        assertEquals(3, stringSet.size(), "addAll must count only distinct elements");
    }

    @Test
    void sizeAfterRetainAllOperation() {
        assertTrue(intSet.addAll(List.of(1, 2, 3, 4, 5)));
        assertTrue(intSet.retainAll(List.of(2, 4, 6)));
        assertEquals(2, intSet.size(), "retainAll should keep only intersecting elements");
        assertTrue(intSet.containsAll(List.of(2, 4)));
    }

    @Test
    void sizeAfterRemoveAllWithNonExistentElements() {
        assertTrue(stringSet.addAll(List.of("x", "y")));
        // nothing removed
        assertFalse(stringSet.removeAll(List.of("a", "b")));
        assertEquals(2, stringSet.size(), "removeAll with no matches must not change size");
    }

    @Test
    void sizeAfterClearOnAlreadyEmptySet() {
        assertTrue(stringSet.isEmpty());
        // should be a no‑op
        stringSet.clear();
        assertEquals(0, stringSet.size(), "clear() on empty set must keep size 0");
    }

    @Test
    void sizeAfterIteratorRemoveDuringTraversal() {
        assertTrue(intSet.addAll(List.of(10, 20, 30)));
        Iterator<Integer> it = intSet.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val.equals(20)) {
                // remove via iterator
                it.remove();
                break;
            }
        }
        assertEquals(2, intSet.size(), "Iterator.remove() must decrement the set size");
        assertFalse(intSet.contains(20));
    }

    @Test
    void sizeAfterAddingElementsAfterClear() {
        assertTrue(stringSet.addAll(List.of("a", "b")));
        stringSet.clear();
        assertEquals(0, stringSet.size());
        assertTrue(stringSet.add("c"));
        assertTrue(stringSet.add("d"));
        assertEquals(2, stringSet.size());
    }

    @Test
    void sizeAfterBuilderWithPrePopulatedElements() {
        // The builder API is not fully documented here, but we can simulate
        // pre‑population by building an empty set and then adding via the
        // public API before the first size() call.
        CompactSet<String> built = CompactSet.<String>builder().build();
        assertTrue(built.addAll(List.of("p", "q", "r")));
        assertEquals(3, built.size(), "Builder‑pre‑populated set must reflect distinct initial elements");
    }

    @Test
    void sizeAfterAddAllWithEmptyCollection() {
        // Adding an empty collection to an empty set.
        assertTrue(stringSet.addAll(Collections.emptyList()));
        assertEquals(0, stringSet.size());
        // Adding an empty collection to a non‑empty set.
        assertTrue(stringSet.add("x"));
        assertTrue(stringSet.addAll(Collections.emptyList()));
        assertEquals(1, stringSet.size());
    }

    @Test
    void sizeWithNullInternalMap_throwsNPE() throws Exception {
        CompactSet<String> victim = new CompactSet<>();
        // Force the private final field 'map' to null via reflection.
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(victim, null);
        assertThrows(NullPointerException.class, victim::size, "Calling size() when internal map is null must throw NPE");
    }

    @Test
    void sizeWhenUnderlyingMapThrowsUnsupportedOperationException(@Mock CompactMap<String, Object> mockMap) throws Exception {
        // Configure mock to throw on size()
        when(mockMap.size()).thenThrow(new UnsupportedOperationException("size not supported"));
        // Inject mock map into a new CompactSet instance.
        CompactSet<String> victim = new CompactSet<>();
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(victim, mockMap);
        assertThrows(UnsupportedOperationException.class, victim::size, "size() must propagate UnsupportedOperationException from the underlying map");
    }

    @Test
    void sizeAfterDeserializationWithMissingMap() throws Exception {
        // Serialize a normal set first.
        CompactSet<String> original = new CompactSet<>();
        original.add("a");
        original.add("b");
        byte[] serialized;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(original);
            serialized = bos.toByteArray();
        }
        // Custom deserialization that discards the 'map' field.
        CompactSet<String> deserialized;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(serialized);
            ObjectInputStream in = new ObjectInputStream(bis) {

                @Override
                protected Object readObjectOverride() throws IOException, ClassNotFoundException {
                    Object obj = super.readObjectOverride();
                    try {
                        Field mapField = CompactSet.class.getDeclaredField("map");
                        mapField.setAccessible(true);
                        mapField.set(obj, null);
                    } catch (NoSuchFieldException | IllegalAccessException e) {
                        // Wrap reflection problems in an IOException to satisfy the method signature.
                        throw new IOException(e);
                    }
                    return obj;
                }
            }) {
            @SuppressWarnings("unchecked")
            CompactSet<String> tmp = (CompactSet<String>) in.readObject();
            deserialized = tmp;
        }
        assertNotNull(deserialized, "Deserialized object must not be null");
        assertThrows(NullPointerException.class, deserialized::size, "size() after deserialization with missing map must throw NPE");
    }
}
