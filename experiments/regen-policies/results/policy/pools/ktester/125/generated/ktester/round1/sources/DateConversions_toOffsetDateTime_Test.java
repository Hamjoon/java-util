package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import org.mockito.Mockito;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class DateConversions_toOffsetDateTime_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    /**
     * Fixed zone used for deterministic results.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter whose options return the deterministic TEST_ZONE.
        converter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
    }

    @Test
    void toOffsetDateTime_fromInstant() {
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        OffsetDateTime expected = instant.atZone(TEST_ZONE).toOffsetDateTime();
        OffsetDateTime actual = DateConversions.toOffsetDateTime(instant, converter);
        assertEquals(expected, actual, "OffsetDateTime conversion from Instant should match expected value");
    }

    @Test
    void toOffsetDateTime_fromDate() {
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        Date date = Date.from(instant);
        OffsetDateTime expected = instant.atZone(TEST_ZONE).toOffsetDateTime();
        OffsetDateTime actual = DateConversions.toOffsetDateTime(date, converter);
        assertEquals(expected, actual, "OffsetDateTime conversion from java.util.Date should match expected value");
    }

    @Test
    void toOffsetDateTime_fromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        // toInstant will interpret the LocalDateTime using the Converter's zone (TEST_ZONE)
        OffsetDateTime expected = ldt.atZone(TEST_ZONE).toOffsetDateTime();
        OffsetDateTime actual = DateConversions.toOffsetDateTime(ldt, converter);
        assertEquals(expected, actual, "OffsetDateTime conversion from LocalDateTime should match expected value");
    }

    @Test
    void toOffsetDateTime_fromZonedDateTime() {
        ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 1, 2, 3, 4, 5, 0, ZoneId.of("America/New_York"));
        // The conversion first obtains the Instant, then re‑applies TEST_ZONE
        OffsetDateTime expected = sourceZdt.toInstant().atZone(TEST_ZONE).toOffsetDateTime();
        OffsetDateTime actual = DateConversions.toOffsetDateTime(sourceZdt, converter);
        assertEquals(expected, actual, "OffsetDateTime conversion from ZonedDateTime should respect the target zone");
    }

    @Test
    void toOffsetDateTime_fromTimestamp() {
        Timestamp ts = Timestamp.valueOf("2023-01-02 03:04:05.123456789");
        Instant instant = ts.toInstant();
        OffsetDateTime expected = instant.atZone(TEST_ZONE).toOffsetDateTime();
        OffsetDateTime actual = DateConversions.toOffsetDateTime(ts, converter);
        assertEquals(expected, actual, "OffsetDateTime conversion from java.sql.Timestamp should match expected value");
    }

    @Test
    void toOffsetDateTime_nullFrom_throwsNullPointerException() {
        // Passing a null source should result in NPE because toInstant cannot handle null.
        assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(null, converter), "Null source object should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_nullConverter_throwsNullPointerException() {
        // Providing a null Converter leads to NPE when the method accesses converter.getOptions().
        Instant instant = Instant.now();
        assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(instant, null), "Null converter should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_converterWithNullOptions_throwsNullPointerException() {
        // Mock a Converter that returns null for getOptions().
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(null);
        Instant instant = Instant.now();
        assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(instant, mockConverter), "Converter with null options should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_converterWithNullZoneId_throwsNullPointerException() {
        // Mock a Converter whose options return a null ZoneId.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(null);
        Instant instant = Instant.now();
        assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(instant, mockConverter), "Converter with null ZoneId should cause NullPointerException");
    }

    @Test
    void toOffsetDateTime_unsupportedSource_throwsIllegalArgumentException() {
        // A String that cannot be parsed to an Instant should cause IllegalArgumentException.
        String badSource = "not-a-date";
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toOffsetDateTime(badSource, converter), "Unsupported source type should propagate IllegalArgumentException");
    }

    @Test
    void toOffsetDateTime_instantOutOfRange_throwsDateTimeException() {
        // Instant far beyond the supported range for OffsetDateTime.
        Instant outOfRange = Instant.ofEpochSecond(Long.MAX_VALUE);
        // The conversion to OffsetDateTime involves atZone, which should throw DateTimeException.
        assertThrows(DateTimeException.class, () -> DateConversions.toOffsetDateTime(outOfRange, converter), "Instant beyond OffsetDateTime range should cause DateTimeException");
    }
}
