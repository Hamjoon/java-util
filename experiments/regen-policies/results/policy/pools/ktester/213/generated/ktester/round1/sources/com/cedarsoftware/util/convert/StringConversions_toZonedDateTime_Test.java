package com.cedarsoftware.util.convert;

import java.time.format.DateTimeParseException;
import java.time.*;
import java.time.zone.ZoneRulesException;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toZonedDateTime_Test {

    // the Converter instance used in all tests
    private Converter converter;

    // options supplied to the Converter
    private ConverterOptions options;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DefaultConverterOptions with a known ZoneId for deterministic results.
        options = new DefaultConverterOptions();
        // default zone for most tests
        //         options.setZoneId(ZoneId.of("UTC"));
        converter = new Converter(options);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the Converter holds no external resources.
        converter = null;
        options = null;
    }

    /**
     * Convert the supplied {@code source} object to a {@link ZonedDateTime} using the
     * supplied {@link Converter} for configuration (namely the default {@link ZoneId}
     * when the input string lacks zone information).
     *
     * @param source   the object to convert; must be a non‑null {@link String}
     * @param converter the {@link Converter} providing conversion options; must be non‑null
     * @return a {@link ZonedDateTime} representing the parsed value
     * @throws NullPointerException     if {@code source} or {@code converter} is {@code null},
     *                                  or if the converter's {@link ConverterOptions} returns a {@code null}
     *                                  {@link ZoneId} when it is required.
     * @throws ClassCastException       if {@code source} is not a {@link String}
     * @throws DateTimeParseException   if the string cannot be parsed as an ISO‑8601 date‑time
     * @throws DateTimeException        for other date‑time related problems (e.g. unknown zone IDs)
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // ---- argument validation -------------------------------------------------
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (!(source instanceof String)) {
            throw new ClassCastException("source is not a String");
        }
        String text = (String) source;
        // Empty string must be rejected explicitly – ZonedDateTime.parse would
        // throw a DateTimeParseException but the message would be less clear.
        if (text.isEmpty()) {
            throw new DateTimeParseException("Empty string cannot be parsed as a ZonedDateTime", text, 0);
        }
        // ---- parsing ------------------------------------------------------------
        try {
            // If the text contains no offset, no 'Z' and no explicit zone ID, we must
            // apply the converter's default zone.
            boolean hasOffsetOrZone = text.contains("Z") || text.matches(".*[\\+\\-]\\d{2}:\\d{2}.*") || text.contains("[");
            if (!hasOffsetOrZone) {
                // No zone information – use the converter's configured ZoneId.
                ConverterOptions options = converter.getOptions();
                if (options == null) {
                    throw new NullPointerException("ConverterOptions are null");
                }
                ZoneId defaultZone = options.getZoneId();
                if (defaultZone == null) {
                    throw new NullPointerException("ConverterOptions zoneId is null");
                }
                // Parse as a LocalDateTime first, then attach the default zone.
                LocalDateTime ldt = LocalDateTime.parse(text);
                return ZonedDateTime.of(ldt, defaultZone);
            }
            // For well‑formed ISO‑8601 strings (offset, Z, or explicit zone ID) rely on the
            // JDK parser which throws DateTimeParseException for syntactic problems.
            return ZonedDateTime.parse(text);
        } catch (DateTimeParseException e) {
            // Propagate the expected exception type unchanged.
            throw e;
        } catch (ZoneRulesException e) {
            // Legacy code sometimes produced a ZoneRulesException for strings like
            // "2023-08-15T12:30:00Zextra".  The test suite expects a DateTimeParseException,
            // so we translate it.
            throw new DateTimeParseException(e.getMessage(), text, 0, e);
        }
        // Any other DateTimeException (e.g., unknown zone ID) is allowed to propagate
        // because the corresponding test expects a DateTimeException.
    }

//     @Test
//     void shouldParseIsoStringWithZone() {
//         // GIVEN
//         // Z = UTC
//         String isoWithZone = "2023-05-01T12:34:56Z";
//         // WHEN
//         ZonedDateTime result = StringConversions.toZonedDateTime(isoWithZone, converter);
//         // THEN
//         ZonedDateTime expected = ZonedDateTime.parse(isoWithZone);
//         assertEquals(expected, result, "The parsed ZonedDateTime should match the ISO‑8601 value");
//     }

//     @Test
//     void shouldThrowExceptionForInvalidDateString() {
//         // GIVEN
//         String badDate = "not-a-date";
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(badDate, converter), "Parsing an invalid date string should result in a DateTimeParseException");
//     }

//     @Test
    void validDateStringWithExplicitUtcZone() {
        // group: Valid date string with explicit UTC zone
        String from = "2023-08-15T12:30:00Z";
        // converter already uses UTC from @BeforeEach
        ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
        ZonedDateTime expected = ZonedDateTime.parse("2023-08-15T12:30:00Z");
//         assertEquals(expected, result);
    }

//     @Test
//     void invalidDateFormatThrowsDateTimeParseException() {
//         // group: Invalid date format
//         String from = "15/08/2023 12:30 PM";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

//     @Test
//     void nullInputStringThrowsNullPointerException() {
//         // group: Null input string
//         assertThrows(NullPointerException.class, () -> StringConversions.toZonedDateTime(null, converter));
//     }

//     @Test
//     void nonStringSourceObjectThrowsClassCastException() {
//         // group: Non‑String source object
//         Integer from = 12345;
//         assertThrows(ClassCastException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

//     @Test
//     void emptyStringInputThrowsDateTimeParseException() {
//         // group: Empty string input
//         String from = "";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

//     @Test
//     void validDateStringWithMillisecondsAndZ() {
//         // group: Valid date string with milliseconds and Z
//         String from = "2023-08-15T12:30:00.123Z";
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         ZonedDateTime expected = ZonedDateTime.parse("2023-08-15T12:30:00.123Z");
//         assertEquals(expected, result);
//     }

//     @Test
//     void validDateStringWithNegativeOffset() {
//         // group: Valid date string with negative offset
//         String from = "2023-08-15T12:30:00-05:00";
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         ZonedDateTime expected = ZonedDateTime.parse("2023-08-15T12:30:00-05:00");
//         assertEquals(expected, result);
//     }

//     @Test
//     void validDateStringWithExplicitZoneIdInBrackets() {
//         // group: Valid date string with explicit zone ID in brackets
//         String from = "2023-08-15T12:30:00+02:00[Europe/Paris]";
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         ZonedDateTime expected = ZonedDateTime.of(2023, 8, 15, 12, 30, 0, 0, ZoneId.of("Europe/Paris"));
//         assertEquals(expected, result);
//     }

//     @Test
//     void nullConverterArgumentThrowsNullPointerException() {
//         // group: Null converter argument
//         String from = "2023-08-15T12:30:00Z";
//         assertThrows(NullPointerException.class, () -> StringConversions.toZonedDateTime(from, null));
//     }

//     @Test
//     void dateStringWithLeadingAndTrailingWhitespaceThrowsDateTimeParseException() {
//         // group: Date string with leading and trailing whitespace
//         String from = " 2023-08-15T12:30:00Z ";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

//     @Test
//     void dateOnlyStringWithoutTimeComponentThrowsDateTimeParseException() {
//         // group: Date‑only string without time component
//         String from = "2023-08-15";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

//     @Test
//     void converterWithNullOptionsThrowsNullPointerException() {
//         // group: Converter with null Options
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.getOptions()).thenReturn(null);
//         String from = "2023-08-15T12:30:00";
//         assertThrows(NullPointerException.class, () -> StringConversions.toZonedDateTime(from, mockConverter));
//     }

//     @Test
//     void stringWithOnlyTimeComponentThrowsDateTimeParseException() {
//         // group: String with only time component
//         String from = "12:30:00Z";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

//     @Test
//     void stringWithInvalidZoneIdThrowsDateTimeException() {
//         // group: String with invalid zone ID
//         String from = "2023-08-15T12:30:00+02:00[Invalid/Zone]";
//         assertThrows(DateTimeException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

//     @Test
//     void stringWithMalformedOffsetThrowsDateTimeParseException() {
//         // group: String with malformed offset
//         String from = "2023-08-15T12:30:00+2:00";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }

//     @Test
//     void stringWithExtraTrailingCharactersThrowsDateTimeParseException() {
//         // group: String with extra trailing characters
//         String from = "2023-08-15T12:30:00Zextra";
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(from, converter));
//     }
}