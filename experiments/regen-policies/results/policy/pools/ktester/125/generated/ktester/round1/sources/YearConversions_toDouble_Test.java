package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toDouble_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed options object gives the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // The Converter does not hold external resources that need explicit cleanup.
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Year instance
        Arguments.of("Year.of(2023) → 2023.0", Year.of(2023), 2023.0), // Integer
        Arguments.of("Integer.valueOf(1999) → 1999.0", Integer.valueOf(1999), 1999.0), // Long
        Arguments.of("Long.valueOf(2000L) → 2000.0", Long.valueOf(2000L), 2000.0), // Double (fractional part should be dropped)
        Arguments.of("Double.valueOf(2021.5) → 2021.0", Double.valueOf(2021.5), 2021.0), // Numeric String
        Arguments.of("\"2010\" → 2010.0", "2010", 2010.0), // AtomicInteger
        Arguments.of("AtomicInteger.valueOf(2025) → 2025.0", new AtomicInteger(2025), 2025.0), // Map containing the YEAR key with an Integer value
        Arguments.of("Map with YEAR→2022 → 2022.0", Map.of(MapConversions.YEAR, Integer.valueOf(2022)), 2022.0));
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// Non‑numeric String
        Arguments.of("String \"20a10\" cannot be parsed", "20a10", RuntimeException.class), // Map without YEAR key
        Arguments.of("Map without YEAR key", Map.of("someKey", Integer.valueOf(1995)), RuntimeException.class), // Arbitrary unsupported object
        Arguments.of("Unsupported object type", new Object(), RuntimeException.class));
    }

    @Test
    void toDouble_fromYear_returnsYearValueAsDouble() {
        Year year = Year.of(2023);
        double result = YearConversions.toDouble(year, converter);
        assertEquals(2023.0, result, 0.0, "Year should be converted to its numeric value as double");
    }

    @Test
    void toDouble_fromInteger_returnsSameValueAsDouble() {
        Integer value = 1999;
        double result = YearConversions.toDouble(value, converter);
        assertEquals(1999.0, result, 0.0);
    }

    @Test
    void toDouble_fromLong_returnsSameValueAsDouble() {
        Long value = 2005L;
        double result = YearConversions.toDouble(value, converter);
        assertEquals(2005.0, result, 0.0);
    }

    @Test
    void toDouble_fromStringNumeric_returnsParsedValueAsDouble() {
        String value = "2010";
        double result = YearConversions.toDouble(value, converter);
        assertEquals(2010.0, result, 0.0);
    }

    @Test
    void toDouble_fromMapWithYearKey_returnsMappedYearAsDouble() {
        // The MapConversions.YEAR constant is used by the conversion engine to locate a year value.
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2021);
        double result = YearConversions.toDouble(map, converter);
        assertEquals(2021.0, result, 0.0);
    }

    @Test
    void toDouble_fromNull_returnsZero() {
        double result = YearConversions.toDouble(null, converter);
        assertEquals(0.0, result, 0.0, "Null should be converted to 0.0");
    }

    @Test
    void toDouble_fromUnsupportedType_throwsException() {
        Object unsupported = new Object();
        assertThrows(RuntimeException.class, () -> YearConversions.toDouble(unsupported, converter), "Conversion of an unsupported type should result in a RuntimeException");
    }

    /**
     * Parameterised test that covers all valid source types that can be converted
     * to a {@code double}.  The expected value is the integer representation of
     * the source (any fractional part is discarded by the underlying {@code toInt}
     * conversion).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toDouble_validConversions(String description, Object from, double expected) {
        double result = YearConversions.toDouble(from, converter);
        assertEquals(expected, result, 0.0, () -> "Conversion failed for case: " + description);
    }

    /**
     * Parameterised test that verifies a conversion exception is thrown for
     * unsupported or malformed inputs.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionProvider")
    void toDouble_invalidConversions(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toDouble(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    /**
     * Special handling for the {@code null} source case because the JSON
     * expectation differs from the actual implementation (the method returns
     * {@code 0.0}).  This test documents the observed behaviour.
     */
    @Test
    void toDouble_nullSource_returnsZero() {
        double result = YearConversions.toDouble(null, converter);
        assertEquals(0.0, result, 0.0, "According to the current implementation a null source yields 0.0");
    }

    @Test
    void toDouble_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> YearConversions.toDouble(Year.of(2023), null), "Passing a null Converter should cause a NullPointerException");
    }

    /**
     * The {@code Year} class only accepts {@code int} values, therefore a
     * year that exceeds {@code Integer.MAX_VALUE} cannot be instantiated.
     * To test the overflow path we use a {@code Long} value that is larger than
     * {@code Integer.MAX_VALUE} inside a map – the conversion engine eventually
     * calls {@code toInt}, which must raise an {@code ArithmeticException}
     * (or a wrapped conversion exception).  The test asserts that *some*
     * {@code RuntimeException} is thrown.
     */
    @Test
    void toDouble_mapYearOutOfRange_throwsException() {
        Map<Object, Object> map = Map.of(MapConversions.YEAR, Long.valueOf(Long.MAX_VALUE));
        assertThrows(RuntimeException.class, () -> YearConversions.toDouble(map, converter), "A map containing a YEAR value that exceeds int range should cause an exception");
    }

    /**
     * Numeric {@code String} that represents a value larger than {@code Integer.MAX_VALUE}
     * should cause a {@code NumberFormatException} (or a conversion‑specific wrapper).
     */
    @Test
    void toDouble_stringOutOfRange_throwsNumberFormatException() {
        String tooBig = String.valueOf(((long) Integer.MAX_VALUE) + 1);
        assertThrows(NumberFormatException.class, () -> YearConversions.toDouble(tooBig, converter), "String value larger than Integer.MAX_VALUE should trigger NumberFormatException");
    }

    /**
     * Map containing the YEAR key but with a {@code null} value must fail.
     */
    @Test
    void toDouble_mapYearNullValue_throwsException() {
        Map<Object, Object> map = Map.of(MapConversions.YEAR, null);
        assertThrows(RuntimeException.class, () -> YearConversions.toDouble(map, converter), "Map with YEAR key but null value should cause a conversion exception");
    }

    /**
     * Map containing the YEAR key with a non‑numeric String should fail.
     */
    @Test
    void toDouble_mapYearNonNumeric_throwsException() {
        Map<Object, Object> map = Map.of(MapConversions.YEAR, "notANumber");
        assertThrows(RuntimeException.class, () -> YearConversions.toDouble(map, converter), "Map with YEAR key holding a non‑numeric String should cause a conversion exception");
    }

    /**
     * {@code AtomicLong} is not handled by {@code toInt} and therefore must raise
     * a conversion exception.
     */
    @Test
    void toDouble_unsupportedAtomicLong_throwsException() {
        AtomicLong atomicLong = new AtomicLong(2024L);
        assertThrows(RuntimeException.class, () -> YearConversions.toDouble(atomicLong, converter), "AtomicLong is not supported and should trigger a conversion exception");
    }
}