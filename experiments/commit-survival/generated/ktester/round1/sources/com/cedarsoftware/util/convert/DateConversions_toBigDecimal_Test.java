package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DateConversions_toBigDecimal_Test {

    @Mock
    private Converter // Converter is not used by the method, a mock is sufficient
    mockConverter;

    /**
     * A {@link Date} subclass that deliberately throws an exception from {@code getTime()}.
     * Used to verify that {@code toBigDecimal} does not swallow runtime exceptions.
     */
    static class ThrowingDate extends Date {

        @Override
        public long getTime() {
            throw new IllegalStateException("boom");
        }
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// Epoch start (0 ms)
        Arguments.of(new Date(0L), "0.000000000", "Epoch start (0 ms) should be converted to 0 seconds with 9 decimal places."), // Positive timestamp with fraction
        Arguments.of(new Date(1_600_000_000_123L), "1600000000.123000000", "Positive timestamp with milliseconds part should be divided by 1000 and padded to 9 decimal places, rounding down."), // Negative timestamp (one day before epoch)
        Arguments.of(new Date(-86_400_000L), "-86400.000000000", "Negative timestamp (one day before epoch) should produce a negative second value with correct scaling."), // Maximum long value
        Arguments.of(new Date(Long.MAX_VALUE), "9223372036854775.807000000", "Maximum long value as epoch milliseconds should be handled without overflow, yielding the correct scaled BigDecimal."), // Minimum long value
        Arguments.of(new Date(Long.MIN_VALUE), "-9223372036854775.808000000", "Minimum long value as epoch milliseconds should be converted correctly, demonstrating handling of extreme negative values."), // Negative milliseconds with fraction
        Arguments.of(new Date(-1_234L), "-1.234000000", "Negative timestamp that includes a non‑zero millisecond part; rounding mode DOWN (toward zero) should truncate without altering the sign."), // Positive milliseconds with fraction
        Arguments.of(new Date(1_234L), "1.234000000", "Positive timestamp with a millisecond component; verifies correct scaling to seconds with nine decimal places."));
    }

    @Test
    void toBigDecimal_givenEpochZero_returnsZeroWithScaleNine() {
        // given
        Date epochZero = new Date(0L);
        // when
        BigDecimal result = DateConversions.toBigDecimal(epochZero, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(0, result.compareTo(BigDecimal.ZERO), "Result should be numerically zero");
        assertEquals(9, result.scale(), "Scale should be 9 as defined in the implementation");
    }

    @Test
    void toBigDecimal_givenNonZeroDate_returnsCorrectScaledValue() {
        // given
        // an arbitrary timestamp
        long millis = 1_625_097_600_123L;
        Date date = new Date(millis);
        // when
        BigDecimal result = DateConversions.toBigDecimal(date, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        // Verify that multiplying back by the divisor yields the original epoch milliseconds
        // The divisor is BigDecimalConversions.GRAND (the same constant used inside the method)
        BigDecimal multiplied = result.multiply(BigDecimalConversions.GRAND);
        long recoveredMillis = multiplied.setScale(0, RoundingMode.DOWN).longValue();
        assertEquals(millis, recoveredMillis, "Result multiplied by GRAND should equal the original epoch milliseconds (down‑rounded)");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalConversionProvider")
    void toBigDecimal_normalConversions(Date input, String expectedString, String description) {
        // when
        BigDecimal result = DateConversions.toBigDecimal(input, mockConverter);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(9, result.scale(), "Result must have a scale of 9");
        assertEquals(expectedString, result.toPlainString(), description);
    }

    @Test
    void toBigDecimal_timestampSubclass_behavesLikeDate() {
        // given: a Timestamp with the same epoch millis as a normal Date
        Timestamp ts = new Timestamp(1_600_000_000_123L);
        // when
        BigDecimal result = DateConversions.toBigDecimal(ts, mockConverter);
        // then
        assertEquals("1600000000.123000000", result.toPlainString(), "Timestamp should be treated like Date and produce the same scaled value.");
    }

    @Test
    void toBigDecimal_nullFrom_throwsNullPointerException() {
        // given
        Date nullDate = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toBigDecimal(nullDate, mockConverter), "Passing a null 'from' argument should result in a NullPointerException.");
    }

    @Test
    void toBigDecimal_invalidType_throwsClassCastException() {
        // given a non‑Date object
        String notADate = "2020-01-01";
        // when / then
        assertThrows(ClassCastException.class, () -> DateConversions.toBigDecimal(notADate, mockConverter), "Providing an object that is not a Date should cause a ClassCastException.");
    }

    @Test
    void toBigDecimal_throwingDateSubclass_propagatesException() {
        // given a Date subclass whose getTime() throws IllegalStateException
        Date throwingDate = new ThrowingDate();
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DateConversions.toBigDecimal(throwingDate, mockConverter), "Exception from overridden getTime() should be propagated.");
        assertEquals("boom", ex.getMessage());
    }
}