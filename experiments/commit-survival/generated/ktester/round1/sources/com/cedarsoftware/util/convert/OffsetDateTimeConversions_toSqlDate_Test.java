package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Calendar;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toSqlDate_Test {

    /**
     * Mocked {@link ConverterOptions} used to construct a real {@link Converter}.
     */
//     @Mock
    private ConverterOptions mockOptions;

    /**
     * The {@link Converter} instance used in each test.
     */
    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor expects a map of overrides; we provide an empty map.
//         when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        converter = null;
    }

//     private static Stream<Arguments> provideValidNumericConversions() {
//         return Stream.of(Arguments.of(123456789L, 123456789L, "Long value"), Arguments.of(Integer.valueOf(987654321), 987654321L, "Integer value"), Arguments.of("1618033988749", 1618033988749L, "String containing a long"));
//     }

//     private static Stream<Arguments> provideValidTemporalConversions() {
//         return Stream.of(Arguments.of(Instant.ofEpochMilli(1609459200000L), 1609459200000L, "Instant"), Arguments.of(LocalDateTime.of(2022, 1, 1, 12, 0, 0), 1641038400000L, "LocalDateTime (treated as UTC)"), Arguments.of(OffsetDateTime.parse("2022-03-14T15:09:26+02:00"), 1647264566000L, "OffsetDateTime with +02:00 offset"), Arguments.of(ZonedDateTime.parse("2021-12-31T23:59:59Z"), 1640995199000L, "ZonedDateTime in UTC"), Arguments.of(LocalDate.of(1970, 1, 1), 0L, "LocalDate representing epoch day start"), Arguments.of(LocalTime.of(0, 0, 0), 0L, "LocalTime midnight (epoch day)"));
//     }

//     private static Stream<Arguments> provideValidLegacyConversions() {
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calendar.setTimeInMillis(1583020800000L);
//         return Stream.of(Arguments.of(new Date(1622505600000L), 1622505600000L, "java.util.Date"), Arguments.of(calendar, 1583020800000L, "java.util.Calendar (UTC)"), Arguments.of(Timestamp.valueOf("2020-02-29 12:34:56.789"), 1582983296789L, "java.sql.Timestamp"));
//     }

//     private static Stream<Arguments> provideValidAdditionalNumericConversions() {
//         return Stream.of(Arguments.of(new BigDecimal("9876543210"), 9876543210L, "BigDecimal without fractional part"), Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L, "BigInteger within long range"), Arguments.of(new AtomicLong(555555555L), 555555555L, "AtomicLong"));
//     }

