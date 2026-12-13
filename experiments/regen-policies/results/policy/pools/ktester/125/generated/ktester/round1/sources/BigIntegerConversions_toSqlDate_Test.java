package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toSqlDate_Test {

    // the real converter used in the tests
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        converter = null;
    }

    // ---------- Date and Instant ----------
    private static Stream<Arguments> dateAndInstantProvider() {
        return Stream.of(Arguments.of(new Date(1_672_531_200_000L), null, 1_672_531_200_000L, "java.util.Date"), Arguments.of(Instant.ofEpochMilli(1_672_531_200_000L), null, 1_672_531_200_000L, "java.time.Instant"));
    }

    // ---------- BigInteger numeric ----------
    private static Stream<Arguments> bigIntegerProvider() {
        return Stream.of(Arguments.of(new BigInteger("0"), null, 0L, null), // overflow > Long.MAX_VALUE
        Arguments.of(new BigInteger("-86400000"), null, -86_400_000L, null), Arguments.of(new BigInteger("9223372036854775808"), null, null, ArithmeticException.class));
    }

    // ---------- Long primitive ----------
    private static Stream<Arguments> longProvider() {
        return Stream.of(Arguments.of(1_672_531_200_000L, 1_672_531_200_000L));
    }

    // ---------- String ISO‑8601 ----------
    private static Stream<Arguments> stringProvider() {
        return Stream.of(// date‑only interpreted as midnight UTC
        Arguments.of("2023-01-01T00:00:00Z", 1_672_531_200_000L), Arguments.of("2023-01-01", 1_672_531_200_000L));
    }

    @Test
    void toSqlDate_givenJavaUtilDate_returnsEquivalentSqlDate() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        Date source = new Date(epochMillis);
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(epochMillis, result.getTime(), "The epoch‑millis of the returned Date must match the source");
        // Verify that the concrete class is java.sql.Date (the expected SQL type)
        assertEquals(java.sql.Date.class, result.getClass(), "Result should be an instance of java.sql.Date");
    }

    @Test
    void toSqlDate_givenInstant_returnsEquivalentSqlDate() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        long expectedMillis = instant.toEpochMilli();
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(instant, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Converted Date must represent the same instant as the source");
        assertEquals(java.sql.Date.class, result.getClass(), "Result should be an instance of java.sql.Date");
    }

    @Test
    void toSqlDate_givenLongEpochMillis_returnsEquivalentSqlDate() {
        // GIVEN
        // 2020‑09‑13T12:26:40Z
        long epochMillis = 1_600_000_000_000L;
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(epochMillis, converter);
        // THEN
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Resulting Date must have the same epoch‑millis as the source long value");
        assertEquals(java.sql.Date.class, result.getClass(), "Result should be an instance of java.sql.Date");
    }

    @Test
    void toSqlDate_givenStringRepresentingDate_returnsEquivalentSqlDate() {
        // GIVEN
        // The Converter can parse ISO‑8601 strings to an Instant.
        String isoString = "2021-07-20T15:30:00Z";
        long expectedMillis = Instant.parse(isoString).toEpochMilli();
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(isoString, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "String source should be parsed to the correct epoch‑millis");
        assertEquals(java.sql.Date.class, result.getClass(), "Result should be an instance of java.sql.Date");
    }

    @Test
    void toSqlDate_givenNullSource_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Date result = BigIntegerConversions.toSqlDate(source, converter);
        // THEN
        assertNull(result, "Converting a null source should return null");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("dateAndInstantProvider")
    void toSqlDate_dateAndInstantConversions(Object source, Converter conv, long expectedMillis, String description) {
        // When converter is null we expect a NullPointerException (as per implementation contract)
        if (conv == null) {
            assertThrows(NullPointerException.class, () -> BigIntegerConversions.toSqlDate(source, null), "Expected NPE when converter is null");
            return;
        }
        Date result = BigIntegerConversions.toSqlDate(source, conv);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Epoch millis must match expected for " + description);
        assertEquals(java.sql.Date.class, result.getClass(), "Result must be java.sql.Date");
    }

    @ParameterizedTest(name = "[{index}] BigInteger {0}")
    @MethodSource("bigIntegerProvider")
    void toSqlDate_bigIntegerConversions(BigInteger source, Converter conv, Long expectedMillis, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> BigIntegerConversions.toSqlDate(source, conv), "Expected exception for BigInteger value " + source);
            return;
        }
        Date result = BigIntegerConversions.toSqlDate(source, conv);
        assertNotNull(result);
        assertEquals(expectedMillis.longValue(), result.getTime(), "Epoch millis should match BigInteger value");
        assertEquals(java.sql.Date.class, result.getClass());
    }

    @ParameterizedTest(name = "[{index}] Long {0}")
    @MethodSource("longProvider")
    void toSqlDate_longConversions(long source, long expectedMillis) {
        Date result = BigIntegerConversions.toSqlDate(source, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime());
        assertEquals(java.sql.Date.class, result.getClass());
    }

    @ParameterizedTest(name = "[{index}] String \"{0}\"")
    @MethodSource("stringProvider")
    void toSqlDate_stringIsoParsing(String source, long expectedMillis) {
        Date result = BigIntegerConversions.toSqlDate(source, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "String '" + source + "' should be parsed to expected epoch millis");
        assertEquals(java.sql.Date.class, result.getClass());
    }

    // ---------- Calendar ----------
    @Test
    void toSqlDate_calendarConversion() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // epoch
        cal.setTimeInMillis(0L);
        Date result = BigIntegerConversions.toSqlDate(cal, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime());
        assertEquals(java.sql.Date.class, result.getClass());
    }

    // ---------- LocalDate ----------
    @Test
    void toSqlDate_localDateConversion() {
        LocalDate ld = LocalDate.of(2023, 1, 1);
        long expected = Instant.parse("2023-01-01T00:00:00Z").toEpochMilli();
        Date result = BigIntegerConversions.toSqlDate(ld, converter);
        assertNotNull(result);
        assertEquals(expected, result.getTime());
        assertEquals(java.sql.Date.class, result.getClass());
    }

    // ---------- LocalDateTime ----------
    @Test
    void toSqlDate_localDateTimeConversion() {
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        // The conversion assumes UTC (or system default zone). For deterministic test we
        // treat it as UTC.
        long expected = Instant.parse("2023-01-01T00:00:00Z").toEpochMilli();
        Date result = BigIntegerConversions.toSqlDate(ldt, converter);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "LocalDateTime should be interpreted as UTC midnight");
        assertEquals(java.sql.Date.class, result.getClass());
    }

    // ---------- Timestamp ----------
    @Test
    void toSqlDate_timestampConversion() {
        Timestamp ts = new Timestamp(1_672_531_200_000L);
        Date result = BigIntegerConversions.toSqlDate(ts, converter);
        assertNotNull(result);
        assertEquals(1_672_531_200_000L, result.getTime());
        assertEquals(java.sql.Date.class, result.getClass());
    }

    // ---------- Null handling ----------
    @Test
    void toSqlDate_nullSourceThrowsNPE() {
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toSqlDate(null, null), "When both source and converter are null a NPE should be thrown");
    }

    // ---------- Unsupported type ----------
    @Test
    void toSqlDate_unsupportedBooleanThrowsIAE() {
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toSqlDate(Boolean.TRUE, converter), "Unsupported Boolean should cause IllegalArgumentException");
    }

    @Test
    void toSqlDate_unsupportedObjectThrowsIAE() {
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toSqlDate(new Object(), converter), "Unsupported generic Object should cause IllegalArgumentException");
    }
}