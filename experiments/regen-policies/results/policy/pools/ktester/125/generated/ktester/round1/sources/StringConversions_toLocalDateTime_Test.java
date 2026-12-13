package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocalDateTime_Test {

    /**
     * The Converter instance used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Converter for every test – the default options are sufficient.
        // Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC in long test suites.
        converter = null;
    }

    /**
     * Supplies all test cases described in the JSON specification.
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the source object</li>
     *   <li>a {@link Converter} (or {@code null})</li>
     *   <li>the expected {@link LocalDateTime} result (or {@code null})</li>
     *   <li>the expected exception type (or {@code null} if no exception)</li>
     *   <li>a textual description for the test name</li>
     * </ul>
     */
//     private static Stream<Arguments> provideToLocalDateTimeCases() {
//         // Helper converter used for the majority of cases
//         Converter defaultConv = new Converter(new ConverterOptions());
//         // ------------------------------------------------------------------
//         // 1. ZonedDateTime Input
//         // ------------------------------------------------------------------
//         ZonedDateTime zdtUtc = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneId.of("UTC"));
//         LocalDateTime ldtFromZdt = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
//         // ------------------------------------------------------------------
//         // 2. OffsetDateTime Input
//         // ------------------------------------------------------------------
//         OffsetDateTime odt = OffsetDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneOffset.ofHours(2));
//         // ------------------------------------------------------------------
//         // 3. LocalDateTime Input
//         // ------------------------------------------------------------------
//         LocalDateTime plainLdt = LocalDateTime.of(2023, 8, 15, 12, 34, 56);
//         // ------------------------------------------------------------------
//         // 4. java.util.Date Input (UTC)
//         // ------------------------------------------------------------------
//         Date dateUtc = Date.from(Instant.parse("2023-08-15T12:34:56Z"));
//         // ------------------------------------------------------------------
//         // 5. ISO‑8601 String with Zone (full format)
//         // ------------------------------------------------------------------
//         String isoWithZone = "2023-08-15T12:34:56+02:00[Europe/Paris]";
//         // ------------------------------------------------------------------
//         // 6. ISO‑8601 String without Zone
//         // ------------------------------------------------------------------
//         String isoNoZone = "2023-08-15T12:34:56";
//         // ------------------------------------------------------------------
//         // 7. Epoch Milliseconds (Long)
//         // ------------------------------------------------------------------
//         // corresponds to 2023-08-15T12:34:56Z
//         long epochMillis = 1692108896000L;
//         // ------------------------------------------------------------------
//         // 8. Calendar Input (UTC)
//         // ------------------------------------------------------------------
//         Calendar calUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calUtc.set(2023, Calendar.AUGUST, 15, 12, 34, 56);
//         calUtc.set(Calendar.MILLISECOND, 0);
//         // ------------------------------------------------------------------
//         // 9. SQL Timestamp Input
//         // ------------------------------------------------------------------
//         java.sql.Timestamp ts = java.sql.Timestamp.valueOf("2023-08-15 12:34:56");
//         // ------------------------------------------------------------------
//         // 10. Unsupported Type Returns Null
//         // ------------------------------------------------------------------
//         Boolean unsupported = Boolean.TRUE;
//         // ------------------------------------------------------------------
//         // 11. DST Transition – Ambiguous Local Time
//         // ------------------------------------------------------------------
//         ZonedDateTime dstAmbiguous = ZonedDateTime.of(2021, 11, 7, 1, 30, 0, 0, ZoneId.of("America/New_York"));
//         // ------------------------------------------------------------------
//         // 12. Maximum Supported Year
//         // ------------------------------------------------------------------
//         String maxYearString = "9999-12-31T23:59:59";
//         // ------------------------------------------------------------------
//         // 13-15. Malformed ISO Strings – expect DateTimeParseException
//         // ------------------------------------------------------------------
//         String invalidMonth = "2023-13-01T00:00:00";
//         String invalidDay = "2023-02-30T12:00:00";
//         String wrongFormat = "2023/08/15 12:34:56";
//         // ------------------------------------------------------------------
//         // 16. Invalid Zone ID in String – expect DateTimeException
//         // ------------------------------------------------------------------
//         String invalidZone = "2023-08-15T12:34:56[Invalid/Zone]";
//         // ------------------------------------------------------------------
//         // 17. Non‑date String Input – expect DateTimeParseException
//         // ------------------------------------------------------------------
//         String nonDate = "not-a-date";
//         // ------------------------------------------------------------------
//         // 18. Invalid Epoch Milliseconds – Overflow – expect DateTimeException
//         // ------------------------------------------------------------------
//         long overflowEpoch = Long.MAX_VALUE;
//         // ------------------------------------------------------------------
//         // 20. Unsupported Numeric Type – BigInteger – expect DateTimeException
//         // ------------------------------------------------------------------
//         BigInteger bigInt = new BigInteger("12345678901234567890");
//         return Stream.of(// ZonedDateTime Input
//         Arguments.of(zdtUtc, defaultConv, ldtFromZdt, null, "ZonedDateTime with UTC should yield its local date‑time part"), // OffsetDateTime Input
//         Arguments.of(odt, defaultConv, ldtFromZdt, null, "OffsetDateTime should be converted via its offset to the same local date‑time"), // LocalDateTime Input
//         Arguments.of(plainLdt, defaultConv, plainLdt, null, "Plain LocalDateTime should be returned unchanged"), // java.util.Date Input (UTC)
//         Arguments.of(dateUtc, defaultConv, ldtFromZdt, null, "java.util.Date interpreted as UTC instant should map to matching LocalDateTime"), // ISO‑8601 String with Zone
//         Arguments.of(isoWithZone, defaultConv, ldtFromZdt, null, "Full ISO‑8601 string with offset and zone ID should be parsed correctly"), // ISO‑8601 String without Zone
//         Arguments.of(isoNoZone, defaultConv, ldtFromZdt, null, "Plain ISO‑8601 local date‑time string should be parsed directly"), // Epoch Milliseconds (Long)
//         Arguments.of(epochMillis, defaultConv, ldtFromZdt, null, "Epoch milliseconds should be converted to the corresponding LocalDateTime"), // Calendar Input (UTC)
//         Arguments.of(calUtc, defaultConv, ldtFromZdt, null, "Calendar set to UTC should yield the same LocalDateTime as the represented instant"), // SQL Timestamp Input
//         Arguments.of(ts, defaultConv, ldtFromZdt, null, "SQL Timestamp should be converted to the matching LocalDateTime"), // Unsupported Type Returns Null
//         Arguments.of(unsupported, defaultConv, null, null, "Unsupported source type should result in null"), // DST Transition – Ambiguous Local Time
//         Arguments.of(dstAmbiguous, defaultConv, LocalDateTime.of(2021, 11, 7, 1, 30, 0), null, "Ambiguous wall‑clock time on DST fall‑back should preserve the local fields"), // Maximum Supported Year
//         Arguments.of(maxYearString, defaultConv, LocalDateTime.of(9999, 12, 31, 23, 59, 59), null, "Upper boundary year 9999 should be parsed without overflow"), // Malformed ISO String – Invalid Month
//         Arguments.of(invalidMonth, defaultConv, null, DateTimeParseException.class, "Month value 13 should trigger DateTimeParseException"), // Malformed ISO String – Invalid Day
//         Arguments.of(invalidDay, defaultConv, null, DateTimeParseException.class, "February 30th should trigger DateTimeParseException"), // Malformed ISO String – Wrong Format
//         Arguments.of(wrongFormat, defaultConv, null, DateTimeParseException.class, "Non‑ISO format should trigger DateTimeParseException"), // Invalid Zone ID in String
//         Arguments.of(invalidZone, defaultConv, null, DateTimeException.class, "Invalid zone ID should trigger DateTimeException"), // Non‑date String Input
//         Arguments.of(nonDate, defaultConv, null, DateTimeParseException.class, "Arbitrary non‑date text should trigger DateTimeParseException"), // Invalid Epoch Milliseconds – Overflow
//         Arguments.of(overflowEpoch, defaultConv, null, DateTimeException.class, "Overflow epoch milliseconds should trigger DateTimeException"), // Null Converter Argument
//         Arguments.of(zdtUtc, null, null, NullPointerException.class, "Passing a null Converter should result in NullPointerException"), // Unsupported Numeric Type – BigInteger
//         Arguments.of(bigInt, defaultConv, null, DateTimeException.class, "BigInteger epoch value out of range should trigger DateTimeException"));
//     }

    @Test
    @DisplayName("toLocalDateTime returns null when source is null")
    void toLocalDateTime_NullInput_ReturnsNull() {
        // given
        Object source = null;
        // when
        LocalDateTime result = StringConversions.toLocalDateTime(source, converter);
        // then
        assertNull(result, "Converting a null source should return null");
    }

    @Test
    @DisplayName("toLocalDateTime correctly converts an ISO‑8601 string with zone")
    void toLocalDateTime_IsoStringWithZone_ConvertsToLocalDateTime() {
        // given
        String isoString = "2023-07-15T12:30:45+02:00";
        // Expected LocalDateTime is the same instant but without the offset.
        LocalDateTime expected = LocalDateTime.of(2023, 7, 15, 12, 30, 45);
        // when
        LocalDateTime actual = StringConversions.toLocalDateTime(isoString, converter);
        // then
        assertEquals(expected, actual, "The LocalDateTime extracted from the ZonedDateTime should match the expected value");
    }

    @Test
    @DisplayName("toLocalDateTime converts a java.util.Date correctly")
    void toLocalDateTime_Date_ConvertsToLocalDateTime() {
        // given
        Instant instant = Instant.parse("2021-12-31T23:59:59Z");
        Date date = Date.from(instant);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        // when
        LocalDateTime actual = StringConversions.toLocalDateTime(date, converter);
        // then
        assertEquals(expected, actual, "A java.util.Date should be converted to the equivalent LocalDateTime in the default zone");
    }

    @Test
    @DisplayName("toLocalDateTime converts a java.time.ZonedDateTime preserving the local part")
    void toLocalDateTime_ZonedDateTime_ExtractsLocalDateTime() {
        // given
        ZonedDateTime zdt = ZonedDateTime.of(1999, 5, 20, 14, 45, 30, 0, ZoneId.of("America/New_York"));
        LocalDateTime expected = zdt.toLocalDateTime();
        // when
        LocalDateTime actual = StringConversions.toLocalDateTime(zdt, converter);
        // then
        assertEquals(expected, actual, "The method should return the local date‑time component of the supplied ZonedDateTime");
    }

    @Test
    @DisplayName("toLocalDateTime converts a java.time.LocalDateTime (treated as already local)")
    void toLocalDateTime_LocalDateTime_ReturnsSameInstance() {
        // given
        LocalDateTime source = LocalDateTime.of(2000, 1, 1, 0, 0, 0);
        // when
        LocalDateTime result = StringConversions.toLocalDateTime(source, converter);
        // then
        assertEquals(source, result, "When the source is already a LocalDateTime the conversion should return an equal value");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideToLocalDateTimeCases")
    void toLocalDateTime_VariousInputs(Object from, Converter conv, Object expectedResult, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // Expect an exception – the converter (or the from object) should trigger it.
            assertThrows(expectedException, () -> StringConversions.toLocalDateTime(from, conv), description);
        } else {
            // Normal conversion – compare the resulting LocalDateTime (or null).
            LocalDateTime actual = StringConversions.toLocalDateTime(from, conv);
            if (expectedResult == null) {
                assertNull(actual, description);
            } else {
                assertEquals(expectedResult, actual, description);
            }
        }
    }
}