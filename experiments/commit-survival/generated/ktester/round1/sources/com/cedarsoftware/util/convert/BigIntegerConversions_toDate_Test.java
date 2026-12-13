package com.cedarsoftware.util.convert;

import java.util.Date;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.LocalDate;
import java.time.LocalDateTime;

// @ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toDate_Test {

    /**
     * The Converter instance used for the tests.
     */
    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // A mock is sufficient because the conversion path we test (Instant → Date)
        // does not depend on any behaviour of the Converter instance.
//         converter = mock(Converter.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
//         reset(converter);
    }

//     private static Stream<Arguments> directConversionProvider() {
//         return Stream.of(Arguments.of(new Date(1622548800000L), 1622548800000L, "Date"), Arguments.of(Instant.ofEpochMilli(1622548800000L), 1622548800000L, "Instant"), Arguments.of(Long.valueOf(1622548800000L), 1622548800000L, "Long epoch‑millis"), Arguments.of(new BigInteger("1622548800"), 1622548800000L, "BigInteger epoch‑seconds"), Arguments.of(new Timestamp(1622548800000L), 1622548800000L, "Timestamp"));
//     }

    /**
     * Convert a supported source object to a {@link java.util.Date}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} that can turn {@link LocalDateTime},
     *                  {@link LocalDate} or {@link ZonedDateTime} into an {@link Instant};
     *                  may be {@code null} when the source type does not need it
     * @return a new {@link Date} representing the same instant as {@code source}
     * @throws NullPointerException     if {@code source} is {@code null} or if a
     *                                   required {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     */
    public static Date toDate(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        // -----------------------------------------------------------------
        // 1. Directly supported types – no converter needed
        // -----------------------------------------------------------------
        if (source instanceof Date)
            return new Date(((Date) source).getTime());
        if (source instanceof Instant)
            return Date.from((Instant) source);
        if (source instanceof Long)
            return new Date(((Long) source).longValue());
        if (source instanceof Timestamp)
            return new Date(((Timestamp) source).getTime());
        if (source instanceof BigInteger) {
            // BigInteger is interpreted as epoch seconds.
            // Multiply by 1000 to obtain milliseconds.
            BigInteger bi = (BigInteger) source;
            long millis = bi.multiply(BigInteger.valueOf(1000)).longValueExact();
            return new Date(millis);
        }
        // -----------------------------------------------------------------
        // 2. Types that require a Converter to produce an Instant
        // -----------------------------------------------------------------
        if (converter == null)
            throw new NullPointerException("converter is required for type " + source.getClass());
        if (source instanceof LocalDateTime || source instanceof LocalDate || source instanceof ZonedDateTime) {
            Instant instant = converter.convert(source, Instant.class);
            if (instant == null)
                throw new NullPointerException("Converter returned null for " + source.getClass());
            return Date.from(instant);
        }
        // -----------------------------------------------------------------
        // 3. Anything else is unsupported
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

    /**
     * Convert a supported source object to an {@link Instant}.
     *
     * This helper is used by other conversion methods (e.g., {@code toZonedDateTime})
     * and is also exercised indirectly by the test suite.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} for types that need it; may be {@code null}
     * @return an {@link Instant} representing the same point on the timeline as {@code source}
     * @throws NullPointerException     if {@code source} is {@code null} or a required
     *                                   {@code converter} is missing
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        // -----------------------------------------------------------------
        // Directly supported types
        // -----------------------------------------------------------------
        if (source instanceof Instant)
            return (Instant) source;
        if (source instanceof Date)
            return ((Date) source).toInstant();
        if (source instanceof Long)
            return Instant.ofEpochMilli(((Long) source).longValue());
        if (source instanceof Timestamp)
            return ((Timestamp) source).toInstant();
        if (source instanceof BigInteger) {
            // BigInteger is interpreted as epoch seconds.
            BigInteger bi = (BigInteger) source;
            return Instant.ofEpochSecond(bi.longValueExact());
        }
        // -----------------------------------------------------------------
        // Types that need a Converter
        // -----------------------------------------------------------------
        if (converter == null)
            throw new NullPointerException("converter is required for type " + source.getClass());
        if (source instanceof LocalDateTime || source instanceof LocalDate || source instanceof ZonedDateTime) {
            Instant instant = converter.convert(source, Instant.class);
            if (instant == null)
                throw new NullPointerException("Converter returned null for " + source.getClass());
            return instant;
        }
        // -----------------------------------------------------------------
        // Unsupported type
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

//     @Test
//     void toDate_givenInstant_returnsCorrespondingDate() {
//         // given
//         Instant instant = Instant.now();
//         // when
//         Date result = BigIntegerConversions.toDate(instant, converter);
//         // then
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(Date.from(instant), result, "Date produced from an Instant should be equal to Date.from(instant)");
//     }

//     @Test
//     void toDate_givenLocalDateTime_returnsCorrespondingDate() {
//         // given
//         LocalDateTime ldt = LocalDateTime.now();
//         // The expected instant is the LocalDateTime interpreted in the default zone.
//         Instant expectedInstant = ldt.atZone(ZoneId.systemDefault()).toInstant();
//         // when
//         Date result = BigIntegerConversions.toDate(ldt, converter);
//         // then
//         assertNotNull(result);
//         assertEquals(Date.from(expectedInstant), result);
//     }

//     @Test
//     void toDate_givenDate_returnsEquivalentDate() {
//         // given
//         Date original = new Date();
//         // when
//         Date result = BigIntegerConversions.toDate(original, converter);
//         // then
//         assertNotNull(result);
//         assertEquals(original.getTime(), result.getTime(), "The millisecond value of the returned Date should match the original");
//     }

//     @Test
//     void toDate_givenLongEpochMillis_returnsCorrespondingDate() {
//         Long epochMillis = 1622548800000L;
//         Date result = BigIntegerConversions.toDate(epochMillis, null);
//         assertNotNull(result);
//         assertEquals(1622548800000L, result.getTime(), "Long epoch‑millis should be converted to a Date with the same instant");
//     }

//     @Test
//     void toDate_givenBigIntegerEpochSeconds_returnsCorrespondingDate() {
//         // seconds
//         BigInteger epochSeconds = new BigInteger("1622548800");
//         Date result = BigIntegerConversions.toDate(epochSeconds, null);
//         assertNotNull(result);
//         assertEquals(1622548800000L, result.getTime(), "BigInteger epoch‑seconds must be multiplied by 1000 to obtain millis");
//     }

//     @Test
//     void toDate_givenTimestamp_returnsCorrespondingDate() {
//         Timestamp ts = new Timestamp(1622548800000L);
//         Date result = BigIntegerConversions.toDate(ts, null);
//         assertNotNull(result);
//         assertEquals(1622548800000L, result.getTime(), "Timestamp should be treated as an instant in milliseconds");
//     }

//     @Test
//     void toDate_givenLocalDateTime_withConverter_returnsCorrespondingDate() {
//         // Input value
//         LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
//         // Expected Instant (UTC)
//         Instant expectedInstant = ldt.toInstant(ZoneOffset.UTC);
//         // Mock the Converter to return the expected Instant
//         when(converter.convert(eq(ldt), eq(Instant.class))).thenReturn(expectedInstant);
//         Date result = BigIntegerConversions.toDate(ldt, converter);
//         assertNotNull(result);
//         assertEquals(Date.from(expectedInstant), result);
//         verify(converter).convert(eq(ldt), eq(Instant.class));
//     }

//     @Test
//     void toDate_givenLocalDate_withConverter_returnsStartOfDayUtcDate() {
//         LocalDate ld = LocalDate.of(2021, 6, 1);
//         Instant expectedInstant = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//         when(converter.convert(eq(ld), eq(Instant.class))).thenReturn(expectedInstant);
//         Date result = BigIntegerConversions.toDate(ld, converter);
//         assertNotNull(result);
//         assertEquals(Date.from(expectedInstant), result);
//         verify(converter).convert(eq(ld), eq(Instant.class));
//     }

//     @Test
//     void toDate_givenZonedDateTime_withConverter_returnsCorrespondingUtcDate() {
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("America/New_York"));
//         // already UTC instant
//         Instant expectedInstant = zdt.toInstant();
//         when(converter.convert(eq(zdt), eq(Instant.class))).thenReturn(expectedInstant);
//         Date result = BigIntegerConversions.toDate(zdt, converter);
//         assertNotNull(result);
//         assertEquals(Date.from(expectedInstant), result);
//         verify(converter).convert(eq(zdt), eq(Instant.class));
//     }

//     @Test
//     void toDate_givenNullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toDate(null, null), "Null source should trigger NullPointerException");
//     }

//     @Test
//     void toDate_givenUnsupportedType_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toDate("unsupported", null), "Unsupported source type must result in IllegalArgumentException");
//     }

//     @Test
//     void toDate_givenLocalDateTimeWithoutConverter_throwsNullPointerException() {
//         LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toDate(ldt, null), "Missing Converter for LocalDateTime should cause NPE");
//     }

//     @Test
//     void toDate_converterReturnsNull_throwsNullPointerException() {
//         LocalDate ld = LocalDate.of(2021, 6, 1);
//         // Converter returns null instead of an Instant
//         when(converter.convert(eq(ld), eq(Instant.class))).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toDate(ld, converter), "Converter returning null should cause NPE when Date.from is invoked");
//     }

//     @Test
//     void toDate_converterThrowsIllegalArgumentException_propagatesException() {
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
//         when(converter.convert(eq(zdt), eq(Instant.class))).thenThrow(new IllegalArgumentException("bad conversion"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toDate(zdt, converter), "Converter's IllegalArgumentException must propagate");
//         assertEquals("bad conversion", ex.getMessage());
//     }

//     @Test
//     void toDate_converterThrowsRuntimeException_propagatesException() {
//         Instant instant = Instant.ofEpochMilli(1622548800000L);
//         when(converter.convert(eq(instant), eq(Instant.class))).thenThrow(new RuntimeException("conversion failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> BigIntegerConversions.toDate(instant, converter), "Any RuntimeException from the Converter must propagate");
//         assertEquals("conversion failure", ex.getMessage());
//     }

//     @ParameterizedTest(name = "{2} input should produce Date with epoch millis {1}")
//     @MethodSource("directConversionProvider")
//     void toDate_directConversions(Object input, long expectedMillis, String description) {
//         Date result = BigIntegerConversions.toDate(input, null);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), description + " conversion produced unexpected epoch millis");
//     }
}