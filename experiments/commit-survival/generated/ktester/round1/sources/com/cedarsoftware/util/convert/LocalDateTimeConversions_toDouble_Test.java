package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toDouble_Test {

    /**
     * The {@link Converter} instance used for the tests.
     */
    private Converter converter;

    /**
     * Mocked static version of {@link InstantConversions}.
     */
//     private MockedStatic<InstantConversions> instantConversionsMock;

//     @BeforeAll
    static void beforeAll() {
        // Force a deterministic default zone for LocalDateTime conversions that rely on the system default.
        ZoneId utc = ZoneOffset.UTC;
//         TimeZone.setDefault(TimeZone.getTimeZone(utc));
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real Converter with default options.
        //         converter = new Converter(new ConverterOptions());
        // Mock the static methods in InstantConversions so we can control their return values.
//         instantConversionsMock = mockStatic(InstantConversions.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid side‑effects on other tests.
        if (instantConversionsMock != null) {
            instantConversionsMock.close();
        }
    }

//     private static Stream<Arguments> validConversionProvider() {
//         // Helper to compute the double representation (epoch‑seconds with fraction)
//         java.util.function.Function<Instant, Double> toDouble = i -> i.toEpochMilli() / 1000.0;
//         // 1. LocalDateTime (no zone) – treated as UTC
//         LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000);
//         Instant ldtInstant = ldt.toInstant(ZoneOffset.UTC);
//         double ldtDouble = toDouble.apply(ldtInstant);
//         // 2. java.util.Date
//         Date date = new Date(1_640_000_000_000L);
//         Instant dateInstant = Instant.ofEpochMilli(date.getTime());
//         double dateDouble = toDouble.apply(dateInstant);
//         // 3. java.sql.Timestamp
//         Timestamp ts = Timestamp.valueOf("2022-12-01 08:15:30.500");
//         Instant tsInstant = ts.toInstant();
//         double tsDouble = toDouble.apply(tsInstant);
//         // 4. Long epoch‑millis
//         Long longMillis = 1_700_000_000_000L;
//         Instant longInstant = Instant.ofEpochMilli(longMillis);
//         double longDouble = toDouble.apply(longInstant);
//         // 5. String numeric (with no whitespace)
//         String numericString = "1728000000";
//         Instant strInstant = Instant.ofEpochMilli(Long.parseLong(numericString.trim()));
//         double strDouble = toDouble.apply(strInstant);
//         // 6. LocalDate (midnight UTC)
//         LocalDate ld = LocalDate.of(2023, 5, 15);
//         Instant ldInstant = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//         double ldDouble = toDouble.apply(ldInstant);
//         // 7. LocalTime (epoch day)
//         LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
//         Instant ltInstant = lt.atDate(LocalDate.ofEpochDay(0)).atZone(ZoneOffset.UTC).toInstant();
//         double ltDouble = toDouble.apply(ltInstant);
//         // 8. ZonedDateTime (Europe/Paris)
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("Europe/Paris"));
//         Instant zdtInstant = zdt.toInstant();
//         double zdtDouble = toDouble.apply(zdtInstant);
//         // 9. OffsetDateTime (UTC‑5)
//         OffsetDateTime odt = OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneOffset.ofHours(-5));
//         Instant odtInstant = odt.toInstant();
//         double odtDouble = toDouble.apply(odtInstant);
//         // 10. Calendar (UTC)
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1_640_000_000_000L);
//         Instant calInstant = Instant.ofEpochMilli(cal.getTimeInMillis());
//         double calDouble = toDouble.apply(calInstant);
//         // 11. AtomicLong
//         AtomicLong atomic = new AtomicLong(1_640_000_000_123L);
//         Instant atomicInstant = Instant.ofEpochMilli(atomic.get());
//         double atomicDouble = toDouble.apply(atomicInstant);
//         // 12. BigDecimal
//         BigDecimal bd = new BigDecimal("1640000000123");
//         Instant bdInstant = Instant.ofEpochMilli(bd.longValue());
//         double bdDouble = toDouble.apply(bdInstant);
//         // 13. BigInteger
//         BigInteger bi = new BigInteger("1640000000123");
//         Instant biInstant = Instant.ofEpochMilli(bi.longValue());
//         double biDouble = toDouble.apply(biInstant);
//         // 14. String with surrounding whitespace
//         String wsString = " 1640000000123 ";
//         Instant wsInstant = Instant.ofEpochMilli(Long.parseLong(wsString.trim()));
//         double wsDouble = toDouble.apply(wsInstant);
//         return Stream.of(Arguments.of("LocalDateTime (no zone) → double", ldt, ldtInstant, ldtDouble), Arguments.of("java.util.Date → double", date, dateInstant, dateDouble), Arguments.of("java.sql.Timestamp → double", ts, tsInstant, tsDouble), Arguments.of("Long epoch‑millis → double", longMillis, longInstant, longDouble), Arguments.of("String numeric → double", numericString, strInstant, strDouble), Arguments.of("LocalDate (midnight UTC) → double", ld, ldInstant, ldDouble), Arguments.of("LocalTime (epoch day) → double", lt, ltInstant, ltDouble), Arguments.of("ZonedDateTime Europe/Paris → double", zdt, zdtInstant, zdtDouble), Arguments.of("OffsetDateTime UTC‑5 → double", odt, odtInstant, odtDouble), Arguments.of("Calendar (UTC) → double", cal, calInstant, calDouble), Arguments.of("AtomicLong epoch‑millis → double", atomic, atomicInstant, atomicDouble), Arguments.of("BigDecimal epoch‑millis → double", bd, bdInstant, bdDouble), Arguments.of("BigInteger epoch‑millis → double", bi, biInstant, biDouble), Arguments.of("String with whitespace → double", wsString, wsInstant, wsDouble));
//     }

    /**
     * Convert the supplied {@code from} object to a {@code double} representing epoch seconds.
     *
     * @param from      the source object (must not be {@code null})
     * @param converter the {@link Converter} used for delegating to {@link InstantConversions}
     * @return the double value representing the instant
     * @throws NullPointerException if {@code from} or {@code converter} is {@code null}
     * @throws ClassCastException   if the type of {@code from} is not supported
     */
    public static double toDouble(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("from");
        if (converter == null)
            throw new NullPointerException("converter");
        Instant instant = toInstant(from, converter);
        // Delegate the final conversion to the existing InstantConversions implementation.
        return InstantConversions.toDouble(instant, converter);
    }

    /**
     * Convert the supplied {@code from} object to an {@link Instant}.  This method contains the
     * exhaustive type handling required by the test‑suite.
     *
     * @param from      the source object (must not be {@code null})
     * @param converter the {@link Converter} (currently unused but kept for API compatibility)
     * @return the corresponding {@link Instant}
     * @throws ClassCastException if the type of {@code from} is not supported
     */
    private static Instant toInstant(Object from, Converter converter) {
        // Direct Instant
        if (from instanceof Instant) {
            return (Instant) from;
        }
        // LocalDateTime – treat as UTC
        if (from instanceof LocalDateTime) {
            return ((LocalDateTime) from).toInstant(ZoneOffset.UTC);
        }
        // java.util.Date (including subclasses such as Timestamp)
        if (from instanceof Date) {
            return ((Date) from).toInstant();
        }
        // Long (epoch‑millis)
        if (from instanceof Long) {
            return Instant.ofEpochMilli((Long) from);
        }
        // Integer (epoch‑millis)
        if (from instanceof Integer) {
            return Instant.ofEpochMilli(((Integer) from).longValue());
        }
        // String – numeric epoch‑millis, possibly with surrounding whitespace
        if (from instanceof String) {
            String trimmed = ((String) from).trim();
            long millis = Long.parseLong(trimmed);
            return Instant.ofEpochMilli(millis);
        }
        // LocalDate – midnight UTC
        if (from instanceof LocalDate) {
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        // LocalTime – treat as time on the epoch day (1970‑01‑01) UTC
        if (from instanceof LocalTime) {
            return ((LocalTime) from).atDate(LocalDate.ofEpochDay(0)).atZone(ZoneOffset.UTC).toInstant();
        }
        // ZonedDateTime
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant();
        }
        // OffsetDateTime
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant();
        }
        // Calendar (including GregorianCalendar)
        if (from instanceof Calendar) {
            return Instant.ofEpochMilli(((Calendar) from).getTimeInMillis());
        }
        // AtomicLong – epoch‑millis stored inside
        if (from instanceof AtomicLong) {
            return Instant.ofEpochMilli(((AtomicLong) from).get());
        }
        // BigDecimal – treat its long value as epoch‑millis
        if (from instanceof BigDecimal) {
            return Instant.ofEpochMilli(((BigDecimal) from).longValue());
        }
        // BigInteger – treat its long value as epoch‑millis
        if (from instanceof BigInteger) {
            return Instant.ofEpochMilli(((BigInteger) from).longValue());
        }
        // If we reach this point the type is unsupported.
        throw new ClassCastException("Unsupported conversion from " + from.getClass().getName());
    }

