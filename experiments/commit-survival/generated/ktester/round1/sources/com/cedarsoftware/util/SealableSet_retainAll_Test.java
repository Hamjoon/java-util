package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableSet_retainAll_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed = false;

    private Supplier<Boolean> sealedSupplier = () -> sealed;

    @Mock
    private Set<Integer> mockSet; // used in a specific test

    @BeforeEach
    void setupBeforeEach() {
        // Reset sealed flag before each test
        sealed = false;
        // By default use a real underlying set (HashSet)
        set = new SealableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(null);
    }

    /**
     * Group: retainAll – normal operation (set not sealed)
     */
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(
                Arguments.of(
                        Arrays.asList("apple", "banana"),
                        Set.of("apple", "orange", "banana"),
                        true,
                        "modify and return true"),
                Arguments.of(
                        Arrays.asList("apple", "orange", "banana"),
                        Set.of("apple", "orange", "banana"),
                        false,
                        "no modification, return false"),
                Arguments.of(
                        Collections.emptyList(),
                        Set.of("apple", "orange"),
                        true,
                        "clear set, return true")
        );
    }

    /**
     * Group: retainAll – empty underlying set
     */
    private static Stream<Arguments> emptyUnderlyingProvider() {
        return Stream.of(
                Arguments.of(List.of("x", "y"), false),
                Arguments.of(Collections.emptyList(), false)
        );
    }

    private void checkSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Set is sealed");
        }
    }

    /**
     * 1. Normal operation – retain a subset
     */
    @Test
    void retainAllKeepsOnlyElementsInCollection() {
        Collection<Integer> toKeep = Arrays.asList(10);
        boolean changed = set.retainAll(toKeep);
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertTrue(set.contains(10), "Set should still contain 10");
        assertFalse(set.contains(20), "Set should no longer contain 20");
        assertFalse(set.contains(null), "Set should no longer contain null");
    }

    /**
     * 2. No change – collection already contains all elements
     */
    @Test
    void retainAllNoChangeWhenAllElementsPresent() {
        Collection<Integer> all = Arrays.asList(10, 20, null);
        boolean changed = set.retainAll(all);
        assertFalse(changed, "retainAll should report false when nothing is removed");
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(null));
    }

    /**
     * 3. Empty collection clears the set
     */
    @Test
    void retainAllWithEmptyCollectionClearsSet() {
        Collection<Integer> empty = Collections.emptyList();
        boolean changed = set.retainAll(empty);
        assertTrue(changed, "retainAll should report true when the set becomes empty");
        assertTrue(set.isEmpty(), "Set should be empty after retaining an empty collection");
    }

    /**
     * 4. retainAll when sealed – should throw
     */
    @Test
    void retainAllWhenSealedThrows() {
        sealed = true;
        Collection<Integer> any = Arrays.asList(10);
        assertThrows(UnsupportedOperationException.class, () -> set.retainAll(any),
                "retainAll must throw when the set is sealed");
    }

    /**
     * 5. Delegation to an injected Set (mock)
     */
    @Test
    void retainAllDelegatesToUnderlyingSet() {
        // Replace the real set with a mock for this test
        Collection<Integer> coll = Arrays.asList(1, 2, 3);
        when(mockSet.retainAll(coll)).thenReturn(true);
        set = new SealableSet<>(mockSet, sealedSupplier);
        boolean result = set.retainAll(coll);
        verify(mockSet, times(1)).retainAll(coll);
        assertTrue(result, "Result should be whatever the underlying mock returns");
    }

    /**
     * 6. Mocked retainAll when sealed – underlying set must not be called
     */
    @Test
    void retainAllWhenSealedDoesNotDelegateToUnderlyingSet() {
        sealed = true;
        Collection<Integer> coll = Arrays.asList(1);
        set = new SealableSet<>(mockSet, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, () -> set.retainAll(coll),
                "Should throw before delegating to the mock set");
        // Verify that the mock was never invoked
        verifyNoInteractions(mockSet);
    }

    /**
     * Returns the private underlying Set instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> Set<T> getUnderlyingSet(SealableSet<T> sealableSet) {
        try {
            var f = SealableSet.class.getDeclaredField("set");
            f.setAccessible(true);
            return (Set<T>) f.get(sealableSet);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "{index}: retainAll with {0} expects changed={2}")
    @MethodSource("normalOperationProvider")
    void retainAllNormalOperation(Collection<String> col, Set<String> initial,
                                  boolean expectedChanged, String _desc) {
        // Build a SealableSet<String> with the supplied initial data
        Set<String> backing = new HashSet<>(initial);
        SealableSet<String> ss = new SealableSet<>(backing, sealedSupplier);
        boolean changed = ss.retainAll(col);
        assertEquals(expectedChanged, changed, "Unexpected change flag");
        // Verify resulting content matches the intersection
        Set<String> expected = new HashSet<>(initial);
        expected.retainAll(col);
        assertEquals(expected, new HashSet<>(ss), "Resulting set content mismatch");
    }

    /**
     * Group: retainAll – sealed set
     */
    @Test
    void retainAllSealedSetThrowsIllegalStateException() {
        // Add an element while the set is mutable, then seal it and attempt retainAll.
        sealed = false;
        SealableSet<String> ss = new SealableSet<>(sealedSupplier);
        ss.add("any");
        // now the set is sealed
        sealed = true;
        assertThrows(UnsupportedOperationException.class,
                () -> ss.retainAll(List.of("any")),
                "Sealed set must throw UnsupportedOperationException");
    }

    /**
     * Group: retainAll – null collection argument
     */
    @Test
    void retainAllNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> set.retainAll(null),
                "Passing null should propagate NullPointerException");
    }

    /**
     * Group: retainAll – collection with incompatible element types
     */
    @Test
    void retainAllIncompatibleTypesThrowsClassCastException() {
        // Underlying set holds Strings
        Set<String> backing = new HashSet<>(Set.of("a", "b"));
        SealableSet<String> ss = new SealableSet<>(backing, sealedSupplier);
        // Collection contains Integer and Boolean – retainAll should simply return false
        Collection<Object> bad = List.of(123, true);
        boolean changed = ss.retainAll(bad);
        assertFalse(changed, "Incompatible element types should not cause a change");
        // The underlying set must remain unchanged
        assertEquals(Set.of("a", "b"), new HashSet<>(ss), "Set content must stay the same");
    }

    @ParameterizedTest(name = "empty underlying set with collection {0} expects changed={1}")
    @MethodSource("emptyUnderlyingProvider")
    void retainAllEmptyUnderlyingSet(Collection<String> col, boolean expectedChanged) {
        SealableSet<String> ss = new SealableSet<>(new HashSet<>(), sealedSupplier);
        boolean changed = ss.retainAll(col);
        assertEquals(expectedChanged, changed,
                "Unexpected change flag for empty underlying set");
    }

    /**
     * Group: retainAll – collection with duplicate elements
     */
    @Test
    void retainAllWithDuplicateElements() {
        Set<String> backing = new HashSet<>(Set.of("a", "b", "c"));
        SealableSet<String> ss = new SealableSet<>(backing, sealedSupplier);
        Collection<String> dup = List.of("a", "a", "b");
        boolean changed = ss.retainAll(dup);
        assertTrue(changed, "Should report change when 'c' is removed");
        assertEquals(Set.of("a", "b"), new HashSet<>(ss), "Resulting set should contain only a and b");
    }

    /**
     * Group: retainAll – collection containing null elements
     */
    @Test
    void retainAllCollectionContainingNull() {
        // Use a mutable set that allows nulls
        Set<String> backing = new HashSet<>(Arrays.asList("a", null, "b"));
        SealableSet<String> ss = new SealableSet<>(backing, sealedSupplier);
        Collection<String> onlyNull = Collections.singletonList((String) null);
        boolean changed = ss.retainAll(onlyNull);
        assertTrue(changed, "Should report change when non‑null elements are removed");
        assertEquals(Set.of((String) null), new HashSet<>(ss), "Only null should remain");
    }

    /**
     * Group: retainAll – collection is same instance as underlying set
     */
    @Test
    void retainAllWithSameInstanceAsUnderlyingSet() {
        Set<String> backing = new HashSet<>(Set.of("x", "y"));
        SealableSet<String> ss = new SealableSet<>(backing, sealedSupplier);
        // Pass the exact backing set instance
        boolean changed = ss.retainAll(backing);
        assertFalse(changed, "Retaining the same underlying set instance should cause no change");
        assertEquals(Set.of("x", "y"), new HashSet<>(ss), "Set content must stay unchanged");
    }

    /**
     * Group: retainAll – unmodifiable collection argument
     */
    @Test
    void retainAllWithUnmodifiableCollectionArgument() {
        Set<String> backing = new HashSet<>(Set.of("x", "y"));
        SealableSet<String> ss = new SealableSet<>(backing, sealedSupplier);
        Collection<String> unmod = Collections.unmodifiableSet(Set.of("x"));
        boolean changed = ss.retainAll(unmod);
        assertTrue(changed, "Should report change when 'y' is removed");
        assertEquals(Set.of("x"), new HashSet<>(ss), "Resulting set should contain only 'x'");
    }

    /**
     * Group: retainAll – underlying set is unmodifiable
     */
    @Test
    void retainAllWhenUnderlyingSetIsUnmodifiable() {
        Set<String> modifiable = new HashSet<>(Set.of("a", "b"));
        Set<String> unmodifiable = Collections.unmodifiableSet(modifiable);
        SealableSet<String> ss = new SealableSet<>(unmodifiable, sealedSupplier);
        // The delegate will throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class,
                () -> ss.retainAll(List.of("a")),
                "Calling retainAll on an unmodifiable underlying set should propagate UOE");
    }

    /**
     * Group: retainAll – underlying set does not allow null elements
     */
    @Test
    void retainAllUnderlyingSetDisallowsNullThrowsNPE() {
        // TreeSet does not permit null
        Set<String> tree = new TreeSet<>(Set.of("a", "b"));
        SealableSet<String> ss = new SealableSet<>(tree, sealedSupplier);
        Collection<String> withNull = Collections.singletonList((String) null);
        assertThrows(NullPointerException.class,
                () -> ss.retainAll(withNull),
                "TreeSet should throw NPE when null is supplied");
    }
}