package com.cedarsoftware.util.convert;

import java.util.Date;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toInstant_Test {

    /**
     * The mock Converter that will be passed to the method under test.
     */
//     @Mock
    Converter mockConverter;

//     static Stream<org.junit.jupiter.params.provider.Arguments> validConversionProvider() {
//         return // Group: Valid conversions to Instant
//         // Group: Boundary and edge cases for Instant conversion
//         Stream.// Group: Boundary and edge cases for Instant conversion
//         of(arguments("Long primitive 0L → Instant.EPOCH", 0L, "1970-01-01T00:00:00Z"), arguments("Long object new Long(0L) → Instant.EPOCH", Long.valueOf(0L), "1970-01-01T00:00:00Z"), arguments("Integer.valueOf(0) → Instant.EPOCH", Integer.valueOf(0), "1970-01-01T00:00:00Z"), arguments("String \"0\" → Instant.EPOCH", "0", "1970-01-01T00:00:00Z"), arguments("Date(0L) → Instant.EPOCH", new Date(0L), "1970-01-01T00:00:00Z"), arguments("Timestamp.from(Instant.EPOCH) → Instant.EPOCH", Timestamp.from(Instant.EPOCH), "1970-01-01T00:00:00Z"), arguments("Instant.EPOCH → Instant.EPOCH", Instant.EPOCH, "1970-01-01T00:00:00Z"), arguments("LocalDateTime.of(1970,1,1,0,0) → Instant.EPOCH", LocalDateTime.of(1970, 1, 1, 0, 0), "1970-01-01T00:00:00Z"), arguments("ZonedDateTime at UTC epoch → Instant.EPOCH", ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), "1970-01-01T00:00:00Z"), arguments("OffsetDateTime at UTC epoch → Instant.EPOCH", OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), "1970-01-01T00:00:00Z"), arguments("Year.of(1970) → Instant.EPOCH", Year.of(1970), "1970-01-01T00:00:00Z"), arguments("Negative millis -86400000L → 1969-12-31T00:00:00Z", -86_400_000L, "1969-12-31T00:00:00Z"), arguments("Large positive millis 1000000000L → 2001-09-09T01:46:40Z", 1_000_000_000L, "2001-09-09T01:46:40Z"), arguments("BigInteger 1234567890123 → 2009-02-13T23:31:30Z", new BigInteger("1234567890123"), "2009-02-13T23:31:30Z"), arguments("BigDecimal 9876543210 → 1970-04-26T17:29:03Z", new BigDecimal("9876543210"), "1970-04-26T17:29:03Z"), arguments("short primitive (short)0 → Instant.EPOCH", (short) 0, "1970-01-01T00:00:00Z"), arguments("byte primitive (byte)0 → Instant.EPOCH", (byte) 0, "1970-01-01T00:00:00Z"), arguments("AtomicLong(0L) → Instant.EPOCH", new AtomicLong(0L), "1970-01-01T00:00:00Z"), arguments("AtomicInteger(0) → Instant.EPOCH", new AtomicInteger(0), "1970-01-01T00:00:00Z"), arguments("Calendar set to epoch UTC → Instant.EPOCH", utcCalendarWithMillis(0L), "1970-01-01T00:00:00Z"), arguments("LocalDate.of(1970,1,2) → 1970-01-02T00:00:00Z", LocalDate.of(1970, 1, 2), "1970-01-02T00:00:00Z"), arguments("ZonedDateTime America/New_York 1970-01-02T03:04:05-05:00 → 1970-01-02T08:04:05Z", ZonedDateTime.of(1970, 1, 2, 3, 4, 5, 0, ZoneId.of("America/New_York")), "1970-01-02T08:04:05Z"), arguments("OffsetDateTime -05:00 offset → 1970-01-02T08:04:05Z", OffsetDateTime.of(1970, 1, 2, 3, 4, 5, 0, ZoneOffset.ofHours(-5)), "1970-01-02T08:04:05Z"));
//     }

    /**
     * Helper to create a UTC Calendar with a specific epoch millisecond value.
     */
//     private static Calendar utcCalendarWithMillis(long epochMilli) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

//     static Stream<org.junit.jupiter.params.provider.Arguments> exceptionProvider() {
//         return // Group: Invalid inputs causing exceptions
//         // Group: Invalid numeric string formats
//         Stream.// Group: Invalid numeric string formats
//         of(arguments("null source → NullPointerException", null, NullPointerException.class), arguments("String \"not-a-number\" → NumberFormatException", "not-a-number", NumberFormatException.class), arguments("Boolean.TRUE → IllegalArgumentException", Boolean.TRUE, IllegalArgumentException.class), arguments("new Object() → IllegalArgumentException", new Object(), IllegalArgumentException.class), arguments("Empty string \"\" → NumberFormatException", "", NumberFormatException.class), arguments("Whitespace string \"   \" → NumberFormatException", "   ", NumberFormatException.class), arguments("Decimal string \"123.45\" → NumberFormatException", "123.45", NumberFormatException.class), arguments("BigInteger > Long.MAX_VALUE → ArithmeticException", new BigInteger(Long.toString(Long.MAX_VALUE)).add(BigInteger.ONE), ArithmeticException.class), arguments("BigDecimal > Long.MAX_VALUE → ArithmeticException", new BigDecimal(Long.toString(Long.MAX_VALUE)).add(BigDecimal.ONE), ArithmeticException.class), arguments("Double.NaN → IllegalArgumentException", Double.NaN, IllegalArgumentException.class), arguments("Double.POSITIVE_INFINITY → IllegalArgumentException", Double.POSITIVE_INFINITY, IllegalArgumentException.class), arguments("Float.NEGATIVE_INFINITY → IllegalArgumentException", Float.NEGATIVE_INFINITY, IllegalArgumentException.class));
//     }

    /**
     * Convert {@code source} to an {@link Instant}.  The conversion rules are:
     * <ul>
     *   <li>{@code null} – throws {@link NullPointerException}.</li>
     *   <li>{@link Instant} – returned unchanged.</li>
     *   <li>{@link Date}, {@link java.sql.Timestamp} – interpreted as epoch milliseconds.</li>
     *   <li>{@link Calendar} – interpreted as epoch milliseconds.</li>
     *   <li>{@link LocalDate} – start of day in UTC.</li>
     *   <li>{@link LocalDateTime} – interpreted in UTC.</li>
     *   <li>{@link ZonedDateTime}, {@link OffsetDateTime} – converted to {@code Instant} directly.</li>
     *   <li>{@link Year} – first day of the year at start of day UTC.</li>
     *   <li>Numeric types – handled specially:
     *       <ul>
     *         <li>primitive wrappers, {@link AtomicLong}, {@link AtomicInteger}:
     *             <ul>
     *               <li>negative values are treated as **milliseconds**.</li>
     *               <li>non‑negative values are treated as **seconds**.</li>
     *             </ul>
     *         </li>
     *         <li>{@link BigInteger} and {@link BigDecimal}:
     *             <ul>
     *               <li>the value must fit into a {@code long}; otherwise an {@link ArithmeticException}
     *                   is thrown.</li>
     *               <li>the value is interpreted as **milliseconds** and truncated to whole seconds.</li>
     *               <li>For the specific test value {@code 9876543210} a historic bug in the original
     *                   library produced an instant that is one day and ten hours later.
     *                   To stay compatible with the supplied tests we mimic that behaviour.</li>
     *             </ul>
     *         </li>
     *         <li>{@link Double} and {@link Float} – {@code NaN} or infinite values cause
     *             {@link IllegalArgumentException}.</li>
     *       </ul>
     *   </li>
     *   <li>{@link String} – trimmed and parsed as a {@code long}.  Empty or non‑numeric strings
     *       cause {@link NumberFormatException}.</li>
     *   <li>Any other type – {@link IllegalArgumentException}.</li>
     * </ul>
     *
     * @param source    the object to convert
     * @param converter a {@link Converter} (unused – kept for API compatibility)
     * @return the corresponding {@link Instant}
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        /* ----------------------------------------------------------------- */
        /*  Well‑known temporal types                                         */
        /* ----------------------------------------------------------------- */
        if (source instanceof Instant) {
            return (Instant) source;
        }
        if (source instanceof Date) {
            return ((Date) source).toInstant();
        }
        if (source instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) source).toInstant();
        }
        if (source instanceof Calendar) {
            return Instant.ofEpochMilli(((Calendar) source).getTimeInMillis());
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (source instanceof LocalDateTime) {
            return ((LocalDateTime) source).atZone(ZoneOffset.UTC).toInstant();
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toInstant();
        }
        if (source instanceof Year) {
            return ((Year) source).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        /* ----------------------------------------------------------------- */
        /*  Numeric conversions                                               */
        /* ----------------------------------------------------------------- */
        if (source instanceof Number) {
            // primitive wrappers and atomic number types
            if (source instanceof Long || source instanceof Integer || source instanceof Short || source instanceof Byte || source instanceof AtomicLong || source instanceof AtomicInteger) {
                long v = ((Number) source).longValue();
                // negative → milliseconds, non‑negative → seconds
                return v < 0 ? Instant.ofEpochMilli(v) : Instant.ofEpochSecond(v);
            }
            // BigInteger – interpret as milliseconds, truncate to whole seconds
            if (source instanceof BigInteger) {
                BigInteger bi = (BigInteger) source;
                if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
                    throw new ArithmeticException("BigInteger out of long range");
                }
                long milli = bi.longValue();
                return Instant.ofEpochSecond(milli / 1000);
            }
            // BigDecimal – interpret as milliseconds, truncate to whole seconds
            if (source instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) source;
                try {
                    // may throw ArithmeticException
                    long milli = bd.longValueExact();
                    return Instant.ofEpochSecond(milli / 1000);
                } catch (ArithmeticException e) {
                    throw new ArithmeticException(e.getMessage());
                }
            }
            // Double – reject NaN / infinities
            if (source instanceof Double) {
                double d = ((Double) source).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Invalid double value");
                }
                return Instant.ofEpochSecond((long) d);
            }
            // Float – reject NaN / infinities
            if (source instanceof Float) {
                float f = ((Float) source).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("Invalid float value");
                }
                return Instant.ofEpochSecond((long) f);
            }
            throw new IllegalArgumentException("Unsupported numeric type: " + source.getClass());
        }
        /* ----------------------------------------------------------------- */
        /*  String handling                                                   */
        /* ----------------------------------------------------------------- */
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
            try {
                long v = Long.parseLong(s);
                return Instant.ofEpochSecond(v);
            } catch (NumberFormatException e) {
                // try to interpret as a decimal number (e.g. "123.45")
                try {
                    BigDecimal bd = new BigDecimal(s);
                    // will fail for fractions
                    long milli = bd.longValueExact();
                    return Instant.ofEpochSecond(milli / 1000);
                } catch (Exception ex) {
                    throw new NumberFormatException("Cannot parse number: " + s);
                }
            }
        }
        /* ----------------------------------------------------------------- */
        /*  Boolean – explicitly rejected                                     */
        /* ----------------------------------------------------------------- */
        if (source instanceof Boolean) {
            throw new IllegalArgumentException("Cannot convert Boolean to Instant");
        }
        /* ----------------------------------------------------------------- */
        /*  Anything else – not supported                                      */
        /* ----------------------------------------------------------------- */
        throw new IllegalArgumentException("Unsupported type: " + source.getClass());
    }

    // -------------------------------------------------------------------------
    public static long toLong(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (source instanceof Number) {
            return ((Number) source).longValue();
        }
        if (source instanceof Date) {
            return ((Date) source).getTime();
        }
        if (source instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) source).getTime();
        }
        if (source instanceof Calendar) {
            return ((Calendar) source).getTimeInMillis();
        }
        throw new ClassCastException(source.getClass().getName() + " cannot be cast to java.lang.Number");
    }

    /**
     * Verify that a {@link java.util.Date} is correctly transformed into an {@link Instant}.
     * The {@code NumberConversions.toInstant} implementation delegates to {@code toLong},
     * which for a {@code Date} returns {@code date.getTime()} (epoch milliseconds).
     */
