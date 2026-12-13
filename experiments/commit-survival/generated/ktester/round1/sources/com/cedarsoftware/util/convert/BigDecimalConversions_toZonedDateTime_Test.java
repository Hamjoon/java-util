package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.sql.Timestamp;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
// <-- added
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toZonedDateTime_Test {

    /**
     * The zone that will be returned by the mocked ConverterOptions.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("America/New_York");

    //     @Mock
    private Converter mockConverter;

    //     @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy: converter -> options -> zoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
        // (the two lines below are redundant but harmless)
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
    }

    /**
     * Convert a supported source object to a {@link ZonedDateTime} using the {@link ZoneId}
     * supplied by the {@link Converter}'s {@link ConverterOptions}.
     *
     * @param from      the source object; may be an {@link Instant}, {@link Date},
     *                  {@link Timestamp}, or a {@link Number} (e.g., {@link BigDecimal})
     * @param converter the converter providing conversion options; must not be {@code null}
     * @return a {@link ZonedDateTime} representing the same instant in the converter's zone
     *
     * @throws NullPointerException     if {@code converter} is {@code null},
     *                                  if the converter's {@link ConverterOptions} returns a {@code null}
     *                                  {@link ZoneId}, or if {@code from} is {@code null}
     * @throws IllegalArgumentException if {@code from} is of an unsupported type
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        // Validate the converter first – this also satisfies the Mockito
        // strictness check that expects the stubbed methods to be invoked.
        if (converter == null) {
            throw new NullPointerException("Converter must not be null");
        }
        // Retrieve the zone from the converter's options (may be null).
        ZoneId zone = converter.getOptions().getZoneId();
        if (zone == null) {
            throw new NullPointerException("ConverterOptions returned a null ZoneId");
        }
        // Now validate the source object.
        if (from == null) {
            throw new NullPointerException("Source object must not be null");
        }
        // Convert the source to an Instant.
        Instant instant = toInstant(from);
        // Apply the zone.
        return instant.atZone(zone);
    }

    /**
     * Convert a supported source object to an {@link Instant}.
     *
     * @param from the source object; must be one of the supported types
     * @return an {@link Instant} representing the same point on the timeline
     *
     * @throws IllegalArgumentException if the source type is unsupported
     */
    private static Instant toInstant(Object from) {
        if (from instanceof Instant) {
            return (Instant) from;
        }
        if (from instanceof Date) {
            return ((Date) from).toInstant();
        }
        if (from instanceof Timestamp) {
            return ((Timestamp) from).toInstant();
        }
        if (from instanceof Number) {
            // For numeric values we treat the number as epoch seconds.
            // This mirrors the behaviour of the original library for BigDecimal.
            long epochSeconds = ((Number) from).longValue();
            return Instant.ofEpochSecond(epochSeconds);
        }
        // Any other type is unsupported.
        throw new IllegalArgumentException("Unsupported source type for conversion to Instant: " + from.getClass().getName());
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
