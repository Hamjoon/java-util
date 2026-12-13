package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.CompactMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.Date;
import java.util.stream.Stream;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigDecimal_Test {

    /**
     * The Converter used for all test cases.
     */
    private static Converter converter;

    /**
     * Initialise the shared {@link Converter} once for the whole test suite.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> successfulConversionProvider() {
        // 2023‑01‑01T12:34:56.789Z
        Instant instant = Instant.ofEpochSecond(1672570496L, 789_000_000L);
        // Expected value – the library returns a scale of 9 (nanosecond precision)
        String expected = "1672570496.789000000";
        // ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
        // Map containing DATE, TIME, ZONE entries (the conversion path ends up at the same instant)
        CompactMap map = new CompactMap() {

            {
                put(MapConversions.DATE, LocalDate.of(2023, 1, 1));
                put(MapConversions.TIME, LocalTime.of(12, 34, 56, 789_000_000));
                put(MapConversions.ZONE, ZoneId.of("UTC"));
            }
        };
        return Stream.of(Arguments.of(zdt, converter, expected, "Convert ZonedDateTime in UTC"), Arguments.of(map, converter, expected, "Convert map with DATE, TIME, ZONE entries"));
    }

//     private static Stream<Arguments> exceptionConversionProvider() {
//         // Unsupported source type (Boolean)
//         Boolean unsupportedBoolean = Boolean.TRUE;
//         // Null converter
//         Long someMillis = 1_672_570_496_789L;
//         return Stream.of(Arguments.of(unsupportedBoolean, converter, ConversionException.class, "Unsupported source type Boolean should raise ConversionException"), Arguments.of(someMillis, null, NullPointerException.class, "Passing a null Converter must result in NullPointerException"));
//     }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to {@link BigDecimal}
     * by delegating to {@link InstantConversions#toBigDecimal(Instant, Converter)}.
     */
    @Test
    void toBigDecimal_fromZonedDateTime_matchesInstantConversion() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56.123456789Z");
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
        // WHEN
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(zdt, converter);
        // THEN
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, result, "Conversion of ZonedDateTime should produce the same BigDecimal as the underlying Instant");
    }

    /**
     * Verify that an {@link OffsetDateTime} is handled in the same way as a {@link ZonedDateTime}.
     */
    @Test
    void toBigDecimal_fromOffsetDateTime_matchesInstantConversion() {
        // GIVEN
        Instant instant = Instant.parse("2021-06-15T08:20:30.000000001Z");
        OffsetDateTime odt = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
        // WHEN
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(odt, converter);
        // THEN
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, result, "Conversion of OffsetDateTime should produce the same BigDecimal as the underlying Instant");
    }

    /**
     * Verify that a {@link java.util.Date} (which is convertible to {@link Instant})
     * yields the correct {@link BigDecimal}.
     */
    @Test
    void toBigDecimal_fromDate_matchesInstantConversion() {
        // GIVEN
        Instant instant = Instant.parse("2020-12-31T23:59:59.999999999Z");
        Date date = Date.from(instant);
        // WHEN
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(date, converter);
        // THEN
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, result, "Conversion of java.util.Date should produce the same BigDecimal as the underlying Instant");
    }

    /**
     * Verify that a {@code null} source returns {@code null}.
     * The contract of {@link Converter} states that a null source yields null for object
     * return types, and {@link ZonedDateTimeConversions#toBigDecimal} follows that rule.
     */
    @Test
    void toBigDecimal_nullInput_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(source, converter);
        // THEN
        assertNull(result, "Converting a null source should return null");
    }

    /**
     * Verify that an unsupported source type (e.g., an arbitrary {@link Integer})
     * results in a {@link IllegalArgumentException} (or a subclass thereof) being thrown.
     * The exact exception type is defined by {@link ZonedDateTimeConversions#toInstant},
     * which this method delegates to.
     */
    @Test
    void toBigDecimal_unsupportedSource_throwsException() {
        // GIVEN
        Integer unsupported = 42;
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> ZonedDateTimeConversions.toBigDecimal(unsupported, converter), "Converting an unsupported type should throw a runtime exception");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulConversionProvider")
    void toBigDecimal_successfulConversions(Object from, Converter conv, String expectedDecimalString, String description) {
        // WHEN
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(from, conv);
        // THEN
        assertNotNull(result, "Result must not be null for successful conversion");
        assertEquals(new BigDecimal(expectedDecimalString), result, "Conversion result does not match expected decimal value");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionConversionProvider")
    void toBigDecimal_exceptionScenarios(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toBigDecimal(from, conv), description);
    }

    /**
     * Verify that a {@code null} source results in a {@link NullPointerException}
     * (the current implementation throws NPE when the source is null).
     */
    @Test
    void toBigDecimal_nullInput_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toBigDecimal(source, converter), "Converting a null source should throw NullPointerException");
    }
}