package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactCIHashSet_getNewSet_Test {

    private TestableCompactCIHashSet<String> testSet;

    /**
     * Simple concrete subclass that exposes the protected {@code getNewSet()}
     * method and satisfies the abstract contract of {@link CompactCIHashSet}.
     *
     * @param <E> element type
     */
    private static class TestableCompactCIHashSet<E> extends CompactCIHashSet<E> {

        /**
         * Delegates to the superclass implementation of {@code getNewSet()}.
         */
        Set<E> invokeGetNewSet() {
            return super.getNewSet();
        }

        /**
         * The case‑insensitive flag – the actual value is irrelevant for this test.
         */
        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        testSet = new TestableCompactCIHashSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to aid GC; not strictly necessary.
        testSet = null;
    }

    @Test
    void getNewSet_ShouldReturnNull() {
        // When
        Set<String> result = testSet.invokeGetNewSet();
        // Then
        assertNull(result, "CompactCIHashSet#getNewSet() should return null");
    }
}
