package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toInt_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

//     private static Stream<Arguments> directPrimitiveAndWrapperProvider() {
//         Converter conv = new Converter(new ConverterOptions());
//         return Stream.of(// Integer passed directly
//         Arguments.of(123, conv, 123), // Long within int range
//         Arguments.of(Long.valueOf(456L), conv, 456), // Double (truncated)
//         Arguments.of(Double.valueOf(78.9), conv, 78), // Numeric String
//         Arguments.of("321", conv, 321), // Non‑numeric String → NumberFormatException
//         Arguments.of("notANumber", conv, NumberFormatException.class), // Null source → null result
//         Arguments.of(null, conv, null), // Boolean true → 1
//         Arguments.of(Boolean.TRUE, conv, 1), // Boolean false → 0
//         Arguments.of(Boolean.FALSE, conv, 0));
//     }

//     private static Stream<Arguments> numericWrapperProvider() {
//         Converter conv = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of(Integer.valueOf(100), conv, 100), Arguments.of(Short.valueOf((short) 13), conv, 13), Arguments.of(Byte.valueOf((byte) 14), conv, 14), Arguments.of(Float.valueOf(12.34f), conv, 12), Arguments.of(new BigDecimal("99.99"), conv, 99), Arguments.of(new BigInteger("101"), conv, 101));
//     }

//     private static Stream<Arguments> atomicNumberProvider() {
//         Converter conv = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of(new AtomicInteger(77), conv, 77), Arguments.of(new AtomicLong(88L), conv, 88));
//     }

//     private static Stream<Arguments> mapBasedProvider() {
//         Converter conv = new Converter(new ConverterOptions());
//         return Stream.of(// {"value":55}
//         Arguments.of(Collections.singletonMap("value", 55), conv, 55), // {"_v":"66"}
//         Arguments.of(Collections.singletonMap("_v", "66"), conv, 66), // {"year":2022}
//         Arguments.of(Collections.singletonMap("year", 2022), conv, 2022), // {"value":"abc"} → NumberFormatException
//         Arguments.of(Collections.singletonMap("value", "abc"), conv, NumberFormatException.class), // empty map → null
//         Arguments.of(Collections.emptyMap(), conv, null));
//     }

//     private static Stream<Arguments> boundaryProvider() {
//         Converter conv = new Converter(new ConverterOptions());
//         return Stream.of(// Long.MAX_VALUE overflows to -1 (as per the library's behaviour)
//         Arguments.of(Long.MAX_VALUE, conv, -1), // Double.NaN → NumberFormatException
//         Arguments.of(Double.NaN, conv, NumberFormatException.class), // Empty string → NumberFormatException
//         Arguments.of("", conv, NumberFormatException.class));
//     }

//     private static Stream<Arguments> unsupportedProvider() {
//         Converter conv = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of(new Object(), conv, IllegalArgumentException.class), Arguments.of(new int[] { 1, 2, 3 }, conv, IllegalArgumentException.class), Arguments.of(Arrays.asList(4, 5, 6), conv, IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> mapNullOrNonNumericProvider() {
//         Converter conv = new Converter(new ConverterOptions());
//         return Stream.of(// {"value":null} → NullPointerException
//         Arguments.of(Collections.singletonMap("value", null), conv, NullPointerException.class), // {"value":true} → NumberFormatException
//         Arguments.of(Collections.singletonMap("value", Boolean.TRUE), conv, NumberFormatException.class));
//     }

//     private static Stream<Arguments> specialNumericProvider() {
//         Converter conv = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of(Double.POSITIVE_INFINITY, conv, NumberFormatException.class), Arguments.of(Double.NEGATIVE_INFINITY, conv, NumberFormatException.class));
//     }

    @Test
    void toInt_fromMapWithIntegerValue_returnsSameInteger() {
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.VALUE, 42);
        Integer result = MapConversions.toInt(map, converter);
        assertEquals(42, result);
    }

    @Test
    void toInt_fromMapWithStringNumber_returnsParsedInteger() {
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.VALUE, "7");
        Integer result = MapConversions.toInt(map, converter);
        assertEquals(7, result);
    }

    @Test
    void toInt_nullSource_returnsNull() {
        Object source = null;
        Integer result = MapConversions.toInt(source, converter);
        assertNull(result);
    }

    @Test
    void toInt_directIntegerSource_returnsSameInteger() {
        Integer source = 123;
        Integer result = MapConversions.toInt(source, converter);
        assertEquals(123, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("directPrimitiveAndWrapperProvider")
    void toInt_directPrimitiveAndWrapper(Object from, Converter conv, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toInt(from, conv), "Expected exception for input: " + from);
        } else {
            Integer result = MapConversions.toInt(from, conv);
            assertEquals(expected, result, "Incorrect conversion result for input: " + from);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("numericWrapperProvider")
    void toInt_numericWrappers(Object from, Converter conv, Integer expected) {
        Integer result = MapConversions.toInt(from, conv);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("atomicNumberProvider")
    void toInt_atomicNumbers(Object from, Converter conv, Integer expected) {
        Integer result = MapConversions.toInt(from, conv);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] map={0}")
    @MethodSource("mapBasedProvider")
    void toInt_mapBased(Object from, Converter conv, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toInt(from, conv));
        } else {
            Integer result = MapConversions.toInt(from, conv);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("boundaryProvider")
    void toInt_boundaryCases(Object from, Converter conv, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toInt(from, conv));
        } else {
            Integer result = MapConversions.toInt(from, conv);
            assertEquals(expected, result);
        }
    }

    @Test
    void toInt_nullConverter_throwsNullPointerException() {
        Map<String, Object> map = Collections.singletonMap(MapConversions.VALUE, "123");
        assertThrows(NullPointerException.class, () -> MapConversions.toInt(map, null), "Passing a null Converter should raise NPE");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("unsupportedProvider")
    void toInt_unsupportedTypes(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toInt(from, conv));
    }

    @ParameterizedTest(name = "[{index}] map={0}")
    @MethodSource("mapNullOrNonNumericProvider")
    void toInt_mapNullOrNonNumeric(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toInt(from, conv));
    }

    @Test
    void toInt_whitespaceString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> MapConversions.toInt("   ", converter));
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("specialNumericProvider")
    void toInt_specialNumeric(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toInt(from, conv));
    }
}