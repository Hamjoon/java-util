package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalDateTime_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use default options – the Converter comes with all built‑in conversions
        // ConverterOptions provides the needed configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @Test
    void testToLocalDateTimeFromOffsetDateTime() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneOffset.UTC);
        // WHEN
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(odt, converter);
        // THEN
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000);
        assertEquals(expected, result);
    }

    @Test
    void testToLocalDateTimeFromZonedDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneId.of("America/New_York"));
        // WHEN
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(zdt, converter);
        // THEN
        LocalDateTime expected = zdt.toLocalDateTime();
        assertEquals(expected, result);
    }

    @Test
    void testToLocalDateTimeFromString() {
        // GIVEN
        // ISO‑8601 string with offset +02:00
        String isoString = "2023-05-10T15:30:45.123+02:00";
        // WHEN
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(isoString, converter);
        // THEN
        // The converter first creates an OffsetDateTime, then we drop the offset.
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000);
        assertEquals(expected, result);
    }

    @Test
    void testNullInputThrowsNPE() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDateTime(nullObj, converter));
    }

//     @Test
//     void testToLocalDateTime_NullSource_ThrowsNullPointerException() {
//         // GIVEN
//         Object source = null;
//         // use default constructor
//         Converter conv = new Converter(new ConverterOptions());
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDateTime(source, conv), "Calling toLocalDateTime with a null source object should throw NullPointerException");
//     }

    @Test
    void testToLocalDateTime_NullConverter_ThrowsNullPointerException() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDateTime(source, null), "Passing a null Converter while the source object is valid must cause NullPointerException");
    }

//     @Test
//     void testToLocalDateTime_UnsupportedSource_ThrowsIllegalArgumentException() {
//         // GIVEN
//         // plain Object is not convertible
//         Object unsupported = new Object();
//         // use default constructor
//         Converter conv = new Converter(new ConverterOptions());
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDateTime(unsupported, conv), "An unsupported source type should result in IllegalArgumentException");
//     }

//     @Test
//     void testToLocalDateTime_InvalidIsoString_ThrowsDateTimeParseException() {
//         // GIVEN
//         // month 13 and impossible time
//         String invalidIso = "2023-13-01T25:61:00Z";
//         // use default constructor
//         Converter conv = new Converter(new ConverterOptions());
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> OffsetDateTimeConversions.toLocalDateTime(invalidIso, conv), "A malformed ISO‑8601 string must cause DateTimeParseException");
//     }

//     @Test
//     void testToLocalDateTime_StringWithoutOffset_ThrowsIllegalArgumentException() {
//         // GIVEN
//         // This string represents a local date‑time but lacks an offset, which cannot be turned
//         // into a ZonedDateTime by the conversion logic.
//         String noOffset = "2023-01-01T10:15:30";
//         // use default constructor
//         Converter conv = new Converter(new ConverterOptions());
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toLocalDateTime(noOffset, conv), "A string without an offset should cause IllegalArgumentException");
//     }

    @Test
    void testToLocalDateTime_ConverterReturnsNull_ThrowsNullPointerException(@Mock Converter mockConverter) {
        // GIVEN
        String isoWithOffset = "2023-01-01T10:15:30Z";
        // Mock the converter so that any attempt to convert to ZonedDateTime returns null.
        // The actual conversion method inside OffsetDateTimeConversions calls
        // converter.convert(..., ZonedDateTime.class) (implementation detail inferred from the library).
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDateTime(isoWithOffset, mockConverter), "If the Converter returns null for the intermediate ZonedDateTime, a NullPointerException is expected");
    }
}