package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toZonedDateTime_Test {

    /**
     * The zone that will be returned by the mocked ConverterOptions.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("America/New_York");

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> zoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
        // Standard hierarchy: converter -> options -> zoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
    }

    @Test
    void toZonedDateTime_fromInstant_returnsZonedDateTimeInConverterZone() {
        // given
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZonedDateTime expected = instant.atZone(TEST_ZONE);
        // when
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(instant, mockConverter);
        // then
        assertEquals(expected, actual, "ZonedDateTime produced from Instant should match the expected zone");
    }

    @Test
    void toZonedDateTime_fromDate_returnsZonedDateTimeInConverterZone() {
        // given
        Instant instant = Instant.parse("2023-06-15T08:15:30Z");
        Date date = Date.from(instant);
        ZonedDateTime expected = instant.atZone(TEST_ZONE);
        // when
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(date, mockConverter);
        // then
        assertEquals(expected, actual, "ZonedDateTime produced from java.util.Date should match the expected zone");
    }

    @Test
    void toZonedDateTime_fromTimestamp_returnsZonedDateTimeInConverterZone() {
        // given
        Instant instant = Instant.parse("2022-12-31T23:59:59Z");
        Timestamp timestamp = Timestamp.from(instant);
        ZonedDateTime expected = instant.atZone(TEST_ZONE);
        // when
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(timestamp, mockConverter);
        // then
        assertEquals(expected, actual, "ZonedDateTime produced from java.sql.Timestamp should match the expected zone");
    }

    @Test
    void toZonedDateTime_nullFrom_throwsNullPointerException() {
        // given: a null source object and a valid mock converter
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toZonedDateTime(from, mockConverter), "Passing a null source should result in NullPointerException");
    }

    @Test
    void toZonedDateTime_nullConverter_throwsNullPointerException() {
        // given: a valid source object but a null converter
        Instant instant = Instant.now();
        // when / then
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toZonedDateTime(instant, null), "Passing a null Converter should result in NullPointerException");
    }

    @Test
    void toZonedDateTime_unsupportedType_throwsIllegalArgumentException() {
        // given: a source object of a type that toInstant cannot handle (plain String)
        String unsupported = "not-a-date";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toZonedDateTime(unsupported, mockConverter), "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toZonedDateTime_nullZoneId_throwsNullPointerException() {
        // given: a converter whose options return a null ZoneId
        Converter converterWithNullZone = mock(Converter.class);
        ConverterOptions optionsWithNullZone = mock(ConverterOptions.class);
        when(converterWithNullZone.getOptions()).thenReturn(optionsWithNullZone);
        // simulate missing zone
        when(optionsWithNullZone.getZoneId()).thenReturn(null);
        Instant instant = Instant.now();
        // when / then
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toZonedDateTime(instant, converterWithNullZone), "A null ZoneId from ConverterOptions should cause NullPointerException");
    }
}
