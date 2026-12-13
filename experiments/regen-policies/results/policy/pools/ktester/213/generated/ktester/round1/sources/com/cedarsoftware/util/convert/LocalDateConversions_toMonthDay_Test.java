package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.stream.Stream;
import java.sql.Timestamp;
import java.time.chrono.JapaneseDate;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toMonthDay_Test {

    /**
     * The Converter is a required argument for the method under test, but the implementation
     * does not use it.  A Mockito mock is sufficient.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple stub implementation used for the “non‑null converter” test case.
     */
//     private static final Converter STUB_CONVERTER = new Converter() {

//         @Override
//         public Object convert(Object o, Class<?> c) {
//             // conversion is irrelevant for this method
//             return null;
//         }
    };

    /**
     * A non‑null Converter instance used for the “non‑null converter” test case.
     * The real Converter can be instantiated with default options.
     */
//     private static final Converter NON_NULL_CONVERTER = new Converter(new ConverterOptions());

    /**
     * A non‑null Converter instance used for the “non‑null converter” test case.
     * The real Converter is not needed – any non‑null instance works because the
     * method ignores the argument.
     */
    private static final Converter DUMMY_CONVERTER = Mockito.mock(Converter.class);

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// regular valid conversions
        Arguments.of(LocalDate.of(2023, 5, 10), null, "--05-10", "Converts a proper LocalDate (2023‑05‑10) to MonthDay"), Arguments.of(LocalDate.of(2000, 2, 29), null, "--02-29", "Handles a leap‑year date (2000‑02‑29)"), // edge dates
        Arguments.of(LocalDate.of(1, 1, 1), null, "--01-01", "Earliest representable year (1‑01‑01)"), Arguments.of(LocalDate.of(9999, 12, 31), null, "--12-31", "Latest typical year (9999‑12‑31)"), // non‑null converter (real implementation, ignored by the method)
        Arguments.of(LocalDate.of(2023, 7, 15), DUMMY_CONVERTER, "--07-15", "Non‑null Converter implementation is ignored"));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// simple wrong type
        Arguments.of("2023-05-10", "String instead of LocalDate"), // other java.time types
        Arguments.of(LocalDateTime.of(2023, 5, 10, 12, 30), "LocalDateTime"), Arguments.of(LocalTime.of(12, 30), "LocalTime"), Arguments.of(Year.of(2023), "Year"), Arguments.of(YearMonth.of(2023, 5), "YearMonth"), Arguments.of(ZonedDateTime.now(), "ZonedDateTime"), Arguments.of(OffsetDateTime.now(), "OffsetDateTime"), Arguments.of(MonthDay.of(5, 10), "MonthDay (already a MonthDay)"), Arguments.of(JapaneseDate.from(LocalDate.of(2023, 5, 10)), "JapaneseDate (ChronoLocalDate)"), // util / sql types
        Arguments.of(new Date(), "java.util.Date"), Arguments.of(Timestamp.valueOf("2023-05-10 12:34:56"), "java.sql.Timestamp"), Arguments.of(Instant.now(), "java.time.Instant"), // generic collections
        Arguments.of(new LinkedHashMap<>(), "LinkedHashMap"));
    }

    @Test
    void toMonthDay_givenLocalDate_returnsCorrespondingMonthDay() {
        // given
        LocalDate source = LocalDate.of(2023, 5, 15);
        MonthDay expected = MonthDay.of(5, 15);
        // when
        MonthDay result = LocalDateConversions.toMonthDay(source, mockConverter);
        // then
        assertEquals(expected, result, "MonthDay should match the month and day of the source LocalDate");
    }

    @Test
    void toMonthDay_givenNull_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toMonthDay(source, mockConverter), "Calling toMonthDay with null should throw NullPointerException because MonthDay.from(null) is illegal");
    }

    @Test
    void toMonthDay_givenNonLocalDate_throwsClassCastException() {
        // given a String, not a LocalDate
        Object source = "2023-05-15";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toMonthDay(source, mockConverter), "Calling toMonthDay with a non‑LocalDate should result in a ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Valid conversion groups (including edge dates and non‑null converter)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validConversionProvider")
    void toMonthDay_validConversion(Object from, Converter converter, String expectedString, String description) {
        // when
        MonthDay result = LocalDateConversions.toMonthDay(from, converter);
        // then
        assertEquals(expectedString, result.toString(), () -> "Expected MonthDay string " + expectedString + " for case: " + description);
    }

    /* -------------------------------------------------------------
     *  Invalid type groups (ClassCastException expected)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidTypeProvider")
    void toMonthDay_invalidType(Object from, String description) {
        // when / then
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toMonthDay(from, mockConverter), () -> "Expected ClassCastException for case: " + description);
    }
}