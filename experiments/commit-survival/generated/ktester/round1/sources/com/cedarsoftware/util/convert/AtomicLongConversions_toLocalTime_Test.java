package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class AtomicLongConversions_toLocalTime_Test {

    @Mock
    private Converter // mock of the Converter dependency
    mockConverter;

    private static final long ATOMIC_VALUE = 12_345L;

    private static final LocalTime EXPECTED_TIME = LocalTime.of(12, 34, 56);

    /**
     * Helper converter used in a few test cases (acts as an identity placeholder).
     */
//     private static final Converter IDENTITY = Converter.IDENTITY;

    /**
     * Dummy converter class used to verify that a custom instance is forwarded unchanged.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour needed – only the instance identity matters for the test.
    }

    /**
     * Supplies the test data for {@link #toLocalTime_validAtomicLongConversion}.
     *
     * <p>Each entry mirrors a case from the JSON specification.
     */
    private static Stream<Arguments> validAtomicLongConversionProvider() {
        return Stream.of(// AtomicLong with value 0 → MIDNIGHT (identity‑like converter)
        Arguments.of("AtomicLong(0) with identity converter → MIDNIGHT", new AtomicLong(0L), mock(Converter.class), LocalTime.MIDNIGHT), // Positive long value – delegate result is mocked to a specific time
        Arguments.of("AtomicLong(12_345_678) with identity converter → mocked time", new AtomicLong(12_345_678L), mock(Converter.class), LocalTime.of(12, 34, 56)), // Negative long value – delegate result is mocked
        Arguments.of("AtomicLong(-1) with identity converter → mocked time", new AtomicLong(-1L), mock(Converter.class), LocalTime.of(23, 59, 59, 999_999_999)), // Large value representing the last nanosecond of a day, using a custom converter
        Arguments.of("AtomicLong(86_399_999_999) with custom converter → mocked time", new AtomicLong(86_399_999_999L), mock(Converter.class), LocalTime.of(23, 59, 59, 999_999_999)));
    }

    @Test
    void toLocalTime_delegatesToLongConversions_andReturnsResult() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(ATOMIC_VALUE);
        // Mock the static method LongConversions.toLocalTime(long, Converter)
        try (MockedStatic<LongConversions> mockedLongConversions = mockStatic(LongConversions.class)) {
            mockedLongConversions.when(() -> LongConversions.toLocalTime(ATOMIC_VALUE, mockConverter)).thenReturn(EXPECTED_TIME);
            // WHEN
            LocalTime result = AtomicLongConversions.toLocalTime(atomicLong, mockConverter);
            // THEN
            assertEquals(EXPECTED_TIME, result, "The returned LocalTime should be the one provided by LongConversions");
            // Verify that the static method was called exactly once with the expected arguments
            mockedLongConversions.verify(() -> LongConversions.toLocalTime(ATOMIC_VALUE, mockConverter), times(1));
        }
    }

    @Test
    void toLocalTime_withNullConverter_returnsResultFromLongConversions() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(ATOMIC_VALUE);
        // Even if the converter is null, the method should forward the call.
        try (MockedStatic<LongConversions> mockedLongConversions = mockStatic(LongConversions.class)) {
            mockedLongConversions.when(() -> LongConversions.toLocalTime(ATOMIC_VALUE, null)).thenReturn(EXPECTED_TIME);
            // WHEN
            LocalTime result = AtomicLongConversions.toLocalTime(atomicLong, null);
            // THEN
            assertEquals(EXPECTED_TIME, result);
            mockedLongConversions.verify(() -> LongConversions.toLocalTime(ATOMIC_VALUE, null), times(1));
        }
    }

    @Test
    void toLocalTime_withNonAtomicLongObjectThrowsClassCastException() {
        // GIVEN
        Object notAtomic = "not an atomic long";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toLocalTime(notAtomic, mockConverter), "A non‑AtomicLong argument should cause a ClassCastException");
    }

    /**
     * Valid conversions – the method should delegate to {@link LongConversions#toLocalTime}
     * and return whatever that static method returns.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validAtomicLongConversionProvider")
    void toLocalTime_validAtomicLongConversion(String description, AtomicLong from, Converter converter, LocalTime mockedResult) {
        // GIVEN – mock the static delegate to return the supplied mockedResult.
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(from.get(), converter)).thenReturn(mockedResult);
            // WHEN
            LocalTime result = AtomicLongConversions.toLocalTime(from, converter);
            // THEN
            assertEquals(mockedResult, result, "The result must be exactly the value returned by LongConversions");
            mocked.verify(() -> LongConversions.toLocalTime(from.get(), converter), times(1));
        }
    }

    @Test
    void toLocalTime_nullFromParameter_throwsNullPointerException() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> AtomicLongConversions.toLocalTime(nullFrom, mockConverter), "Calling with a null 'from' should throw NullPointerException when .get() is invoked");
        // The message is not defined by the implementation; we only assert the type.
        assertNotNull(npe);
    }

    @Test
    void toLocalTime_invalidFromType_string_throwsClassCastException() {
        // GIVEN
        Object notAtomic = "some string";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toLocalTime(notAtomic, mockConverter), "A non‑AtomicLong argument should cause a ClassCastException");
    }

    @Test
    void toLocalTime_invalidFromType_integer_throwsClassCastException() {
        // GIVEN
        Object notAtomic = Integer.valueOf(12345);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toLocalTime(notAtomic, mockConverter), "An Integer argument should also cause a ClassCastException");
    }

    @Test
    void toLocalTime_nullConverterParameter_throwsNullPointerExceptionFromLongConversions() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(0L);
        // Mock LongConversions to throw NPE when the converter argument is null.
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(0L, null)).thenThrow(new NullPointerException("converter is null"));
            // WHEN / THEN
            NullPointerException npe = assertThrows(NullPointerException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, null), "Passing a null Converter should result in a NullPointerException from LongConversions");
            assertEquals("converter is null", npe.getMessage());
            mocked.verify(() -> LongConversions.toLocalTime(0L, null), times(1));
        }
    }

    @Test
    void toLocalTime_outOfRangeLongValue_maxValue_throwsDateTimeException() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(Long.MAX_VALUE);
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(Long.MAX_VALUE, mockConverter)).thenThrow(DateTimeException.class);
            // WHEN / THEN
            assertThrows(DateTimeException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, mockConverter), "Value exceeding the nanosecond‑of‑day range should propagate DateTimeException");
            mocked.verify(() -> LongConversions.toLocalTime(Long.MAX_VALUE, mockConverter), times(1));
        }
    }

    @Test
    void toLocalTime_outOfRangeLongValue_negativeBeyondRange_throwsDateTimeException() {
        // GIVEN
        // far beyond the allowed negative range
        long outOfRangeNeg = -86_400_000_000_000L;
        AtomicLong atomicLong = new AtomicLong(outOfRangeNeg);
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(outOfRangeNeg, mockConverter)).thenThrow(DateTimeException.class);
            // WHEN / THEN
            assertThrows(DateTimeException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, mockConverter), "Negative value beyond the allowed range should propagate DateTimeException");
            mocked.verify(() -> LongConversions.toLocalTime(outOfRangeNeg, mockConverter), times(1));
        }
    }
}