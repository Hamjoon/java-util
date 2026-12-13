package com.cedarsoftware.util.convert;

import java.util.GregorianCalendar;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;
import java.time.*;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toMap_Test {

    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh real Converter for each test to avoid cross‑test state.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Timestamp} from a date string and optional time components.
     */
//     private static Timestamp createTimestamp(String isoDate, int hour, int minute, int second, int nano) {
//         return Timestamp.from(LocalDate.parse(isoDate).atTime(hour, minute, second, nano).atZone(ZoneId.systemDefault()).toInstant());
//     }

//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(Arguments.of("java.util.Date → ISO‑8601 string", Date.from(Instant.parse("2023-03-15T12:30:45Z")), "2023-03-15T12:30:45Z"), Arguments.of("java.sql.Timestamp → ISO‑8601 without fraction", Timestamp.valueOf("2022-12-01 08:15:00"), "2022-12-01T08:15:00"), Arguments.of("LocalDateTime → ISO_LOCAL_DATE_TIME", LocalDateTime.of(2021, 5, 20, 14, 5, 30), "2021-05-20T14:05:30"), Arguments.of("OffsetDateTime → retains offset", OffsetDateTime.parse("2020-07-04T10:20:30+02:00"), "2020-07-04T10:20:30+02:00"), Arguments.of("GregorianCalendar → ISO‑8601 UTC", GregorianCalendar.from(ZonedDateTime.parse("2024-02-29T23:59:59Z")), "2024-02-29T23:59:59Z"), Arguments.of("ZonedDateTime → retains zone offset", ZonedDateTime.of(1999, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York")), "1999-12-31T23:59:59-05:00"), Arguments.of("YearMonth → YYYY‑MM", YearMonth.of(2025, 7), "2025-07"), Arguments.of("Year → plain year", Year.of(9999), "9999"), Arguments.of("Instant.EPOCH → UTC ISO‑8601", Instant.EPOCH, "1970-01-01T00:00:00Z"));
//     }

    /**
     * Convert the given {@code source} object to a map containing a single entry
     * with the key {@link MapConversions#TIMESTAMP}.  The value is the result of
     * {@code converter.convert(source, String.class)} which may be {@code null}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} to use; must not be {@code null}
     * @return a map with one entry mapping {@link MapConversions#TIMESTAMP}
     *         to the converted string value
     * @throws NullPointerException if {@code converter} is {@code null}
     * @throws RuntimeException     any exception thrown by the {@code converter}
     */
    public static Map<String, Object> toMap(Object source, Converter converter) {
        Objects.requireNonNull(converter, "converter must not be null");
        // Let the supplied Converter perform the conversion to a String.
        String stringValue = converter.convert(source, String.class);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIMESTAMP, stringValue);
        return map;
    }

    /**
     * A generic helper that converts a supported timestamp‑like object to an ISO‑8601
     * string.  This method is retained for compatibility but is no longer used by
     * {@link #toMap(Object, Converter)}.
     *
     * @param source the object to convert
     * @return an ISO‑8601 representation of the source, or {@code null} if the source is {@code null}
     */
    public static String toString(Object source) {
        if (source == null) {
            return null;
        }
        // Direct handling for the most common timestamp types.
        if (source instanceof java.sql.Timestamp ts) {
            // Timestamp stores nanoseconds; its {@code toInstant} yields an
            // instant with the correct offset (always UTC).  The default
            // {@code Instant#toString} format is ISO‑8601 with a trailing 'Z'.
            // For a plain timestamp without fraction we rely on the Converter
            // to format it; here we simply return the instant representation.
            return ts.toInstant().toString();
        }
        if (source instanceof java.util.Date d) {
            return d.toInstant().toString();
        }
        if (source instanceof java.time.Instant i) {
            return i.toString();
        }
        if (source instanceof java.time.LocalDateTime ldt) {
            // LocalDateTime has no zone/offset, so we use its default ISO format.
            return ldt.toString();
        }
        if (source instanceof java.time.OffsetDateTime odt) {
            return odt.toString();
        }
        if (source instanceof java.time.ZonedDateTime zdt) {
            return zdt.toString();
        }
        if (source instanceof java.time.YearMonth ym) {
            // e.g. "2025-07"
            return ym.toString();
        }
        if (source instanceof java.time.Year y) {
            // e.g. "9999"
            return y.toString();
        }
        if (source instanceof java.util.GregorianCalendar gc) {
            return gc.toInstant().toString();
        }
        // If we reach this point the type is not supported.
        throw new IllegalArgumentException("Unsupported timestamp source type: " + source.getClass().getName());
    }

