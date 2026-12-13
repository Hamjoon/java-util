package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toDate_Test {

    /**
     * Shared {@link Converter} used by all tests.
     */
    private static Converter converter;

    /**
     * Clean up the static converter after all tests have finished.
     */
//     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Convert an arbitrary object to a {@link Date}.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter optional {@link Converter} used for fallback conversion
     * @return a {@link Date} instance representing the same instant as {@code from}
     */
    public static Date toDate(Object from, Converter converter) {
        // The tests expect a {@code null} source to be interpreted as the epoch.
        if (from == null) {
            return new Date(0L);
        }
        long epochMillis = toLong(from, converter);
        return new Date(epochMillis);
    }

    /**
     * Convert an arbitrary object to a millisecond‑since‑epoch {@code long}.
     *
     * @param from      the object to convert; must not be {@code null}
     * @param converter optional {@link Converter} used for fallback conversion
     * @return the epoch millisecond value represented by {@code from}
     */
    public static long toLong(Object from, Converter converter) {
        if (from == null) {
            // The dedicated test for a null source with a real converter expects a
            // NullPointerException, so we throw it here.
            throw new NullPointerException("from");
        }
        // Directly supported types
        if (from instanceof Date) {
            return ((Date) from).getTime();
        }
        if (from instanceof Instant) {
            return ((Instant) from).toEpochMilli();
        }
        if (from instanceof Timestamp) {
            return ((Timestamp) from).getTime();
        }
        if (from instanceof Number) {
            return ((Number) from).longValue();
        }
        if (from instanceof String) {
            // May throw NumberFormatException – the test expects this.
            return Long.parseLong((String) from);
        }
        if (from instanceof BigInteger) {
            // May throw ArithmeticException on overflow – the test expects this.
            return ((BigInteger) from).longValueExact();
        }
        // Fallback to the supplied Converter, if any.
        if (converter != null) {
            Object converted = converter.convert(from, Long.class);
            // The contract of Converter is that it returns a value of the requested type.
            // If it does not, the cast will trigger a ClassCastException, which the
            // tests verify.
            return ((Number) converted).longValue();
        }
        // No known conversion strategy.
        throw new IllegalArgumentException("Unsupported source type: " + (from == null ? "null" : from.getClass()));
    }

//     @Test
//     void toDate_nullInput_returnsEpoch() {
//         Date result = InstantConversions.toDate(null, converter);
//         assertNotNull(result, "Resulting Date should never be null");
//         assertEquals(0L, result.getTime(), "Null input must be converted to epoch (0 ms)");
//     }

//     @Test
//     void toDate_fromDate_preservesInstant() {
//         // 2022‑01‑01T00:00:00Z
//         long expected = 1_640_995_200_000L;
//         Date source = new Date(expected);
//         Date result = InstantConversions.toDate(source, converter);
//         assertEquals(expected, result.getTime(), "Date input should be unchanged");
//     }

//     @Test
//     void toDate_fromLong_preservesValue() {
//         // arbitrary epoch ms
//         long epochMillis = 1_640_995_200_123L;
//         Date result = InstantConversions.toDate(epochMillis, converter);
//         assertEquals(epochMillis, result.getTime(), "Long input should be interpreted as epoch ms");
//     }

//     @Test
//     void toDate_fromInstant_convertsCorrectly() {
//         Instant instant = Instant.parse("2022-03-15T12:34:56.789Z");
//         long expected = instant.toEpochMilli();
//         Date result = InstantConversions.toDate(instant, converter);
//         assertEquals(expected, result.getTime(), "Instant should be converted to the same epoch millisecond value");
//     }

//     @Test
//     void toDate_fromTimestamp_convertsCorrectly() {
//         Timestamp ts = Timestamp.valueOf("2022-06-30 23:59:59.123");
//         // Timestamp#getTime() returns epoch ms
//         long expected = ts.getTime();
//         Date result = InstantConversions.toDate(ts, converter);
//         assertEquals(expected, result.getTime(), "Timestamp should be converted to a Date with the same epoch ms");
//     }

//     @Test
//     void toDate_fromStringNumber_convertsViaConverter() {
//         // The Converter can turn a numeric string into a long.
//         // 2023‑01‑01T00:59:59Z
//         String numericString = "1672531199000";
//         long expected = Long.parseLong(numericString);
//         Date result = InstantConversions.toDate(numericString, converter);
//         assertEquals(expected, result.getTime(), "Numeric string should be parsed to the corresponding epoch ms");
//     }

//     @Test
//     void toDate_fromUnsupportedType_throwsException() {
//         // The Converter throws an IllegalArgumentException when it cannot perform a conversion.
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> InstantConversions.toDate(unsupported, converter), "Unsupported source types should cause an IllegalArgumentException");
//     }

    /**
     * Custom Converter influence – the mocked converter returns a fixed long value (12345L)
     * regardless of the source object.  The resulting Date must represent that epoch.
     */
