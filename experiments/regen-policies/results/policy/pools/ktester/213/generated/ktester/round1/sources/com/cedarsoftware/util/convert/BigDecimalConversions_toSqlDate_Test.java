package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Date;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;

class BigDecimalConversions_toSqlDate_Test {

    private Converter converter;

    /* -----------------------------------------------------------------
     *  Simple concrete implementation of the ConverterOptions interface
     * ----------------------------------------------------------------- */
    private static class TestConverterOptions implements ConverterOptions {

        private ZoneId zoneId;

        TestConverterOptions(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        @Override
        public ZoneId getZoneId() {
            return zoneId;
        }

//         @Override
//         public void setZoneId(ZoneId zoneId) {
//             this.zoneId = zoneId;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default system zone for the basic tests.
        converter = new Converter(new TestConverterOptions(ZoneId.systemDefault()));
    }

    /* -------------------------------------------------
     *  Helper to build a Converter with a specific ZoneId
     * ------------------------------------------------- */
    private static Converter converterWithZone(ZoneId zone) {
        // In a full test suite you would configure the Converter with the
        // desired ZoneId, but here we simply return a new instance using the
        // TestConverterOptions wrapper.
        return new Converter(new TestConverterOptions(zone));
    }

    /* -------------------------------------------------
     *  VALID CONVERSION TESTS (parameterised)
     * ------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// java.util.Date → sql.Date (UTC)
        Arguments.of(java.util.Date.from(Instant.parse("2023-03-15T10:30:00Z")), converterWithZone(ZoneId.of("UTC")), Date.valueOf(LocalDate.of(2023, 3, 15)), "java.util.Date with UTC zone"), // java.time.Instant → sql.Date (America/Los_Angeles, date shift)
        Arguments.of(Instant.parse("2023-03-15T02:00:00Z"), converterWithZone(ZoneId.of("America/Los_Angeles")), Date.valueOf(LocalDate.of(2023, 3, 14)), "Instant with America/Los_Angeles zone (date shift)"), // java.sql.Timestamp → sql.Date (Asia/Tokyo)
        Arguments.of(Timestamp.valueOf("2023-12-31 23:45:00"), converterWithZone(ZoneId.of("Asia/Tokyo")), Date.valueOf(LocalDate.of(2023, 12, 31)), "Timestamp with Asia/Tokyo zone"), // java.time.LocalDate → sql.Date (UTC)
        Arguments.of(LocalDate.of(2022, 5, 10), converterWithZone(ZoneId.of("UTC")), Date.valueOf(LocalDate.of(2022, 5, 10)), "LocalDate input"));
    }

    /* -------------------------------------------------
     *  ERROR HANDLING TESTS (parameterised)
     * ------------------------------------------------- */
//     private static Stream<Arguments> errorConversionProvider() {
//         return Stream.of(// null source object
//         Arguments.of(null, converterWithZone(ZoneId.of("UTC")), NullPointerException.class, "Null source should trigger NullPointerException"), // unsupported source type (Boolean)
//         Arguments.of(Boolean.TRUE, converterWithZone(ZoneId.of("UTC")), ConversionException.class, "Unsupported source type should raise ConversionException"), // null Converter
//         Arguments.of(java.util.Date.from(Instant.parse("2023-03-15T10:30:00Z")), null, NullPointerException.class, "Null converter should raise NullPointerException"), // Converter with null ZoneId (should result in NPE inside conversion)
//         Arguments.of(java.util.Date.from(Instant.parse("2023-03-15T10:30:00Z")), new Converter(new TestConverterOptions(null)), NullPointerException.class, "Converter with null ZoneId should raise NullPointerException"), // malformed String source
//         Arguments.of("not-a-date", converterWithZone(ZoneId.of("UTC")), ConversionException.class, "Non‑parseable String should raise ConversionException"), // ambiguous LocalDateTime during DST gap (America/New_York)
//         Arguments.of(LocalDateTime.of(2021, 3, 14, 2, 30), converterWithZone(ZoneId.of("America/New_York")), DateTimeException.class, "DST gap LocalDateTime should raise DateTimeException"));
//     }

    @Test
    void toSqlDate_fromUtilDate_returnsCorrectSqlDate() {
        // GIVEN
        LocalDate expectedLocalDate = LocalDate.of(2023, 3, 15);
        Instant instant = expectedLocalDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        java.util.Date utilDate = java.util.Date.from(instant);
        // WHEN
        java.util.Date result = BigDecimalConversions.toSqlDate(utilDate, converter);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof Date, "Result should be java.sql.Date");
        assertEquals(Date.valueOf(expectedLocalDate), result);
    }

    @Test
    void toSqlDate_fromLocalDateTime_returnsCorrectSqlDate() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 23, 45, 12);
        LocalDate expectedLocalDate = ldt.toLocalDate();
        // WHEN
        java.util.Date result = BigDecimalConversions.toSqlDate(ldt, converter);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof Date, "Result should be java.sql.Date");
        assertEquals(Date.valueOf(expectedLocalDate), result);
    }

    @Test
    void toSqlDate_fromNull_returnsNull() {
        // GIVEN
        Object from = null;
        // WHEN
        java.util.Date result = BigDecimalConversions.toSqlDate(from, converter);
        // THEN
        assertNull(result, "Converting a null source should return null");
    }

    @ParameterizedTest(name = "[{index}] Valid conversion – {3}")
    @MethodSource("validConversionProvider")
    void toSqlDate_validConversions(Object from, Converter conv, Date expected, String description) {
        // WHEN
        java.util.Date result = BigDecimalConversions.toSqlDate(from, conv);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof Date, "Result should be an instance of java.sql.Date");
        assertEquals(expected, result, "Converted date does not match expected value");
    }

    @ParameterizedTest(name = "[{index}] Error handling – {3}")
    @MethodSource("errorConversionProvider")
    void toSqlDate_errorScenarios(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigDecimalConversions.toSqlDate(from, conv), description);
    }
}