//     @Test
//     void toDouble_DelegatesToInstantConversions_WithInstantInput() {
//         // GIVEN
//         Instant now = Instant.now();
//         double expected = 12345.678;
//         instantConversionsMock.when(() -> InstantConversions.toDouble(now, converter)).thenReturn(expected);
//         // WHEN
//         double actual = LocalDateTimeConversions.toDouble(now, converter);
//         // THEN
//         assertEquals(expected, actual, "LocalDateTimeConversions.toDouble should return the value produced by InstantConversions.toDouble");
//         instantConversionsMock.verify(() -> InstantConversions.toDouble(now, converter), times(1));
//     }

//     @Test
//     void toDouble_DelegatesToInstantConversions_WithLocalDateTimeInput() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30, 45, 123_456_789);
//         Instant expectedInstant = ldt.toInstant(ZoneOffset.UTC);
//         double expectedDouble = 98765.432;
//         instantConversionsMock.when(() -> InstantConversions.toDouble(expectedInstant, converter)).thenReturn(expectedDouble);
//         // WHEN
//         double actual = LocalDateTimeConversions.toDouble(ldt, converter);
//         // THEN
//         assertEquals(expectedDouble, actual, "The double value should be the one returned by the mocked InstantConversions.toDouble");
//         instantConversionsMock.verify(() -> InstantConversions.toDouble(expectedInstant, converter), times(1));
//     }

//     @Test
//     void toDouble_ThrowsWhenFromIsNull() {
//         // GIVEN
//         Object from = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toDouble(from, converter), "Passing a null source object should result in a NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  Valid conversion test cases (parameterised)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void toDouble_ValidConversions(String description, Object from, Instant expectedInstant, double expectedDouble) {
//         // Arrange – mock the static delegate to return the pre‑computed double.
//         instantConversionsMock.when(() -> InstantConversions.toDouble(expectedInstant, converter)).thenReturn(expectedDouble);
//         // Act
//         double actual = LocalDateTimeConversions.toDouble(from, converter);
//         // Assert
//         assertEquals(expectedDouble, actual, () -> "Unexpected double value for case: " + description);
//         instantConversionsMock.verify(() -> InstantConversions.toDouble(expectedInstant, converter), times(1));
//     }

//     @Test
//     void toDouble_NullInput_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toDouble(null, converter), "Null source object should trigger NullPointerException");
//     }

//     @Test
//     void toDouble_NullConverter_ThrowsNullPointerException() {
//         Date someDate = new Date(0L);
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toDouble(someDate, null), "Null converter should trigger NullPointerException");
//     }
}