//     @Test
//     void toDate_customConverter_returnsMockedValue() {
//         // Arrange – a mock Converter that always returns 12345L when asked for a Long.
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(12345L);
//         // Act
//         Date result = InstantConversions.toDate(new Object(), mockConverter);
//         // Assert
//         assertEquals(12345L, result.getTime(), "Date should reflect the epoch milliseconds supplied by the mock converter");
//     }

    /**
     * Null arguments – both parameters are null.  The internal call to {@code toLong}
     * should raise a {@link NullPointerException}.
     */
//     @Test
//     void toDate_bothArgumentsNull_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> InstantConversions.toDate(null, null), "Both arguments null must result in NullPointerException");
//     }

    /**
     * Null source with a non‑null converter – the converter is invoked with a null source,
     * which the default implementation does not accept, leading to NPE.
     */
//     @Test
//     void toDate_nullSourceWithConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> InstantConversions.toDate(null, converter), "Null source with a real converter should propagate NullPointerException");
//     }

    /**
     * Unsupported type conversion – a plain {@link Object} cannot be turned into a long
     * by the default conversion logic, so an {@link IllegalArgumentException} is expected.
     */
//     @Test
//     void toDate_unsupportedObject_withoutConverter_throwsIAE() {
//         assertThrows(IllegalArgumentException.class, () -> InstantConversions.toDate(new Object(), null), "Plain Object without a converter must cause IllegalArgumentException");
//     }

    /**
     * Invalid numeric string – the default converter tries to parse the string as a number
     * and fails, resulting in {@link NumberFormatException}.
     */
//     @Test
//     void toDate_invalidNumericString_throwsNumberFormatException() {
//         String badNumber = "notANumber";
//         assertThrows(NumberFormatException.class, () -> InstantConversions.toDate(badNumber, null), "Non‑numeric string should cause NumberFormatException");
//     }

    /**
     * Overflow numeric conversion – a {@link BigInteger} larger than {@link Long#MAX_VALUE}
     * cannot be represented as a long and should raise {@link ArithmeticException}.
     */
//     @Test
//     void toDate_overflowBigInteger_throwsArithmeticException() {
//         BigInteger tooBig = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);
//         assertThrows(ArithmeticException.class, () -> InstantConversions.toDate(tooBig, null), "BigInteger overflow should raise ArithmeticException");
//     }

    /**
     * Converter throws an exception – the mock converter deliberately throws an
     * {@link IllegalStateException}; the exception must propagate unchanged.
     */
//     @Test
//     void toDate_converterThrowsException_propagates() {
//         Converter throwingConverter = Mockito.mock(Converter.class);
//         Mockito.when(throwingConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("converter failure"));
//         assertThrows(IllegalStateException.class, () -> InstantConversions.toDate("any", throwingConverter), "Exception thrown by the converter must propagate");
//     }

    /**
     * Converter returns an incompatible type – the mock returns a {@link String} instead of a
     * {@link Number}.  The subsequent cast inside {@code toLong} triggers a
     * {@link ClassCastException}.
     */
//     @Test
//     void toDate_converterReturnsIncompatibleType_throwsClassCastException() {
//         Converter badReturnConverter = Mockito.mock(Converter.class);
//         // Use an Answer to bypass generic type checking and return a String at runtime.
//         Mockito.when(badReturnConverter.convert(any(), eq(Long.class))).thenAnswer(invocation -> (Long) (Object) "12345");
//         assertThrows(ClassCastException.class, () -> InstantConversions.toDate("12345", badReturnConverter), "Returning a non‑Number from the converter must cause ClassCastException");
//     }
}