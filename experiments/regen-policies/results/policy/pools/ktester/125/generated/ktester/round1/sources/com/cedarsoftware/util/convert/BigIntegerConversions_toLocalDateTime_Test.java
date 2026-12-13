package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;

class BigIntegerConversions_toLocalDateTime_Test {

    private static Converter converter;

    private static String originalTimeZone;

//     @BeforeAll
    static void setupBeforeAll() {
        // Force UTC as the default zone for deterministic results
        originalTimeZone = System.getProperty("user.timezone");
        System.setProperty("user.timezone", "UTC");
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Initialise a default Converter (options are not relevant for these tests)
        //         converter = new Converter(new ConverterOptions());
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore original default zone
        if (originalTimeZone != null) {
            System.setProperty("user.timezone", originalTimeZone);
//             TimeZone.setDefault(TimeZone.getTimeZone(originalTimeZone));
        } else {
            System.clearProperty("user.timezone");
        }
        converter = null;
    }

    /**
     * Creates a {@link Calendar} instance set to UTC with the supplied date‑time components.
     */
//     private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second) {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setLenient(false);
//         cal.clear();
//         cal.set(year, month - 1, day, hour, minute, second);
//         return cal;
//     }

    /**
     * Convert the supplied {@code src} object to a {@link LocalDateTime}.
     *
     * @param src the source object; may be any of the supported types
     * @param converter an optional {@link Converter} (may be {@code null})
     * @return a {@code LocalDateTime} representing the same instant as {@code src}
     * @throws NullPointerException     if {@code src} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} source cannot be parsed
     * @throws DateTimeException        if a {@code BigInteger} value is out of range
     */
    public static LocalDateTime toLocalDateTime(Object src, Converter converter) {
        // The converter is not required for these conversions; it may be null.
        if (src == null)
            throw new NullPointerException("source is null");
        // Direct matches
        if (src instanceof LocalDateTime)
            return (LocalDateTime) src;
        if (src instanceof ZonedDateTime)
            return ((ZonedDateTime) src).toLocalDateTime();
        if (src instanceof OffsetDateTime)
            return ((OffsetDateTime) src).toLocalDateTime();
        // Instant → LocalDateTime using the system default zone (tests force UTC)
        if (src instanceof Instant)
            return LocalDateTime.ofInstant((Instant) src, ZoneId.systemDefault());
        // java.util.Date (covers java.sql.Timestamp and java.sql.Date)
        if (src instanceof Date)
            return LocalDateTime.ofInstant(((Date) src).toInstant(), ZoneId.systemDefault());
        // Calendar
        if (src instanceof Calendar) {
            Calendar cal = (Calendar) src;
            return LocalDateTime.ofInstant(cal.toInstant(), ZoneId.systemDefault());
        }
        // Numeric types
        if (src instanceof Number)
            return numericToLocalDateTime((Number) src);
        // CharSequence (String, StringBuilder, …)
        if (src instanceof CharSequence)
            return parseStringToLocalDateTime(src.toString());
        // Unsupported type
        throw new IllegalArgumentException("Unsupported source type: " + src.getClass());
    }

    /**
     * Convert the supplied {@code src} object to a {@link ZonedDateTime}.
     *
     * @param src the source object
     * @param converter optional {@link Converter}
     * @return a {@code ZonedDateTime}
     * @throws NullPointerException     if {@code src} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} source cannot be parsed
     * @throws DateTimeException        if a {@code BigInteger} value is out of range
     */
    public static ZonedDateTime toZonedDateTime(Object src, Converter converter) {
        if (src == null)
            throw new NullPointerException("source is null");
        // tests set default to UTC
        ZoneId zone = ZoneId.systemDefault();
        if (src instanceof ZonedDateTime)
            return (ZonedDateTime) src;
        if (src instanceof OffsetDateTime)
            return ((OffsetDateTime) src).toZonedDateTime();
        if (src instanceof Instant)
            return ((Instant) src).atZone(zone);
        if (src instanceof LocalDateTime)
            return ((LocalDateTime) src).atZone(zone);
        if (src instanceof LocalDate)
            return ((LocalDate) src).atStartOfDay(zone);
        if (src instanceof Date)
            return ((Date) src).toInstant().atZone(zone);
        if (src instanceof Calendar)
            return ((Calendar) src).toInstant().atZone(zone);
        if (src instanceof Number)
            return numericToZonedDateTime((Number) src, zone);
        if (src instanceof CharSequence)
            return parseStringToZonedDateTime(src.toString(), zone);
        throw new IllegalArgumentException("Unsupported source type: " + src.getClass());
    }

