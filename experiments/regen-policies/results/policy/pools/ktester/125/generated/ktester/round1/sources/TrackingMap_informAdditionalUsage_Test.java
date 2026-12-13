package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_informAdditionalUsage_Test {

    private TrackingMap<String, Integer> trackingMap;

    /* -----------------------------------------------------------------------
     *  Collection that throws during iteration
     * ----------------------------------------------------------------------- */
    private static class ThrowingCollection extends AbstractCollection<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<String>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public String next() {
                    throw new RuntimeException("Iterating error");
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }
    }

    /* -----------------------------------------------------------------------
     *  Concurrent‑modification scenario
     * ----------------------------------------------------------------------- */
    private static class ConcurrentModifyingCollection extends AbstractCollection<String> {

        private final List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));

        @Override
        public Iterator<String> iterator() {
            // Capture iterator, then modify the backing list to trigger CME on next()
            Iterator<String> it = backing.iterator();
            // Structural modification after iterator creation
            backing.add("c");
            return it;
        }

        @Override
        public int size() {
            return backing.size();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a simple HashMap as the backing map for deterministic behaviour
        trackingMap = new TrackingMap<>(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC – not strictly necessary
        trackingMap = null;
    }

    /* -----------------------------------------------------------------------
     *  Normal collection scenarios
     * ----------------------------------------------------------------------- */
    private static Stream<Arguments> normalCollectionProvider() {
        return Stream.of(// distinct keys
        Arguments.of(List.of("key1", "key2", "key3"), Set.of("key1", "key2", "key3"), "Adds a collection of distinct keys to the internal readKeys set"), // duplicate keys
        Arguments.of(List.of("dupKey", "dupKey", "uniqueKey"), Set.of("dupKey", "uniqueKey"), "Duplicate elements are collapsed by the Set"), // empty collection – expect no change (empty set)
        Arguments.of(Collections.emptyList(), Collections.emptySet(), "Empty collection leaves the internal set unchanged"), // already‑tracked key (map is empty, but keysUsed starts empty)
        Arguments.of(List.of("existingKey"), Set.of("existingKey"), "A key added once appears only once in keysUsed"));
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case scenarios (nulls, empty unmodifiable, etc.)
     * ----------------------------------------------------------------------- */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// null collection – expect NPE
        Arguments.of(null, NullPointerException.class, null, "Passing null should throw NullPointerException"), // collection containing a null element
        Arguments.of(Arrays.asList(null, "validKey"), null, Set.of((String) null, "validKey"), "A null element should be added to the set along with non‑null keys"), // multiple null entries – collapsed to a single null
        Arguments.of(Arrays.asList(null, null, "validKey"), null, Set.of((String) null, "validKey"), "Multiple null entries collapse to a single null in the set"), // mix of existing and new keys
        Arguments.of(Arrays.asList("existingKey", "newKey1", "newKey2"), null, Set.of("existingKey", "newKey1", "newKey2"), "Existing keys are retained and new keys are added"), // Set implementation as argument (behaves like List)
        Arguments.of(new HashSet<>(Arrays.asList("key1", "key2", "key3")), null, Set.of("key1", "key2", "key3"), "A Set argument should be handled identically to a List"), // empty unmodifiable collection – no effect
        Arguments.of(Collections.unmodifiableCollection(Collections.emptyList()), null, Collections.emptySet(), "Empty unmodifiable collection should have no effect"));
    }

    /* -----------------------------------------------------------------------
     *  Large collection scenario
     * ----------------------------------------------------------------------- */
    private static Stream<Arguments> largeCollectionProvider() {
        List<String> largeList = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            largeList.add("k" + i);
        }
        Set<String> expectedSet = new HashSet<>(largeList);
        return Stream.of(Arguments.of(largeList, expectedSet));
    }

    @Test
    void informAdditionalUsageAddsToKeysUsed() {
        // Arrange
        trackingMap.put("alpha", 1);
        trackingMap.put("beta", 2);
        // "gamma" not present in map
        Collection<String> additional = Arrays.asList("beta", "gamma");
        // Act
        trackingMap.informAdditionalUsage(additional);
        // Assert – the keys passed should appear in keysUsed()
        Set<String> keysUsed = trackingMap.keysUsed();
        assertTrue(keysUsed.containsAll(additional), "keysUsed should contain all keys supplied to informAdditionalUsage");
    }

    @Test
    void informAdditionalUsagePreservesEntriesDuringExpunge() {
        // Arrange
        trackingMap.put("keep", 10);
        trackingMap.put("discard", 20);
        Collection<String> additional = Collections.singletonList("keep");
        // Act
        trackingMap.informAdditionalUsage(additional);
        trackingMap.expungeUnused();
        // Assert – only the "keep" entry should remain
        assertEquals(1, trackingMap.size(), "Only one entry should survive expunge");
        assertEquals(10, trackingMap.get("keep"));
        assertFalse(trackingMap.containsKey("discard"));
    }

    @Test
    void informAdditionalUsageWithEmptyCollectionDoesNotPreserve() {
        // Arrange
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        Collection<String> empty = Collections.emptyList();
        // Act
        trackingMap.informAdditionalUsage(empty);
        trackingMap.expungeUnused();
        // Assert – no entries should survive because none were marked as used
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
    }

    @Test
    void informAdditionalUsageNullCollectionThrowsNPE() {
        // Arrange
        trackingMap.put("x", 100);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> trackingMap.informAdditionalUsage((Collection<String>) null), "Passing null to informAdditionalUsage should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCollectionProvider")
    void informAdditionalUsage_normalCollections(Collection<String> additional, Set<String> expected, String description) {
        // Act
        trackingMap.informAdditionalUsage(additional);
        // Assert
        Set<String> keysUsed = trackingMap.keysUsed();
        assertEquals(expected, keysUsed, "keysUsed should contain exactly the expected keys");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeCaseProvider")
    void informAdditionalUsage_edgeCases(Collection<String> additional, Class<? extends Throwable> expectedException, Set<String> expectedSet, String description) {
        if (expectedException != null) {
            // Expect an exception (e.g., NullPointerException)
            assertThrows(expectedException, () -> trackingMap.informAdditionalUsage(additional), description);
        } else {
            // Normal execution – verify resulting keysUsed
            trackingMap.informAdditionalUsage(additional);
            Set<String> keysUsed = trackingMap.keysUsed();
            assertEquals(expectedSet, keysUsed, "keysUsed should match the expected set for: " + description);
        }
    }

    @ParameterizedTest
    @MethodSource("largeCollectionProvider")
    void informAdditionalUsage_largeCollection(Collection<String> additional, Set<String> expected) {
        // Act
        trackingMap.informAdditionalUsage(additional);
        // Assert
        assertEquals(expected, trackingMap.keysUsed(), "All 50 distinct keys should be present without duplicates");
    }

    @Test
    void informAdditionalUsage_collectionThatThrows_propagatesException() {
        Collection<String> throwing = new ThrowingCollection();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> trackingMap.informAdditionalUsage(throwing), "Exception from iterator should propagate");
        assertEquals("Iterating error", ex.getMessage());
    }

    @Test
    void informAdditionalUsage_concurrentModification_throwsCME() {
        Collection<String> concurrent = new ConcurrentModifyingCollection();
        assertThrows(ConcurrentModificationException.class, () -> trackingMap.informAdditionalUsage(concurrent), "Concurrent modification during iteration should result in CME");
    }
}
