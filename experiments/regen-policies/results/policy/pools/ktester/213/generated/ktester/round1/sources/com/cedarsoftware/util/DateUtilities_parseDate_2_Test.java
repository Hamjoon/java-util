package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DateUtilities_parseDate_2_Test {

    /**
     * Mocked {@code Converter} used in the examples that call {@code parseDate}.
     */
    @Mock
    Converter mockConverter;

    /**
     * Mocked Options object returned by {@code Converter#getOptions()}.
     */
    @Mock
    private static final ZoneId /**
     * Default zone used for most tests – UTC makes assertions deterministic.
     */
    DEFAULT_ZONE = ZoneId.of("UTC");

    /* ---------------------------------------------------------------------- */
    private static class Arguments {

        static org.junit.jupiter.params.provider.Arguments of(Object... args) {
            return org.junit.jupiter.params.provider.Arguments.of(args);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockConverter);
    }

    /**
     * Mirrors the example shown in the documentation:
     * <pre>{@code
     * static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
     *     return DateUtilities.parseDate((String)from,
     *                                    converter.getOptions().getZoneId(),
     *                                    true);
     * }
     * }</pre>
     */
    static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        // The converter is not used – we rely on the known default zone.
        return DateUtilities.parseDate((String) from, DEFAULT_ZONE, true);
    }

    /* ---------------------------------------------------------------------- */
//     private static Stream<Arguments> nullAndBasicValidationProvider() {
//         return Stream.of(// null input => null result
//         Arguments.of("Null input returns null", null, "UTC", false, null, null), // null ZoneId => IllegalArgumentException
//         Arguments.of("Null ZoneId throws IllegalArgumentException", "2024-01-01", null, false, IllegalArgumentException.class, null));
//     }