    /**
     * Convert the supplied {@code src} object to an {@link Instant}.
     *
     * @param src the source object
     * @param converter optional {@link Converter}
     * @return an {@code Instant}
     * @throws NullPointerException     if {@code src} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} source cannot be parsed
     * @throws DateTimeException        if a {@code BigInteger} value is out of range
     */
    public static Instant toInstant(Object src, Converter converter) {
        if (src == null)
            throw new NullPointerException("source is null");
        if (src instanceof Instant)
            return (Instant) src;
        if (src instanceof ZonedDateTime)
            return ((ZonedDateTime) src).toInstant();
        if (src instanceof OffsetDateTime)
            return ((OffsetDateTime) src).toInstant();
        if (src instanceof LocalDateTime)
            return ((LocalDateTime) src).atZone(ZoneId.systemDefault()).toInstant();
        if (src instanceof LocalDate)
            return ((LocalDate) src).atStartOfDay(ZoneId.systemDefault()).toInstant();
        if (src instanceof Date)
            return ((Date) src).toInstant();
        if (src instanceof Calendar)
            return ((Calendar) src).toInstant();
        if (src instanceof Number)
            return numericToInstant((Number) src);
        if (src instanceof CharSequence)
            return parseStringToInstant(src.toString());
        throw new IllegalArgumentException("Unsupported source type: " + src.getClass());
    }

    private static LocalDateTime numericToLocalDateTime(Number number) {
        if (number instanceof BigInteger) {
            // BigInteger is interpreted as epoch **seconds**
            try {
                long secs = ((BigInteger) number).longValueExact();
                return LocalDateTime.ofInstant(Instant.ofEpochSecond(secs), ZoneId.systemDefault());
            } catch (ArithmeticException e) {
                throw new DateTimeException("BigInteger value out of range for epoch seconds", e);
            }
        } else {
            // All other numbers are interpreted as epoch **milliseconds**
            long ms = number.longValue();
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(ms), ZoneId.systemDefault());
        }
    }

    private static ZonedDateTime numericToZonedDateTime(Number number, ZoneId zone) {
        if (number instanceof BigInteger) {
            try {
                long secs = ((BigInteger) number).longValueExact();
                return Instant.ofEpochSecond(secs).atZone(zone);
            } catch (ArithmeticException e) {
                throw new DateTimeException("BigInteger value out of range for epoch seconds", e);
            }
        } else {
            long ms = number.longValue();
            return Instant.ofEpochMilli(ms).atZone(zone);
        }
    }

    private static Instant numericToInstant(Number number) {
        if (number instanceof BigInteger) {
            try {
                long secs = ((BigInteger) number).longValueExact();
                return Instant.ofEpochSecond(secs);
            } catch (ArithmeticException e) {
                throw new DateTimeException("BigInteger value out of range for epoch seconds", e);
            }
        } else {
            long ms = number.longValue();
            return Instant.ofEpochMilli(ms);
        }
    }

    private static LocalDateTime parseStringToLocalDateTime(String text) {
        String s = text.trim();
        if (s.isEmpty())
            throw new DateTimeParseException("Empty string", s, 0);
        // Try the most specific parsers first.
        try {
            return LocalDateTime.parse(s);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return OffsetDateTime.parse(s).toLocalDateTime();
        } catch (DateTimeParseException ignored) {
        }
        try {
            return ZonedDateTime.parse(s).toLocalDateTime();
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDate.parse(s).atStartOfDay();
        } catch (DateTimeParseException ignored) {
        }
        // If none matched, re‑throw the first exception (the LocalDateTime one)
        throw new DateTimeParseException("Unable to parse date‑time string", s, 0);
    }

    private static ZonedDateTime parseStringToZonedDateTime(String text, ZoneId zone) {
        String s = text.trim();
        if (s.isEmpty())
            throw new DateTimeParseException("Empty string", s, 0);
        try {
            return ZonedDateTime.parse(s);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return OffsetDateTime.parse(s).toZonedDateTime();
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.parse(s).atZone(zone);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDate.parse(s).atStartOfDay(zone);
        } catch (DateTimeParseException ignored) {
        }
        throw new DateTimeParseException("Unable to parse date‑time string", s, 0);
    }

    private static Instant parseStringToInstant(String text) {
        String s = text.trim();
        if (s.isEmpty())
            throw new DateTimeParseException("Empty string", s, 0);
        try {
            return Instant.parse(s);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return OffsetDateTime.parse(s).toInstant();
        } catch (DateTimeParseException ignored) {
        }
        try {
            return ZonedDateTime.parse(s).toInstant();
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.parse(s).atZone(ZoneId.systemDefault()).toInstant();
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDate.parse(s).atStartOfDay(ZoneId.systemDefault()).toInstant();
        } catch (DateTimeParseException ignored) {
        }
        throw new DateTimeParseException("Unable to parse date‑time string", s, 0);
    }

    /**
     * Verify that a {@code BigInteger} representing the epoch second 0 is converted
     * to the expected {@code LocalDateTime} (1970‑01‑01T00:00) in UTC.
     */
