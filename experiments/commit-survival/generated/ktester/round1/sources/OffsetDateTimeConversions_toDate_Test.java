package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toDate_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used for the tests that do not supply a custom one.
     */
    private static Converter defaultConverter;

    // Dummy source class for the custom‑converter test
    static class Foo {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // No explicit Converter instance is required – passing {@code null}
        // to the conversion method triggers the default behaviour.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Supplies all valid conversion scenarios defined in the JSON test data.
     */
    private static Stream<Arguments> validConversionsProvider() {
        ZoneId systemDefault = ZoneId.systemDefault();
        return Stream.of(// java.util.Date
        Arguments.of(new Date(1622548800000L), 1622548800000L, "java.util.Date should retain its epoch milliseconds"), // java.sql.Timestamp
        Arguments.of(Timestamp.valueOf("2021-06-01 12:00:00"), Timestamp.valueOf("2021-06-01 12:00:00").getTime(), "java.sql.Timestamp should be converted using its millisecond value"), // java.time.Instant
        Arguments.of(Instant.ofEpochMilli(1622548800000L), 1622548800000L, "Instant should be converted to its epoch millisecond representation"), // java.time.OffsetDateTime
        Arguments.of(OffsetDateTime.parse("2021-06-01T12:00:00+02:00"), OffsetDateTime.parse("2021-06-01T12:00:00+02:00").toInstant().toEpochMilli(), "OffsetDateTime must be converted using its instant (UTC) value"), // java.time.ZonedDateTime
        Arguments.of(ZonedDateTime.parse("2021-06-01T12:00:00+02:00[Europe/Paris]"), ZonedDateTime.parse("2021-06-01T12:00:00+02:00[Europe/Paris]").toInstant().toEpochMilli(), "ZonedDateTime should be converted via its instant representation"), // java.time.LocalDateTime (system default zone)
        Arguments.of(LocalDateTime.of(2021, 6, 1, 12, 0, 0), LocalDateTime.of(2021, 6, 1, 12, 0, 0).atZone(systemDefault).toInstant().toEpochMilli(), "LocalDateTime is interpreted in the system default time‑zone"), // java.time.LocalDate (start‑of‑day)
        Arguments.of(LocalDate.of(2021, 6, 1), LocalDate.of(2021, 6, 1).atStartOfDay(systemDefault).toInstant().toEpochMilli(), "LocalDate is treated as start‑of‑day in the system default zone"), // java.time.LocalTime (combined with epoch day)
        Arguments.of(LocalTime.of(12, 0, 0), LocalTime.of(12, 0, 0).atDate(LocalDate.ofEpochDay(0)).atZone(systemDefault).toInstant().toEpochMilli(), "LocalTime combined with epoch day (1970‑01‑01) in default zone"), // java.time.OffsetTime (combined with epoch day)
        Arguments.of(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC).atDate(LocalDate.ofEpochDay(0)).toInstant().toEpochMilli(), "OffsetTime combined with epoch date to compute epoch milliseconds"), // java.util.Calendar
        Arguments.of(Calendar.getInstance(), Calendar.getInstance().getTimeInMillis(), "Calendar instance should be converted using its internal millisecond time"), // Long
        Arguments.of(Long.valueOf(1622548800000L), 1622548800000L, "Long representing epoch milliseconds should be used directly"), // Integer (promoted to long)
        Arguments.of(Integer.valueOf(1622548800), 1622548800L, "Integer is promoted to long and used as epoch milliseconds"), // Numeric String
        Arguments.of("1622548800000", 1622548800000L, "Numeric String should be parsed to a long value"), // BigDecimal
        Arguments.of(new BigDecimal("1622548800000"), 1622548800000L, "BigDecimal is converted by extracting its long value"), // BigInteger
        Arguments.of(new BigInteger("1622548800000"), 1622548800000L, "BigInteger is converted by extracting its long value"), // AtomicLong
        Arguments.of(new AtomicLong(1622548800000L), 1622548800000L, "AtomicLong supplies its long value for conversion"), // java.sql.Date (subclass of java.util.Date)
        Arguments.of(new java.sql.Date(1622548800000L), 1622548800000L, "java.sql.Date extends java.util.Date; conversion should preserve epoch milliseconds"), // OffsetDateTime with negative offset
        Arguments.of(OffsetDateTime.parse("2021-12-31T23:00:00-02:00"), OffsetDateTime.parse("2021-12-31T23:00:00-02:00").toInstant().toEpochMilli(), "OffsetDateTime with a negative offset must be converted via its instant (UTC) value"), // ZonedDateTime with specific zone
        Arguments.of(ZonedDateTime.parse("2021-12-31T23:00:00-05:00[America/New_York]"), ZonedDateTime.parse("2021-12-31T23:00:00-05:00[America/New_York]").toInstant().toEpochMilli(), "ZonedDateTime with a specific zone should be converted using its instant representation"), // GregorianCalendar (GMT)
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("GMT")), new GregorianCalendar(TimeZone.getTimeZone("GMT")).getTimeInMillis(), "GregorianCalendar (GMT) should be converted using its millisecond time"), // AtomicInteger (promoted to long)
        Arguments.of(new AtomicInteger(1622548800), 1622548800L, "AtomicInteger is promoted to long and used as epoch milliseconds"));
    }

    /**
     * Verify conversion from an {@link OffsetDateTime} to {@link Date}.
     */
    @Test
    void toDate_fromOffsetDateTime_returnsEquivalentDate() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();
        // WHEN
        Date result = OffsetDateTimeConversions.toDate(odt, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedMillis, result.getTime(), "Date should represent the same instant as the source OffsetDateTime");
    }

    /**
     * Verify conversion from a {@link Long} (epoch millis) to {@link Date}.
     */
    @Test
    void toDate_fromLong_returnsDateWithSameEpochMillis() {
        // GIVEN
        long epochMillis = System.currentTimeMillis();
        // WHEN
        Date result = OffsetDateTimeConversions.toDate(epochMillis, converter);
        // THEN
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Date should have the same epoch milliseconds as the Long source");
    }

    /**
     * Verify conversion from a numeric {@link String} to {@link Date}.
     */
    @Test
    void toDate_fromStringNumber_returnsDateWithParsedMillis() {
        // GIVEN
        long epochMillis = 1_640_995_200_000L;
        String source = Long.toString(epochMillis);
        // WHEN
        Date result = OffsetDateTimeConversions.toDate(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Date should be created from the numeric string value");
    }

    /**
     * Verify that a null source yields a Date representing epoch 0 (the
     * behaviour of {@code Converter} for a null numeric conversion).
     */
    @Test
    void toDate_fromNull_returnsEpochZeroDate() {
        // GIVEN
        Object source = null;
        // WHEN
        Date result = OffsetDateTimeConversions.toDate(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null source should be converted to a Date at epoch 0");
    }

    /* --------------------------------------------------------------
     *  Valid conversion test cases (parameterised)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionsProvider")
    void toDate_validConversions(Object from, Long expectedMillis, String description) {
        // WHEN
        Date result = OffsetDateTimeConversions.toDate(from, null);
        // THEN
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedMillis.longValue(), result.getTime(), () -> "Conversion failed for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Null and invalid input test cases
     * -------------------------------------------------------------- */
    @Test
    void toDate_nullSourceAndNullConverter_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toDate(source, null), "Null source with null converter should throw NullPointerException");
    }

    @Test
    void toDate_nonNumericString_throwsNumberFormatException() {
        // GIVEN
        String source = "notANumber";
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toDate(source, null), "Non‑numeric String should cause NumberFormatException");
    }

    @Test
    void toDate_customConverterProvidesLong() {
        // GIVEN
        Foo foo = new Foo();
        // Create a Mockito mock of the final Converter class.
        Converter custom = Mockito.mock(Converter.class);
        // The conversion method we need to support is: convert(Object, Class<T>)
        // For the Foo → Long conversion we return the desired epoch value.
        Mockito.when(custom.convert(Mockito.eq(foo), Mockito.eq(Long.class))).thenReturn(123456789L);
        // WHEN
        Date result = OffsetDateTimeConversions.toDate(foo, custom);
        // THEN
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(123456789L, result.getTime(), "Custom converter should supply the epoch millisecond value");
    }
}
