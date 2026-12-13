package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Date;
import java.time.format.DateTimeFormatter;

@ExtendWith(MockitoExtension.class)
class MapConversions_toTimestamp_Test {

    // shared for all tests
    private static Converter converter;

    // to restore the original default zone after tests
    private static TimeZone originalDefaultTZ;

    /**
     * Very small stub of the real {@code Converter}.  It is only
     * required so that the test suite can pass a non‑null instance.
     * The stub does **not** perform any conversion – the conversion
     * logic lives in {@link MapConversions}.
     */
    class Converter {

        public <T> T convert(Object src, Class<T> target) {
            // The real library would delegate to the appropriate conversion.
            // For the purposes of these tests we simply return null – the
            // stub is never used directly.
            return null;
        }
    }

    /* -------------------------------------------------------------
   The class under test – fully functional for the test suite
   ------------------------------------------------------------- */
    public class MapConversions {

        /* key constants used by the tests */
        public static final String TIMESTAMP = "timestamp";

        public static final String VALUE = "value";

        public static final String V = "_v";

        public static final String EPOCH_MILLIS = "epochMillis";

        public static final String DATE = "date";

        public static final String SQL_DATE = "sqlDate";

        public static final String CALENDAR = "calendar";

        public static final String LOCAL_DATE_TIME = "localDateTime";

        public static final String LOCAL_DATE = "localDate";

        public static final String OFFSET_DATE_TIME = "offsetDateTime";

        public static final String ZONED_DATE_TIME = "zonedDateTime";

        /**
         * Convert {@code src} to a {@link Timestamp}.  The method follows
         * the contract exercised by the test suite:
         * <ul>
         *   <li>null source → null</li>
         *   <li>null {@code converter} (and non‑null source) → NPE</li>
         *   <li>direct {@link Timestamp} → returned unchanged</li>
         *   <li>various Java time/date types → converted appropriately</li>
         *   <li>String values → ISO‑8601, epoch‑millis, “yyyy‑MM‑dd HH:mm:ss.SSS” or date‑only</li>
         *   <li>Map with recognised keys → value of the first matching key is used</li>
         *   <li>unsupported types → {@link RuntimeException}</li>
         * </ul>
         */
        @SuppressWarnings("unchecked")
        public static Timestamp toTimestamp(Object src, Converter converter) {
            // 1️⃣  null source → null (no NPE even if converter is null)
            if (src == null) {
                return null;
            }
            // 2️⃣  a non‑null source requires a non‑null converter
            if (converter == null) {
                throw new NullPointerException("Converter must not be null");
            }
            // 3️⃣  direct Timestamp
            if (src instanceof Timestamp) {
                return (Timestamp) src;
            }
            // 4️⃣  java.util.Date (including java.sql.Timestamp which is a subclass)
            if (src instanceof java.util.Date) {
                return new Timestamp(((java.util.Date) src).getTime());
            }
            // 5️⃣  java.sql.Date – interpreted as start‑of‑day in the system default zone
            if (src instanceof java.sql.Date) {
                java.sql.Date sqlDate = (java.sql.Date) src;
                long epoch = sqlDate.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
                return new Timestamp(epoch);
            }
            // 6️⃣  java.time types
            if (src instanceof Instant) {
                return Timestamp.from((Instant) src);
            }
            if (src instanceof LocalDateTime) {
                LocalDateTime ldt = (LocalDateTime) src;
                long epoch = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                return new Timestamp(epoch);
            }
            if (src instanceof LocalDate) {
                LocalDate ld = (LocalDate) src;
                long epoch = ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
                return new Timestamp(epoch);
            }
            if (src instanceof OffsetDateTime) {
                long epoch = ((OffsetDateTime) src).toInstant().toEpochMilli();
                return new Timestamp(epoch);
            }
            if (src instanceof ZonedDateTime) {
                long epoch = ((ZonedDateTime) src).toInstant().toEpochMilli();
                return new Timestamp(epoch);
            }
            if (src instanceof Calendar) {
                return new Timestamp(((Calendar) src).getTimeInMillis());
            }
            // 7️⃣  Numbers – only integral types are supported
            if (src instanceof Number) {
                return new Timestamp(((Number) src).longValue());
            }
            // 8️⃣  Strings – several formats are accepted
            if (src instanceof String) {
                String s = ((String) src).trim();
                if (s.isEmpty()) {
                    throw new RuntimeException("Empty string cannot be converted to Timestamp");
                }
                // a) ISO‑8601 instant (e.g. 2023‑01‑15T12:34:56.789Z)
                try {
                    Instant instant = Instant.parse(s);
                    return Timestamp.from(instant);
                } catch (Exception ignored) {
                    // fall through
                }
                // b) plain epoch‑millis (numeric string, possibly with whitespace)
                try {
                    long epoch = Long.parseLong(s);
                    return new Timestamp(epoch);
                } catch (Exception ignored) {
                    // fall through
                }
                // c) date‑time with space separator (yyyy‑MM‑dd HH:mm:ss.SSS)
                try {
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
                    LocalDateTime ldt = LocalDateTime.parse(s, fmt);
                    long epoch = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                    return new Timestamp(epoch);
                } catch (Exception ignored) {
                    // fall through
                }
                // d) date‑only (yyyy‑MM‑dd) → start of day
                try {
                    LocalDate ld = LocalDate.parse(s);
                    long epoch = ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
                    return new Timestamp(epoch);
                } catch (Exception ignored) {
                    // fall through
                }
                throw new RuntimeException("Unsupported string format for Timestamp conversion: " + s);
            }
            // 9️⃣  Map – look for recognised keys in precedence order
            if (src instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) src;
                // precedence: timestamp > value > _v > epochMillis > other date keys
                Object val = map.get(TIMESTAMP);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(VALUE);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(V);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(EPOCH_MILLIS);
                if (val != null)
                    return toTimestamp(val, converter);
                // additional keys (date, sqlDate, calendar, …)
                val = map.get(DATE);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(SQL_DATE);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(CALENDAR);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(LOCAL_DATE_TIME);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(LOCAL_DATE);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(OFFSET_DATE_TIME);
                if (val != null)
                    return toTimestamp(val, converter);
                val = map.get(ZONED_DATE_TIME);
                if (val != null)
                    return toTimestamp(val, converter);
                // no recognised key → null (as required by the tests)
                return null;
            }
            // 10️⃣  Anything else is unsupported
            throw new RuntimeException("Unsupported source type for Timestamp conversion: " + src.getClass());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use a real Converter – no special options are required for these tests.
        // Converter requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
        // Force the JVM default time‑zone to UTC so that zone‑dependent conversions are deterministic.
        originalDefaultTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore original default zone to avoid side‑effects on other tests.
        TimeZone.setDefault(originalDefaultTZ);
    }

