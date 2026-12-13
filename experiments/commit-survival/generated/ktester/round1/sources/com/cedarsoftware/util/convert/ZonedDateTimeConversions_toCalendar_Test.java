package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.GregorianCalendar;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    /**
     * Minimal {@link Converter} implementation used for the parameterised tests.
     * It simply returns a {@link ConverterOptions} that supplies the supplied
     * {@link ZoneId} (or {@code null} if the constructor argument is {@code null}).
     */
//     private static final class TestConverter extends Converter {

        private final ZoneId zoneId;

//         TestConverter(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        @Override
        public ConverterOptions getOptions() {
            return new TestConverterOptions(zoneId);
        }
    }

    /**
     * Converter whose {@code getOptions()} returns {@code null}.
     * Used to verify the NPE when the options object itself is missing.
     */
//     private static final class TestConverterWithNullOptions extends Converter {

        @Override
        public ConverterOptions getOptions() {
            return null;
        }
    }

    /**
     * Minimal {@link ConverterOptions} implementation used for the tests.
     */
    private static final class TestConverterOptions implements ConverterOptions {

        private final ZoneId zoneId;

        TestConverterOptions(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        @Override
        public TimeZone getTimeZone() {
            return (zoneId == null) ? null : TimeZone.getTimeZone(zoneId);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock converter used in several tests.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockConverter, mockOptions);
    }

    /**
     * Supplies arguments for {@link #toCalendar_validConversions(...)}.
     *
     * Each argument corresponds to one entry in the JSON test data where the expected
     * result is a successful conversion.
     */
    private static Stream<Arguments> provideValidConversionCases() {
        return Stream.of(// Normal case – New York converter
        Arguments.of("Normal case – New York converter", ZonedDateTime.parse("2023-03-25T15:30:45.123Z"), ZoneId.of("America/New_York"), "America/New_York", 1679754645123L, null), // Converter options return null → system default
        Arguments.of("Converter options return null (system default)", ZonedDateTime.parse("2021-06-15T08:00:00+02:00[Europe/Paris]"), null, "systemDefault", 1623732000000L, null), // Epoch instant, UTC
        Arguments.of("Epoch instant, UTC", ZonedDateTime.parse("1970-01-01T00:00:00Z"), ZoneId.of("UTC"), "UTC", 0L, null), // Boundary case – London zone
        Arguments.of("Boundary case – London zone", ZonedDateTime.parse("2038-01-19T03:14:07Z"), ZoneId.of("Europe/London"), "Europe/London", 2147483647000L, null), // Fixed‑offset zone UTC+05:30
        Arguments.of("Fixed‑offset zone UTC+05:30", ZonedDateTime.of(2022, 6, 1, 0, 0, 0, 0, ZoneOffset.UTC), ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutes(5, 30)), "UTC+05:30", 1654041600000L, null), // Cross‑zone conversion – New York view
        Arguments.of("Cross‑zone conversion – New York view", ZonedDateTime.parse("2021-12-31T23:00:00-02:00[America/Noronha]"), ZoneId.of("America/New_York"), "America/New_York", 1640998800000L, "2021-12-31T20:00:00.000"), // Source +01:00, converter UTC
        Arguments.of("Source +01:00, converter UTC", ZonedDateTime.parse("2023-01-01T12:34:56.123+01:00[Europe/Paris]"), ZoneId.of("UTC"), "UTC", 1672576496123L, null));
    }

    /**
     * Helper that creates a {@link Converter} mock whose {@code getOptions()}
     * returns a {@link TestConverterOptions} based on the supplied {@link ZoneId}.
     */
    private static Converter createTestConverter(ZoneId zoneId) {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(new TestConverterOptions(zoneId));
        return converter;
    }

    /**
     * Helper that creates a {@link Converter} mock whose {@code getOptions()}
     * returns {@code null}.
     */
    private static Converter createNullOptionsConverter() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        return converter;
    }

    @Test
    void toCalendar_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
        // GIVEN – a ZonedDateTime in a specific zone and a Converter that supplies UTC
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("America/New_York"));
        // WHEN – converting
        Calendar result = ZonedDateTimeConversions.toCalendar(source, mockConverter);
        // THEN – the Calendar reflects the same epoch‑millis and the mock’s time zone
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(source.toInstant().toEpochMilli(), result.getTimeInMillis(), "Calendar should represent the same instant as the source ZonedDateTime");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions");
    }

    @Test
    void toCalendar_respectsDifferentConverterTimeZone() {
        // GIVEN – a different TimeZone configured in the mock options
        TimeZone pacific = TimeZone.getTimeZone("America/Los_Angeles");
        when(mockOptions.getTimeZone()).thenReturn(pacific);
        ZonedDateTime source = ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneId.of("UTC"));
        // WHEN
        Calendar result = ZonedDateTimeConversions.toCalendar(source, mockConverter);
        // THEN
        assertEquals(pacific, result.getTimeZone(), "Calendar should adopt the TimeZone provided by the ConverterOptions");
        assertEquals(source.toInstant().toEpochMilli(), result.getTimeInMillis(), "Instant value must remain unchanged regardless of the Calendar's TimeZone");
    }

    @Test
    void toCalendar_nullSource_throwsNullPointerException() {
        // GIVEN a null source object
        Object nullSource = null;
        // WHEN / THEN – a NullPointerException is expected because the method casts to ZonedDateTime
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(nullSource, mockConverter), "Passing null as the source should result in NullPointerException");
    }

    @Test
    void toCalendar_invalidSourceType_throwsClassCastException() {
        // GIVEN an object that is not a ZonedDateTime
        Object notZdt = "I am not a ZonedDateTime";
        // WHEN / THEN – a ClassCastException is expected due to the explicit cast inside the method
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toCalendar(notZdt, mockConverter), "Passing an object of the wrong type should cause a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideValidConversionCases")
    void toCalendar_validConversions(String description, ZonedDateTime source, ZoneId converterZone, String expectedZoneId, long expectedEpochMilli, String expectedLocalDateTime) {
        // Arrange – create a Converter that supplies the desired zone (or null)
        Converter converter = createTestConverter(converterZone);
        // Act
        Calendar cal = ZonedDateTimeConversions.toCalendar(source, converter);
        // Assert – Calendar class
        assertNotNull(cal, "Calendar must not be null");
        assertTrue(cal instanceof GregorianCalendar, "Calendar should be a GregorianCalendar");
        // Assert – TimeZone
        TimeZone actualTz = cal.getTimeZone();
        if ("systemDefault".equals(expectedZoneId)) {
            assertEquals(TimeZone.getDefault().getID(), actualTz.getID(), "Expected system default time‑zone");
        } else {
            assertEquals(expectedZoneId, actualTz.getID(), "Calendar should use the zone supplied by the converter");
        }
        // Assert – epoch milliseconds (instant)
        assertEquals(expectedEpochMilli, cal.getTimeInMillis(), "Calendar must contain the same instant as the source ZonedDateTime");
        // Optional – verify the local date‑time representation when interpreted in the
        // expected zone (used for the cross‑zone test case).
        if (expectedLocalDateTime != null) {
            ZoneId zoneForInterpretation = ZoneId.of(expectedZoneId);
            LocalDateTime actualLdt = Instant.ofEpochMilli(cal.getTimeInMillis()).atZone(zoneForInterpretation).toLocalDateTime();
            assertEquals(LocalDateTime.parse(expectedLocalDateTime), actualLdt, "LocalDateTime view of the Calendar does not match expected value");
        }
    }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        // GIVEN a valid source but a null converter
        ZonedDateTime source = ZonedDateTime.parse("2022-12-31T23:59:59Z");
        // WHEN / THEN – NPE because converter is null
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(source, null), "Passing null as the converter should trigger NullPointerException");
    }

    @Test
    void toCalendar_converterOptionsNull_throwsNullPointerException() {
        // GIVEN a source and a converter whose getOptions() returns null
        ZonedDateTime source = ZonedDateTime.parse("2023-03-25T15:30:45.123Z");
        Converter converter = createNullOptionsConverter();
        // WHEN / THEN – NPE when the method tries to call .getTimeZone()
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toCalendar(source, converter), "Null options should cause NullPointerException before Calendar creation");
    }

    @Test
    void toCalendar_instantBeyondRange_throwsDateTimeException() {
        // GIVEN a ZonedDateTime whose instant cannot be expressed as epoch‑millis
        ZonedDateTime source = ZonedDateTime.ofInstant(Instant.MAX, ZoneOffset.UTC);
        Converter converter = createTestConverter(ZoneId.of("UTC"));
        // WHEN / THEN – the call to toEpochMilli() throws DateTimeException
        assertThrows(DateTimeException.class, () -> ZonedDateTimeConversions.toCalendar(source, converter), "Instant beyond range must cause DateTimeException");
    }
}