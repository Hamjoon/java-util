package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalTime_Test {

    /**
     * Mocked {@link Converter} that will be injected into the static method under test.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A sample {@link ZonedDateTime} used as the stubbed return value from the mock.
     */
    private static ZonedDateTime sampleZonedDateTime;

    /**
     * The expected {@link LocalTime} derived from {@link #sampleZonedDateTime}.
     */
    private static LocalTime expectedLocalTime;

    /**
     * Original JVM default zone – restored in {@link #resetDefaultZone()}.
     */
    private static ZoneId originalDefaultZone;

    /**
     * Fixed {@link ZonedDateTime} used when the mock converter is asked to produce a result.
     */
    private static final ZonedDateTime MOCK_ZDT = ZonedDateTime.of(2023, 8, 15, 14, 30, 45, 0, ZoneId.of("Europe/Paris"));

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Object source;

        // either LocalTime or Class<? extends Throwable>
        final Object expected;

        final String description;

        ArgumentsHolder(Object source, Object expected, String description) {
            this.source = source;
            this.expected = expected;
            this.description = description;
        }

        // Convenience constructors for the two test families
        ArgumentsHolder(Object source, LocalTime expected, String description) {
            this(source, (Object) expected, description);
        }

        ArgumentsHolder(Object source, Class<? extends Throwable> expectedException, String description) {
            this(source, (Object) expectedException, description);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create a deterministic ZonedDateTime (UTC) that will be used across all tests.
        sampleZonedDateTime = ZonedDateTime.of(// year
        2023, // month
        1, // day
        15, // hour
        14, // minute
        30, // second
        45, // nano
        0, ZoneId.of("UTC"));
        expectedLocalTime = sampleZonedDateTime.toLocalTime();
        // Remember the original default zone and enforce a known zone for deterministic results.
        originalDefaultZone = ZoneId.systemDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Paris"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default, any conversion request for a ZonedDateTime will return the fixed mock value.
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(MOCK_ZDT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions so that each test starts with a clean mock state.
        reset(mockConverter);
    }

    @AfterAll
    static void resetDefaultZone() {
        // Restore the original default zone after all tests have run.
        TimeZone.setDefault(TimeZone.getTimeZone(originalDefaultZone));
    }

    /* -------------------------------------------------------------
     *  Parameterized successful conversion tests (converter == null)
     * ------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> successfulConversionProvider() {
//         return successfulConversionHolderProvider().map(ah -> Arguments.of(ah.source, ah.expected, ah.description));
//     }

    /* -------------------------------------------------------------
     *  Parameterized error scenario tests (converter == null)
     * ------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> errorScenarioProvider() {
//         return errorScenarioHolderProvider().map(ah -> Arguments.of(ah.source, ah.expected, ah.description));
//     }

    /**
     * Supplies arguments for the parameterized tests (JUnit 5 requires a static method returning a Stream).
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> successfulConversionProvider() {
//         return successfulConversionProvider().map(ah -> org.junit.jupiter.params.provider.Arguments.of(ah.source, ah.expected, ah.description));
//     }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> errorScenarioProvider() {
//         return errorScenarioProvider().map(ah -> org.junit.jupiter.params.provider.Arguments.of(ah.source, ah.expected, ah.description));
//     }

    /**
     * Creates a {@link Calendar} with the given fields; if {@code zoneId} is null the default JVM zone is used.
     */
    private static Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, String zoneId) {
        TimeZone tz = (zoneId == null) ? TimeZone.getDefault() : TimeZone.getTimeZone(zoneId);
        Calendar cal = Calendar.getInstance(tz);
        cal.setLenient(false);
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    /**
     * Utility to build a {@link CompactLinkedMap} with var‑args key/value pairs.
     */
    private static CompactLinkedMap<String, Object> mapOf(Object... keyValues) {
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }

    /* -------------------------------------------------------------
     *  Parameterized successful conversion tests (converter == null)
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> successfulConversionHolderProvider() {
        return Stream.of(// ZonedDateTime itself
        new ArgumentsHolder(ZonedDateTime.parse("2023-08-15T14:30:45+02:00[Europe/Paris]"), LocalTime.of(14, 30, 45), "ZonedDateTime source"), // OffsetDateTime (system default zone = Europe/Paris)
        new ArgumentsHolder(OffsetDateTime.parse("2023-08-15T14:30:45+02:00"), LocalTime.of(14, 30, 45), "OffsetDateTime source"), // LocalDateTime (interpreted in default zone)
        new ArgumentsHolder(LocalDateTime.of(2023, 8, 15, 14, 30, 45), LocalTime.of(14, 30, 45), "LocalDateTime source"), // java.util.Date (epoch millis)
        new ArgumentsHolder(Date.from(Instant.parse("2023-08-15T12:30:45Z")), LocalTime.of(14, 30, 45), "java.util.Date source"), // java.sql.Timestamp (nanoseconds ignored)
        new ArgumentsHolder(Timestamp.valueOf("2023-08-15 14:30:45.123"), LocalTime.of(14, 30, 45), "java.sql.Timestamp source"), // Calendar with explicit Europe/Paris zone
        new ArgumentsHolder(createCalendar(2023, Calendar.AUGUST, 15, 14, 30, 45, "Europe/Paris"), LocalTime.of(14, 30, 45), "Calendar with explicit zone"), // Long epoch‑millis
        new ArgumentsHolder(Long.valueOf(Instant.parse("2023-08-15T12:30:45Z").toEpochMilli()), LocalTime.of(14, 30, 45), "Long epoch‑millis"), // ISO‑8601 string with zone
        new ArgumentsHolder("2023-08-15T14:30:45+02:00[Europe/Paris]", LocalTime.of(14, 30, 45), "String with zone"), // Map with TIME and ZONE entries
        new ArgumentsHolder(mapOf(MapConversions.TIME, "14:30:45", MapConversions.ZONE, "Europe/Paris"), LocalTime.of(14, 30, 45), "Map with TIME and ZONE"), // Instant (interpreted as UTC then converted to default zone)
        new ArgumentsHolder(Instant.parse("2023-08-15T12:30:45Z"), LocalTime.of(14, 30, 45), "Instant source"), // Plain time string without zone (parsed as LocalDateTime)
        new ArgumentsHolder("2023-08-15T14:30:45", LocalTime.of(14, 30, 45), "String without zone"), // LocalTime (treated as time on epoch date)
        new ArgumentsHolder(LocalTime.of(14, 30, 45), LocalTime.of(14, 30, 45), "LocalTime source"), // AtomicLong containing epoch‑millis
        new ArgumentsHolder(new AtomicLong(Instant.parse("2023-08-15T12:30:45Z").toEpochMilli()), LocalTime.of(14, 30, 45), "AtomicLong epoch‑millis"), // BigInteger epoch‑millis
        new ArgumentsHolder(new BigInteger("1692105045000"), LocalTime.of(14, 30, 45), "BigInteger epoch‑millis"), // BigDecimal epoch‑seconds (fractional part ignored)
        new ArgumentsHolder(new BigDecimal("1692105045.123"), LocalTime.of(14, 30, 45), "BigDecimal epoch‑seconds"), // Map with DATE and TIME only (no ZONE) – uses default zone
        new ArgumentsHolder(mapOf(MapConversions.DATE, "2023-08-15", MapConversions.TIME, "14:30:45"), LocalTime.of(14, 30, 45), "Map with DATE and TIME only"), // Calendar created with default JVM zone (set to 14:30:45)
        new ArgumentsHolder(createCalendar(2023, Calendar.AUGUST, 15, 14, 30, 45, null), LocalTime.of(14, 30, 45), "Calendar with default zone"));
    }

    /* -------------------------------------------------------------
     *  Parameterized error scenario tests (converter == null)
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> errorScenarioHolderProvider() {
        return Stream.of(// Null source
        new ArgumentsHolder(null, NullPointerException.class, "Null source"), // Unsupported type (Boolean)
        new ArgumentsHolder(Boolean.TRUE, IllegalArgumentException.class, "Unsupported Boolean source"), // Malformed string
        new ArgumentsHolder("not-a-date-or-time", DateTimeParseException.class, "Malformed date‑time string"), // Empty string
        new ArgumentsHolder("", DateTimeParseException.class, "Empty string"), // Date‑only string
        new ArgumentsHolder("2023-08-15", DateTimeParseException.class, "Date‑only string"), // Map missing ZONE
        new ArgumentsHolder(mapOf(MapConversions.TIME, "14:30:45"), IllegalArgumentException.class, "Map missing ZONE"), // Map with null ZONE
        new ArgumentsHolder(mapOf(MapConversions.TIME, "14:30:45", MapConversions.ZONE, null), IllegalArgumentException.class, "Map with null ZONE"), // Map with unexpected key
        new ArgumentsHolder(mapOf("unexpectedKey", "value"), IllegalArgumentException.class, "Map with unexpected key"), // Double (unsupported numeric type)
        new ArgumentsHolder(Double.valueOf(12345.67), IllegalArgumentException.class, "Unsupported Double source"), // LocalDate (no time component)
        new ArgumentsHolder(LocalDate.of(2023, 8, 15), IllegalArgumentException.class, "LocalDate source"), // Invalid zone identifier in string
        new ArgumentsHolder("2023-08-15T14:30:45+02:00[Invalid/Zone]", DateTimeException.class, "String with invalid zone"), // Map with invalid zone identifier
        new ArgumentsHolder(mapOf(MapConversions.TIME, "14:30:45", MapConversions.ZONE, "Invalid/Zone"), DateTimeException.class, "Map with invalid zone"), // Map with malformed TIME value
        new ArgumentsHolder(mapOf(MapConversions.TIME, "25:61:61", MapConversions.ZONE, "Europe/Paris"), DateTimeParseException.class, "Map with malformed TIME"), // Map with null TIME entry
        new ArgumentsHolder(mapOf(MapConversions.TIME, null, MapConversions.ZONE, "Europe/Paris"), IllegalArgumentException.class, "Map with null TIME"), // Long overflow (epoch‑millis too large)
        new ArgumentsHolder(Long.valueOf(Long.MAX_VALUE), DateTimeException.class, "Long.MAX_VALUE epoch‑millis overflow"), // BigInteger overflow
        new ArgumentsHolder(new BigInteger("9223372036854775808"), DateTimeException.class, "BigInteger overflow"), // OffsetTime (unsupported temporal type)
        new ArgumentsHolder(OffsetTime.of(14, 30, 45, 0, ZoneOffset.UTC), IllegalArgumentException.class, "OffsetTime source"));
    }

    @Test
    @DisplayName("toLocalTime returns the LocalTime part of the ZonedDateTime supplied by the Converter")
    void toLocalTime_ReturnsExpectedLocalTime() {
        // GIVEN
        Object arbitrarySource = "any source object – it is ignored because the Converter is mocked";
        // WHEN
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(arbitrarySource, mockConverter);
        // THEN
        assertEquals(expectedLocalTime, actual, "The LocalTime returned should match the LocalTime of the stubbed ZonedDateTime");
        // Verify that the mock was used exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(eq(arbitrarySource), eq(ZonedDateTime.class));
    }

    @Test
    @DisplayName("toLocalTime works with a ZonedDateTime in a non‑UTC zone")
    void toLocalTime_WithDifferentZone() {
        // GIVEN
        ZonedDateTime differentZoneZdt = ZonedDateTime.of(2023, 1, 15, 9, 15, 30, 0, ZoneId.of("America/New_York"));
        LocalTime expected = differentZoneZdt.toLocalTime();
        // Stub the mock to return the ZonedDateTime with a different zone.
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(differentZoneZdt);
        Object source = new Object();
        // WHEN
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(source, mockConverter);
        // THEN
        assertEquals(expected, actual, "The method should return the LocalTime of the ZonedDateTime irrespective of its zone");
        verify(mockConverter, times(1)).convert(eq(source), eq(ZonedDateTime.class));
    }

    @Test
    @DisplayName("toLocalTime propagates null when the Converter returns null")
    void toLocalTime_WhenConverterReturnsNull_ReturnsNull() {
        // GIVEN
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(null);
        Object source = "null-producing source";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalTime(source, mockConverter), "If the underlying conversion yields null, a NullPointerException is expected because toLocalTime() calls toLocalTime() on the result.");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("successfulConversionProvider")
    void toLocalTime_SuccessfulConversions(Object source, LocalTime expected, String description) {
        // WHEN
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(source, null);
        // THEN
        assertEquals(expected, actual, "Failed for case: " + description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("errorScenarioProvider")
    void toLocalTime_ErrorScenarios(Object source, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(source, null), "Expected exception for case: " + description);
    }

    /* -------------------------------------------------------------
     *  Tests involving a custom Converter (mocked)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Custom Converter returns a ZonedDateTime – method extracts its LocalTime")
    void toLocalTime_WithCustomConverter_ReturnsConvertedLocalTime() {
        // GIVEN
        Object arbitrarySource = new Object();
        // Mock already returns MOCK_ZDT from @BeforeEach
        // WHEN
        LocalTime result = ZonedDateTimeConversions.toLocalTime(arbitrarySource, mockConverter);
        // THEN
        assertEquals(MOCK_ZDT.toLocalTime(), result);
        verify(mockConverter, times(1)).convert(eq(arbitrarySource), eq(ZonedDateTime.class));
    }

    @Test
    @DisplayName("Custom Converter throws RuntimeException – exception propagates")
    void toLocalTime_WithCustomConverter_ThrowsException() {
        // GIVEN
        RuntimeException ex = new RuntimeException("conversion failed");
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenThrow(ex);
        Object source = "any";
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ZonedDateTimeConversions.toLocalTime(source, mockConverter));
        assertSame(ex, thrown, "The original exception should propagate unchanged");
    }

    @Test
    @DisplayName("Custom Converter returns null – NullPointerException is thrown")
    void toLocalTime_WithCustomConverter_ReturnsNull() {
        // GIVEN
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(null);
        Object source = "any";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalTime(source, mockConverter), "Null result from converter should cause NPE when toLocalTime() is invoked");
    }
}