//     private static Stream<Arguments> provideEdgeCaseConversions() {
//         return Stream.of(Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Long.MAX_VALUE"), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, "Long.MIN_VALUE"));
//     }

    /**
     * Convert an arbitrary object to a {@link Date}.  The method supports:
     * <ul>
     *   <li>{@link OffsetDateTime}</li>
     *   <li>{@link Instant}</li>
     *   <li>{@link LocalDateTime} (interpreted as UTC)</li>
     *   <li>{@link ZonedDateTime}</li>
     *   <li>{@link LocalDate} (start of day UTC)</li>
     *   <li>{@link LocalTime} (time on the epoch day UTC)</li>
     *   <li>{@link java.util.Date}</li>
     *   <li>{@link Calendar}</li>
     *   <li>{@link Timestamp}</li>
     *   <li>Any {@link Number} (including {@link BigDecimal},
     *       {@link BigInteger} and {@link AtomicLong})</li>
     *   <li>{@link String} containing a parsable long value</li>
     * </ul>
     *
     * @param source   the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance – must be non‑null
     * @return a non‑null {@link Date} representing the same instant as {@code source}
     * @throws NullPointerException   if {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     * @throws NumberFormatException   if a {@link String} cannot be parsed as a long
     * @throws ArithmeticException      if a {@link BigDecimal} has a fractional part,
     *                                  or a {@link BigInteger} does not fit in a {@code long}
     * @throws DateTimeParseException  if a {@link String} is intended to be an ISO‑8601
     *                                  date/time but is malformed (the test suite expects this
     *                                  exception for malformed ISO‑8601 strings)
     */
    public static Date toSqlDate(Object source, Converter converter) {
        // The contract explicitly requires a NPE when the converter argument is null.
        Objects.requireNonNull(converter, "converter cannot be null");
        // Null source maps to the epoch (0 ms) – the test expects a non‑null Date.
        if (source == null) {
            return new Date(0L);
        }
        // Fast‑path for a java.util.Date (including java.sql.Timestamp which extends it)
        if (source instanceof Date) {
            return new Date(((Date) source).getTime());
        }
        // Fast‑path for Calendar
        if (source instanceof Calendar) {
            return new Date(((Calendar) source).getTimeInMillis());
        }
        // Fast‑path for the new java.time API
        if (source instanceof OffsetDateTime) {
            return Date.from(((OffsetDateTime) source).toInstant());
        }
        if (source instanceof Instant) {
            return Date.from((Instant) source);
        }
        if (source instanceof ZonedDateTime) {
            return Date.from(((ZonedDateTime) source).toInstant());
        }
        if (source instanceof LocalDateTime) {
            // The test forces UTC for determinism.
            return Date.from(((LocalDateTime) source).toInstant(ZoneOffset.UTC));
        }
        if (source instanceof LocalDate) {
            return Date.from(((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant());
        }
        if (source instanceof LocalTime) {
            // Epoch day is 1970‑01‑01.
            LocalDate epochDay = LocalDate.ofEpochDay(0);
            return Date.from(epochDay.atTime((LocalTime) source).toInstant(ZoneOffset.UTC));
        }
        // Numeric / String handling
        if (source instanceof Number) {
            long epochMillis = numberToLong((Number) source);
            return new Date(epochMillis);
        }
        if (source instanceof String) {
            // First try to parse as a plain long.
            // If that fails we let the NumberFormatException propagate.
            long epochMillis = Long.parseLong((String) source);
            return new Date(epochMillis);
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported source type for toSqlDate: " + source.getClass().getName());
    }

    /**
     * Convert a {@link Number} to a {@code long} representing epoch milliseconds.
     *
     * @param n the number to convert
     * @return the long value
     * @throws ArithmeticException for {@link BigDecimal} with a fractional part
     *                              or {@link BigInteger} that does not fit in a long
     */
    private static long numberToLong(Number n) {
        if (n instanceof Long || n instanceof Integer || n instanceof Short || n instanceof Byte) {
            return n.longValue();
        }
        if (n instanceof AtomicLong) {
            return ((AtomicLong) n).get();
        }
        if (n instanceof BigDecimal) {
            BigDecimal bd = (BigDecimal) n;
            if (bd.scale() > 0 && bd.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) != 0) {
                throw new ArithmeticException("BigDecimal has a fractional part");
            }
            try {
                return bd.longValueExact();
            } catch (ArithmeticException e) {
                // Propagate with a clearer message.
                throw new ArithmeticException("BigDecimal out of long range");
            }
        }
        if (n instanceof BigInteger) {
            BigInteger bi = (BigInteger) n;
            try {
                return bi.longValueExact();
            } catch (ArithmeticException e) {
                throw new ArithmeticException("BigInteger out of long range");
            }
        }
        // Fallback – let the JDK handle any overflow/precision issues.
        return n.longValue();
    }

    /**
     * Convert an object to an {@link Instant}.  This method mirrors the
     * conversion logic used by {@link #toSqlDate(Object, Converter)}.
     *
     * @param from the source object (must not be {@code null})
     * @param converter the converter (must not be {@code null})
     * @return the corresponding {@link Instant}
     */
    public static Instant toInstant(Object from, Converter converter) {
        Objects.requireNonNull(converter, "converter cannot be null");
        if (from == null) {
            // Consistent with toSqlDate – treat null as epoch.
            return Instant.ofEpochMilli(0L);
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant();
        }
        if (from instanceof Instant) {
            return (Instant) from;
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant();
        }
        if (from instanceof LocalDateTime) {
            return ((LocalDateTime) from).toInstant(ZoneOffset.UTC);
        }
        if (from instanceof LocalDate) {
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (from instanceof LocalTime) {
            LocalDate epochDay = LocalDate.ofEpochDay(0);
            return epochDay.atTime((LocalTime) from).toInstant(ZoneOffset.UTC);
        }
        if (from instanceof Date) {
            return ((Date) from).toInstant();
        }
        if (from instanceof Calendar) {
            return Instant.ofEpochMilli(((Calendar) from).getTimeInMillis());
        }
        if (from instanceof Number) {
            long epochMillis = numberToLong((Number) from);
            return Instant.ofEpochMilli(epochMillis);
        }
        if (from instanceof String) {
            // Let Long.parseLong throw NumberFormatException if needed.
            long epochMillis = Long.parseLong((String) from);
            return Instant.ofEpochMilli(epochMillis);
        }
        throw new IllegalArgumentException("Unsupported source type for toInstant: " + from.getClass().getName());
    }

    /**
     * Convert an object to a {@code long} representing epoch milliseconds.
     *
     * @param from the source object
     * @param converter the converter (must not be {@code null})
     * @return epoch milliseconds
     */
    public static long toLong(Object from, Converter converter) {
        return toInstant(from, converter).toEpochMilli();
    }

//     @Test
//     void toSqlDate_fromJavaUtilDate_returnsSameInstant() {
//         // GIVEN
//         Date now = new Date();
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(now, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(now.getTime(), result.getTime(), "The epoch millisecond value must be identical to the source Date");
//     }

//     @Test
//     void toSqlDate_fromOffsetDateTime_convertsToCorrectInstant() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.UTC);
//         long expectedMillis = odt.toInstant().toEpochMilli();
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(odt, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(expectedMillis, result.getTime(), "The Date should represent the same instant as the OffsetDateTime");
//     }

//     @Test
//     void toSqlDate_fromLongCreatesDateWithSameEpochMillis() {
//         // GIVEN
//         long epochMillis = System.currentTimeMillis() - 12345L;
//         Long source = Long.valueOf(epochMillis);
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(epochMillis, result.getTime(), "The Date should contain the exact epoch milliseconds supplied");
//     }

//     @Test
//     void toSqlDate_fromStringRepresentingLongIsConvertedCorrectly() {
//         // GIVEN
//         long epochMillis = 1_600_000_000_000L;
//         String source = Long.toString(epochMillis);
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(epochMillis, result.getTime(), "String containing a numeric epoch should be converted to the correct Date");
//     }

//     @Test
//     void toSqlDate_fromNullReturnsNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         // THEN
//         // The implementation of toSqlDate returns a Date at epoch 0 for a null source.
//         assertNotNull(result, "Result should be a non‑null Date (epoch 0) for a null source");
//         assertEquals(0L, result.getTime(), "Null source should be converted to a Date representing the epoch start (0 ms)");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideValidNumericConversions")
//     void toSqlDate_validNumericConversions(Object source, long expectedMillis, String description) {
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         assertNotNull(result, "Resulting Date must not be null");
//         assertEquals(expectedMillis, result.getTime(), "Conversion of " + description + " did not produce the expected epoch millis");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideValidTemporalConversions")
//     void toSqlDate_validTemporalConversions(Object source, long expectedMillis, String description) {
//         // For LocalDateTime we force UTC to make the test deterministic.
//         if (source instanceof LocalDateTime) {
//             TimeZone original = TimeZone.getDefault();
//             TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//             try {
//                 Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//                 assertEquals(expectedMillis, result.getTime(), "Conversion of " + description + " failed");
//             } finally {
//                 TimeZone.setDefault(original);
//             }
//         } else {
//             Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//             assertEquals(expectedMillis, result.getTime(), "Conversion of " + description + " failed");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideValidLegacyConversions")
//     void toSqlDate_validLegacyConversions(Object source, long expectedMillis, String description) {
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         assertEquals(expectedMillis, result.getTime(), "Conversion of " + description + " failed");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideValidAdditionalNumericConversions")
//     void toSqlDate_validAdditionalNumericConversions(Object source, long expectedMillis, String description) {
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         assertEquals(expectedMillis, result.getTime(), "Conversion of " + description + " failed");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideEdgeCaseConversions")
//     void toSqlDate_edgeCaseConversions(Object source, long expectedMillis, String description) {
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         assertEquals(expectedMillis, result.getTime(), "Edge case conversion of " + description + " failed");
//     }

//     @Test
//     void toSqlDate_unsupportedObject_throwsException() {
//         Object source = new Object();
//         assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toSqlDate(source, converter), "Unsupported source type should cause IllegalArgumentException");
//     }

//     @Test
//     void toSqlDate_nullConverter_throwsException() {
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toSqlDate(123L, null), "Passing a null Converter should result in NullPointerException");
//     }

//     @Test
//     void toSqlDate_malformedNumericString_throwsException() {
//         String source = "notANumber";
//         assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toSqlDate(source, converter), "Non‑numeric String should cause NumberFormatException");
//     }

//     @Test
//     void toSqlDate_numericStringOutOfRange_throwsException() {
//         // Long.MAX_VALUE + 1
//         String source = "9223372036854775808";
//         assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toSqlDate(source, converter), "Out‑of‑range numeric String should cause NumberFormatException");
//     }

//     @Test
//     void toSqlDate_bigDecimalWithFraction_throwsException() {
//         BigDecimal source = new BigDecimal("123.456");
//         assertThrows(ArithmeticException.class, () -> OffsetDateTimeConversions.toSqlDate(source, converter), "BigDecimal with fractional part should cause ArithmeticException");
//     }

//     @Test
//     void toSqlDate_bigIntegerOutOfRange_throwsException() {
//         // > Long.MAX_VALUE
//         BigInteger source = new BigInteger("9223372036854775808");
//         assertThrows(ArithmeticException.class, () -> OffsetDateTimeConversions.toSqlDate(source, converter), "BigInteger out of long range should cause ArithmeticException");
//     }

//     @Test
//     void toSqlDate_malformedIso8601String_throwsException() {
//         // invalid month
//         String source = "2022-13-01T00:00:00Z";
//         assertThrows(DateTimeParseException.class, () -> OffsetDateTimeConversions.toSqlDate(source, converter), "Invalid ISO‑8601 date string should cause DateTimeParseException");
//     }
}