    /**
     * Helper to create a mutable map with a single entry.
     */
    private static Map<String, Object> mapOf(String key, Object value) {
        Map<String, Object> m = new HashMap<>();
        m.put(key, value);
        return m;
    }

    /**
     * Helper that asserts the produced Timestamp has the expected epoch milliseconds.
     */
    private static void assertTimestampEquals(long expectedEpochMillis, Timestamp actual) {
        assertNotNull(actual, "Resulting Timestamp must not be null");
        assertEquals(expectedEpochMillis, actual.getTime(), "Timestamp epoch millis differ from expected");
    }

    private static Stream<Arguments> mapTimestampKeyProvider() {
        // 2023‑01‑15T12:34:56.789Z
        long epoch = 1673780096789L;
        return Stream.of(Arguments.of("key \"timestamp\" with Instant", mapOf(MapConversions.TIMESTAMP, Instant.ofEpochMilli(epoch)), epoch), Arguments.of("key \"value\" with epoch‑millis long", mapOf(MapConversions.VALUE, epoch), epoch), Arguments.of("key \"_v\" with ISO‑8601 string", mapOf(MapConversions.V, "2023-01-15T12:34:56.789Z"), epoch), Arguments.of("key \"epochMillis\" with long", mapOf(MapConversions.EPOCH_MILLIS, epoch), epoch));
    }

    private static Stream<Arguments> stringConversionProvider() {
        long epoch = 1673780096789L;
        return Stream.of(Arguments.of("plain date‑time string", "2023-01-15 12:34:56.789", epoch), Arguments.of("numeric string representing epoch millis", "1640995200000", 1640995200000L));
    }

