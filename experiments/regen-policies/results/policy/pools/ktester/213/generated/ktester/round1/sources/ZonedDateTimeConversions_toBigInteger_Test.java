package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.time.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigInteger_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use default options – the constructor populates the built‑in conversion map.
        // ConverterOptions provides the default configuration.
        // Since ConverterOptions is abstract, instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        // Force deterministic zone handling for tests that rely on the system default zone.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    /**
     * Helper that asserts the two conversion paths produce the same {@link BigInteger}.
     */
    private void assertSameBigInteger(Object source) {
        BigInteger expected = converter.convert(source, BigInteger.class);
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(source, converter);
        assertEquals(expected, actual, () -> "BigInteger conversion mismatch for source type: " + source.getClass());
    }

    /**
     * Asserts that the conversion performed by {@code ZonedDateTimeConversions} matches the
     *  expected {@link BigInteger} value.
     */
    private void assertBigIntegerEquals(Object source, BigInteger expected) {
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(source, converter);
        assertEquals(expected, actual, () -> "Unexpected BigInteger for source [" + source + "] of type " + (source == null ? "null" : source.getClass()));
    }

    private static Stream<Arguments> instantSourceProvider() {
        Instant instant = Instant.parse("2023-01-15T12:34:56Z");
        long epochMilli = 1673780096000L;
        return Stream.of(Arguments.of(BigInteger.valueOf(1673780096L), instant), // UTC = 10:34:56
        Arguments.of(BigInteger.valueOf(1673780096L), Date.from(instant)), // UTC = 17:34:56
        Arguments.of(BigInteger.valueOf(1673780096L), Timestamp.valueOf("2023-01-15 12:34:56")), Arguments.of(BigInteger.valueOf(1673772896L), ZonedDateTime.parse("2023-01-15T12:34:56+02:00[Europe/Paris]")), Arguments.of(BigInteger.valueOf(1673802496L), OffsetDateTime.parse("2023-01-15T12:34:56-05:00")), Arguments.of(BigInteger.valueOf(1673780096L), epochMilli), Arguments.of(BigInteger.valueOf(1673780096L), "2023-01-15T12:34:56Z"));
    }

    private static Stream<Arguments> additionalTemporalProvider() {
        // Calendar in UTC – 2023-01-15T12:34:56Z
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.JANUARY, 15, 12, 34, 56);
        utcCal.set(Calendar.MILLISECOND, 0);
        // Calendar in America/New_York – local time 2023-01-15T12:34:56 (UTC‑5)
        Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        nyCal.set(2023, Calendar.JANUARY, 15, 12, 34, 56);
        nyCal.set(Calendar.MILLISECOND, 0);
        // YearMonth – interpreted as first day of month at start of day UTC
        YearMonth ym = YearMonth.of(2023, 1);
        // Year – interpreted as first day of year at start of day UTC
        Year yr = Year.of(2023);
        return Stream.of(// 2023‑01‑15T12:34:56Z
        Arguments.of(BigInteger.valueOf(1673780096L), utcCal), Arguments.of(BigInteger.valueOf(1673802496L), nyCal), Arguments.of(BigInteger.valueOf(1672531200L), ym), Arguments.of(BigInteger.valueOf(1672531200L), yr));
    }

    @Test
    void toBigInteger_givenZonedDateTime_returnsCorrectValue() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 123_456_789, ZoneId.of("UTC"));
        assertSameBigInteger(zdt);
    }

    @Test
    void toBigInteger_givenOffsetDateTime_returnsCorrectValue() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 987_654_321, ZoneOffset.ofHours(-5));
        assertSameBigInteger(odt);
    }

    @Test
    void toBigInteger_givenInstant_returnsCorrectValue() {
        Instant instant = Instant.now();
        assertSameBigInteger(instant);
    }

    @Test
    void toBigInteger_givenLocalDateTime_assumesSystemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 17, 12, 34, 56, 0);
        assertSameBigInteger(ldt);
    }

    @Test
    void toBigInteger_givenDate_returnsCorrectValue() {
        // current instant
        Date date = new Date();
        assertSameBigInteger(date);
    }

    @Test
    void toBigInteger_givenLongEpochMilli_returnsCorrectValue() {
        long epochMilli = System.currentTimeMillis();
        assertSameBigInteger(epochMilli);
    }

    @Test
    void toBigInteger_givenStringRepresentingNumber_returnsCorrectValue() {
        // a plausible epoch‑millis value
        String numericString = "1622547800123";
        assertSameBigInteger(numericString);
    }

    @Test
    void toBigInteger_givenNull_returnsNull() {
        assertNull(ZonedDateTimeConversions.toBigInteger(null, converter), "Conversion of null should yield null");
    }

    @ParameterizedTest(name = "[{index}] source={0}")
    @MethodSource("instantSourceProvider")
    void toBigInteger_givenVariousInstantSources_returnsExpected(BigInteger expected, Object source) {
        // The method under test returns epoch seconds as a BigInteger.
        assertBigIntegerEquals(source, expected);
    }

    @Test
    void toBigInteger_givenCustomConverter_parsesCustomPattern() {
        // Source string using a custom pattern "yyyy-MM-dd HH:mm:ss"
        String source = "2023-01-15 12:34:56";
        // Mock Converter – only the conversion to Instant is needed.
        Converter mockConverter = mock(Converter.class);
        Instant expectedInstant = LocalDateTime.parse(source, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).atZone(ZoneOffset.UTC).toInstant();
        // When the mock is asked to convert the source to an Instant, return the parsed value.
        when(mockConverter.convert(eq(source), eq(Instant.class))).thenReturn(expectedInstant);
        // The mock should also be able to convert the resulting Instant to BigInteger via the real logic.
        // Delegate that call to the real Converter to keep the test focused on the custom parsing.
        when(mockConverter.convert(eq(expectedInstant), eq(BigInteger.class))).thenCallRealMethod();
        // Expected BigInteger is the epoch‑seconds of the parsed instant.
        BigInteger expected = BigInteger.valueOf(expectedInstant.getEpochSecond());
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(source, mockConverter);
        assertEquals(expected, actual, "Custom converter should produce the correct BigInteger");
    }

    @Test
    void toBigInteger_givenNullSource_returnsNull() {
        assertNull(ZonedDateTimeConversions.toBigInteger(null, converter), "Conversion of null should yield null");
    }

    @Test
    void toBigInteger_givenEmptyString_throwsDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toBigInteger("", converter), "Empty string cannot be parsed to an Instant");
    }

    @Test
    void toBigInteger_givenUnsupportedObject_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toBigInteger(unsupported, converter), "Unsupported object type should cause IllegalArgumentException");
    }

    @Test
    void toBigInteger_givenCollection_throwsClassCastException() {
        List<Integer> list = List.of(1, 2, 3);
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toBigInteger(list, converter), "Collection cannot be converted to an Instant");
    }

    @ParameterizedTest(name = "[{index}] source={0}")
    @MethodSource("additionalTemporalProvider")
    void toBigInteger_givenAdditionalTemporalTypes_returnsExpected(BigInteger expected, Object source) {
        assertBigIntegerEquals(source, expected);
    }

    @Test
    void toBigInteger_givenMalformedIsoString_throwsDateTimeParseException() {
        String malformed = "2023-13-40T25:61:61Z";
        assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toBigInteger(malformed, converter));
    }

    @Test
    void toBigInteger_givenNonDateString_throwsDateTimeParseException() {
        String notADate = "not-a-date";
        assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toBigInteger(notADate, converter));
    }

    @Test
    void toBigInteger_givenFloat_throwsIllegalArgumentException() {
        Float f = 12345.67f;
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toBigInteger(f, converter));
    }

    @Test
    void toBigInteger_givenBigDecimal_throwsIllegalArgumentException() {
        BigDecimal bd = new BigDecimal("1673780096000");
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toBigInteger(bd, converter));
    }

    @Test
    void toBigInteger_givenBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toBigInteger(true, converter));
    }

    @Test
    void toBigInteger_givenCharArray_throwsIllegalArgumentException() {
        char[] chars = { '2', '0', '2', '3' };
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toBigInteger(chars, converter));
    }

    @Test
    void toBigInteger_whenConverterThrowsRuntimeException_propagatesException() {
        String source = "2023-01-15 12:34:56";
        Converter mock = mock(Converter.class);
        when(mock.convert(eq(source), eq(Instant.class))).thenThrow(new RuntimeException("conversion failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ZonedDateTimeConversions.toBigInteger(source, mock));
        assertEquals("conversion failed", ex.getMessage());
    }

    @Test
    void toBigInteger_givenOptionalEmpty_throwsNullPointerException() {
        Optional<Object> empty = Optional.empty();
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toBigInteger(empty, converter));
    }
}
