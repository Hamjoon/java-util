package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class YearConversions_toFloat_Test {

    // shared for all test cases
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Null input
        Arguments.of("Null input should return 0.0f", null, 0.0f), // Primitive wrappers and primitives
        Arguments.of("Integer value is converted directly to float", 42, 42.0f), Arguments.of("Long within int range is cast to int then to float", 123456789L, 123456789.0f), Arguments.of("Double is truncated to int before being returned as float", 3.14, 3.0f), Arguments.of("String containing a valid integer representation is parsed", "-7", -7.0f), // Year
        Arguments.of("Year instance should be converted to its numeric value", Year.of(1999), 1999.0f), // Map with YEAR key (int, long, string)
        Arguments.of("Map with YEAR key as Integer", mapOfYear(2022), 2022.0f), Arguments.of("Map with YEAR key as numeric String", mapOfYear("2025"), 2025.0f), Arguments.of("Map with YEAR key as Long within int range", mapOfYear(5L), 5.0f), // Booleans
        Arguments.of("Boolean true is interpreted as 1", true, 1.0f), Arguments.of("Boolean false is interpreted as 0", false, 0.0f), // Atomic types
        Arguments.of("AtomicInteger value is extracted", new AtomicInteger(10), 10.0f), Arguments.of("AtomicLong beyond int range overflows to -1", new AtomicLong(Long.MAX_VALUE), -1.0f), Arguments.of("AtomicBoolean true is interpreted as 1", new AtomicBoolean(true), 1.0f), Arguments.of("AtomicBoolean false is interpreted as 0", new AtomicBoolean(false), 0.0f), // BigDecimal / BigInteger
        Arguments.of("BigDecimal is truncated to its integer part", new BigDecimal("123.99"), 123.0f), Arguments.of("BigInteger exceeding int range overflows to Integer.MIN_VALUE", new BigInteger("2147483648"), -2147483648.0f), // String edge cases
        Arguments.of("String with surrounding whitespace is trimmed", "  42  ", 42.0f), Arguments.of("String with explicit plus sign", "+15", 15.0f), Arguments.of("String representing negative zero", "-0", 0.0f), // Boundary / overflow cases
        Arguments.of("Integer.MAX_VALUE stays unchanged", Integer.MAX_VALUE, (float) Integer.MAX_VALUE), Arguments.of("Integer.MIN_VALUE stays unchanged", Integer.MIN_VALUE, (float) Integer.MIN_VALUE), Arguments.of("Long.MAX_VALUE overflows to -1 when cast to int", Long.MAX_VALUE, -1.0f), Arguments.of("Long.MIN_VALUE cast to int yields 0", Long.MIN_VALUE, 0.0f), Arguments.of("Double.MAX_VALUE truncates to Integer.MAX_VALUE", Double.MAX_VALUE, (float) Integer.MAX_VALUE), Arguments.of("Double.NEGATIVE_INFINITY yields 0 after casting to int", Double.NEGATIVE_INFINITY, 0.0f), // Year edge values
        Arguments.of("Maximum supported Year value", Year.of(Year.MAX_VALUE), 999_999_999.0f), Arguments.of("Minimum supported Year value", Year.of(Year.MIN_VALUE), -999_999_999.0f));
    }

    private static Stream<Arguments> invalidConversionsProvider() {
        return Stream.of(// Non‑numeric string
        Arguments.of("Non‑numeric string should cause NumberFormatException", "notANumber", NumberFormatException.class), // Map without YEAR key
        Arguments.of("Map without YEAR key should trigger IllegalArgumentException", mapWithoutYear(), IllegalArgumentException.class), // Unsupported object type
        Arguments.of("Unsupported object type should result in UnsupportedOperationException", new Object(), UnsupportedOperationException.class), // Empty string / whitespace only
        Arguments.of("Empty string cannot be parsed", "", NumberFormatException.class), Arguments.of("Whitespace‑only string cannot be parsed", "   ", NumberFormatException.class), // Map with YEAR key but bad value
        Arguments.of("Map YEAR value non‑numeric string -> NumberFormatException", mapOfYear("notANumber"), NumberFormatException.class), Arguments.of("Map YEAR value null -> IllegalArgumentException", mapOfYear(null), IllegalArgumentException.class), Arguments.of("Map YEAR value Boolean -> IllegalArgumentException", mapOfYear(true), IllegalArgumentException.class), // Unsupported type (java.util.Date)
        Arguments.of("java.util.Date is not supported", new Date(), UnsupportedOperationException.class));
    }

    private static Map<String, Object> mapOfYear(Object yearValue) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(MapConversions.YEAR, yearValue);
        return map;
    }

    private static Map<String, Object> mapWithoutYear() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("someKey", 123);
        return map;
    }

    @Test
    void toFloat_NullInput_ReturnsZero() {
        // given
        Object source = null;
        // when
        float result = YearConversions.toFloat(source, converter);
        // then
        assertEquals(0.0f, result, "Null input should be converted to 0.0f");
    }

    @Test
    void toFloat_YearObject_ReturnsYearAsFloat() {
        // given
        Year year = Year.of(2023);
        // when
        float result = YearConversions.toFloat(year, converter);
        // then
        assertEquals(2023.0f, result, "Year should be converted to its numeric value as float");
    }

    @Test
    void toFloat_StringNumber_ReturnsParsedFloat() {
        // given
        String src = "123";
        // when
        float result = YearConversions.toFloat(src, converter);
        // then
        assertEquals(123.0f, result, "Numeric string should be parsed to its int value and returned as float");
    }

    @Test
    void toFloat_Integer_ReturnsSameValueAsFloat() {
        // given
        Integer src = 456;
        // when
        float result = YearConversions.toFloat(src, converter);
        // then
        assertEquals(456.0f, result, "Integer should be converted directly to float");
    }

    @Test
    void toFloat_Double_TruncatesToIntThenFloat() {
        // given
        // conversion to int should drop the fractional part
        Double src = 12.9;
        // when
        float result = YearConversions.toFloat(src, converter);
        // then
        assertEquals(12.0f, result, "Double should be truncated to int before being returned as float");
    }

    @Test
    void toFloat_MapWithYearKey_ReturnsYearAsFloat() {
        // given
        Map<String, Object> map = new HashMap<>();
        // YEAR constant is the expected key for a Year map
        map.put(MapConversions.YEAR, 1999);
        // when
        float result = YearConversions.toFloat(map, converter);
        // then
        assertEquals(1999.0f, result, "Map containing a YEAR key should be converted to that int value as float");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void toFloat_ValidConversions(String description, Object input, float expected) {
        float result = YearConversions.toFloat(input, converter);
        assertEquals(expected, result, 0.0001f, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionsProvider")
    void toFloat_InvalidConversions(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toFloat(input, converter), description);
    }
}