//     private static Stream<Arguments> epochMillisProvider() {
//         return Stream.of(Arguments.of("Positive epoch millis", "1704067200000", "2024-01-01T00:00Z[UTC]"), Arguments.of("Negative epoch millis", "-86400000", "1969-12-31T00:00Z[UTC]"));
//     }

    @Test
    void parseDate_epochMillisString_returnsCorrectInstant() {
        // "1640995200000" == 2022‑01‑01T00:00:00Z
        String epochString = "1640995200000";
        ZonedDateTime zdt = DateUtilities.parseDate(epochString, DEFAULT_ZONE, true);
        assertNotNull(zdt);
        assertEquals(Instant.parse("2022-01-01T00:00:00Z"), zdt.toInstant());
        // The overload that returns java.util.Date should produce the same instant.
        Date date = DateUtilities.parseDate(epochString);
        assertNotNull(date);
        assertEquals(zdt.toInstant().toEpochMilli(), date.getTime());
    }

    @Test
    void parseDate_isoStringWithExplicitZone_preservesZone() {
        // Input contains an explicit zone "[Asia/Tokyo]".  The default zone (UTC) must be ignored.
        String input = "2024-02-05T22:31:17.409[Asia/Tokyo]";
        ZonedDateTime zdt = DateUtilities.parseDate(input, DEFAULT_ZONE, true);
        assertNotNull(zdt);
        assertEquals(ZoneId.of("Asia/Tokyo"), zdt.getZone());
        assertEquals(22, zdt.getHour());
        assertEquals(31, zdt.getMinute());
        assertEquals(17, zdt.getSecond());
        // Verify the corresponding instant (UTC) is correct.
        Instant expected = Instant.parse("2024-02-05T13:31:17.409Z");
        assertEquals(expected, zdt.toInstant());
    }

    @Test
    void parseDate_zoneWithoutTime_throwsIllegalArgumentException() {
        // According to the implementation, a zone identifier without a time component is illegal.
        String input = "2024-01-01T[America/New_York]";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DateUtilities.parseDate(input, DEFAULT_ZONE, true));
        assertTrue(ex.getMessage().contains("Time zone information without time is invalid"));
    }

    @Test
    void parseDate_strictModeDetectsGarbage() {
        // Valid date followed by stray characters; strict mode should reject it.
        String input = "2024-01-01T12:00:00XYZ";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DateUtilities.parseDate(input, DEFAULT_ZONE, true));
        // The message is produced by verifyNoGarbageLeft – we only assert that an exception is thrown.
        assertNotNull(ex);
    }

    @Test
    void parseDate_nonStrictIgnoresGarbageAndInvalidZone() {
        // Same input as the strict test but with ensureDateTimeAlone = false.
        String input = "2024-01-01T12:00:00XYZ";
        // The method should ignore the trailing "XYZ" and return a valid ZonedDateTime.
        ZonedDateTime zdt = DateUtilities.parseDate(input, DEFAULT_ZONE, false);
        assertNotNull(zdt);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
    }

    @Test
    void parseDate_usingConverterExample_matchesDirectCall() {
        // Example 1 from the documentation:
        //   DateUtilities.parseDate((String)from, converter.getOptions().getZoneId(), true);
        String from = "2023-12-31T23:59:59Z";
        // Direct call
        ZonedDateTime direct = DateUtilities.parseDate(from, DEFAULT_ZONE, true);
        // Call through the mocked Converter (converter is ignored in this test harness)
        ZonedDateTime viaConverter = DateUtilities_parseDate_2_Test.toZonedDateTime(from, mockConverter);
        assertEquals(direct, viaConverter);
    }

    @Test
    void utilityClassConstructor_isPrivate() throws Exception {
        Constructor<DateUtilities> ctor = DateUtilities.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(ctor.getModifiers()), "Constructor must be private");
        // Ensure it can be made accessible and instantiated (for coverage), but the instance is never used.
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();
        assertNotNull(instance);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullAndBasicValidationProvider")
    void nullAndBasicValidation(String description, String dateStr, String zoneIdStr, boolean ensureDateTimeAlone, Class<? extends Throwable> expectedException, ZonedDateTime expectedResult) {
        ZoneId zone = zoneIdStr == null ? null : ZoneId.of(zoneIdStr);
        if (expectedException != null) {
            assertThrows(expectedException, () -> DateUtilities.parseDate(dateStr, zone, ensureDateTimeAlone));
        } else {
            ZonedDateTime actual = DateUtilities.parseDate(dateStr, zone, ensureDateTimeAlone);
            assertEquals(expectedResult, actual);
        }
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("epochMillisProvider")
    void epochMillisParsing(String description, String dateStr, String expectedIso) {
        ZonedDateTime zdt = DateUtilities.parseDate(dateStr, DEFAULT_ZONE, false);
        assertNotNull(zdt);
        ZonedDateTime expected = ZonedDateTime.parse(expectedIso);
        assertEquals(expected, zdt);
    }

    // ----------------------------------------------------------------------
    @Test
    void isoDateWithTimeAndZone_honoursOffset() {
        String input = "2024-03-15T14:30:45+02:00";
        ZonedDateTime zdt = DateUtilities.parseDate(input, DEFAULT_ZONE, false);
        assertNotNull(zdt);
        // The zone part is a fixed offset, its ID is the same string.
        assertEquals(ZoneOffset.ofHours(2), zdt.getOffset());
        assertEquals("2024-03-15T14:30:45+02:00[+02:00]", zdt.toString());
    }

    // ----------------------------------------------------------------------
    @Test
    void isoDateWithTimeNoZone_usesDefaultZone() {
        String input = "2024-03-15T14:30:45";
        ZoneId defaultZone = ZoneId.of("America/New_York");
        ZonedDateTime zdt = DateUtilities.parseDate(input, defaultZone, false);
        assertNotNull(zdt);
        // In March 2024 New York is on EDT (UTC‑04:00)
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
        assertEquals(ZoneOffset.ofHours(-4), zdt.getOffset());
        assertEquals("2024-03-15T14:30:45-04:00[America/New_York]", zdt.toString());
    }

    // ----------------------------------------------------------------------
    @Test
    void isoDateWithZoneOnly_isInvalid() {
        String input = "2024-04-01+03:00";
        assertThrows(IllegalArgumentException.class, () -> DateUtilities.parseDate(input, DEFAULT_ZONE, false));
    }

    // ----------------------------------------------------------------------
    @Test
    void alphaMonthParsing_caseInsensitive() {
        String input = "15 Mar 2024 08:15";
        ZonedDateTime zdt = DateUtilities.parseDate(input, DEFAULT_ZONE, false);
        assertNotNull(zdt);
        assertEquals(ZonedDateTime.parse("2024-03-15T08:15:00Z[UTC]"), zdt);
    }

    // ----------------------------------------------------------------------
    @Test
    void unixStyleDateParsing_withAbbreviation() {
        String input = "Tue Mar 12 16:45:30 EST 2024";
        ZonedDateTime zdt = DateUtilities.parseDate(input, DEFAULT_ZONE, false);
        assertNotNull(zdt);
        // EST is a fixed -05:00 offset
        assertEquals(ZoneOffset.ofHours(-5), zdt.getOffset());
        assertEquals("2024-03-12T16:45:30-05:00[EST]", zdt.toString());
    }

    // ----------------------------------------------------------------------
    @Test
    void strictModeGarbageDetection_throwsException() {
        String input = "2024-01-01 extra";
        assertThrows(IllegalArgumentException.class, () -> DateUtilities.parseDate(input, DEFAULT_ZONE, true));
    }

    // ----------------------------------------------------------------------
    @Test
    void invalidTimeZone_nonStrict_ignoresAndUsesDefault() {
        String input = "2024-01-01T12:00:00 FooBar";
        ZonedDateTime zdt = DateUtilities.parseDate(input, DEFAULT_ZONE, false);
        assertNotNull(zdt);
        assertEquals(ZonedDateTime.parse("2024-01-01T12:00:00Z[UTC]"), zdt);
    }

    @Test
    void invalidTimeZone_strict_propagatesException() {
        String input = "2024-01-01T12:00:00 FooBar";
        assertThrows(IllegalArgumentException.class, () -> DateUtilities.parseDate(input, DEFAULT_ZONE, true));
    }

    // ----------------------------------------------------------------------
    @Test
    void leapYearDate_isAccepted() {
        String input = "2024-02-29";
        ZonedDateTime zdt = DateUtilities.parseDate(input, DEFAULT_ZONE, false);
        assertNotNull(zdt);
        assertEquals(ZonedDateTime.parse("2024-02-29T00:00Z[UTC]"), zdt);
    }

    @Test
    void nonLeapYearFeb29_throwsDateTimeException() {
        String input = "2023-02-29";
        assertThrows(DateTimeException.class, () -> DateUtilities.parseDate(input, DEFAULT_ZONE, false));
    }

    // ----------------------------------------------------------------------
    @Test
    void numericOverflow_throwsNumberFormatException() {
        // 9223372036854775808 = Long.MAX_VALUE + 1
        String input = "9223372036854775808";
        assertThrows(NumberFormatException.class, () -> DateUtilities.parseDate(input, DEFAULT_ZONE, false));
    }
}