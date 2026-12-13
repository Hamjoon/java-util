package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TrackingMap_informAdditionalUsage_Test {

    private TrackingMap<Integer, String> trackingMap;

    private Map<Integer, String> backingMap;

    /**
     * A custom collection that throws a {@link RuntimeException} when its iterator
     * is requested. This simulates a failure during iteration.
     */
    private static class RuntimeExceptionCollection<E> implements Collection<E> {

        @Override
        public Iterator<E> iterator() {
            throw new RuntimeException("Iterator failure");
        }

        // The remaining methods are not used in the test; they can throw UnsupportedOperationException.
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a simple HashMap as the wrapped map – the contents are irrelevant for the
        // informAdditionalUsage behaviour, we only need a non‑null map for the constructor.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        trackingMap = null;
        backingMap = null;
    }

    private static Stream<Arguments> provideSingleCallCases() {
        return Stream.of(// Add distinct keys
        Arguments.of(List.of(1, 2, 3), Set.of(1, 2, 3), "Add distinct keys"), // Add empty collection
        Arguments.of(Collections.emptyList(), Collections.emptySet(), "Add empty collection"), // Add duplicate keys
        Arguments.of(List.of(5, 6, 5, 6), Set.of(5, 6), "Add duplicate keys"), // Collection containing null
        Arguments.of(Arrays.asList(null, 7), new HashSet<>(Arrays.asList(null, 7)), "Add collection containing null"));
    }

    @Test
    void informAdditionalUsage_addsAllKeysFromCollection() {
        // given
        Collection<Integer> additional = Arrays.asList(1, 2, 3);
        // when
        trackingMap.informAdditionalUsage(additional);
        // then
        Set<Integer> usedKeys = trackingMap.keysUsed();
        assertEquals(new HashSet<>(additional), usedKeys, "keysUsed should contain exactly the keys supplied to informAdditionalUsage");
    }

    @Test
    void informAdditionalUsage_isIdempotentForDuplicateKeys() {
        // given
        Collection<Integer> firstBatch = Arrays.asList(4, 5);
        // 5 is duplicate
        Collection<Integer> secondBatch = Arrays.asList(5, 6);
        // when
        trackingMap.informAdditionalUsage(firstBatch);
        trackingMap.informAdditionalUsage(secondBatch);
        // then
        Set<Integer> expected = new HashSet<>(Arrays.asList(4, 5, 6));
        assertEquals(expected, trackingMap.keysUsed(), "keysUsed should contain each key only once even when duplicates are supplied");
    }

    @Test
    void informAdditionalUsage_withEmptyCollectionLeavesKeysUnchanged() {
        // given
        Collection<Integer> empty = Collections.emptyList();
        // when
        trackingMap.informAdditionalUsage(empty);
        // then
        assertTrue(trackingMap.keysUsed().isEmpty(), "keysUsed should remain empty when an empty collection is supplied");
    }

    @Test
    void informAdditionalUsage_nullCollectionThrowsNullPointerException() {
        // given
        Collection<Integer> nullCollection = null;
        // when / then
        assertThrows(NullPointerException.class, () -> trackingMap.informAdditionalUsage(nullCollection), "Passing null to informAdditionalUsage should result in NullPointerException");
    }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("provideSingleCallCases")
//     void informAdditionalUsage_singleCall_behaviour(List<String> input, Set<String> expected, String description) {
//         // when
//         trackingMap.informAdditionalUsage(input);
//         // then
//         assertEquals(expected, trackingMap.keysUsed(), "keysUsed should match expected set for case: " + description);
//     }

    @Test
    void informAdditionalUsage_cumulativeAddition() {
        // first call
        trackingMap.informAdditionalUsage(List.of(1, 2));
        assertEquals(Set.of(1, 2), trackingMap.keysUsed(), "After first call keysUsed should contain 1 and 2");
        // second call adds a mix of existing and new keys
        trackingMap.informAdditionalUsage(List.of(2, 3, 4));
        assertEquals(Set.of(1, 2, 3, 4), trackingMap.keysUsed(), "After second call keysUsed should contain 1, 2, 3, 4 without duplicates");
    }

    @Test
    void informAdditionalUsage_collectionThrowsRuntimeException_propagates() {
        // given
        Collection<Integer> badCollection = new RuntimeExceptionCollection<>();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> trackingMap.informAdditionalUsage(badCollection), "Exception from iterator should be propagated");
        assertEquals("Iterator failure", ex.getMessage(), "Propagated exception should retain original message");
    }
}