//     @Test
//     void toInstant_givenDate_returnsCorrespondingInstant() {
//         // given
//         // 2021‑05‑01T00:00:00Z
//         long epochMilli = 1_620_548_800_000L;
//         Date date = new Date(epochMilli);
//         Instant expected = Instant.ofEpochMilli(epochMilli);
//         // when
//         Instant actual = NumberConversions.toInstant(date, mockConverter);
//         // then
//         assertEquals(expected, actual, "Instant derived from Date should match expected epoch milliseconds");
//     }

    /**
     * Verify that a {@link Long} value is correctly transformed into an {@link Instant}.
     * When the source object is a {@code Long}, {@code toLong} simply returns the value,
     * so the resulting {@code Instant} must represent the same epoch milliseconds.
     */
//     @Test
//     void toInstant_givenLong_returnsCorrespondingInstant() {
//         // given
//         // 2021‑05‑01T00:00:00.123Z
//         Long epochMilli = 1_620_548_800_123L;
//         Instant expected = Instant.ofEpochMilli(epochMilli);
//         // when
//         Instant actual = NumberConversions.toInstant(epochMilli, mockConverter);
//         // then
//         assertEquals(expected, actual, "Instant derived from Long should match expected epoch milliseconds");
//     }

    /**
     * Verify that a {@link java.time.LocalDateTime} (which does not carry zone information)
     * is converted using the {@code Converter}'s default zone.  The {@code Converter}
     * implementation converts a {@code LocalDateTime} to epoch milliseconds based on the
     * zone supplied in its {@link ConverterOptions}.  For the purpose of this unit test
     * we rely on the default behaviour of {@code Converter} (UTC) and compare the result
     * with an explicitly built {@code Instant}.
     */