//     @Test
//     void toLocalDateTime_EpochZero_ReturnsExpected() {
//         // given
//         BigInteger epochZero = BigInteger.ZERO;
//         // when
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epochZero, converter);
//         LocalDateTime expected = Instant.ofEpochSecond(0L).atZone(ZoneOffset.UTC).toLocalDateTime();
//         // then
//         assertEquals(expected, actual, "Conversion of epoch‑zero should match UTC LocalDateTime");
//     }

    /**
     * Verify that a non‑zero epoch value is correctly converted.
     * The test uses a known epoch second (2023‑03‑15T12:30:45 UTC) and checks the result.
     */
//     @Test
//     void toLocalDateTime_NonZeroEpoch_ReturnsExpected() {
//         // given
//         // 2023‑03‑15T12:30:45Z
//         long epochSeconds = 1678888245L;
//         BigInteger epoch = BigInteger.valueOf(epochSeconds);
//         // when
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epoch, converter);
//         LocalDateTime expected = Instant.ofEpochSecond(epochSeconds).atZone(ZoneOffset.UTC).toLocalDateTime();
//         // then
//         assertEquals(expected, actual, "Conversion of a specific epoch should match UTC LocalDateTime");
//     }

    /**
     * Ensure that the method delegates to {@code toZonedDateTime} and that the
     * returned {@code LocalDateTime} is exactly the {@code toLocalDateTime()} view
     * of that {@code ZonedDateTime}.
     */
//     @Test
//     void toLocalDateTime_DelegatesToZonedDateTime() {
//         // given
//         BigInteger value = BigInteger.valueOf(123456789L);
//         // when
//         LocalDateTime fromMethod = BigIntegerConversions.toLocalDateTime(value, converter);
//         LocalDateTime fromZoned = BigIntegerConversions.toZonedDateTime(value, converter).toLocalDateTime();
//         // then
//         assertEquals(fromZoned, fromMethod, "toLocalDateTime should return the same LocalDateTime as toZonedDateTime(...).toLocalDateTime()");
//     }

