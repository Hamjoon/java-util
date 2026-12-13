package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class YearConversions_toDouble_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options provides the standard configuration needed
        // for the primitive and java.time conversions exercised in these tests.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> directDelegationCases() {
        return Stream.of(// Year instance
        arguments(Year.of(2023), 2023.0, null), // Integer
        arguments(Integer.valueOf(1999), 1999.0, null), // Long within int range
        arguments(Long.valueOf(2015L), 2015.0, null), // Numeric String
        arguments("2005", 2005.0, null), // Non‑numeric String
        arguments("not-a-number", null, NumberFormatException.class), // Null source
        arguments(null, null, NullPointerException.class), // Map with YEAR key → Year
        arguments(Map.of(MapConversions.YEAR, Year.of(2020)), 2020.0, null), // Map with YEAR key → Integer
        arguments(Map.of(MapConversions.YEAR, Integer.valueOf(2010)), 2010.0, null), // Map without YEAR key
        arguments(Map.of("otherKey", 1234), null, IllegalArgumentException.class), // BigDecimal representing an integer
        arguments(new BigDecimal("1995"), 1995.0, null), // Boolean true / false
        arguments(Boolean.TRUE, 1.0, null), arguments(Boolean.FALSE, 0.0, null));
    }

    private static Stream<Arguments> extendedCoverageCases() {
        return Stream.of(// Double (fractional part truncated)
        arguments(Double.valueOf(2022.9), 2022.0, null), // Float (fractional part truncated)
        arguments(Float.valueOf(1999.1f), 1999.0, null), // Short
        arguments(Short.valueOf((short) 1985), 1985.0, null), // Byte
        arguments(Byte.valueOf((byte) 120), 120.0, null), // AtomicInteger
        arguments(new AtomicInteger(2021), 2021.0, null), // AtomicLong (within int range)
        arguments(new AtomicLong(2022L), 2022.0, null), // AtomicBoolean true
        arguments(new AtomicBoolean(true), 1.0, null), // Map with YEAR key → numeric String
        arguments(Map.of(MapConversions.YEAR, "2023"), 2023.0, null), // Map with YEAR key → BigDecimal
        arguments(Map.of(MapConversions.YEAR, new BigDecimal("2024")), 2024.0, null), // Empty String
        arguments("", null, NumberFormatException.class), // Whitespace only String
        arguments("   ", null, NumberFormatException.class), // Unsupported Character type
        arguments(Character.valueOf('A'), null, IllegalArgumentException.class), // Negative Year
        arguments(Year.of(-500), -500.0, null), // Year zero
        arguments(Year.of(0), 0.0, null));
    }

    private static Stream<Arguments> exceptionScenarioCases() {
        return Stream.of(// String overflow beyond Integer.MAX_VALUE
        arguments("2147483648", NumberFormatException.class), // Long outside int range
        arguments(Long.valueOf(Long.MAX_VALUE), IllegalArgumentException.class), // Map with YEAR key but null value
        arguments(Map.of(MapConversions.YEAR, null), NullPointerException.class), // java.util.Date (unsupported)
        arguments(new Date(), IllegalArgumentException.class), // UUID (unsupported)
        arguments(UUID.randomUUID(), IllegalArgumentException.class), // int array (unsupported)
        arguments(new int[] { 2020 }, IllegalArgumentException.class), // List (unsupported)
        arguments(List.of(2020), IllegalArgumentException.class), // BigDecimal with fractional part
        arguments(new BigDecimal("1995.5"), NumberFormatException.class), // Double.NaN (invalid year)
        arguments(Double.NaN, IllegalArgumentException.class), // Float.POSITIVE_INFINITY (invalid year)
        arguments(Float.POSITIVE_INFINITY, IllegalArgumentException.class));
    }

    @Test
    void toDouble_fromYear_returnsYearValueAsDouble() {
        Year year = Year.of(2023);
        double result = YearConversions.toDouble(year, converter);
        assertEquals(2023.0, result, "Year should be converted to its numeric value");
    }

    @Test
    void toDouble_fromInteger_returnsSameValueAsDouble() {
        Integer value = 42;
        double result = YearConversions.toDouble(value, converter);
        assertEquals(42.0, result, "Integer should be converted to double preserving the value");
    }

    @Test
    void toDouble_fromString_parsesNumericString() {
        String numeric = "1999";
        double result = YearConversions.toDouble(numeric, converter);
        assertEquals(1999.0, result, "String containing a number should be parsed to double");
    }

    @Test
    void toDouble_fromNull_returnsZero() {
        double result = YearConversions.toDouble(null, converter);
        assertEquals(0.0, result, "Null input should result in 0.0 according to Converter null‑handling rules");
    }

    @ParameterizedTest(name = "[{index}] toDouble({0}) => {1}")
    @MethodSource("directDelegationCases")
    void toDouble_directDelegation(Object from, Double expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> YearConversions.toDouble(from, converter), "Expected exception for input: " + from);
        } else {
            double result = YearConversions.toDouble(from, converter);
            assertEquals(expected, result, 0.0, "Conversion result mismatch for input: " + from);
        }
    }

    @ParameterizedTest(name = "[{index}] toDouble({0}) => {1}")
    @MethodSource("extendedCoverageCases")
    void toDouble_extendedCoverage(Object from, Double expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> YearConversions.toDouble(from, converter), "Expected exception for input: " + from);
        } else {
            double result = YearConversions.toDouble(from, converter);
            assertEquals(expected, result, 0.0, "Conversion result mismatch for input: " + from);
        }
    }

    @ParameterizedTest(name = "[{index}] toDouble({0}) throws {2}")
    @MethodSource("exceptionScenarioCases")
    void toDouble_exceptionScenarios(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toDouble(from, converter), "Expected exception for input: " + from);
    }
}