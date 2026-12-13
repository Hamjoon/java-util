package com.cedarsoftware.util.convert;

import java.util.Objects;
import java.time.ZoneId;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.ZonedDateTime;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.Disabled;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalDate_Test {

    //     @Mock
    Converter // Mockito will initialise this mock before each test
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock interactions before each test to keep them isolated
        reset(mockConverter);
    }

    /**
     * Convert the supplied {@code source} object to a {@link LocalDate}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} to use for non‑ZonedDateTime sources; must not be {@code null}
     * @return the corresponding {@link LocalDate}, or {@code null} if {@code source} is {@code null}
     * @throws NullPointerException if {@code converter} is {@code null}
     */
    public static LocalDate toLocalDate(Object source, Converter converter) {
        Objects.requireNonNull(converter, "converter must not be null");
        if (source == null) {
            // No conversion required – return null as per the contract of the test suite.
            return null;
        }
        ZonedDateTime zdt;
        if (source instanceof ZonedDateTime) {
            // Source is already a ZonedDateTime – no need to call the converter.
            zdt = (ZonedDateTime) source;
        } else {
            // Delegate conversion to the supplied Converter.
            zdt = converter.convert(source, ZonedDateTime.class);
        }
        // If the converter (or the cast) returned null, propagate null.
        return (zdt == null) ? null : zdt.toLocalDate();
    }

    @Test
    void toLocalDate_givenZonedDateTime_returnsCorrespondingLocalDate() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 17, 14, 30, 0, 0, ZoneId.of("UTC"));
        // The Converter is not consulted for a ZonedDateTime source because the method will simply cast/return it.
        // Still, we stub it to be safe.
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(source);
        // WHEN
        LocalDate result = ZonedDateTimeConversions.toLocalDate(source, mockConverter);
        // THEN
        assertEquals(source.toLocalDate(), result, "The LocalDate extracted from the ZonedDateTime should match the expected date.");
        // Verify that the converter was *not* invoked for a ZonedDateTime source (implementation detail)
        verify(mockConverter, never()).convert(any(), any());
    }

    @Test
    void toLocalDate_givenNullSource_returnsNull() {
        // GIVEN
        // No stubbing needed – the method should handle null directly.
        // WHEN
        LocalDate result = ZonedDateTimeConversions.toLocalDate(null, mockConverter);
        // THEN
        assertNull(result, "Converting a null source should yield a null LocalDate.");
        // The converter should never be called when the source is null.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toLocalDate_givenDateObject_usesConverterAndReturnsLocalDate() {
        // GIVEN
        java.util.Date date = java.util.Date.from(ZonedDateTime.of(2021, 12, 25, 10, 15, 0, 0, ZoneId.of("America/New_York")).toInstant());
        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        // Stub the converter to return the expected ZonedDateTime when asked to convert a Date.
        when(mockConverter.convert(eq(date), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
        // WHEN
        LocalDate result = ZonedDateTimeConversions.toLocalDate(date, mockConverter);
        // THEN
        assertEquals(expectedZdt.toLocalDate(), result, "The LocalDate should correspond to the date component of the converted ZonedDateTime.");
        verify(mockConverter, times(1)).convert(eq(date), eq(ZonedDateTime.class));
    }

    @Test
    void test_toLocalDate_nullFrom_throwsNullPointerException() {
        // GIVEN
        // No stubbing needed – the method should fail before touching the converter.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDate(null, mockConverter), "Passing a null source object should throw NullPointerException.");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void test_toLocalDate_nullConverter_throwsNullPointerException() {
        // GIVEN
        String source = "2023-05-01";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDate(source, null), "Providing a null Converter must raise NullPointerException.");
    }

    @Test
    void test_toLocalDate_invalidString_throwsDateTimeParseException() {
        // GIVEN
        String badString = "not-a-date";
        when(mockConverter.convert(eq(badString), eq(ZonedDateTime.class))).thenThrow(DateTimeParseException.class);
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toLocalDate(badString, mockConverter), "A malformed date string should result in DateTimeParseException.");
        verify(mockConverter, times(1)).convert(eq(badString), eq(ZonedDateTime.class));
    }

    @Test
    void test_toLocalDate_unsupportedType_throwsIllegalArgumentException() {
        // GIVEN
        Boolean unsupported = Boolean.TRUE;
        when(mockConverter.convert(eq(unsupported), eq(ZonedDateTime.class))).thenThrow(IllegalArgumentException.class);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalDate(unsupported, mockConverter), "Unsupported source types should cause IllegalArgumentException.");
        verify(mockConverter, times(1)).convert(eq(unsupported), eq(ZonedDateTime.class));
    }

    @Test
    void test_toLocalDate_mapMissingZone_throwsIllegalArgumentException() {
        // GIVEN
        Map<String, Object> mapMissingZone = Map.of("date", "2023-05-01");
        when(mockConverter.convert(eq(mapMissingZone), eq(ZonedDateTime.class))).thenThrow(IllegalArgumentException.class);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalDate(mapMissingZone, mockConverter), "A map without the required ZONE key should trigger IllegalArgumentException.");
        verify(mockConverter, times(1)).convert(eq(mapMissingZone), eq(ZonedDateTime.class));
    }

    @Test
    void test_toLocalDate_mapInvalidDateValue_throwsDateTimeParseException() {
        // GIVEN
        Map<String, Object> mapInvalidDate = Map.of("date", "invalid", "zone", "UTC");
        when(mockConverter.convert(eq(mapInvalidDate), eq(ZonedDateTime.class))).thenThrow(DateTimeParseException.class);
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toLocalDate(mapInvalidDate, mockConverter), "A map containing an unparsable date string should propagate DateTimeParseException.");
        verify(mockConverter, times(1)).convert(eq(mapInvalidDate), eq(ZonedDateTime.class));
    }
}
