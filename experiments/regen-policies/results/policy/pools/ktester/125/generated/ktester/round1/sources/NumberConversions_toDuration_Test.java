package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDuration_Test {

    /**
     * The Converter used by the tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC in long test suites.
        converter = null;
    }

    private static Stream<Arguments> provideBasicNumeric() {
        return Stream.of(Arguments.of(12345L, "PT12.345S", "Convert a Long value (12345) directly to a Duration of 12.345 seconds."), Arguments.of(100, "PT0.1S", "Convert an Integer value (100) to a Duration of 0.1 seconds."), Arguments.of(0, "PT0S", "Zero value should produce a zero‑length Duration."), // byte extremes
        Arguments.of(Byte.valueOf((byte) 127), "PT0.127S", "Maximum byte value (127) ms yields 0.127 seconds."), Arguments.of(Byte.valueOf((byte) -128), "PT-0.128S", "Minimum byte value (-128) ms yields a negative Duration of -0.128 seconds."), // short extremes
        Arguments.of(Short.valueOf((short) 32767), "PT32.767S", "Maximum short value (32767) ms converts to 32.767 seconds."), Arguments.of(Short.valueOf((short) -32768), "PT-32.768S", "Minimum short value (-32768) ms yields a negative Duration of -32.768 seconds."));
    }

    private static Stream<Arguments> provideStringNumeric() {
        return Stream.of(Arguments.of("2000", "PT2S", "String containing a decimal number should be parsed to long and converted to a 2‑second Duration."), Arguments.of("   3500   ", "PT3.5S", "String with surrounding whitespace should be trimmed, parsed, and converted to a 3.5‑second Duration."));
    }

    private static Stream<Arguments> provideBigNumbers() {
        return Stream.of(Arguments.of(new BigDecimal("5.9"), "PT5S", "BigDecimal is truncated to its long value (5) before creating a Duration of 5 seconds."), Arguments.of(new BigInteger("1234567890123"), "PT1234567890.123S", "BigInteger is converted to long (may overflow) and used as milliseconds; here it fits within long range."));
    }

    private static Stream<Arguments> provideDateAndTimestamp() {
        Date date = Date.from(Instant.parse("1970-01-01T00:00:05.000Z"));
        Timestamp ts = Timestamp.from(Instant.parse("1970-01-01T00:00:10.250Z"));
        return Stream.of(Arguments.of(date, "PT5S", "Date representing epoch + 5000 ms should produce a Duration of 5 seconds."), Arguments.of(ts, "PT10.25S", "Timestamp is converted to its millisecond epoch value and yields a 10.25‑second Duration."));
    }

    private static Stream<Arguments> provideTemporalObjects() {
        Instant instant = Instant.parse("1970-01-01T00:00:08Z");
        LocalDateTime ldt = LocalDateTime.parse("1970-01-01T00:00:02.250");
        ZonedDateTime zdt = ZonedDateTime.parse("1970-01-01T00:00:04.500+02:00");
        OffsetDateTime odt = OffsetDateTime.parse("1970-01-01T00:00:06.750-01:00");
        return Stream.of(Arguments.of(instant, "PT8S", "Instant representing epoch + 8000 ms converts directly to an 8‑second Duration."), Arguments.of(ldt, "PT2.25S", "LocalDateTime interpreted as milliseconds from epoch (2.250 s) yields a Duration of 2.25 seconds."), Arguments.of(zdt, "PT2.5S", "ZonedDateTime with +02:00 offset corresponds to 2500 ms UTC, resulting in a 2.5‑second Duration."), Arguments.of(odt, "PT7.75S", "OffsetDateTime adjusted to UTC yields 7750 ms, producing a Duration of 7.75 seconds."));
    }

    private static Stream<Arguments> provideCalendar() {
        GregorianCalendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(Instant.parse("1970-01-01T00:00:09.123Z")));
        return Stream.of(Arguments.of(cal, "PT9.123S", "Calendar set to epoch + 9123 ms converts to a Duration of 9.123 seconds."));
    }

    private static Stream<Arguments> provideFloatingPoints() {
        return Stream.of(Arguments.of(1234.567, "PT1.234S", "Double value is truncated to long (1234) milliseconds, resulting in a Duration of 1.234 seconds."), Arguments.of(0.999, "PT0S", "Double less than 1 ms truncates to 0, producing a zero‑length Duration."), Arguments.of(-2500.9, "PT-2.5S", "Negative double is truncated toward zero (-2500) and yields a negative Duration of -2.5 seconds."), Arguments.of(1000.0, "PT1S", "Scientific notation double (1000.0) converts to 1 second Duration."));
    }

    private static Stream<Arguments> provideAtomicTypes() {
        return Stream.of(Arguments.of(new AtomicLong(7500L), "PT7.5S", "AtomicLong holding 7500 ms is converted to a Duration of 7.5 seconds."), Arguments.of(new AtomicInteger(123), "PT0.123S", "AtomicInteger holding 123 ms yields a Duration of 0.123 seconds."), Arguments.of(new AtomicLong(-4500L), "PT-4.5S", "Negative AtomicLong value produces a negative Duration of -4.5 seconds."));
    }

    private static Stream<Arguments> provideOverflow() {
        return Stream.of(Arguments.of("9223372036854775807", "PT9223372036854775.807S", "Maximum long value (9,223,372,036,854,775,807) as milliseconds should be represented correctly in a Duration."), Arguments.of("-9223372036854775808", "PT-9223372036854775.808S", "Minimum long value should produce a negative Duration of the corresponding magnitude."));
    }

    private static Stream<Arguments> provideInvalidInputs() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Passing null as the source object should result in a NullPointerException from the underlying toLong conversion."), Arguments.of(true, IllegalArgumentException.class, "A Boolean value cannot be converted to a long; toLong should throw IllegalArgumentException."), // string parsing edge cases
        Arguments.of("", NumberFormatException.class, "Empty string cannot be parsed to a number; toLong throws NumberFormatException."), Arguments.of("   ", NumberFormatException.class, "String containing only whitespace is trimmed to empty and fails parsing."), Arguments.of("12abc34", NumberFormatException.class, "Non‑numeric characters cause parsing to fail."), Arguments.of("0xFF", NumberFormatException.class, "Hexadecimal notation is not supported by the default parser."));
    }

    @Test
    void toDuration_givenLong_returnsDurationOfMillis() {
        // GIVEN
        Long source = 1_234L;
        // WHEN
        Duration result = NumberConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofMillis(1_234L), result, "Duration should represent the same number of milliseconds as the source Long");
    }

    @Test
    void toDuration_givenStringNumber_returnsDurationOfMillis() {
        // GIVEN
        String source = "5678";
        // WHEN
        Duration result = NumberConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofMillis(5_678L), result, "String containing a numeric value should be converted to the corresponding Duration");
    }

    @Test
    void toDuration_givenNull_returnsZeroDuration() {
        // GIVEN
        Object source = null;
        // WHEN
        Duration result = NumberConversions.toDuration(source, converter);
        // THEN
        assertEquals(Duration.ofMillis(0L), result, "Null input should be treated as 0 milliseconds");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideBasicNumeric")
    void toDuration_basicNumeric(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideStringNumeric")
    void toDuration_stringNumeric(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideBigNumbers")
    void toDuration_bigNumbers(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideDateAndTimestamp")
    void toDuration_dateAndTimestamp(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideTemporalObjects")
    void toDuration_temporalObjects(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideCalendar")
    void toDuration_calendar(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideFloatingPoints")
    void toDuration_floatingPoints(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideAtomicTypes")
    void toDuration_atomicTypes(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideOverflow")
    void toDuration_overflow(Object from, String expectedIso, String description) {
        Duration expected = Duration.parse(expectedIso);
        Duration result = NumberConversions.toDuration(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideInvalidInputs")
    void toDuration_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDuration(from, converter), description);
    }

    @Test
    void toDuration_nullConverterWithValidSource() {
        // GIVEN
        Integer source = 2500;
        // WHEN
        Duration result = NumberConversions.toDuration(source, null);
        // THEN
        assertEquals(Duration.ofMillis(2500L), result, "When converter is null, the method should still convert a plain Integer (2500) to a 2.5‑second Duration.");
    }

    @Test
    void toDuration_customConverterReturnsSpecificValue() {
        // GIVEN
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        // Stub the generic convert method to return a specific long value.
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(42_000L);
        // WHEN
        Duration result = NumberConversions.toDuration(source, mockConverter);
        // THEN
        assertEquals(Duration.ofMillis(42_000L), result, "Custom Converter extracts the long value 42000 from a CustomNumber object; Duration should be 42 seconds.");
    }

    @Test
    void toDuration_customConverterThrowsException() {
        // GIVEN
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("conversion failed"));
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> NumberConversions.toDuration(source, mockConverter), "The provided Converter throws IllegalStateException during conversion; the exception should propagate out of toDuration.");
    }

    @Test
    void toDuration_customConverterReturnsNullLeadsToNPE() {
        // GIVEN
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        // Simulate a null return – the Converter contract expects a Long, so returning null will cause NPE later.
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> NumberConversions.toDuration(source, mockConverter), "Custom Converter returns null for the long value; the subsequent Duration.ofMillis(null) triggers NPE.");
    }
}