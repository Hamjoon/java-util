package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_retainAll_Test {

    private CaseInsensitiveSet<String> caseInsensitiveSet;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test case.
        caseInsensitiveSet = new CaseInsensitiveSet<>();
        caseInsensitiveSet.add("Apple");
        caseInsensitiveSet.add("Banana");
        caseInsensitiveSet.add("Cherry");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        caseInsensitiveSet = null;
    }

    private static Stream<Arguments> provideAllElementsCases() {
        // Cases where the supplied collection contains all existing elements (case‑insensitive)
        return Stream.of(
                Arguments.of(Arrays.asList("apple", "banana", "cherry"), false,
                        Arrays.asList("Apple", "Banana", "Cherry")),
                Arguments.of(Arrays.asList("APPLE", "BANANA", "CHERRY"), false,
                        Arrays.asList("Apple", "Banana", "Cherry"))
        );
    }

    private static Stream<Arguments> providePartialRemovalCases() {
        // Cases where only a subset matches
        return Stream.of(
                Arguments.of(Arrays.asList("apple"), true,
                        Collections.singletonList("Apple")),
                Arguments.of(Arrays.asList("banana"), true,
                        Collections.singletonList("Banana")),
                Arguments.of(Arrays.asList("banana", "apple"), true,
                        Arrays.asList("Apple", "Banana"))
        );
    }

    private static Stream<Arguments> provideEmptyCollectionCases() {
        // Empty collection should clear the set
        return Stream.of(
                Arguments.of(Collections.emptyList(), true, Collections.emptyList())
        );
    }

    @Test
    void retainAll_NoChange_ReturnsFalse() {
        // GIVEN a collection that contains all elements of the set (case‑insensitive)
        Collection<String> retainCollection = Arrays.asList("Apple", "Banana", "Cherry");
        // WHEN retainAll is invoked
        boolean changed = caseInsensitiveSet.retainAll(retainCollection);
        // THEN the set is unchanged and the method returns false
        assertFalse(changed, "retainAll should return false when nothing is removed");
        assertEquals(3, caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.containsAll(retainCollection));
    }

    @Test
    void retainAll_SomeElementsRemoved_ReturnsTrue() {
        // GIVEN a collection that only contains a subset of the set
        Collection<String> retainCollection = Collections.singletonList("Banana");
        // WHEN retainAll is invoked
        boolean changed = caseInsensitiveSet.retainAll(retainCollection);
        // THEN only the intersecting element remains and the method returns true
        assertTrue(changed, "retainAll should return true when elements are removed");
        assertEquals(1, caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.contains("Banana"));
        assertFalse(caseInsensitiveSet.contains("Apple"));
        assertFalse(caseInsensitiveSet.contains("Cherry"));
    }

    @Test
    void retainAll_CaseInsensitiveMatching_RemovesCorrectly() {
        // GIVEN a collection that matches elements ignoring case
        Collection<String> retainCollection = Arrays.asList("apple", "CHERRY");
        // WHEN retainAll is invoked
        boolean changed = caseInsensitiveSet.retainAll(retainCollection);
        // THEN the set keeps the case‑preserving original strings and reports a change
        assertTrue(changed, "retainAll should detect removal when case‑insensitive match is used");
        assertEquals(2, caseInsensitiveSet.size());
        // The original case versions should still be present
        assertTrue(caseInsensitiveSet.contains("Apple"));
        assertTrue(caseInsensitiveSet.contains("Cherry"));
        // The element that did not match (Banana) should be gone
        assertFalse(caseInsensitiveSet.contains("Banana"));
    }

    @Test
    void retainAll_EmptyCollection_ClearsSet() {
        // GIVEN an empty collection
        Collection<String> empty = Collections.emptyList();
        // WHEN retainAll is invoked
        boolean changed = caseInsensitiveSet.retainAll(empty);
        // THEN the set becomes empty and the method reports a change
        assertTrue(changed, "retainAll should return true when all elements are removed");
        assertTrue(caseInsensitiveSet.isEmpty());
    }

    @Test
    void retainAll_NullElementsInCollection_IgnoresNulls() {
        // GIVEN a collection that contains null and a valid element
        Collection<String> retainCollection = Arrays.asList(null, "Banana");
        // WHEN retainAll is invoked
        boolean changed = caseInsensitiveSet.retainAll(retainCollection);
        // THEN only "Banana" remains; null is simply ignored because the set never contained null
        assertTrue(changed, "retainAll should return true when elements are removed");
        assertEquals(1, caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.contains("Banana"));
        assertFalse(caseInsensitiveSet.contains("Apple"));
        assertFalse(caseInsensitiveSet.contains("Cherry"));
    }

    @ParameterizedTest(name = "retainAll with all elements present – expect changed={1}")
    @MethodSource("provideAllElementsCases")
    void retainAll_AllElementsPresent(Collection<String> collection, boolean expectedChanged,
                                      List<String> expectedContents) {
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertEquals(expectedChanged, changed, "Unexpected change flag");
        assertEquals(expectedContents.size(), caseInsensitiveSet.size(),
                "Unexpected set size after retainAll");
        assertTrue(caseInsensitiveSet.containsAll(expectedContents),
                "Set does not contain the expected elements");
    }

    @ParameterizedTest(name = "retainAll with partial match – expect changed={1}")
    @MethodSource("providePartialRemovalCases")
    void retainAll_PartialMatch(Collection<String> collection, boolean expectedChanged,
                               List<String> expectedContents) {
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertEquals(expectedChanged, changed);
        assertEquals(expectedContents.size(), caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.containsAll(expectedContents));
    }

    @ParameterizedTest(name = "retainAll with empty collection – expect changed={1}")
    @MethodSource("provideEmptyCollectionCases")
    void retainAll_EmptyCollection(Collection<String> collection, boolean expectedChanged,
                                  List<String> expectedContents) {
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertEquals(expectedChanged, changed);
        assertEquals(expectedContents.size(), caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.isEmpty());
    }

    @Test
    void retainAll_SetContainsNull_CollectionContainsNullAndString_NoChange() throws Exception {
        // Put a null entry into the set via reflection (the public add(null) would NPE)
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> internalMap = (Map<Object, Object>) mapField.get(caseInsensitiveSet);
        // direct insertion of null key
        internalMap.put(null, null);
        // Collection contains same string (different case) and null
        Collection<Object> collection = Arrays.asList("apple", null);
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertFalse(changed, "retainAll should report no change when both elements are retained");
        // Apple, Banana, Cherry, null
        assertEquals(4, caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.contains("Apple"));
        assertTrue(caseInsensitiveSet.contains(null));
    }

    @Test
    void retainAll_DuplicateAndDifferentCaseEntries_NoChange() {
        // Collection with duplicates and different capitalisation
        Collection<String> collection = Arrays.asList("APPLE", "BANANA", "APPLE");
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertFalse(changed, "retainAll should report no change when all elements are present");
        assertEquals(3, caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.containsAll(Arrays.asList("Apple", "Banana", "Cherry")));
    }

    @Test
    void retainAll_MixedTypes_OnlyStringMatches_NoChange() {
        // Collection mixes non‑String type with a matching string (different case)
        Collection<Object> collection = Arrays.asList(123, "apple");
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertFalse(changed, "retainAll should not change the set when the matching string is present");
        assertEquals(3, caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.contains("Apple"));
        assertTrue(caseInsensitiveSet.contains("Banana"));
        assertTrue(caseInsensitiveSet.contains("Cherry"));
    }

    @Test
    void retainAll_MixedNonMatchingTypes_AllRemoved() {
        // Collection contains only non‑matching elements of a different type
        Collection<Object> collection = Arrays.asList(123, 456);
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertTrue(changed, "retainAll should report a change when nothing matches");
        assertTrue(caseInsensitiveSet.isEmpty(), "Set should be empty after retainAll");
    }

    @Test
    void retainAll_NullCollection_ThrowsNPE() {
        // Passing null as the collection argument should result in NPE
        assertThrows(NullPointerException.class,
                () -> caseInsensitiveSet.retainAll(null),
                "retainAll should throw NullPointerException for null argument");
    }

    @Test
    void retainAll_CollectionWithNullElement_ThrowsNPE() {
        // The implementation builds a CaseInsensitiveMap which does not allow null keys.
        Collection<Object> collection = Collections.singletonList(null);
        assertThrows(NullPointerException.class,
                () -> caseInsensitiveSet.retainAll(collection),
                "retainAll should throw NullPointerException when collection contains null");
    }

    @Test
    void retainAll_IteratorThrowsRuntimeException_PropagatesException() {
        // Mock a collection whose iterator throws a RuntimeException during iteration
        @SuppressWarnings("unchecked")
        Collection<Object> badCollection = mock(Collection.class);
        Iterator<Object> badIterator = mock(Iterator.class);
        when(badCollection.iterator()).thenReturn(badIterator);
        when(badIterator.hasNext()).thenThrow(new RuntimeException("Iterator failure"));
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> caseInsensitiveSet.retainAll(badCollection),
                "retainAll should propagate iterator RuntimeException");
        assertEquals("Iterator failure", ex.getMessage());
    }

    @Test
    void retainAll_EmptySet_WithNullInCollection_ReturnsTrueAndAddsNull() throws Exception {
        // Empty the set first
        caseInsensitiveSet.clear();
        // Insert null into the set via reflection (simulating a pre‑existing null entry)
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> internalMap = (Map<Object, Object>) mapField.get(caseInsensitiveSet);
        internalMap.put(null, null);
        // Collection contains only null
        Collection<Object> collection = Collections.singletonList(null);
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertTrue(changed, "retainAll should report a change when null is retained");
        assertEquals(1, caseInsensitiveSet.size());
        assertTrue(caseInsensitiveSet.contains(null));
    }

    @Test
    void retainAll_SetInitiallyEmpty_RetainOnEmptySet_NoChange() {
        // Ensure the set is empty
        caseInsensitiveSet.clear();
        // Collection with any element – set remains empty, no change
        Collection<String> collection = Collections.singletonList("anything");
        boolean changed = caseInsensitiveSet.retainAll(collection);
        assertFalse(changed, "retainAll should report no change when set is already empty");
        assertTrue(caseInsensitiveSet.isEmpty());
    }
}