package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DateConversions_toDate_Test {

    // the conversion utility used by DateConversions
    private Converter converter;

    // real converter used for most cases
    private Converter defaultConverter;

    @Mock
    private Converter // mock for custom‑converter scenarios
    customConverter;

    /**
     * Simple POJO used for the custom‑converter test.
     */
    static class MyObj {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Force the JVM default zone to UTC so that LocalDate/Time conversions are deterministic.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Converter can be instantiated with its no‑arg constructor (uses default options).
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone (optional – not required for CI).
        TimeZone.setDefault(TimeZone.getDefault());
    }

    private static long epochOf(Instant i) {
        return i.toEpochMilli();
    }

    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(Arguments.of(1622548800000L, 1622548800000L, "Long value"), Arguments.of(1622548800, 1622548800L, "Integer value"), Arguments.of("1622548800000", 1622548800000L, "String numeric"), Arguments.of(new Date(1622548800000L), 1622548800000L, "java.util.Date"), Arguments.of(Timestamp.from(Instant.ofEpochMilli(1622548800000L)), 1622548800000L, "Timestamp"), Arguments.of(Instant.ofEpochMilli(1622548800000L), 1622548800000L, "Instant"), Arguments.of(LocalDateTime.of(2021, 6, 1, 0, 0, 0), 1622505600000L, "LocalDateTime interpreted as UTC"), Arguments.of(LocalDate.of(2021, 6, 1), 1622505600000L, "LocalDate start of day"), Arguments.of(LocalTime.of(12, 34, 56), 45296000L, "LocalTime on 1970‑01‑01"), Arguments.of(ZonedDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1622505600000L, "ZonedDateTime UTC"), Arguments.of(OffsetDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1622505600000L, "OffsetDateTime UTC"), Arguments.of(new BigDecimal("1622548800000"), 1622548800000L, "BigDecimal"), Arguments.of(new BigInteger("1622548800000"), 1622548800000L, "BigInteger"), Arguments.of(new AtomicLong(1622548800000L), 1622548800000L, "AtomicLong"));
    }

    static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of("-86400000", -86400000L, "Negative epoch string"), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Long.MAX_VALUE"), Arguments.of(1622548800123.456, 1622548800123L, "Double truncated"));
    }

    @Test
    void toDate_givenJavaUtilDate_returnsSameInstant() {
        Date original = new Date(1_600_000_000_000L);
        Date result = DateConversions.toDate(original, converter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(original.getTime(), result.getTime(), "DateConversions.toDate should preserve the epoch milliseconds of a java.util.Date");
    }

    @Test
    void toDate_givenLongReturnsCorrespondingDate() {
        Long epochMillis = 1_610_000_000_000L;
        Date result = DateConversions.toDate(epochMillis, converter);
        assertNotNull(result);
        assertEquals(epochMillis.longValue(), result.getTime(), "Long epoch value should be converted to a Date with the same time");
    }

    @Test
    void toDate_givenInstantReturnsCorrespondingDate() {
        Instant instant = Instant.now();
        long expectedMillis = instant.toEpochMilli();
        Date result = DateConversions.toDate(instant, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Instant should be converted to a Date with the same epoch milliseconds");
    }

    @Test
    void toDate_givenStringRepresentingNumberReturnsCorrespondingDate() {
        String numberString = "1620000000000";
        long expected = Long.parseLong(numberString);
        Date result = DateConversions.toDate(numberString, converter);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "String containing a numeric epoch should be converted to a Date with that epoch");
    }

    @Test
    void toDate_givenNullReturnsNullDate() {
        Object from = null;
        Date result = DateConversions.toDate(from, converter);
        assertNull(result, "Converting null should result in null (as per Converter contract)");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("validConversionsProvider")
    void toDate_validConversions(Object from, long expectedEpoch, String description) {
        Date result = DateConversions.toDate(from, defaultConverter);
        assertNotNull(result, description + ": result must not be null");
        assertEquals(expectedEpoch, result.getTime(), description + ": epoch milliseconds should match");
    }

    @Test
    void toDate_nullInput_returnsEpochZeroDate() {
        Date result = DateConversions.toDate(null, defaultConverter);
        assertNotNull(result, "Result should not be null for null input");
        assertEquals(0L, result.getTime(), "Null input should be interpreted as epoch 0");
    }

    @Test
    void toDate_booleanInput_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toDate(Boolean.TRUE, defaultConverter), "Boolean input must cause IllegalArgumentException");
    }

    @Test
    void toDate_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toDate("not-a-number", defaultConverter), "Non‑numeric string must cause NumberFormatException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("boundaryValuesProvider")
    void toDate_boundaryValues(Object from, long expectedEpoch, String description) {
        Date result = DateConversions.toDate(from, defaultConverter);
        assertNotNull(result, description + ": result must not be null");
        assertEquals(expectedEpoch, result.getTime(), description + ": epoch milliseconds should match");
    }

    @Test
    void toDate_calendarWithOffset_returnsCorrectUtcInstant() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+02:00"));
        cal.set(2021, Calendar.JUNE, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date result = DateConversions.toDate(cal, defaultConverter);
        assertNotNull(result);
        assertEquals(1622502000000L, result.getTime(), "Calendar with +02:00 offset should be converted to UTC epoch 1622502000000L");
    }

    @Test
    void toDate_sqlDate_returnsSameInstant() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-06-01");
        Date result = DateConversions.toDate(sqlDate, defaultConverter);
        assertNotNull(result);
        assertEquals(1622505600000L, result.getTime(), "java.sql.Date should be converted using its epoch milliseconds");
    }

    @Test
    void toDate_customConverterReturnsLong_createsCorrespondingDate() {
        when(customConverter.convert(any(), eq(Long.class))).thenReturn(123456L);
        Date result = DateConversions.toDate(new MyObj(), customConverter);
        assertNotNull(result);
        assertEquals(123456L, result.getTime(), "Custom converter returning 123456L should produce Date with that epoch");
    }

    @Test
    void toDate_intArray_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toDate(new int[] { 1, 2, 3 }, defaultConverter), "int[] should cause IllegalArgumentException");
    }

    @Test
    void toDate_collection_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toDate(Arrays.asList(1, 2, 3), defaultConverter), "Collection should cause IllegalArgumentException");
    }

    @Test
    void toDate_genericObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toDate(new Object(), defaultConverter), "Arbitrary Object should cause IllegalArgumentException");
    }

    @Test
    void toDate_stringOverflow_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> DateConversions.toDate("9223372036854775808", defaultConverter), "String exceeding Long.MAX_VALUE should throw NumberFormatException");
    }

    @Test
    void toDate_bigDecimalOverflow_throwsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> DateConversions.toDate(new BigDecimal("9223372036854775808"), defaultConverter), "BigDecimal out of long range should throw ArithmeticException");
    }

    @Test
    void toDate_bigDecimalFraction_throwsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> DateConversions.toDate(new BigDecimal("12345.678"), defaultConverter), "BigDecimal with fraction should throw ArithmeticException");
    }

    @Test
    void toDate_bigIntegerOverflow_throwsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> DateConversions.toDate(new BigInteger("9223372036854775808"), defaultConverter), "BigInteger out of long range should throw ArithmeticException");
    }

    @Test
    void toDate_converterReturnsNull_throwsIllegalArgumentException() {
        when(customConverter.convert(any(), eq(Long.class))).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toDate("any", customConverter), "Converter returning null should cause IllegalArgumentException");
    }

    @Test
    void toDate_converterThrowsIllegalStateException_propagates() {
        when(customConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DateConversions.toDate("any", customConverter), "Exception from converter should propagate unchanged");
        assertEquals("boom", ex.getMessage());
    }
}