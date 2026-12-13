package com.cedarsoftware.util;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableSet_removeAll_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed = false;

    private Supplier<Boolean> sealedSupplier = () -> sealed;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the sealed flag is reset before each test
        sealed = false;
        // The public constructor that accepts a Supplier<Boolean> is used.
        set = new SealableSet<>(sealedSupplier);
        // Populate the set with deterministic content for the normal‑operation tests.
        set.add(10);
        set.add(20);
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        set = null;
    }

    /**
     * Provides test data for the normal unsealed scenarios.
     */
//     private static Stream<Arguments> normalRemoveAllProvider() {
//         return Stream.of(
//                 // Empty collection – nothing removed, method returns false
//                 Arguments.of(Collections.emptyList(), false, Set.of(10, 20, null)),
//                 // All matching elements – both 10 and 20 are removed, returns true
//                 Arguments.of(Arrays.asList(10, 20), true, Set.of((Integer) null)),
//                 // No matching elements – set unchanged, returns false
//                 Arguments.of(Arrays.asList(30, 40), false, Set.of(10, 20, null)),
//                 // Mixed match – only 10 removed, returns true
//                 Arguments.of(Arrays.asList(10, 99), true, Set.of(20, null)),
//                 // Collection containing null – null element removed, returns true
//                 Arguments.of(Collections.singletonList(null), true, Set.of(10, 20))
//         );
//     }

    /**
     * Helper that replaces the private {@code set} field of a {@link SealableSet}
     * instance via reflection.
     */
    private static <T> void injectDelegateSet(SealableSet<T> sealableSet, Set<T> delegate) {
        try {
            var f = SealableSet.class.getDeclaredField("set");
            f.setAccessible(true);
            f.set(sealableSet, delegate);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject delegate set", e);
        }
    }

    /**
     * Helper that throws if the set is currently sealed.
     */
    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("This set has been sealed and is now immutable");
        }
    }

//     @Test
//     void testRemoveAllWhenNotSealed_RemovesExistingElements() {
//         Collection<Integer> toRemove = Arrays.asList(10, null);
//         boolean changed = set.removeAll(toRemove);
//         assertTrue(changed, "removeAll should return true when it modifies the set");
//         assertFalse(set.contains(10), "Set should no longer contain 10");
//         assertFalse(set.contains(null), "Set should no longer contain null");
//         assertTrue(set.contains(20), "Set should still contain 20");
//         assertEquals(1, set.size(), "Set size should be 1 after removal");
//     }

//     @Test
//     void testRemoveAllWhenNotSealed_NoMatchingElements() {
//         Collection<Integer> toRemove = Arrays.asList(30, 40);
//         boolean changed = set.removeAll(toRemove);
//         assertFalse(changed, "removeAll should return false when nothing is removed");
//         assertTrue(set.contains(10));
//         assertTrue(set.contains(20));
//         assertTrue(set.contains(null));
//         assertEquals(3, set.size(), "Set size should remain unchanged");
//     }

    @Test
    void testRemoveAllWhenNotSealed_EmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        boolean changed = set.removeAll(empty);
        assertFalse(changed, "removeAll should return false for an empty collection");
        assertEquals(3, set.size(), "Set size should remain unchanged");
    }

//     @Test
//     void testRemoveAllWhenSealed_ThrowsIllegalStateException() {
//         sealed = true;
//         Collection<Integer> toRemove = Arrays.asList(10, 20);
//         assertThrows(IllegalStateException.class, () -> set.removeAll(toRemove));
//     }

    @Test
    void testRemoveAll_NullCollection_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> set.removeAll(null),
                "Calling removeAll with a null collection must throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] removeAll({0}) → changed={1}")
    @MethodSource("normalRemoveAllProvider")
    void testRemoveAll_Unsealed_NormalOperation(Collection<Integer> toRemove,
                                                boolean expectedChanged,
                                                Set<Integer> expectedRemaining) {
        // Act
        boolean changed = set.removeAll(toRemove);
        // Assert return flag
        assertEquals(expectedChanged, changed,
                "removeAll should return " + expectedChanged + " for collection " + toRemove);
        // Assert set contents
        for (Integer element : expectedRemaining) {
            assertTrue(set.contains(element), "Set should still contain " + element);
        }
        // Verify that no unexpected elements remain
        assertEquals(expectedRemaining.size(), set.size(),
                "Set size should match expected remaining elements");
    }

    @Test
    void testRemoveAll_UnderlyingSetDisallowsNull_PropagatesNullPointerException() {
        // Use a TreeSet which does not permit null elements
        Set<Integer> treeSet = new TreeSet<>();
        treeSet.add(1);
        treeSet.add(2);
        injectDelegateSet(set, treeSet);
        // Collection containing a null should cause the underlying TreeSet to throw NPE
        Collection<Integer> toRemove = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> set.removeAll(toRemove),
                "Underlying TreeSet should propagate NullPointerException for null element");
    }

//     @Test
//     void testRemoveAll_UnderlyingSetUnmodifiable_PropagatesUnsupportedOperationException() {
//         // Wrap a mutable set with Collections.unmodifiableSet
//         Set<Integer> mutable = new HashSet<>(Arrays.asList(1, 2, 3));
//         Set<Integer> unmodifiable = Collections.unmodifiableSet(mutable);
//         injectDelegateSet(set, unmodifiable);
//         Collection<Integer> toRemove = Collections.singletonList(1);
//         assertThrows(UnsupportedOperationException.class, () -> set.removeAll(toRemove),
//                 "Unmodifiable delegate set must propagate UnsupportedOperationException");
//     }

//     @Test
//     void testRemoveAll_UnderlyingSetTypeMismatch_PropagatesClassCastException() {
//         // Underlying set holds Integers
//         Set<Integer> intSet = new HashSet<>(Arrays.asList(1, 2, 3));
//         injectDelegateSet(set, intSet);
//         // Collection contains a String – removeAll on the delegate will throw ClassCastException
//         Collection<String> mismatched = Collections.singletonList("string");
//         @SuppressWarnings("unchecked")
//         Collection<?> raw = (Collection<?>) mismatched;
//         assertThrows(ClassCastException.class, () -> set.removeAll(raw),
//                 "Delegate set should propagate ClassCastException for incompatible element types");
//     }
}