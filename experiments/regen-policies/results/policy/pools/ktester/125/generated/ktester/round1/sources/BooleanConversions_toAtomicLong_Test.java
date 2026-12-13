package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class BooleanConversions_toAtomicLong_Test {

    @Mock
    private Converter // Converter is not used by the method, but required for the signature
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for the @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close Mockito mocks to avoid memory leaks
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Supplies valid Boolean inputs together with the expected long value.
     */
    private static Stream<Arguments> validBooleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, 1L, "Boolean.TRUE should map to 1"), Arguments.of(Boolean.FALSE, 0L, "Boolean.FALSE should map to 0"));
    }

    /**
     * Supplies inputs of incompatible types that should trigger a {@link ClassCastException}
     * when the method attempts to cast them to {@link Boolean}.
     */
    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("true", "String value should cause ClassCastException"), Arguments.of(123, "Integer value should cause ClassCastException"));
    }

    @Test
    void toAtomicLong_true_returnsOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        AtomicLong result = BooleanConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(1L, result.get(), "AtomicLong value should be 1 for Boolean.TRUE");
    }

    @Test
    void toAtomicLong_false_returnsZero() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        AtomicLong result = BooleanConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(0L, result.get(), "AtomicLong value should be 0 for Boolean.FALSE");
    }

    @Test
    void toAtomicLong_null_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicLong(source, mockConverter), "Passing null should result in NullPointerException due to unboxing");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("validBooleanProvider")
    void toAtomicLong_validBooleans_returnsExpectedAtomicLong(Boolean source, long expected, String description) {
        // WHEN
        AtomicLong result = BooleanConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(expected, result.get(), () -> "AtomicLong value should be " + expected + " for input " + source);
    }

    @Test
    void toAtomicLong_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicLong(source, mockConverter), "Passing null should result in NullPointerException due to unboxing");
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("invalidTypeProvider")
    void toAtomicLong_invalidType_throwsClassCastException(Object source, String description) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicLong(source, mockConverter), description);
    }
}
