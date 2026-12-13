package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicLong_Test {

    /**
     * The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Subclass that overrides {@code get()} to throw a checked RuntimeException.
     */
    private static class AtomicBooleanThrowingGet extends AtomicBoolean {

        private static final long serialVersionUID = 1L;

        AtomicBooleanThrowingGet(boolean initialValue) {
            super(initialValue);
        }

//         @Override
//         public boolean get() {
//             throw new RuntimeException("boom from get()");
//         }
    }

    /**
     * Subclass that overrides {@code get()} to throw an AssertionError (an {@code Error}).
     */
    private static class AtomicBooleanThrowingErrorGet extends AtomicBoolean {

        private static final long serialVersionUID = 1L;

        AtomicBooleanThrowingErrorGet(boolean initialValue) {
            super(initialValue);
        }

//         @Override
//         public boolean get() {
//             throw new AssertionError("assertion error from get()");
//         }
    }

    /**
     * Simple subclass that does not change behaviour – used to verify that
     * casting works with subclasses.
     */
    private static class AtomicBooleanSubclass extends AtomicBoolean {

        private static final long serialVersionUID = 1L;

        AtomicBooleanSubclass(boolean initialValue) {
            super(initialValue);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock interactions before each test.
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock Converter was not used by the method.
        verifyNoInteractions(mockConverter);
    }

    @Test
    @DisplayName("toAtomicLong returns 1 when AtomicBoolean is true")
    void testToAtomicLong_True() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(1L, result.get(), "AtomicLong value should be 1 for true AtomicBoolean");
    }

    @Test
    @DisplayName("toAtomicLong returns 0 when AtomicBoolean is false")
    void testToAtomicLong_False() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(0L, result.get(), "AtomicLong value should be 0 for false AtomicBoolean");
    }

    @Test
    @DisplayName("toAtomicLong throws NullPointerException when source is null")
    void testToAtomicLong_NullSource() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toAtomicLong(source, mockConverter), "Method should throw NPE when source is null");
    }

    @Test
    @DisplayName("toAtomicLong throws ClassCastException when source is not an AtomicBoolean")
    void testToAtomicLong_ClassCastException() {
        // given
        Object source = Integer.valueOf(5);
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicLong(source, mockConverter), "Method should throw ClassCastException for non‑AtomicBoolean input");
    }

    @Test
    @DisplayName("toAtomicLong works even if the supplied Converter would throw when used")
    void testToAtomicLong_ConverterNeverInvoked() {
        // given: a mock Converter that throws on any method call
        Converter throwingConverter = mock(Converter.class);
        doThrow(new IllegalStateException("Should not be called")).when(throwingConverter).convert(any(), any());
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, throwingConverter);
        // then
        assertNotNull(result);
        assertEquals(1L, result.get(), "Result should still be 1 despite a 'dangerous' converter");
        // No interaction verification needed for this local mock – we only care that the method didn't call it.
    }

    /* --------------------------------------------------------------
     *  Result immutability tests
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Returned AtomicLong is immutable with respect to later changes in the source")
    void testResultImmutability_True() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // mutate source after conversion
        source.set(false);
        assertEquals(1L, result.get(), "AtomicLong should retain the original true value");
    }

    @Test
    @DisplayName("Returned AtomicLong is immutable with respect to later changes in the source (false case)")
    void testResultImmutability_False() {
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // mutate source after conversion
        source.set(true);
        assertEquals(0L, result.get(), "AtomicLong should retain the original false value");
    }

    /* --------------------------------------------------------------
     *  Instance uniqueness test
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Two calls produce distinct AtomicLong instances")
    void testInstanceUniqueness() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicLong first = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        AtomicLong second = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        assertNotSame(first, second, "Each invocation should return a new AtomicLong instance");
        assertEquals(1L, first.get());
        assertEquals(1L, second.get());
    }

    /* --------------------------------------------------------------
     *  Subclass handling tests
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Subclass of AtomicBoolean is accepted and correctly converted")
    void testSubclassAtomicBoolean() {
        AtomicBoolean source = new AtomicBooleanSubclass(true);
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        assertEquals(1L, result.get(), "Subclass instance with true should yield AtomicLong(1)");
    }

    @Test
    @DisplayName("RuntimeException thrown from overridden get() propagates")
    void testGetterRuntimeExceptionPropagation() {
        // Create a mock AtomicBoolean that throws a RuntimeException when get() is called
        AtomicBoolean source = mock(AtomicBoolean.class);
        when(source.get()).thenThrow(new RuntimeException("boom from get()"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> AtomicBooleanConversions.toAtomicLong(source, mockConverter), "RuntimeException from get() should propagate");
        assertTrue(thrown.getMessage().contains("boom"));
    }

    @Test
    @DisplayName("Error (AssertionError) thrown from overridden get() propagates unchanged")
    void testGetterErrorPropagation() {
        // Create a mock AtomicBoolean that throws an AssertionError when get() is called
        AtomicBoolean source = mock(AtomicBoolean.class);
        when(source.get()).thenThrow(new AssertionError("assertion error from get()"));
        AssertionError thrown = assertThrows(AssertionError.class, () -> AtomicBooleanConversions.toAtomicLong(source, mockConverter), "AssertionError from get() should propagate");
        assertTrue(thrown.getMessage().contains("assertion"));
    }
}