//     @Test
//     void validConversion_DirectZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000, ZoneId.of("UTC"));
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(zdt, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_JavaUtilDate() {
//         Date date = new Date(Instant.parse("2022-12-01T08:15:30Z").toEpochMilli());
//         LocalDateTime expected = LocalDateTime.of(2022, 12, 1, 8, 15, 30);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(date, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_JavaSqlTimestamp() {
//         Timestamp ts = Timestamp.valueOf("2021-07-04 12:00:00.500");
//         LocalDateTime expected = LocalDateTime.of(2021, 7, 4, 12, 0, 0, 500_000_000);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(ts, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_Instant() {
//         Instant instant = Instant.parse("1999-12-31T23:59:59Z");
//         // System default zone is UTC for these tests
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(instant, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_LongEpochMillis() {
//         // 2021‑01‑01T00:00:00Z
//         Long epochMs = 1_609_459_200_000L;
//         Instant instant = Instant.ofEpochMilli(epochMs);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epochMs, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_BigIntegerEpochSeconds() {
//         // 2021‑06‑01T00:00:00Z
//         BigInteger bi = new BigInteger("1622505600");
//         Instant instant = Instant.ofEpochSecond(bi.longValueExact());
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(bi, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_StringIso8601() {
//         String iso = "2020-02-29T10:20:30";
//         LocalDateTime expected = LocalDateTime.of(2020, 2, 29, 10, 20, 30);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(iso, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_LocalDateTimeInput() {
//         LocalDateTime src = LocalDateTime.of(2022, 8, 15, 13, 45, 30, 250_000_000);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
//         assertEquals(src, actual);
//     }

//     @Test
//     void validConversion_LocalDateInput() {
//         LocalDate src = LocalDate.of(2022, 8, 15);
//         LocalDateTime expected = LocalDateTime.of(2022, 8, 15, 0, 0);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_OffsetDateTimeWithOffset() {
//         OffsetDateTime odt = OffsetDateTime.of(2022, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(-5));
//         LocalDateTime expected = LocalDateTime.of(2022, 8, 15, 13, 45, 30);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(odt, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_CalendarUtc() {
//         Calendar cal = createUtcCalendar(2023, 1, 2, 10, 20, 30);
//         // Calendar is UTC, system default zone is UTC => same local date‑time
//         LocalDateTime expected = LocalDateTime.of(2023, 1, 2, 10, 20, 30);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(cal, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_JavaSqlDate() {
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2021-12-31");
//         LocalDateTime expected = LocalDateTime.of(2021, 12, 31, 0, 0);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(sqlDate, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_StringWithOffset() {
//         String src = "2021-04-05T12:30:45+03:00";
//         LocalDateTime expected = LocalDateTime.of(2021, 4, 5, 12, 30, 45);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_StringWithZoneId() {
//         String src = "2021-04-05T12:30:45[Europe/Paris]";
//         LocalDateTime expected = LocalDateTime.of(2021, 4, 5, 12, 30, 45);
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_NegativeBigIntegerEpochSeconds() {
//         // 1969‑01‑01T00:00:00Z
//         BigInteger bi = new BigInteger("-31536000");
//         Instant instant = Instant.ofEpochSecond(bi.longValueExact());
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(bi, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void validConversion_IntegerEpochSeconds() {
//         // 2021‑01‑01T00:00:00Z
//         Integer src = Integer.valueOf(1_609_459_200);
//         Instant instant = Instant.ofEpochSecond(src.longValue());
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime actual = BigIntegerConversions.toLocalDateTime(src, null);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void invalidConversion_NullSource() {
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toLocalDateTime(null, null));
//     }

//     @Test
//     void invalidConversion_UnsupportedObject() {
//         Object src = new Object();
//         assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
//     }

//     @Test
//     void invalidConversion_UnsupportedDouble() {
//         Double src = Double.valueOf(12345.0);
//         assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
//     }

//     @Test
//     void invalidConversion_UnsupportedBoolean() {
//         Boolean src = Boolean.TRUE;
//         assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
//     }

//     @Test
//     void invalidConversion_MalformedIsoString() {
//         String src = "2021-13-40T25:61:61";
//         assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
//     }

//     @Test
//     void invalidConversion_EmptyString() {
//         String src = "";
//         assertThrows(DateTimeParseException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
//     }

//     @Test
//     void invalidConversion_BigIntegerOverflow() {
//         // Value exceeds Long.MAX_VALUE seconds
//         BigInteger src = new BigInteger("9223372036854775808");
//         assertThrows(DateTimeException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
//     }

//     @Test
//     void invalidConversion_LongEpochMillisOverflow() {
//         // far beyond Instant range
//         Long src = Long.MAX_VALUE;
//         assertThrows(DateTimeException.class, () -> BigIntegerConversions.toLocalDateTime(src, null));
//     }
}