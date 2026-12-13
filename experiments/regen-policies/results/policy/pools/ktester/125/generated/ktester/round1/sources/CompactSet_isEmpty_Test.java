package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompactSet_isEmpty_Test {

    /**
     * Instance used by the simple “given‑when‑then” tests.
     */
    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to guarantee isolation.
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make accidental reuse impossible.
        set = null;
    }

    /**
     * Supplies combinations of collections to be added via {@code addAll}
     * and the expected emptiness after a subsequent {@code clear()}.
     */
    private static Stream<Arguments> addAllClearProvider() {
        return Stream.of(// single element
        Arguments.of(Arrays.asList("x"), true), // multiple elements
        Arguments.of(Arrays.asList("a", "b", "c"), true), // empty collection
        Arguments.of(Collections.emptyList(), true));
    }

    @Test
    void isEmptyOnNewInstance() {
        // given: a freshly created CompactSet (handled by @BeforeEach)
        // when: we query its emptiness
        boolean empty = set.isEmpty();
        // then: it must be empty
        assertTrue(empty, "A newly created CompactSet should be empty");
        assertEquals(0, set.size(), "Size must be zero for an empty set");
    }

    @Test
    void isEmptyAfterAddAndRemove() {
        // given: a set with one element added
        assertTrue(set.add("foo"), "First addition must succeed");
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
        assertEquals(1, set.size(), "Size should be 1 after one addition");
        // when: the element is removed
        assertTrue(set.remove("foo"), "Removal of existing element must succeed");
        // then: the set reports empty again
        assertTrue(set.isEmpty(), "Set should be empty after removing its only element");
        assertEquals(0, set.size(), "Size must be zero after removal");
    }

    @Test
    void isEmptyWithBuilderConfiguration() {
        // given: a CompactSet built with custom configuration (case‑insensitive, sorted, compactSize 50)
        CompactSet<String> custom = CompactSet.<String>builder().caseSensitive(false).sortedOrder().compactSize(50).build();
        // when: we query emptiness before any element is added
        assertTrue(custom.isEmpty(), "Custom‑configured set should be empty initially");
        assertEquals(0, custom.size(), "Custom set size must be zero initially");
        // then: after adding an element it becomes non‑empty
        assertTrue(custom.add("Apple"));
        assertFalse(custom.isEmpty(), "Set should not be empty after adding an element");
    }

    @Test
    void isEmptyWhenConstructedFromNonEmptyCollection() {
        // given: a collection containing two distinct strings
        List<String> source = Arrays.asList("alpha", "beta");
        // when: we build a CompactSet from that collection
        CompactSet<String> fromCollection = new CompactSet<>(source);
        // then: the set must reflect the collection's contents
        assertFalse(fromCollection.isEmpty(), "Set built from a non‑empty collection must not be empty");
        assertEquals(2, fromCollection.size(), "Size must match the source collection");
        assertTrue(fromCollection.containsAll(source), "All source elements must be present");
    }

    @Test
    void isEmptyWhenConstructedFromEmptyCollection() {
        // given: an empty collection
        Collection<String> empty = Collections.emptyList();
        // when: we build a CompactSet from it
        CompactSet<String> fromEmpty = new CompactSet<>(empty);
        // then: the resulting set must be empty
        assertTrue(fromEmpty.isEmpty(), "Set built from an empty collection should be empty");
        assertEquals(0, fromEmpty.size(), "Size must be zero for an empty source collection");
    }

    @Test
    void isEmptyAfterClearingViaIterator() {
        // given: a set with several elements
        set.addAll(Arrays.asList("one", "two", "three"));
        assertFalse(set.isEmpty(), "Pre‑condition: set should not be empty");
        // when: we clear it using the iterator's remove method
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        // then: the set reports empty
        assertTrue(set.isEmpty(), "Set should be empty after iterator‑based clear");
        assertEquals(0, set.size(), "Size must be zero after iterator‑based clear");
    }

    @Test
    void isEmptyOnBuilderCreatedInstance() {
        // given: a set created via the builder with default configuration
        CompactSet<String> built = CompactSet.<String>builder().build();
        // when / then
        assertTrue(built.isEmpty(), "Builder‑created set should start empty");
        assertEquals(0, built.size(), "Size must be zero for a newly built set");
    }

    @Test
    void isEmptyAfterClear() {
        // given: a set with several elements
        set.addAll(Arrays.asList("one", "two", "three"));
        assertFalse(set.isEmpty(), "Pre‑condition: set must not be empty");
        // when: clear is invoked
        set.clear();
        // then: the set is empty again
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size must be zero after clear()");
    }

    @Test
    void isEmptyAfterAddAllAndClearViaIterator() {
        // given: a set populated via addAll
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty(), "Pre‑condition: set should not be empty after addAll");
        // when: we remove all elements using the iterator's remove()
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        // then: the set reports empty
        assertTrue(set.isEmpty(), "Set should be empty after iterator‑based removal of all elements");
        assertEquals(0, set.size(), "Size must be zero after iterator‑based clear");
    }

    @Test
    void isEmptyIdempotentClear() {
        // given: an already empty set
        assertTrue(set.isEmpty(), "Pre‑condition: set is empty");
        // when: clear is called on the empty set
        set.clear();
        // then: still empty
        assertTrue(set.isEmpty(), "Calling clear on an empty set must leave it empty");
    }

    @Test
    void isEmptyAfterAddingNullElement() {
        // given: a null element is added (CompactSet permits null)
        assertTrue(set.add(null), "Adding null should succeed");
        // then: set is not empty
        assertFalse(set.isEmpty(), "Set containing null must report not empty");
        assertEquals(1, set.size(), "Size must be 1 after adding null");
    }

    @Test
    void isEmptyAfterAddingAndRemovingNull() {
        // given: null added
        set.add(null);
        assertFalse(set.isEmpty(), "Set should not be empty after adding null");
        // when: null removed
        assertTrue(set.remove(null), "Removing null must succeed");
        // then: set is empty again
        assertTrue(set.isEmpty(), "Set should be empty after removing the null element");
        assertEquals(0, set.size(), "Size must be zero after removing null");
    }

    @Test
    void isEmptyAfterDuplicateAdds() {
        // given: same element added twice
        assertTrue(set.add("dup"), "First addition must succeed");
        assertFalse(set.add("dup"), "Second addition should be ignored (duplicate)");
        // then: set is not empty and size is 1
        assertFalse(set.isEmpty(), "Set with a duplicate addition must still be non‑empty");
        assertEquals(1, set.size(), "Size must reflect distinct elements only");
    }

    @Test
    void isEmptyAfterRemoveSingleElement() {
        // given: a single element added
        set.add("single");
        assertFalse(set.isEmpty(), "Set should not be empty after addition");
        // when: element removed
        assertTrue(set.remove("single"), "Removal must succeed");
        // then: empty again
        assertTrue(set.isEmpty(), "Set should be empty after removing its only element");
    }

    @Test
    void isEmptyAfterRemoveAll() {
        // given: several distinct elements
        set.addAll(Arrays.asList("x", "y", "z"));
        assertFalse(set.isEmpty(), "Pre‑condition: set not empty");
        // when: removeAll with a collection containing all elements
        assertTrue(set.removeAll(Arrays.asList("x", "y", "z")), "removeAll should remove all elements");
        // then: set is empty
        assertTrue(set.isEmpty(), "Set must be empty after removeAll of all elements");
        assertEquals(0, set.size(), "Size must be zero after removeAll");
    }

    @Test
    void isEmptyAfterRetainAllWithEmptyCollection() {
        // given: several elements
        set.addAll(Arrays.asList("p", "q"));
        assertFalse(set.isEmpty(), "Pre‑condition: set not empty");
        // when: retainAll with empty collection (should clear the set)
        assertTrue(set.retainAll(Collections.emptyList()), "retainAll with empty collection should clear the set");
        // then: empty
        assertTrue(set.isEmpty(), "Set must be empty after retainAll with empty collection");
        assertEquals(0, set.size(), "Size must be zero after retainAll");
    }

    @Test
    void isEmptyAfterIteratorRemoveLastElement() {
        // given: a set with two elements
        set.addAll(Arrays.asList("first", "second"));
        assertEquals(2, set.size());
        // when: iterator removes first element, then second element
        Iterator<String> it = set.iterator();
        // points to "first"
        it.next();
        // remove "first"
        it.remove();
        // points to "second"
        it.next();
        // remove "second"
        it.remove();
        // then: set is empty
        assertTrue(set.isEmpty(), "Set should be empty after iterator removes all elements");
        assertEquals(0, set.size(), "Size must be zero after iterator removals");
    }

    @Test
    void isEmptyFromCollectionWithDuplicates() {
        // given: collection containing duplicate values
        List<String> dupList = Arrays.asList("a", "a", "b");
        // when: construct set from that collection
        CompactSet<String> fromDup = new CompactSet<>(dupList);
        // then: set is not empty and contains distinct elements only
        assertFalse(fromDup.isEmpty(), "Set built from collection with duplicates must not be empty");
        assertEquals(2, fromDup.size(), "Size must reflect distinct elements");
        assertTrue(fromDup.containsAll(Arrays.asList("a", "b")), "Distinct elements must be present");
    }

    @Test
    void isEmptyFromAnotherEmptyCompactSetViaAddAll() {
        // given: an empty source CompactSet
        CompactSet<String> emptySource = new CompactSet<>();
        // when: a new set adds all elements from the empty source
        CompactSet<String> target = new CompactSet<>();
        target.addAll(emptySource);
        // then: target remains empty
        assertTrue(target.isEmpty(), "Adding all from an empty CompactSet must result in an empty set");
        assertEquals(0, target.size(), "Size must be zero");
    }

    @Test
    void isEmptyDelegatesToUnderlyingCompactMap() throws Exception {
        // Create a fresh set and replace its internal map with a Mockito mock.
        CompactSet<String> mockedSet = new CompactSet<>();
        // Mock CompactMap (raw type is sufficient for this test)
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = mock(CompactMap.class);
        // Configure mock behavior for both true and false scenarios
        when(mockMap.isEmpty()).thenReturn(true);
        // Inject mock via reflection
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(mockedSet, mockMap);
        // Verify that isEmpty() returns the mock's value
        assertTrue(mockedSet.isEmpty(), "isEmpty() should return true when underlying map reports empty");
        verify(mockMap, times(1)).isEmpty();
        // Change mock to return false and test again
        reset(mockMap);
        when(mockMap.isEmpty()).thenReturn(false);
        assertFalse(mockedSet.isEmpty(), "isEmpty() should return false when underlying map reports non‑empty");
        verify(mockMap, times(1)).isEmpty();
    }

    @ParameterizedTest(name = "addAll {0} then clear -> isEmpty={1}")
    @MethodSource("addAllClearProvider")
    void isEmptyAfterAddAllThenClear(Collection<String> toAdd, boolean expectedEmpty) {
        // given
        set.addAll(toAdd);
        assertEquals(toAdd.isEmpty() ? 0 : toAdd.size(), set.size(), "Pre‑condition size check");
        // when
        set.clear();
        // then
        assertEquals(expectedEmpty, set.isEmpty(), "After clear() the set should be empty regardless of prior contents");
        assertEquals(0, set.size(), "Size must be zero after clear()");
    }
}