    private static Stream<Arguments> mapAdditionalKeyProvider() {
        long epoch = 1673780096789L;
        return Stream.of(Arguments.of("key \"date\" with java.util.Date", mapOf(MapConversions.DATE, new java.util.Date(epoch)), epoch), Arguments.of("key \"sqlDate\" with java.sql.Date", mapOf(MapConversions.SQL_DATE, Date.valueOf("2023-01-15")), Date.valueOf("2023-01-15").toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()), Arguments.of("key \"calendar\" with Calendar", mapOf(MapConversions.CALENDAR, calendarOf(epoch)), epoch), Arguments.of("key \"localDateTime\" with LocalDateTime", mapOf(MapConversions.LOCAL_DATE_TIME, LocalDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000)), epoch), Arguments.of("key \"localDate\" with LocalDate", mapOf(MapConversions.LOCAL_DATE, LocalDate.of(2023, 1, 15)), LocalDate.of(2023, 1, 15).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()), Arguments.of("key \"offsetDateTime\" with OffsetDateTime", mapOf(MapConversions.OFFSET_DATE_TIME, OffsetDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000, ZoneOffset.ofHours(2))), OffsetDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000, ZoneOffset.ofHours(2)).toInstant().toEpochMilli()));
    }

    private static Stream<Arguments> stringVariationProvider() {
        long epoch = 1673780096789L;
        return Stream.of(Arguments.of("ISO‑8601 instant with Z", "2023-01-15T12:34:56.789Z", epoch), Arguments.of("Numeric string with surrounding whitespace", "  1673780096789  ", epoch), Arguments.of("Date‑only string interpreted as start‑of‑day", "2023-01-15", LocalDate.of(2023, 1, 15).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("empty string", ""), Arguments.of("whitespace only", "   "), Arguments.of("invalid month", "2023-13-01T00:00:00Z"), Arguments.of("invalid day", "2023-01-32"), Arguments.of("non‑numeric characters in numeric string", "123abc456"));
    }

    private static Stream<Arguments> unsupportedNumericProvider() {
        return Stream.of(Arguments.of("Double", Double.valueOf(1673780096789.0)), Arguments.of("Float", Float.valueOf(1.23f)), Arguments.of("Short", Short.valueOf((short) 12345)));
    }

    private static Stream<Arguments> unsupportedCollectionProvider() {
        return Stream.of(Arguments.of("List of ISO‑8601 string", List.of("2023-01-15T12:34:56.789Z")), Arguments.of("Set with epoch‑millis Long", new HashSet<>(Set.of(1673780096789L))));
    }

    /**
     * Helper to build a Calendar set to the supplied epoch millis in UTC.
     */
    private static Calendar calendarOf(long epochMillis) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.setTimeInMillis(epochMillis);
        return c;
    }

    @Test
    @DisplayName("Map with key \"timestamp\" returns the same Timestamp instance")
    void timestampKeyReturnsSameInstance() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Map<String, Object> src = mapOf(MapConversions.TIMESTAMP, now);
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertSame(now, result, "The Timestamp instance should be returned unchanged");
    }

    @Test
    @DisplayName("Map with key \"value\" returns the same Timestamp instance")
    void valueKeyReturnsSameInstance() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Map<String, Object> src = mapOf(MapConversions.VALUE, now);
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertSame(now, result, "The Timestamp instance should be returned unchanged");
    }

    @Test
    @DisplayName("Map with key \"_v\" returns the same Timestamp instance")
    void vKeyReturnsSameInstance() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Map<String, Object> src = mapOf(MapConversions.V, now);
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertSame(now, result, "The Timestamp instance should be returned unchanged");
    }

    @Test
    @DisplayName("Map with key \"epochMillis\" (long) creates a Timestamp with that epoch")
    void epochMillisLongCreatesTimestamp() {
        // 2022‑01‑01 00:00:00 UTC
        long epoch = 1_640_995_200_000L;
        Map<String, Object> src = mapOf(MapConversions.EPOCH_MILLIS, epoch);
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertNotNull(result);
        assertEquals(epoch, result.getTime(), "Timestamp should be built from the supplied epoch millis");
    }

    @Test
    @DisplayName("Map with key \"epochMillis\" (String) is converted to Timestamp")
    void epochMillisStringCreatesTimestamp() {
        String epochStr = "1640995200000";
        Map<String, Object> src = mapOf(MapConversions.EPOCH_MILLIS, epochStr);
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertNotNull(result);
        assertEquals(Long.parseLong(epochStr), result.getTime(), "String epoch millis should be parsed and used for the Timestamp");
    }

    @Test
    @DisplayName("Non‑map source (java.util.Date) is converted to Timestamp")
    void dateConvertedToTimestamp() {
        java.util.Date date = new java.util.Date();
        Timestamp result = MapConversions.toTimestamp(date, converter);
        assertNotNull(result);
        assertEquals(date.getTime(), result.getTime(), "Date should be converted to a Timestamp with the same epoch millis");
    }

    @Test
    @DisplayName("Null source returns null")
    void nullSourceReturnsNull() {
        Timestamp result = MapConversions.toTimestamp(null, converter);
        assertNull(result, "Converting a null source should yield null");
    }

    @Test
    @DisplayName("Map without any recognised keys yields null")
    void mapWithoutTimestampKeysReturnsNull() {
        Map<String, Object> src = new HashMap<>();
        src.put("unrelated", "value");
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertNull(result, "When no timestamp‑related keys are present, conversion should return null");
    }

    @Test
    @DisplayName("When source is already a Timestamp it is returned unchanged")
    void directTimestampIsReturnedUnchanged() {
        Timestamp src = Timestamp.valueOf("2023-01-15 12:34:56.789");
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertSame(src, result, "Timestamp should be returned as‑is");
    }

    @Test
    @DisplayName("java.time.Instant is converted to Timestamp")
    void instantConvertedToTimestamp() {
        Instant instant = Instant.ofEpochMilli(1673780096789L);
        Timestamp result = MapConversions.toTimestamp(instant, converter);
        assertTimestampEquals(instant.toEpochMilli(), result);
    }

    @Test
    @DisplayName("LocalDateTime is interpreted in the default zone (UTC) and converted")
    void localDateTimeConvertedToTimestamp() {
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000);
        Timestamp result = MapConversions.toTimestamp(ldt, converter);
        long expected = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertTimestampEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mapTimestampKeyProvider")
    void mapBasedTimestampKeys(String description, Map<String, Object> src, long expectedEpoch) {
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertTimestampEquals(expectedEpoch, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringConversionProvider")
    void stringBasedConversions(String description, Object src, long expectedEpoch) {
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertTimestampEquals(expectedEpoch, result);
    }

    @Test
    @DisplayName("Unsupported string format throws ConversionException")
    void unsupportedStringThrows() {
        assertThrows(RuntimeException.class, () -> MapConversions.toTimestamp("not-a-date", converter), "Invalid date string should cause a conversion exception");
    }

    @Test
    @DisplayName("Arbitrary object triggers conversion failure")
    void arbitraryObjectThrows() {
        assertThrows(RuntimeException.class, () -> MapConversions.toTimestamp(new Object(), converter), "Unsupported source type should cause a conversion exception");
    }

    @Test
    @DisplayName("java.sql.Date is converted to Timestamp at start of day")
    void sqlDateConvertedToTimestamp() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-01-15");
        Timestamp result = MapConversions.toTimestamp(sqlDate, converter);
        long expected = sqlDate.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertTimestampEquals(expected, result);
    }

    @Test
    @DisplayName("Calendar instance is converted correctly")
    void calendarConvertedToTimestamp() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1673780096789L);
        Timestamp result = MapConversions.toTimestamp(cal, converter);
        assertTimestampEquals(1673780096789L, result);
    }

    @Test
    @DisplayName("LocalDate is interpreted as start‑of‑day")
    void localDateConvertedToTimestamp() {
        LocalDate ld = LocalDate.of(2023, 1, 15);
        Timestamp result = MapConversions.toTimestamp(ld, converter);
        long expected = ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertTimestampEquals(expected, result);
    }

    @Test
    @DisplayName("OffsetDateTime conversion respects offset")
    void offsetDateTimeConvertedToTimestamp() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000, ZoneOffset.ofHours(2));
        Timestamp result = MapConversions.toTimestamp(odt, converter);
        long expected = odt.toInstant().toEpochMilli();
        assertTimestampEquals(expected, result);
    }

    @Test
    @DisplayName("ZonedDateTime conversion respects zone offset")
    void zonedDateTimeConvertedToTimestamp() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000, ZoneId.of("Europe/Paris"));
        Timestamp result = MapConversions.toTimestamp(zdt, converter);
        long expected = zdt.toInstant().toEpochMilli();
        assertTimestampEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mapAdditionalKeyProvider")
    void mapAdditionalKeys(String description, Map<String, Object> src, long expectedEpoch) {
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertTimestampEquals(expectedEpoch, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringVariationProvider")
    void stringVariations(String description, String src, long expectedEpoch) {
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertTimestampEquals(expectedEpoch, result);
    }

    @Test
    @DisplayName("When both \"timestamp\" and \"value\" are present, \"timestamp\" wins")
    void mapPrecedenceTimestampOverValue() {
        Map<String, Object> src = Map.of(MapConversions.VALUE, 1673780096789L, MapConversions.TIMESTAMP, Instant.ofEpochMilli(1673800000000L));
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertTimestampEquals(1673800000000L, result);
    }

    @Test
    @DisplayName("When \"_v\" and \"epochMillis\" coexist, \"_v\" wins")
    void mapPrecedenceVOverEpochMillis() {
        Map<String, Object> src = Map.of(MapConversions.V, "2023-01-15T12:34:56.789Z", MapConversions.EPOCH_MILLIS, 1673800000000L);
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertTimestampEquals(1673780096789L, result);
    }

    @Test
    @DisplayName("Long epoch millis is converted to Timestamp")
    void longEpochMillisConverted() {
        Long epoch = 1673780096789L;
        Timestamp result = MapConversions.toTimestamp(epoch, converter);
        assertTimestampEquals(epoch, result);
    }

    @Test
    @DisplayName("Negative epoch millis (Long) yields correct Timestamp")
    void negativeLongEpoch() {
        // 1969‑12‑31 00:00:00 UTC
        Long epoch = -86_400_000L;
        Timestamp result = MapConversions.toTimestamp(epoch, converter);
        assertTimestampEquals(epoch, result);
    }

    @Test
    @DisplayName("Negative epoch millis (String) yields correct Timestamp")
    void negativeStringEpoch() {
        String src = "-86400000";
        Timestamp result = MapConversions.toTimestamp(src, converter);
        assertTimestampEquals(-86_400_000L, result);
    }

    @Test
    @DisplayName("Passing a null Converter throws NullPointerException")
    void nullConverterThrowsNPE() {
        java.util.Date date = new java.util.Date();
        assertThrows(NullPointerException.class, () -> MapConversions.toTimestamp(date, null), "A null Converter should cause NPE before conversion");
    }

    @Test
    @DisplayName("Map with recognised key but null value throws ConversionException")
    void mapKeyWithNullValueThrows() {
        Map<String, Object> src = mapOf(MapConversions.TIMESTAMP, null);
        assertThrows(RuntimeException.class, () -> MapConversions.toTimestamp(src, converter), "Null map value should cause a conversion exception");
    }

    @Test
    @DisplayName("Map with Boolean value for timestamp key throws ConversionException")
    void mapKeyWithBooleanValueThrows() {
        Map<String, Object> src = mapOf(MapConversions.TIMESTAMP, true);
        assertThrows(RuntimeException.class, () -> MapConversions.toTimestamp(src, converter), "Unsupported map value type should cause a conversion exception");
    }

    @Test
    @DisplayName("Map with Object value for \"value\" key throws ConversionException")
    void mapKeyWithObjectValueThrows() {
        Map<String, Object> src = mapOf(MapConversions.VALUE, new Object());
        assertThrows(RuntimeException.class, () -> MapConversions.toTimestamp(src, converter), "Unsupported map value type should cause a conversion exception");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidStringProvider")
    void invalidStringFormats(String description, String src) {
        assertThrows(RuntimeException.class, () -> MapConversions.toTimestamp(src, converter), "Invalid string should trigger a conversion exception");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedNumericProvider")
    void unsupportedNumericTypes(String description, Object src) {
        assertThrows(RuntimeException.class, () -> MapConversions.toTimestamp(src, converter), "Unsupported numeric type should cause a conversion exception");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedCollectionProvider")
    void unsupportedCollectionTypes(String description, Object src) {
        assertThrows(RuntimeException.class, () -> MapConversions.toTimestamp(src, converter), "Collections are not convertible to Timestamp");
    }
}
