package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalDate_Test {

    /**
     * The shared Converter used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the no‑arg constructor which supplies default options.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Provider for null‑source and null‑converter cases.
     */
    private static Stream<Arguments> nullArgumentProvider() {
        // The provider is executed before @BeforeAll, so we create a Converter here using the default constructor.
//         Converter tempConverter = new Converter();
        return Stream.of(Arguments.of(null, tempConverter, NullPointerException.class, "null source object"), Arguments.of(LocalDate.of(2023, 5, 17), null, NullPointerException.class, "null converter"));
    }

    /**
     * Provider for unsupported source types that should trigger IllegalArgumentException.
     */
    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean source"), Arguments.of(Integer.valueOf(12345), IllegalArgumentException.class, "Integer source"), Arguments.of(Double.valueOf(12345.67), IllegalArgumentException.class, "Double source"), Arguments.of(LocalTime.of(12, 34, 56), IllegalArgumentException.class, "LocalTime source"), Arguments.of(YearMonth.of(2023, 5), IllegalArgumentException.class, "YearMonth source"), Arguments.of(java.sql.Date.valueOf("2023-05-17"), IllegalArgumentException.class, "java.sql.Date source"));
    }

    /**
     * Provider for malformed date strings that should cause DateTimeParseException.
     */
    private static Stream<Arguments> malformedStringProvider() {
        return Stream.of(Arguments.of("2023/05/17", DateTimeParseException.class, "Slash‑separated format"), Arguments.of("", DateTimeParseException.class, "Empty string"), Arguments.of("not-a-date", DateTimeParseException.class, "Non‑date text"));
    }

    /**
     * Provider for valid string conversion (already covered in template) – kept for completeness.
     */
    private static Stream<Arguments> validStringProvider() {
        return Stream.of(Arguments.of("2023-05-17", LocalDate.of(2023, 5, 17)));
    }

    /**
     * Provider for epoch‑millisecond {@code Long} values – also covered in the template but added here for completeness.
     */
    private static Stream<Arguments> epochMilliProvider() {
        LocalDate date = LocalDate.of(2023, 5, 17);
        long epochMilli = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return Stream.of(Arguments.of(Long.valueOf(epochMilli), date));
    }

    @Test
    void shouldConvertLocalDateToLocalDate() {
        // GIVEN
        LocalDate source = LocalDate.of(2023, Month.MAY, 17);
        // WHEN
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        // THEN
        assertEquals(source, result, "LocalDate should be returned unchanged");
    }

    @Test
    void shouldConvertLocalDateTimeToLocalDate() {
        // GIVEN
        LocalDateTime source = LocalDateTime.of(2023, Month.MAY, 17, 15, 30, 45);
        LocalDate expected = source.toLocalDate();
        // WHEN
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertZonedDateTimeToLocalDate() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 17, 8, 0, 0, 0, ZoneId.of("UTC"));
        LocalDate expected = source.toLocalDate();
        // WHEN
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertDateToLocalDate() {
        // GIVEN
        LocalDate expected = LocalDate.of(2023, Month.MAY, 17);
        ZonedDateTime zdt = expected.atStartOfDay(ZoneId.systemDefault());
        Date source = Date.from(zdt.toInstant());
        // WHEN
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertSqlTimestampToLocalDate() {
        // GIVEN
        LocalDate expected = LocalDate.of(2023, Month.MAY, 17);
        ZonedDateTime zdt = expected.atStartOfDay(ZoneId.systemDefault());
        Timestamp source = Timestamp.from(zdt.toInstant());
        // WHEN
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertInstantToLocalDate() {
        // GIVEN
        LocalDate expected = LocalDate.of(2023, Month.MAY, 17);
        Instant source = expected.atStartOfDay(ZoneId.systemDefault()).toInstant();
        // WHEN
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertCalendarToLocalDate() {
        // GIVEN
        LocalDate expected = LocalDate.of(2023, Month.MAY, 17);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault().getId()));
        cal.set(2023, Calendar.MAY, 17, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // WHEN
        LocalDate result = DoubleConversions.toLocalDate(cal, converter);
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullArgumentProvider")
    void shouldThrowWhenNullArguments(Object source, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> DoubleConversions.toLocalDate(source, conv), "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedTypeProvider")
    void shouldThrowIllegalArgumentForUnsupportedTypes(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> DoubleConversions.toLocalDate(source, converter), "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("malformedStringProvider")
    void shouldThrowDateTimeParseExceptionForInvalidStrings(String source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> DoubleConversions.toLocalDate(source, converter), "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    @ParameterizedTest(name = "Valid string \"{0}\" should be parsed to {1}")
    @MethodSource("validStringProvider")
    void shouldParseValidIsoString(String source, LocalDate expected) {
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "Long epoch millis {0} should convert to {1}")
    @MethodSource("epochMilliProvider")
    void shouldConvertLongEpochMillis(Long source, LocalDate expected) {
        LocalDate result = DoubleConversions.toLocalDate(source, converter);
        assertEquals(expected, result);
    }
}