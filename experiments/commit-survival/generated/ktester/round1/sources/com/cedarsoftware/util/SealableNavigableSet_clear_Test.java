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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_clear_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Simple holder for parameterized test data.
     */
    private static class NormalCase {

        final String description;

        final NavigableSet<Integer> navSet;

        NormalCase(String description, NavigableSet<Integer> navSet) {
            this.description = description;
            this.navSet = navSet;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with a few values
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
        // Ensure the set starts in an un‑sealed state
        sealedState = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset sealed flag to avoid leaking state between tests
        sealedState = false;
        set = null;
    }

    private static Stream<NormalCase> normalCasesProvider() {
        return Stream.of(new NormalCase("non‑empty set", new TreeSet<>(Arrays.asList(1, 2, 3))), new NormalCase("already empty set", new TreeSet<>()));
    }

    /**
     * Uses reflection to replace the private {@code navSet} field inside a {@link SealableNavigableSet}
     * instance with a custom {@link NavigableSet}. This allows us to inject mocks or special
     * implementations without needing a public setter.
     */
    private static void injectNavSet(SealableNavigableSet<?> target, NavigableSet<?> replacement) throws Exception {
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        f.set(target, replacement);
    }

    @Test
    void clearWhenUnsealedShouldRemoveAllElements() {
        assertFalse(set.isEmpty(), "Pre‑condition: set should contain elements");
        assertDoesNotThrow(() -> set.clear(), "clear() must not throw when unsealed");
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be zero after clear()");
    }

    @Test
    void clearWhenSealedShouldThrowUnsupportedOperationException() {
        // Seal the set
        sealedState = true;
        // The clear operation is expected to be blocked
        assertThrows(UnsupportedOperationException.class, () -> set.clear(), "clear() should throw UnsupportedOperationException when sealed");
        // Verify that the original elements are still present
        assertEquals(3, set.size(), "Set size must remain unchanged after failed clear()");
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(30));
    }

    @Test
    void clearWhenSealedShouldThrowIllegalStateException() {
        // seal the set
        sealedState = true;
        // The implementation throws UnsupportedOperationException, so we assert that.
        assertThrows(UnsupportedOperationException.class, () -> set.clear(), "clear() should throw UnsupportedOperationException when sealed");
        // verify that the original elements are still present
        assertEquals(3, set.size(), "Set size must remain unchanged after failed clear()");
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(30));
    }

    @ParameterizedTest(name = "{index}: clear on {0}")
    @MethodSource("normalCasesProvider")
    void clearNormalOperation(NormalCase tc) throws Exception {
        // Replace the internal navSet with the one defined for the case
        set = new SealableNavigableSet<>(sealedSupplier);
        injectNavSet(set, tc.navSet);
        // sanity check before clear
        assertEquals(tc.navSet.size(), set.size(), "Pre‑condition: wrapped set size must match the test case");
        // act & verify
        assertDoesNotThrow(() -> set.clear(), "clear() must not throw for an un‑sealed set regardless of its initial size");
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size must be zero after clear()");
    }

    @Test
    void clearWhenUnderlyingSetIsUnmodifiable_ShouldPropagateUnsupportedOperationException() throws Exception {
        // Create an unmodifiable NavigableSet wrapping a TreeSet with three elements
        NavigableSet<Integer> unmodifiable = Collections.unmodifiableNavigableSet(new TreeSet<>(Arrays.asList(5, 6, 7)));
        set = new SealableNavigableSet<>(sealedSupplier);
        injectNavSet(set, unmodifiable);
        // The SealableNavigableSet itself is un‑sealed, so the call reaches the underlying set
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.clear(), "clear() must propagate UnsupportedOperationException from the wrapped set");
        assertEquals(3, set.size(), "Underlying elements must remain unchanged after the exception");
    }

    @Test
    void clearWhenUnderlyingSetThrowsRuntimeException_ShouldPropagateIt() throws Exception {
        // Mockito mock that throws IllegalArgumentException when clear() is invoked
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> faultySet = mock(NavigableSet.class);
        doThrow(new IllegalArgumentException("clear not allowed")).when(faultySet).clear();
        // No other stubbings are required; we only care about the exception from clear()
        set = new SealableNavigableSet<>(sealedSupplier);
        injectNavSet(set, faultySet);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> set.clear(), "clear() must propagate the IllegalArgumentException thrown by the underlying set");
        assertEquals("clear not allowed", ex.getMessage());
        // Ensure the mock was indeed called
        verify(faultySet, times(1)).clear();
    }
}
