package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableSet_clear_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed = false;

    private Supplier<Boolean> sealedSupplier = () -> sealed;

    /**
     * Minimal Set implementation that delegates to an internal {@link HashSet}
     * but deliberately throws from {@link #clear()}.
     */
    private static class ThrowingSet<E> extends AbstractSet<E> {

        private final Set<E> delegate = new HashSet<>();

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException("clear() not supported");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SealableSet for each test and populate it with a few elements
        set = new SealableSet<>(sealedSupplier);
        set.add(1);
        set.add(2);
        set.add(null);
        // Ensure the set starts in an un‑sealed state
        sealed = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent
        set = null;
    }

    private static Stream<Arguments> unsealedClearProvider() {
        return Stream.of(Arguments.of("Non‑empty backing set", new HashSet<>(Arrays.asList(1, 2, 3, null))), Arguments.of("Already empty backing set", Collections.emptySet()));
    }

    /**
     * Helper used by the “underlying set throws” test to inject a custom delegate.
     */
    private <T> void setBackingSet(SealableSet<T> sealableSet, Set<T> delegate) {
        try {
            Field f = SealableSet.class.getDeclaredField("set");
            f.setAccessible(true);
            f.set(sealableSet, delegate);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testClearWhenUnsealedEmptiesSet() {
        // Pre‑condition: set contains three elements
        assertEquals(3, set.size());
        // Action
        set.clear();
        // Post‑condition: set is empty and contains no previously added elements
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be zero after clear()");
        assertFalse(set.contains(1));
        assertFalse(set.contains(2));
        assertFalse(set.contains(null));
    }

    @Test
    void testClearWhenSealedThrowsException() {
        // Seal the set
        sealed = true;
        // clear() must refuse to operate when sealed
        assertThrows(UnsupportedOperationException.class, set::clear);
    }

    @Test
    void testClearIdempotentOnEmptySet() {
        // Empty the set first
        set.clear();
        assertTrue(set.isEmpty());
        // Calling clear again should not throw and should leave the set empty
        assertDoesNotThrow(set::clear);
        assertTrue(set.isEmpty(), "Set should remain empty after a second clear()");
    }

    @Test
    void testClearAfterMutatingOperations() {
        // Perform a mixture of add/remove before clearing
        set.add(3);
        assertTrue(set.remove(1));
        // elements: 2, null, 3
        assertEquals(3, set.size());
        // Now clear
        set.clear();
        // Verify empty state
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains(2));
        assertFalse(set.contains(3));
        assertFalse(set.contains(null));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsealedClearProvider")
    void testClearWhenUnsealed(String description, Set<Integer> initialContents) {
        // Arrange – replace the backing set with the supplied initial contents
        replaceBackingSet(new HashSet<>(initialContents));
        // Pre‑condition
        assertEquals(initialContents.size(), set.size(), "Pre‑condition: size must match the supplied initial contents");
        // Act
        assertDoesNotThrow(set::clear, "clear() should not throw when un‑sealed");
        // Assert – the underlying set must be empty
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size must be zero after clear()");
        // Verify that none of the original elements are present
        for (Integer i : initialContents) {
            assertFalse(set.contains(i), "Element " + i + " must not be present after clear()");
        }
    }

    @Test
    void testClearWhenSealedAndNonEmptyThrowsException() {
        // Arrange – seal the set after it has been populated by @BeforeEach
        sealed = true;
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, set::clear, "clear() must refuse to operate when sealed");
        // The concrete type depends on the implementation of throwIfSealed()
        assertTrue(ex instanceof IllegalStateException || ex instanceof UnsupportedOperationException, "Expected IllegalStateException or UnsupportedOperationException, got: " + ex);
        // The underlying elements must stay untouched
        assertEquals(3, set.size(), "Underlying set must retain its elements");
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(null));
    }

    @Test
    void testClearWhenSealedAndEmptyThrowsException() throws Exception {
        // Arrange – make the backing set empty and then seal it
        // empty set
        replaceBackingSet(new HashSet<>());
        sealed = true;
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, set::clear, "clear() must still throw when sealed even if the set is already empty");
        assertTrue(ex instanceof IllegalStateException || ex instanceof UnsupportedOperationException, "Expected IllegalStateException or UnsupportedOperationException, got: " + ex);
        assertTrue(set.isEmpty(), "Set should remain empty");
    }

    @Test
    void testClearPropagatesExceptionFromUnderlyingSet() {
        // Arrange – a custom Set whose clear() throws UnsupportedOperationException
        SealableSet<Integer> throwingSet = new SealableSet<>(sealedSupplier);
        setBackingSet(throwingSet, new ThrowingSet<>());
        // Act & Assert – the exception from the delegate must propagate unchanged
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, throwingSet::clear, "Exception from underlying Set.clear() must be propagated");
        assertEquals("clear() not supported", ex.getMessage());
    }

    @Test
    void testClearWhenBackingSetIsNullThrowsNullPointerException() throws Exception {
        // Arrange – force the private field 'set' to null via reflection
        Field f = SealableSet.class.getDeclaredField("set");
        f.setAccessible(true);
        f.set(set, null);
        // Act & Assert
        assertThrows(NullPointerException.class, set::clear, "clear() should throw NPE when the internal backing set is null");
    }

    /**
     * Replaces the private {@code set} field of the current {@link #set} instance
     * with the supplied {@code newBackingSet}. Used to control the exact contents
     * of the underlying collection.
     */
    @SuppressWarnings("unchecked")
    private void replaceBackingSet(Set<Integer> newBackingSet) {
        try {
            Field f = SealableSet.class.getDeclaredField("set");
            f.setAccessible(true);
            f.set(set, newBackingSet);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}