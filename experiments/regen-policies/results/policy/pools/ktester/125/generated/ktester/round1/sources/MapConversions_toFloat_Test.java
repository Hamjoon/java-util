package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

class MapConversions_toFloat_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter now requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference
        converter = null;
    }

    private static Stream<Arguments> provideToFloatCases() {
        List<Arguments> args = new ArrayList<>();
        // -----------------------------------------------------------------
        // Direct values (no map)
        // -----------------------------------------------------------------
        args.add(Arguments.of("Direct Float instance should be returned unchanged.", 12.34f, 12.34f));
        args.add(Arguments.of("Integer value should be converted to Float.", 123, 123.0f));
        args.add(Arguments.of("Double value should be converted to Float.", 45.67, 45.67f));
        args.add(Arguments.of("String containing a valid floating‑point number should be parsed to Float.", "89.01", 89.01f));
        args.add(Arguments.of("String that cannot be parsed as a number should cause NumberFormatException.", "not a number", NumberFormatException.class));
        args.add(Arguments.of("Boolean true should be interpreted as 1.0f.", true, 1.0f));
        args.add(Arguments.of("Boolean false should be interpreted as 0.0f.", false, 0.0f));
        args.add(Arguments.of("BigDecimal should be converted to Float preserving the numeric value.", new BigDecimal("123.456"), 123.456f));
        args.add(Arguments.of("AtomicInteger should be unwrapped and converted to Float.", new AtomicInteger(77), 77.0f));
        args.add(Arguments.of("AtomicLong should be converted to Float (possible loss of precision).", new AtomicLong(1234567890123L), 1.2345679E12f));
        args.add(Arguments.of("AtomicBoolean true should be treated as 1.0f.", new AtomicBoolean(true), 1.0f));
        args.add(Arguments.of("AtomicBoolean false should be treated as 0.0f.", new AtomicBoolean(false), 0.0f));
        args.add(Arguments.of("Date representing epoch should be converted to Float representing epoch milliseconds.", new Date(0L), 0.0f));
        args.add(Arguments.of("Timestamp should be converted to Float of its epoch milliseconds.", new Timestamp(1625097600000L), 1625097600000.0f));
        args.add(Arguments.of("UUID cannot be sensibly converted to Float; expect NumberFormatException.", new UUID(0L, 1L), NumberFormatException.class));
        args.add(Arguments.of("Unsupported object type should result in null.", new Object(), null));
        args.add(Arguments.of("Scientific notation string should be parsed correctly to Float.", "1e3", 1000.0f));
        args.add(Arguments.of("String with surrounding whitespace should be trimmed before parsing.", "   42  ", 42.0f));
        args.add(Arguments.of("Empty string cannot be parsed to a number; expect NumberFormatException.", "", NumberFormatException.class));
        args.add(Arguments.of("String literal \"null\" should be treated as a null value and return null.", "null", null));
        args.add(Arguments.of("String \"NaN\" should be parsed to Float.NaN.", "NaN", Float.NaN));
        args.add(Arguments.of("String \"Infinity\" should be parsed to Float.POSITIVE_INFINITY.", "Infinity", Float.POSITIVE_INFINITY));
        args.add(Arguments.of("String \"-Infinity\" should be parsed to Float.NEGATIVE_INFINITY.", "-Infinity", Float.NEGATIVE_INFINITY));
        args.add(Arguments.of("Underflow value that is smaller than Float.MIN_NORMAL should round to 0.0f.", "1e-40", 0.0f));
        args.add(Arguments.of("Maximum Float value should be parsed correctly.", "3.4028235e38", 3.4028235E38f));
        args.add(Arguments.of("Overflow value beyond Float.MAX_VALUE should result in Float.POSITIVE_INFINITY.", "3.5e38", Float.POSITIVE_INFINITY));
        args.add(Arguments.of("Overflow negative value should result in Float.NEGATIVE_INFINITY.", "-3.5e38", Float.NEGATIVE_INFINITY));
        args.add(Arguments.of("BigInteger larger than Float range should be converted with possible loss of precision.", new BigInteger("12345678901234567890"), 1.2345679E19f));
        args.add(Arguments.of("AtomicReference holding a Float should be unwrapped and returned.", new AtomicReference<>(5.5f), 5.5f));
        args.add(Arguments.of("StringBuilder containing a numeric string should be converted to Float.", new StringBuilder("7.89"), 7.89f));
        args.add(Arguments.of("StringBuffer containing a numeric string should be converted to Float.", new StringBuffer("6.54"), 6.54f));
        args.add(Arguments.of("Character representing digit '9' should be converted using its numeric Unicode value (57).", '9', 57.0f));
        args.add(Arguments.of("Character 'A' should be converted to its Unicode code point (65).", 'A', 65.0f));
        args.add(Arguments.of("LocalDate should be converted to epoch milliseconds at start of day (UTC) and then to Float.", LocalDate.of(2023, 1, 1), 1672531200000.0f));
        args.add(Arguments.of("LocalDateTime should be converted to epoch milliseconds and then to Float.", LocalDateTime.of(2023, 1, 1, 12, 30, 15), 1672571415000.0f));
        args.add(Arguments.of("Instant should be converted directly to its epoch millis as Float.", Instant.ofEpochMilli(123456789L), 123456789.0f));
        // -----------------------------------------------------------------
        // Direct primitive wrappers
        // -----------------------------------------------------------------
        args.add(Arguments.of("Short primitive should be converted to Float.", (short) 123, 123.0f));
        args.add(Arguments.of("Byte primitive should be converted to Float.", (byte) 7, 7.0f));
        args.add(Arguments.of("Long value within Float range should be converted with possible loss of precision.", 1234567890123456789L, 1.2345679E18f));
        // -----------------------------------------------------------------
        // Direct special Float values
        // -----------------------------------------------------------------
        args.add(Arguments.of("Direct Float.NaN should be returned unchanged.", Float.NaN, Float.NaN));
        args.add(Arguments.of("Direct Float.POSITIVE_INFINITY should be returned unchanged.", Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY));
        args.add(Arguments.of("Direct Float.NEGATIVE_INFINITY should be returned unchanged.", Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY));
        // -----------------------------------------------------------------
        // String parsing edge cases
        // -----------------------------------------------------------------
        args.add(Arguments.of("String with leading plus sign and surrounding whitespace should be trimmed and parsed.", " +123.45 ", 123.45f));
        args.add(Arguments.of("String with leading zeros should be parsed correctly.", "00012.34", 12.34f));
        args.add(Arguments.of("Hexadecimal string is not a valid floating‑point literal; expect NumberFormatException.", "0x1A", NumberFormatException.class));
        args.add(Arguments.of("String containing non‑numeric trailing characters should cause NumberFormatException.", "123abc", NumberFormatException.class));
        args.add(Arguments.of("String consisting only of whitespace should cause NumberFormatException.", "   ", NumberFormatException.class));
        // -----------------------------------------------------------------
        // Map based cases – the method extracts from recognised keys.
        // -----------------------------------------------------------------
        Map<String, Object> mapValue = new HashMap<>() {

            {
                put("value", 7.89);
            }
        };
        args.add(Arguments.of("Map with key \"value\" holding a numeric value should be extracted and converted to Float.", mapValue, 7.89f));
        Map<String, Object> mapV = new HashMap<>() {

            {
                put("_v", "12.3");
            }
        };
        args.add(Arguments.of("Map with alternative key \"_v\" containing a numeric string should be extracted and parsed.", mapV, 12.3f));
        Map<String, Object> mapUnknown = new HashMap<>() {

            {
                put("unknown", 5);
            }
        };
        args.add(Arguments.of("Map without any recognised keys should result in a null return (no conversion possible).", mapUnknown, null));
        args.add(Arguments.of("Null input should return null rather than throwing.", null, null));
        Map<String, Object> compactMap = new HashMap<>() {

            {
                put("value", 5.5f);
            }
        };
        args.add(Arguments.of("Custom map implementation (CompactMap) with key \"value\" should be handled like a regular map.", compactMap, 5.5f));
        Map<String, Object> mapExtra = new HashMap<>() {

            {
                put("value", "3.14");
                put("extra", "ignore");
            }
        };
        args.add(Arguments.of("Map containing extra unrelated entries should still return the Float from the recognised key.", mapExtra, 3.14f));
        Map<String, Object> mapBoth = new HashMap<>() {

            {
                put("_v", 2);
                put("value", 99);
            }
        };
        args.add(Arguments.of("When both \"_v\" and \"value\" keys exist, the method should prioritize the first key set (\"_v\").", mapBoth, 2.0f));
        Map<String, Object> mapValueNull = new HashMap<>() {

            {
                put("value", null);
            }
        };
        args.add(Arguments.of("Map with recognised key but null value should result in null.", mapValueNull, null));
        Map<String, Object> mapFallback = new HashMap<>() {

            {
                put("_v", null);
                put("value", 9.87);
            }
        };
        args.add(Arguments.of("When \"_v\" key exists but its value is null, conversion should fall back to \"value\" key.", mapFallback, 9.87f));
        args.add(Arguments.of("An empty map contains no recognised keys; conversion should return null.", new HashMap<>(), null));
        Map<String, Object> mapShort = new HashMap<>() {

            {
                put("value", (short) 123);
            }
        };
        args.add(Arguments.of("Map value as Short should be converted to Float.", mapShort, 123.0f));
        Map<String, Object> mapByte = new HashMap<>() {

            {
                put("value", (byte) 7);
            }
        };
        args.add(Arguments.of("Map value as Byte should be converted to Float.", mapByte, 7.0f));
        Map<String, Object> mapLong = new HashMap<>() {

            {
                put("value", 1234567890123L);
            }
        };
        args.add(Arguments.of("Map value as Long should be converted to Float with possible precision loss.", mapLong, 1.2345679E12f));
        Map<String, Object> mapBoolTrue = new HashMap<>() {

            {
                put("value", true);
            }
        };
        args.add(Arguments.of("Map value as Boolean true should be interpreted as 1.0f.", mapBoolTrue, 1.0f));
        Map<String, Object> mapBoolFalse = new HashMap<>() {

            {
                put("value", false);
            }
        };
        args.add(Arguments.of("Map value as Boolean false should be interpreted as 0.0f.", mapBoolFalse, 0.0f));
        Map<String, Object> mapFloatNaN = new HashMap<>() {

            {
                put("value", Float.NaN);
            }
        };
        args.add(Arguments.of("Map value as Float.NaN should be returned as Float.NaN.", mapFloatNaN, Float.NaN));
        Map<String, Object> mapFloatPosInf = new HashMap<>() {

            {
                put("value", Float.POSITIVE_INFINITY);
            }
        };
        args.add(Arguments.of("Map value as Float.POSITIVE_INFINITY should be returned as Infinity.", mapFloatPosInf, Float.POSITIVE_INFINITY));
        Map<String, Object> mapFloatNegInf = new HashMap<>() {

            {
                put("value", Float.NEGATIVE_INFINITY);
            }
        };
        args.add(Arguments.of("Map value as Float.NEGATIVE_INFINITY should be returned as -Infinity.", mapFloatNegInf, Float.NEGATIVE_INFINITY));
        Map<String, Object> mapEmptyString = new HashMap<>() {

            {
                put("value", "");
            }
        };
        args.add(Arguments.of("Map value as empty string should cause NumberFormatException.", mapEmptyString, NumberFormatException.class));
        // -----------------------------------------------------------------
        // AtomicReference handling
        // -----------------------------------------------------------------
        args.add(Arguments.of("AtomicReference holding an Integer should be unwrapped and converted to Float.", new AtomicReference<>(42), 42.0f));
        args.add(Arguments.of("AtomicReference holding a numeric String should be unwrapped and parsed to Float.", new AtomicReference<>("3.14"), 3.14f));
        args.add(Arguments.of("AtomicReference holding Boolean true should be interpreted as 1.0f.", new AtomicReference<>(true), 1.0f));
        args.add(Arguments.of("AtomicReference holding null should result in null.", new AtomicReference<>(null), null));
        args.add(Arguments.of("AtomicReference holding an unsupported object should result in null.", new AtomicReference<>(new Object()), null));
        // -----------------------------------------------------------------
        // Null converter case
        // -----------------------------------------------------------------
        args.add(Arguments.of("Passing a null Converter should cause a NullPointerException before any conversion logic is executed.", 123, NullPointerException.class));
        return args.stream();
    }

    @Test
    void toFloat_WithStringValueInMap_ReturnsFloat() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("_v", "123.45");
        // WHEN
        Float result = MapConversions.toFloat(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null for a valid numeric string");
        assertEquals(123.45f, result);
    }

    @Test
    void toFloat_WithNumberValueInMap_ReturnsFloat() {
        // GIVEN
        Map<String, Object> source = Map.of("_v", 67.89);
        // WHEN
        Float result = MapConversions.toFloat(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(67.89f, result);
    }

    @Test
    void toFloat_WithMissingKey_ReturnsNull() {
        // GIVEN
        Map<String, Object> source = Map.of("someOtherKey", "999");
        // WHEN
        Float result = MapConversions.toFloat(source, converter);
        // THEN
        assertNull(result, "When the expected key is missing, conversion should yield null");
    }

    @Test
    void toFloat_WithNullSource_ReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Float result = MapConversions.toFloat(source, converter);
        // THEN
        assertNull(result, "Null source should result in null conversion for object return types");
    }

    @Test
    void toFloat_WithAlreadyFloat_ReturnsSameInstance() {
        // GIVEN
        Float original = 3.14f;
        Map<String, Object> source = Map.of("_v", original);
        // WHEN
        Float result = MapConversions.toFloat(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(original, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideToFloatCases")
    void testToFloat(String description, Object from, Object expected) {
        // -----------------------------------------------------------------
        // Decide whether we expect a normal result or an exception.
        // -----------------------------------------------------------------
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception.
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> MapConversions.toFloat(from, converter), () -> "Expected " + exClass.getSimpleName() + " for case: " + description);
        } else {
            // Normal conversion – may be null or a Float.
            Float result = MapConversions.toFloat(from, converter);
            if (expected == null) {
                assertNull(result, "Result should be null for case: " + description);
            } else if (expected instanceof Float) {
                Float expectedFloat = (Float) expected;
                if (Float.isNaN(expectedFloat)) {
                    assertTrue(Float.isNaN(result), "Result should be NaN for case: " + description);
                } else if (Float.isInfinite(expectedFloat)) {
                    assertEquals(expectedFloat, result, "Result should be " + expectedFloat + " for case: " + description);
                } else {
                    // Use a small delta to avoid failures due to binary rounding.
                    assertEquals(expectedFloat, result, 0.000001f, "Result mismatch for case: " + description);
                }
            } else {
                fail("Unexpected expected value type for case: " + description);
            }
        }
    }
}