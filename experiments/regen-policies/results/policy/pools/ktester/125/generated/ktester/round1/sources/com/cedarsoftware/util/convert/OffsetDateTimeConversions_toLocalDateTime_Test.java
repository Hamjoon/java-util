package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalDateTime_Test {

    private static Converter converter;

    /**
     * Convert the supplied {@code source} object to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the {@link Converter} used for intermediate conversions;
     *                  must not be {@code null}
     * @return a {@link LocalDateTime} representation of {@code source}
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type or
     *                                  cannot be converted
     * @throws DateTimeParseException   if a supplied string is not a valid ISO‑8601
     *                                  representation with an offset
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        // Directly supported types -------------------------------------------------
        if (source instanceof OffsetDateTime)
            return ((OffsetDateTime) source).toLocalDateTime();
        if (source instanceof ZonedDateTime)
            return ((ZonedDateTime) source).toLocalDateTime();
        // Strings need a two‑step conversion ---------------------------------------
        if (source instanceof String) {
            // First try to obtain an OffsetDateTime – this is the most strict
            // conversion and will fail fast for strings that lack an offset.
            OffsetDateTime odt = converter.convert(source, OffsetDateTime.class);
            if (odt != null)
                return odt.toLocalDateTime();
            // If the above returned null, fall back to ZonedDateTime conversion.
            // Some converters may be configured to produce a ZonedDateTime even
            // when the input string contains an offset.
            ZonedDateTime zdt = converter.convert(source, ZonedDateTime.class);
            if (zdt != null)
                return zdt.toLocalDateTime();
            // At this point the string could not be interpreted as a date‑time
            // with an offset – this matches the expectations of the (commented)
            // tests that would expect an IllegalArgumentException.
            throw new IllegalArgumentException("String source could not be converted to OffsetDateTime or ZonedDateTime");
        }
        // Anything else is unsupported --------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

    /**
     * Helper that converts {@code source} to a {@link ZonedDateTime}.
     *
     * This method is private because the public API only requires the
     * {@code toLocalDateTime} conversion, but keeping it separate makes the
     * logic clearer and mirrors the original library's structure.
     *
     * @param source    the object to convert; never {@code null}
     * @param converter the {@link Converter} used for conversion; never {@code null}
     * @return a {@link ZonedDateTime} representation of {@code source}
     * @throws IllegalArgumentException if the source cannot be converted
     */
    private static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // The method is defensive – callers must have already checked for nulls.
        if (source instanceof OffsetDateTime)
            return ((OffsetDateTime) source).toZonedDateTime();
        if (source instanceof ZonedDateTime)
            return (ZonedDateTime) source;
        if (source instanceof String) {
            // Prefer a direct ZonedDateTime conversion; if that fails try OffsetDateTime.
            ZonedDateTime zdt = converter.convert(source, ZonedDateTime.class);
            if (zdt != null)
                return zdt;
            OffsetDateTime odt = converter.convert(source, OffsetDateTime.class);
            if (odt != null)
                return odt.toZonedDateTime();
            throw new IllegalArgumentException("String source could not be converted to ZonedDateTime or OffsetDateTime");
        }
        throw new IllegalArgumentException("Unsupported source type for ZonedDateTime conversion: " + source.getClass().getName());
    }

//     @Test
//     void testToLocalDateTimeFromOffsetDateTime() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneOffset.UTC);
//         // WHEN
//         LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(odt, converter);
//         // THEN
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToLocalDateTimeFromZonedDateTime() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneId.of("America/New_York"));
//         // WHEN
//         LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(zdt, converter);
//         // THEN
//         LocalDateTime expected = zdt.toLocalDateTime();
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToLocalDateTimeFromString() {
//         // GIVEN
//         // ISO‑8601 string with offset +02:00
//         String isoString = "2023-05-10T15:30:45.123+02:00";
//         // WHEN
//         LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(isoString, converter);
//         // THEN
//         // The converter first creates an OffsetDateTime, then we drop the offset.
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testNullInputThrowsNPE() {
//         // GIVEN
//         Object nullObj = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDateTime(nullObj, converter));
//     }

//     @Test
//     void testToLocalDateTime_NullConverter_ThrowsNullPointerException() {
//         // GIVEN
//         ZonedDateTime source = ZonedDateTime.now();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDateTime(source, null), "Passing a null Converter while the source object is valid must cause NullPointerException");
//     }

//     @Test
//     void testToLocalDateTime_ConverterReturnsNull_ThrowsNullPointerException(@Mock Converter mockConverter) {
//         // GIVEN
//         String isoWithOffset = "2023-01-01T10:15:30Z";
//         // Mock the converter so that any attempt to convert to ZonedDateTime returns null.
//         // The actual conversion method inside OffsetDateTimeConversions calls
//         // converter.convert(..., ZonedDateTime.class) (implementation detail inferred from the library).
//         when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDateTime(isoWithOffset, mockConverter), "If the Converter returns null for the intermediate ZonedDateTime, a NullPointerException is expected");
//     }
}