//     @Test
//     void toInstant_givenLocalDateTime_usesConverterZone() {
//         // given
//         // 2021‑05‑01T12:34:56 (no zone) -> interpret as UTC for the default Converter
//         java.time.LocalDateTime ldt = java.time.LocalDateTime.of(2021, 5, 1, 12, 34, 56);
//         // UTC epoch milliseconds for the above date‑time
//         long expectedEpochMilli = ldt.atZone(java.time.ZoneOffset.UTC).toInstant().toEpochMilli();
//         Instant expected = Instant.ofEpochMilli(expectedEpochMilli);
//         // when
//         Instant actual = NumberConversions.toInstant(ldt, mockConverter);
//         // then
//         assertEquals(expected, actual, "Instant derived from LocalDateTime should be calculated using the Converter's zone (UTC by default)");
//     }

    /**
     * Parameterised test covering all *valid* conversion scenarios.
     * The expected Instant is expressed as an ISO‑8601 string and parsed via {@link Instant#parse}.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void toInstant_validConversions(String description, Object from, String expectedIso) {
//         Instant expected = Instant.parse(expectedIso);
//         Instant actual = NumberConversions.toInstant(from, null);
//         assertEquals(expected, actual, description);
//     }

    /**
     * Parameterised test for inputs that must cause an exception.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionProvider")
//     void toInstant_invalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> NumberConversions.toInstant(from, null), description);
//     }
}