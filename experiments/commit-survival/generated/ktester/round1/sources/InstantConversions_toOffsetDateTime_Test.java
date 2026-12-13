package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.zone.ZoneRulesException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toOffsetDateTime_Test {

    /**
     * Mocked {@link Converter} used in all test cases.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by {@link Converter#getOptions()}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Initializes Mockito annotations before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already creates the mocks, we only need to wire them together.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// 1. epoch instant, UTC
        Arguments.of(Instant.ofEpochSecond(0L), TimeZone.getTimeZone("UTC"), null, "Convert the epoch instant using UTC – offset +00:00"), // 2. fixed positive offset GMT+02:00
        Arguments.of(Instant.parse("2023-03-25T12:34:56Z"), TimeZone.getTimeZone("GMT+02:00"), null, "Convert a non‑epoch instant using GMT+02:00"), // 3. fixed negative offset GMT-05:00
        Arguments.of(Instant.parse("2023-11-10T08:15:30Z"), TimeZone.getTimeZone("GMT-05:00"), null, "Convert an instant using GMT-05:00"), // 4. summer New York (DST = -04:00)
        Arguments.of(Instant.parse("2023-07-15T12:00:00Z"), TimeZone.getTimeZone("America/New_York"), null, "Convert a summer‑time instant for America/New_York (DST -04:00)"), // 5. winter New York (standard = -05:00)
        Arguments.of(Instant.parse("2023-01-15T12:00:00Z"), TimeZone.getTimeZone("America/New_York"), null, "Convert a winter‑time instant for America/New_York (standard -05:00)"), // 6. Converter options null → NPE
        Arguments.of(Instant.ofEpochSecond(0L), null, NullPointerException.class, "Converter.getOptions() returns null → NPE"), // 7. 'from' not an Instant → ClassCastException
        Arguments.of("not an instant", TimeZone.getTimeZone("UTC"), ClassCastException.class, "Non‑Instant 'from' argument should cause ClassCastException"));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// 1. from == null → NPE (cast succeeds with null, but atOffset dereferences)
        Arguments.of(null, TimeZone.getTimeZone("UTC"), NullPointerException.class, "`from` argument null should cause NullPointerException"), // 2. converter == null → NPE
        Arguments.of(Instant.ofEpochSecond(0L), TimeZone.getTimeZone("UTC"), NullPointerException.class, "`converter` argument null should cause NullPointerException"), // 3. options present but getTimeZone() returns null → NPE
        Arguments.of(Instant.ofEpochSecond(0L), null, NullPointerException.class, "ConverterOptions.getTimeZone() returns null → NPE"), // 4. non‑hour offset GMT+05:30
        Arguments.of(Instant.parse("2022-12-31T23:45:00Z"), TimeZone.getTimeZone("GMT+05:30"), null, "TimeZone with +05:30 offset should yield ZoneOffset.ofHoursMinutes(5,30)"), // 5. negative epoch instant with UTC
        Arguments.of(Instant.ofEpochSecond(-86400L), TimeZone.getTimeZone("UTC"), null, "Negative epoch instant with UTC"), // 6. custom TimeZone that returns +01:00 only for System.currentTimeMillis()
        Arguments.of(Instant.parse("2030-01-01T12:00:00Z"), new TimeZone() {

            @Override
            public String getID() {
                return "Custom+01:00";
            }

            @Override
            public int getOffset(long date) {
                // Return +01:00 (3600_000 ms) only when the argument equals the current time.
                return (date == System.currentTimeMillis()) ? 3_600_000 : 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                // For the purpose of the test we delegate to the long‑date version.
                return getOffset(System.currentTimeMillis());
            }

            @Override
            public void setRawOffset(int offsetMillis) {
                // No‑op for this test.
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }
        }, null, "Custom TimeZone that distinguishes System.currentTimeMillis()"));
    }

    private static Stream<Arguments> exceptionScenarioProvider() {
        // Helper TimeZone that always returns +20:00 (72000000 ms) – exceeds ±18:00.
        TimeZone offsetTooLarge = new TimeZone() {

            @Override
            public String getID() {
                return "GMT+20:00";
            }

            @Override
            public int getOffset(long date) {
                // +20 hours in ms
                return 72_000_000;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return getOffset(System.currentTimeMillis());
            }

            @Override
            public void setRawOffset(int offsetMillis) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }
        };
        // Helper TimeZone that throws an IllegalStateException when getOffset is called.
        TimeZone throwingTZ = new TimeZone() {

            @Override
            public String getID() {
                return "ThrowingTZ";
            }

            @Override
            public int getOffset(long date) {
                throw new IllegalStateException("forced failure");
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return getOffset(System.currentTimeMillis());
            }

            @Override
            public void setRawOffset(int offsetMillis) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }
        };
        return Stream.of(// 1. Offset beyond ±18:00 → DateTimeException from ZoneOffset.ofTotalSeconds
        Arguments.of(Instant.ofEpochSecond(0L), offsetTooLarge, DateTimeException.class, "Offset +20:00 exceeds allowed range → DateTimeException"), // 2. TimeZone throws IllegalStateException → should propagate unchanged
        Arguments.of(Instant.ofEpochSecond(0L), throwingTZ, IllegalStateException.class, "Custom TimeZone throws IllegalStateException → should propagate"));
    }

    @Test
    void toOffsetDateTime_WithNewYorkTimeZone() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        TimeZone nyTimeZone = TimeZone.getTimeZone("America/New_York");
        when(mockOptions.getTimeZone()).thenReturn(nyTimeZone);
        // WHEN
        OffsetDateTime result = InstantConversions.toOffsetDateTime(instant, mockConverter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-5);
        OffsetDateTime expected = instant.atOffset(expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should reflect the New York (UTC‑05:00) offset for the given instant.");
    }

    @Test
    void toOffsetDateTime_WithUtcTimeZone() {
        // GIVEN
        Instant instant = Instant.parse("2023-06-15T08:30:45Z");
        TimeZone utcTimeZone = TimeZone.getTimeZone("UTC");
        when(mockOptions.getTimeZone()).thenReturn(utcTimeZone);
        // WHEN
        OffsetDateTime result = InstantConversions.toOffsetDateTime(instant, mockConverter);
        // THEN
        ZoneOffset expectedOffset = ZoneOffset.UTC;
        OffsetDateTime expected = instant.atOffset(expectedOffset);
        assertEquals(expected, result, "OffsetDateTime should have a UTC offset when the converter's time zone is UTC.");
    }

    /* -------------------------------------------------------------
     *  Group 1 – Normal conversions (including simple error cases)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("normalConversionProvider")
    void toOffsetDateTime_normalConversions(Object from, TimeZone tz, Class<? extends Throwable> expectedException, String description) {
        if (tz != null) {
            when(mockOptions.getTimeZone()).thenReturn(tz);
        } else {
            // When the test wants options to be null we let the mock return null.
            when(mockConverter.getOptions()).thenReturn(null);
        }
        if (expectedException != null) {
            assertThrows(expectedException, () -> InstantConversions.toOffsetDateTime(from, mockConverter), description);
        } else {
            OffsetDateTime result = InstantConversions.toOffsetDateTime(from, mockConverter);
            assertNotNull(result, description);
            long now = System.currentTimeMillis();
            int totalSeconds = tz.getOffset(now) / 1000;
            ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(totalSeconds);
            OffsetDateTime expected = ((Instant) from).atOffset(expectedOffset);
            assertEquals(expected, result, description);
        }
    }

    /* -------------------------------------------------------------
     *  Group 2 – Edge‑case conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("edgeCaseProvider")
    void toOffsetDateTime_edgeCases(Object from, TimeZone tz, Class<? extends Throwable> expectedException, String description) {
        if (tz != null) {
            when(mockOptions.getTimeZone()).thenReturn(tz);
        } else {
            // For the case where getTimeZone() itself returns null.
            when(mockOptions.getTimeZone()).thenReturn(null);
        }
        if (expectedException != null) {
            assertThrows(expectedException, () -> InstantConversions.toOffsetDateTime(from, mockConverter), description);
        } else {
            OffsetDateTime result = InstantConversions.toOffsetDateTime(from, mockConverter);
            assertNotNull(result, description);
            long now = System.currentTimeMillis();
            int totalSeconds = tz.getOffset(now) / 1000;
            ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(totalSeconds);
            OffsetDateTime expected = ((Instant) from).atOffset(expectedOffset);
            assertEquals(expected, result, description);
        }
    }

    /* -------------------------------------------------------------
     *  Group 3 – Exception‑scenario conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("exceptionScenarioProvider")
    void toOffsetDateTime_exceptionScenarios(Object from, TimeZone tz, Class<? extends Throwable> expectedException, String description) {
        when(mockOptions.getTimeZone()).thenReturn(tz);
        assertThrows(expectedException, () -> InstantConversions.toOffsetDateTime(from, mockConverter), description);
    }
}
