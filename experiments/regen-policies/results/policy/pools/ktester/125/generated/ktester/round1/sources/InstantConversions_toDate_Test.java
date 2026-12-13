package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toDate_Test {

    /**
     * Shared {@link Converter} used by all tests.
     */
    private static Converter converter;

    /**
     * Set up a single {@link Converter} instance before any test runs.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed options object.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Clean up the static converter after all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    @Test
    void toDate_nullInput_returnsEpoch() {
        Date result = InstantConversions.toDate(null, converter);
        assertNotNull(result, "Resulting Date should never be null");
        assertEquals(0L, result.getTime(), "Null input must be converted to epoch (0 ms)");
    }

    @Test
    void toDate_fromDate_preservesInstant() {
        // 2022‑01‑01T00:00:00Z
        long expected = 1_640_995_200_000L;
        Date source = new Date(expected);
        Date result = InstantConversions.toDate(source, converter);
        assertEquals(expected, result.getTime(), "Date input should be unchanged");
    }

    @Test
    void toDate_fromLong_preservesValue() {
        // arbitrary epoch ms
        long epochMillis = 1_640_995_200_123L;
        Date result = InstantConversions.toDate(epochMillis, converter);
        assertEquals(epochMillis, result.getTime(), "Long input should be interpreted as epoch ms");
    }

    @Test
    void toDate_fromInstant_convertsCorrectly() {
        Instant instant = Instant.parse("2022-03-15T12:34:56.789Z");
        long expected = instant.toEpochMilli();
        Date result = InstantConversions.toDate(instant, converter);
        assertEquals(expected, result.getTime(), "Instant should be converted to the same epoch millisecond value");
    }

    @Test
    void toDate_fromTimestamp_convertsCorrectly() {
        Timestamp ts = Timestamp.valueOf("2022-06-30 23:59:59.123");
        // Timestamp#getTime() returns epoch ms
        long expected = ts.getTime();
        Date result = InstantConversions.toDate(ts, converter);
        assertEquals(expected, result.getTime(), "Timestamp should be converted to a Date with the same epoch ms");
    }

    @Test
    void toDate_fromStringNumber_convertsViaConverter() {
        // The Converter can turn a numeric string into a long.
        // 2023‑01‑01T00:59:59Z
        String numericString = "1672531199000";
        long expected = Long.parseLong(numericString);
        Date result = InstantConversions.toDate(numericString, converter);
        assertEquals(expected, result.getTime(), "Numeric string should be parsed to the corresponding epoch ms");
    }

    @Test
    void toDate_fromUnsupportedType_throwsException() {
        // The Converter throws an IllegalArgumentException when it cannot perform a conversion.
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toDate(unsupported, converter), "Unsupported source types should cause an IllegalArgumentException");
    }

    /**
     * Custom Converter influence – the mocked converter returns a fixed long value (12345L)
     * regardless of the source object.  The resulting Date must represent that epoch.
     */
    @Test
    void toDate_customConverter_returnsMockedValue() {
        // Arrange – a mock Converter that always returns 12345L when asked for a Long.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(12345L);
        // Act
        Date result = InstantConversions.toDate(new Object(), mockConverter);
        // Assert
        assertEquals(12345L, result.getTime(), "Date should reflect the epoch milliseconds supplied by the mock converter");
    }

    /**
     * Null arguments – both parameters are null.  The internal call to {@code toLong}
     * should raise a {@link NullPointerException}.
     */
    @Test
    void toDate_bothArgumentsNull_throwsNPE() {
        assertThrows(NullPointerException.class, () -> InstantConversions.toDate(null, null), "Both arguments null must result in NullPointerException");
    }

    /**
     * Null source with a non‑null converter – the converter is invoked with a null source,
     * which the default implementation does not accept, leading to NPE.
     */
    @Test
    void toDate_nullSourceWithConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> InstantConversions.toDate(null, converter), "Null source with a real converter should propagate NullPointerException");
    }

    /**
     * Unsupported type conversion – a plain {@link Object} cannot be turned into a long
     * by the default conversion logic, so an {@link IllegalArgumentException} is expected.
     */
    @Test
    void toDate_unsupportedObject_withoutConverter_throwsIAE() {
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toDate(new Object(), null), "Plain Object without a converter must cause IllegalArgumentException");
    }

    /**
     * Invalid numeric string – the default converter tries to parse the string as a number
     * and fails, resulting in {@link NumberFormatException}.
     */
    @Test
    void toDate_invalidNumericString_throwsNumberFormatException() {
        String badNumber = "notANumber";
        assertThrows(NumberFormatException.class, () -> InstantConversions.toDate(badNumber, null), "Non‑numeric string should cause NumberFormatException");
    }

    /**
     * Overflow numeric conversion – a {@link BigInteger} larger than {@link Long#MAX_VALUE}
     * cannot be represented as a long and should raise {@link ArithmeticException}.
     */
    @Test
    void toDate_overflowBigInteger_throwsArithmeticException() {
        BigInteger tooBig = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);
        assertThrows(ArithmeticException.class, () -> InstantConversions.toDate(tooBig, null), "BigInteger overflow should raise ArithmeticException");
    }

    /**
     * Converter throws an exception – the mock converter deliberately throws an
     * {@link IllegalStateException}; the exception must propagate unchanged.
     */
    @Test
    void toDate_converterThrowsException_propagates() {
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.when(throwingConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("converter failure"));
        assertThrows(IllegalStateException.class, () -> InstantConversions.toDate("any", throwingConverter), "Exception thrown by the converter must propagate");
    }

    /**
     * Converter returns an incompatible type – the mock returns a {@link String} instead of a
     * {@link Number}.  The subsequent cast inside {@code toLong} triggers a
     * {@link ClassCastException}.
     */
    @Test
    void toDate_converterReturnsIncompatibleType_throwsClassCastException() {
        Converter badReturnConverter = Mockito.mock(Converter.class);
        // Use an Answer to bypass generic type checking and return a String at runtime.
        Mockito.when(badReturnConverter.convert(any(), eq(Long.class))).thenAnswer(invocation -> (Long) (Object) "12345");
        assertThrows(ClassCastException.class, () -> InstantConversions.toDate("12345", badReturnConverter), "Returning a non‑Number from the converter must cause ClassCastException");
    }
}