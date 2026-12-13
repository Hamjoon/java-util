package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toBigDecimal_Test {

    /**
     * shared Converter instance used by all test methods
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance – the default options are sufficient for the tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference (helps GC in larger test suites)
        converter = null;
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Integer input
        Arguments.of(42, BigDecimal.valueOf(42)), // String that represents an integer
        Arguments.of("2023", BigDecimal.valueOf(2023)), // Year instance
        Arguments.of(Year.of(1999), BigDecimal.valueOf(1999)), // Floating‑point number – truncated
        Arguments.of(7.8d, BigDecimal.valueOf(7)), // Null input – treated as 0
        Arguments.of(null, BigDecimal.ZERO), // Boolean values
        Arguments.of(Boolean.TRUE, BigDecimal.valueOf(1)), Arguments.of(Boolean.FALSE, BigDecimal.valueOf(0)), // Atomic wrappers
        Arguments.of(new AtomicInteger(123), BigDecimal.valueOf(123)), Arguments.of(new AtomicLong(456L), BigDecimal.valueOf(456)), Arguments.of(new AtomicBoolean(true), BigDecimal.valueOf(1)), // Numeric edge cases
        Arguments.of("-5", BigDecimal.valueOf(-5)), Arguments.of("2147483647", BigDecimal.valueOf(2147483647)), // Long.MAX_VALUE cast to int overflows to -1
        Arguments.of(9223372036854775807L, BigDecimal.valueOf(-1)), // String parsing edge cases
        Arguments.of("  42 ", BigDecimal.valueOf(42)), Arguments.of("+7", BigDecimal.valueOf(7)), Arguments.of("-12", BigDecimal.valueOf(-12)), // Other numeric types – truncates fractional part
        Arguments.of(new BigDecimal("123.45"), BigDecimal.valueOf(123)), // overflow to int
        Arguments.of(new BigInteger("9876543210"), BigDecimal.valueOf(1286608618)), Arguments.of((short) 9, BigDecimal.valueOf(9)), Arguments.of((byte) -3, BigDecimal.valueOf(-3)), // Map with YEAR key – the map conversion logic eventually calls toInt
        Arguments.of(createMapWithYear("2022"), BigDecimal.valueOf(2022)));
    }

    private static Map<String, Object> createMapWithYear(String value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(YEAR, value);
        return map;
    }

    private static Stream<Arguments> exceptionConversionsProvider() {
        return Stream.of(// Non‑numeric string
        Arguments.of("abc", IllegalArgumentException.class), // Unsupported object type
        Arguments.of(new Object(), IllegalArgumentException.class), // Parsing error exceptions
        Arguments.of("", IllegalArgumentException.class), Arguments.of("   ", IllegalArgumentException.class), Arguments.of("12.34", IllegalArgumentException.class), Arguments.of("0xFF", IllegalArgumentException.class));
    }

    @Test
    void toBigDecimal_fromYear_returnsYearValue() {
        Year year = Year.of(2023);
        BigDecimal result = YearConversions.toBigDecimal(year, converter);
        assertEquals(BigDecimal.valueOf(2023), result);
    }

    @Test
    void toBigDecimal_fromMapWithYearKey_returnsMappedValue() {
        Map<String, Object> map = new LinkedHashMap<>();
        // MapConversions.YEAR is the expected key name
        map.put(YEAR, "2022");
        BigDecimal result = YearConversions.toBigDecimal(map, converter);
        assertEquals(BigDecimal.valueOf(2022), result);
    }

    @Test
    void toBigDecimal_fromStringNumber_returnsParsedValue() {
        String source = "1999";
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(1999), result);
    }

    @Test
    void toBigDecimal_fromInteger_returnsSameValue() {
        Integer source = 123;
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(123), result);
    }

    @Test
    void toBigDecimal_fromNull_returnsZero() {
        BigDecimal result = YearConversions.toBigDecimal(null, converter);
        assertEquals(BigDecimal.ZERO, result);
    }

    @ParameterizedTest(name = "[{index}] toBigDecimal({0}) = {1}")
    @MethodSource("validConversionsProvider")
    void toBigDecimal_success(Object from, BigDecimal expected) {
        assertEquals(expected, YearConversions.toBigDecimal(from, converter));
    }

    @ParameterizedTest(name = "[{index}] toBigDecimal({0}) throws {1}")
    @MethodSource("exceptionConversionsProvider")
    void toBigDecimal_failure(Object from, Class<? extends Throwable> exceptionClass) {
        assertThrows(exceptionClass, () -> YearConversions.toBigDecimal(from, converter));
    }
}