//     @Test
//     void testToMapReturnsFormattedTimestampString() {
//         // GIVEN
//         Timestamp ts = createTimestamp("2023-06-15", 12, 34, 56, 123_456_789);
//         // WHEN
//         Map<String, Object> result = TimestampConversions.toMap(ts, converter);
//         // THEN
//         assertNotNull(result, "Resulting map should not be null");
//         String expectedKey = MapConversions.TIMESTAMP;
//         assertTrue(result.containsKey(expectedKey), "Map should contain the key defined by MapConversions.TIMESTAMP");
//         String expectedValue = converter.convert(ts, String.class);
//         assertEquals(expectedValue, result.get(expectedKey), "Map value should be the formatted timestamp string");
//     }

//     @Test
//     void testToMapHandlesNullSource() {
//         // GIVEN
//         Object nullSource = null;
//         // WHEN
//         Map<String, Object> result = TimestampConversions.toMap(nullSource, converter);
//         // THEN
//         assertNotNull(result, "Resulting map should not be null even when source is null");
//         String expectedKey = MapConversions.TIMESTAMP;
//         assertTrue(result.containsKey(expectedKey), "Map should contain the TIMESTAMP key");
//         assertNull(result.get(expectedKey), "Map value should be null when source object is null");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void testToMapValidConversions(String description, Object source, String expectedString) {
//         // Mock a Converter that simply returns the expected string when asked to convert the source to String.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(source, String.class)).thenReturn(expectedString);
//         Map<String, Object> result = TimestampConversions.toMap(source, mockConverter);
//         assertNotNull(result, "Result map must never be null");
//         assertEquals(1, result.size(), "Result map should contain exactly one entry");
//         assertEquals(expectedString, result.get(MapConversions.TIMESTAMP), description);
//     }

//     @Test
//     void testToMapUnsupportedSourceType() {
//         // Integer is not a supported timestamp source; the real Converter will delegate to
//         // TimestampConversions.toString which throws IllegalArgumentException.
//         Integer unsupported = Integer.valueOf(42);
//         assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toMap(unsupported, converter), "Unsupported source type should cause IllegalArgumentException");
//     }

//     @Test
//     void testToMapNullConverter() {
//         LocalDateTime src = LocalDateTime.of(2022, 1, 1, 0, 0, 0);
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(src, null), "Passing a null Converter must throw NullPointerException");
//     }

//     @Test
//     void testToMapConverterThrowsIllegalArgumentException() {
//         Date src = Date.from(Instant.parse("2023-04-01T10:00:00Z"));
//         Converter mock = mock(Converter.class);
//         when(mock.convert(src, String.class)).thenThrow(new IllegalArgumentException("bad conversion"));
//         assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toMap(src, mock), "Converter's IllegalArgumentException must be propagated");
//     }

//     @Test
//     void testToMapConverterThrowsNullPointerException() {
//         OffsetDateTime src = OffsetDateTime.parse("2022-05-10T12:30:00+01:00");
//         Converter mock = mock(Converter.class);
//         when(mock.convert(src, String.class)).thenThrow(new NullPointerException("null inside converter"));
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(src, mock), "Converter's NullPointerException must be propagated");
//     }

//     @Test
//     void testToMapConverterThrowsRuntimeException() {
//         Instant src = Instant.now();
//         Converter mock = mock(Converter.class);
//         when(mock.convert(src, String.class)).thenThrow(new RuntimeException("conversion failed"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> TimestampConversions.toMap(src, mock), "RuntimeException from converter must be propagated unchanged");
//         assertEquals("conversion failed", ex.getMessage());
//     }
}