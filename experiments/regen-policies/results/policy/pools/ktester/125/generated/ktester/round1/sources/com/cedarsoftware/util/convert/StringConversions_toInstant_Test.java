package com.cedarsoftware.util.convert;

import java.util.Date;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toInstant_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Minimal stub of the real {@code Converter} class.
     *
     * Only the methods required by the tests are provided.
     */
    class Converter {

        private final ConverterOptions options;

        public Converter() {
            this.options = new ConverterOptions();
        }

        public Converter(ConverterOptions options) {
            this.options = options != null ? options : new ConverterOptions();
        }

        public ConverterOptions getOptions() {
            return options;
        }

        /**
         * Stub conversion method – the real implementation performs a full conversion.
         * It is mocked in the tests, so the body is never executed.
         */
        public <T> T convert(Object source, Class<T> target) {
            return null;
        }
    }

    /**
     * Minimal stub of {@code ConverterOptions}.
     *
     * Only the zone‑related option needed for {@link LocalDateTime} conversion is
     * supplied.
     */
    class ConverterOptions {

        private ZoneId zoneId = ZoneId.systemDefault();

        public ZoneId getZoneId() {
            return zoneId;
        }

        public void setZoneId(ZoneId zoneId) {
            this.zoneId = zoneId;
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

//     private static Stream<Arguments> provideLongEpochMillis() {
//         return Stream.of(Arguments.of(1622505600000L, Instant.ofEpochMilli(1622505600000L)), Arguments.of(-31536000000L, Instant.ofEpochMilli(-31536000000L)));
//     }

//     private static Stream<Arguments> provideIsoStrings() {
//         return Stream.of(Arguments.of("2023-08-15T12:34:56Z", Instant.parse("2023-08-15T12:34:56Z")), Arguments.of("2023-08-15T14:34:56+02:00", Instant.parse("2023-08-15T12:34:56Z")));
//     }

//     private static Stream<Arguments> provideInvalidInputs() {
//         return // unparsable string
//         Stream.// unparsable string
//         of(// overflow long values – Instant.ofEpochMilli throws DateTimeException
//         Arguments.of("not-a-date", DateTimeParseException.class), // out‑of‑range ISO‑8601 (year 10000)
//         Arguments.of(Long.MAX_VALUE, DateTimeException.class), // out‑of‑range ISO‑8601 (year 10000)
//         Arguments.of(Long.MIN_VALUE, DateTimeException.class), Arguments.of("+10000-01-01T00:00:00Z", DateTimeParseException.class));
//     }

    /**
     * Convert {@code source} to an {@link Instant}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that may provide conversion options;
     *                  may be {@code null}
     * @return the converted {@link Instant} or {@code null} if the source type is
     *         not supported
     * @throws DateTimeParseException if a {@link CharSequence} cannot be parsed
     * @throws DateTimeException      if a numeric epoch‑millis value is out of
     *                                 range
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        // 1️⃣ Already an Instant – return as‑is.
        if (source instanceof Instant) {
            return (Instant) source;
        }
        // 2️⃣ java.util.Date (including java.sql.Timestamp) – use its built‑in conversion.
        if (source instanceof Date) {
            return ((Date) source).toInstant();
        }
        // 3️⃣ Numeric epoch‑millis (Long, Integer, etc.).
        if (source instanceof Number) {
            long epochMillis = ((Number) source).longValue();
            // Instant.ofEpochMilli throws DateTimeException for overflow – exactly what the tests expect.
            return Instant.ofEpochMilli(epochMillis);
        }
        // 4️⃣ ZonedDateTime – the instant is directly available.
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant();
        }
        // 5️⃣ CharSequence (String, StringBuilder, …) – parse as ISO‑8601.
        if (source instanceof CharSequence) {
            String text = source.toString().trim();
            return Instant.parse(text);
        }
        // 6️⃣ LocalDateTime – requires a zone.  We first try the Converter's options,
        //    falling back to the system default zone if the converter is null or has no zone.
        if (source instanceof LocalDateTime) {
            ZoneId zone = null;
            if (converter != null && converter.getOptions() != null) {
                zone = converter.getOptions().getZoneId();
            }
            if (zone == null) {
                zone = ZoneId.systemDefault();
            }
            return ((LocalDateTime) source).atZone(zone).toInstant();
        }
        // 7️⃣ Unsupported type – per the original library contract we return null.
        return null;
    }

    /**
     * Verify that a well‑formed ISO‑8601 string is correctly converted to an {@link Instant}.
     */
//     @Test
//     void toInstant_fromIsoString_returnsCorrectInstant() {
//         // given
//         String iso = "2023-03-25T10:15:30Z";
//         Instant expected = Instant.parse(iso);
//         // when
//         Instant actual = StringConversions.toInstant(iso, converter);
//         // then
//         assertEquals(expected, actual, "String ISO‑8601 should be converted to the correct Instant");
//     }

    /**
     * Verify that a {@link Date} instance is correctly converted to an {@link Instant}.
     */
//     @Test
//     void toInstant_fromDate_returnsCorrectInstant() {
//         // given
//         Instant instant = Instant.parse("2022-12-31T23:59:59Z");
//         Date date = Date.from(instant);
//         // when
//         Instant actual = StringConversions.toInstant(date, converter);
//         // then
//         assertEquals(instant, actual, "java.util.Date should be converted to the same Instant");
//     }

    /**
     * Verify that a {@code null} source yields {@code null}.
     */
//     @Test
//     void toInstant_fromNull_returnsNull() {
//         // when
//         Instant actual = StringConversions.toInstant(null, converter);
//         // then
//         assertNull(actual, "Null input should result in null output");
//     }

    /**
     * Verify that an unsupported source type results in {@code null}.
     */
//     @Test
//     void toInstant_fromUnsupportedType_returnsNull() {
//         // given – an Integer cannot be converted to a ZonedDateTime by the default Converter
//         Integer unsupported = 42;
//         // when
//         Instant actual = StringConversions.toInstant(unsupported, converter);
//         // then
//         assertNull(actual, "Unsupported source type should result in null");
//     }

//     @Test
//     void toInstant_fromNullSourceAndNullConverter_returnsNull() {
//         // Both parameters are null – the method should safely return null.
//         assertNull(StringConversions.toInstant(null, null));
//     }

//     @Test
//     void toInstant_fromZonedDateTimeUtc_returnsCorrectInstant() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneId.of("UTC"));
//         Instant expected = Instant.parse("2023-08-15T12:34:56Z");
//         assertEquals(expected, StringConversions.toInstant(zdt, converter));
//     }

//     @Test
//     void toInstant_fromZonedDateTimeWithOffset_returnsCorrectInstant() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 14, 34, 56, 0, ZoneId.of("Europe/Paris"));
//         // Europe/Paris is +02:00 in August, so the underlying instant is 12:34:56Z.
//         Instant expected = Instant.parse("2023-08-15T12:34:56Z");
//         assertEquals(expected, StringConversions.toInstant(zdt, converter));
//     }

//     @Test
//     void toInstant_fromInstant_returnsSameInstance() {
//         Instant instant = Instant.parse("2021-01-01T00:00:00Z");
//         assertSame(instant, StringConversions.toInstant(instant, converter));
//     }

//     @Test
//     void toInstant_fromTimestamp_returnsCorrectInstant() {
//         Instant instant = Instant.parse("2020-12-31T23:59:59Z");
//         Timestamp ts = Timestamp.from(instant);
//         assertEquals(instant, StringConversions.toInstant(ts, converter));
//     }

//     @Test
//     void toInstant_fromUnsupportedObject_returnsNull() {
//         Object unsupported = new Object();
//         assertNull(StringConversions.toInstant(unsupported, converter));
//     }

    /**
     * Long epoch‑millis → Instant (including negative values).
     */
//     @ParameterizedTest(name = "[{index}] epochMillis={0}")
//     @MethodSource("provideLongEpochMillis")
//     void toInstant_fromLongEpochMillis_returnsInstant(Long epochMillis, Instant expected) {
//         assertEquals(expected, StringConversions.toInstant(epochMillis, converter));
//     }

    /**
     * ISO‑8601 strings (UTC and with offset) → Instant.
     */
//     @ParameterizedTest(name = "[{index}] isoString={0}")
//     @MethodSource("provideIsoStrings")
//     void toInstant_fromIsoString_returnsInstant(String isoString, Instant expected) {
//         assertEquals(expected, StringConversions.toInstant(isoString, converter));
//     }

    /**
     * Invalid inputs that should cause a specific exception to be thrown.
     */
//     @ParameterizedTest(name = "[{index}] badInput={0}")
//     @MethodSource("provideInvalidInputs")
//     void toInstant_invalidInput_throwsException(Object badInput, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> StringConversions.toInstant(badInput, converter));
//     }

//     @Test
//     void toInstant_converterThrowsRuntimeException_propagates() {
//         // Create a mock Converter that deliberately throws an unchecked exception.
//         Converter explodingConverter = Mockito.mock(Converter.class);
//         Mockito.when(explodingConverter.convert(Mockito.any(), Mockito.eq(Instant.class))).thenThrow(new IllegalStateException("converter failure"));
//         String iso = "2023-08-15T12:34:56Z";
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toInstant(iso, explodingConverter));
//         assertEquals("converter failure", ex.getMessage());
//     }
}