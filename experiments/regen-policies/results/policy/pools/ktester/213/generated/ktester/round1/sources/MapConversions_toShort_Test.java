package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toShort_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; the abstract class can be
        // instantiated via an anonymous subclass (it has no abstract methods).
        sharedConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to release; clear reference for GC.
        sharedConverter = null;
    }

    private static Stream<Arguments> provideValidConversions() {
        return Stream.of(// Direct Short instance should be returned unchanged.
        Arguments.of(Short.valueOf((short) 5), Short.valueOf((short) 5)), // Integer that fits in Short range.
        Arguments.of(Integer.valueOf(10), Short.valueOf((short) 10)), // Long value within Short range.
        Arguments.of(Long.valueOf(123L), Short.valueOf((short) 123)), // String containing a numeric value.
        Arguments.of("45", Short.valueOf((short) 45)), // Map with key "value" and numeric String.
        Arguments.of(Map.of("value", "7"), Short.valueOf((short) 7)), // Map with key "_v" and numeric value.
        Arguments.of(Map.of("_v", 8), Short.valueOf((short) 8)), // Both keys present – "value" takes precedence.
        Arguments.of(Map.of("value", "9", "_v", 10), Short.valueOf((short) 9)), // String representing Short.MIN_VALUE.
        Arguments.of("-32768", Short.valueOf(Short.MIN_VALUE)), // String representing Short.MAX_VALUE.
        Arguments.of("32767", Short.valueOf(Short.MAX_VALUE)), // Byte instance within range.
        Arguments.of(Byte.valueOf((byte) 12), Short.valueOf((short) 12)), // Double with whole‑number value.
        Arguments.of(Double.valueOf(15.0), Short.valueOf((short) 15)), // BigInteger that fits.
        Arguments.of(new BigInteger("12345"), Short.valueOf((short) 12345)), // BigDecimal that represents an integer.
        Arguments.of(new BigDecimal("300"), Short.valueOf((short) 300)), // Map with Integer value.
        Arguments.of(Map.of("value", Integer.valueOf(22)), Short.valueOf((short) 22)), // Map with whitespace‑padded numeric String.
        Arguments.of(Map.of("_v", "  33  "), Short.valueOf((short) 33)), // Map with explicit plus sign.
        Arguments.of(Map.of("value", "+44"), Short.valueOf((short) 44)), // String with leading zeros.
        Arguments.of("0007", Short.valueOf((short) 7)), // AtomicInteger within range.
        Arguments.of(new AtomicInteger(55), Short.valueOf((short) 55)));
    }

//     private static Stream<Arguments> provideInvalidConversions() {
//         return Stream.of(// Non‑numeric String.
//         Arguments.of("abc", ConversionException.class), // Empty map.
//         Arguments.of(Collections.emptyMap(), ConversionException.class), // Unsupported object type.
//         Arguments.of(new Object(), ConversionException.class), // Numeric value exceeding Short.MAX_VALUE.
//         Arguments.of(Integer.valueOf(40000), ConversionException.class), // Map with expected key but null value.
//         Arguments.of(Map.of("value", null), ConversionException.class), Arguments.of(Map.of("_v", null), ConversionException.class), // Both keys present, "value" non‑numeric.
//         Arguments.of(Map.of("value", "abc", "_v", "12"), ConversionException.class), // Map numeric value exceeds Short.MAX_VALUE.
//         Arguments.of(Map.of("value", 40000), ConversionException.class), // Boolean not supported for Short conversion (as per JSON expectations).
//         Arguments.of(Boolean.TRUE, ConversionException.class), // Character instance not convertible.
//         Arguments.of(Character.valueOf('5'), ConversionException.class), // NaN Double.
//         Arguments.of(Double.NaN, ConversionException.class), // NaN Float.
//         Arguments.of(Float.NaN, ConversionException.class), // Integer below Short.MIN_VALUE.
//         Arguments.of(Integer.valueOf(-40000), ConversionException.class), // Negative BigInteger outside range.
//         Arguments.of(new BigInteger("-40000"), ConversionException.class), // Empty string.
//         Arguments.of("", ConversionException.class), // Sign only string.
//         Arguments.of("+", ConversionException.class), // Map value empty string.
//         Arguments.of(Map.of("value", ""), ConversionException.class), // Map value whitespace only.
//         Arguments.of(Map.of("_v", "   "), ConversionException.class), // LocalDate not convertible.
//         Arguments.of(LocalDate.now(), ConversionException.class), // java.util.Date not convertible.
//         Arguments.of(new Date(), ConversionException.class), // Enum type.
//         Arguments.of(Month.JANUARY, ConversionException.class), // Byte array.
//         Arguments.of(new byte[] { 1, 2 }, ConversionException.class), // Collection type.
//         Arguments.of(List.of(5), ConversionException.class), // Nested map as value.
//         Arguments.of(Map.of("value", Map.of("inner", "1")), ConversionException.class), // AtomicLong exceeding range.
//         Arguments.of(new AtomicLong(40000L), ConversionException.class));
//     }

    @Test
    void toShort_fromMapWithValueKey() {
        Map<String, Object> map = new HashMap<>();
        // key defined by MapConversions.VALUE
        map.put("value", "123");
        Short result = MapConversions.toShort(map, sharedConverter);
        assertEquals(Short.valueOf((short) 123), result);
    }

    @Test
    void toShort_fromMapWithVKey() {
        Map<String, Object> map = new HashMap<>();
        // alternative key defined by MapConversions.V
        map.put("_v", "456");
        Short result = MapConversions.toShort(map, sharedConverter);
        assertEquals(Short.valueOf((short) 456), result);
    }

    @Test
    void toShort_fromNumber() {
        Integer source = 789;
        Short result = MapConversions.toShort(source, sharedConverter);
        assertEquals(Short.valueOf((short) 789), result);
    }

    @Test
    void toShort_fromString() {
        String source = "321";
        Short result = MapConversions.toShort(source, sharedConverter);
        assertEquals(Short.valueOf((short) 321), result);
    }

    @Test
    void toShort_fromBooleanTrue() {
        Boolean source = Boolean.TRUE;
        Short result = MapConversions.toShort(source, sharedConverter);
        // Converter converts true → 1, false → 0 for numeric targets
        assertEquals(Short.valueOf((short) 1), result);
    }

    @Test
    void toShort_fromBooleanFalse() {
        Boolean source = Boolean.FALSE;
        Short result = MapConversions.toShort(source, sharedConverter);
        assertEquals(Short.valueOf((short) 0), result);
    }

    @Test
    void toShort_fromNullReturnsNull() {
        Short result = MapConversions.toShort(null, sharedConverter);
        assertNull(result);
    }

    @Test
    void toShort_fromIncompatibleStringThrowsNumberFormatException() {
        String source = "not-a-number";
        assertThrows(NumberFormatException.class, () -> MapConversions.toShort(source, sharedConverter));
    }

    @Test
    void toShort_fromMapMissingValueKeyReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("otherKey", "99");
        Short result = MapConversions.toShort(map, sharedConverter);
        // No recognised key → conversion falls back to null (as per Converter contract)
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] toShort({0}) => {1}")
    @MethodSource("provideValidConversions")
    void toShort_valid(Object from, Short expected) {
        Short actual = MapConversions.toShort(from, sharedConverter);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] toShort({0}) throws {1}")
    @MethodSource("provideInvalidConversions")
    void toShort_invalid(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toShort(from, sharedConverter));
    }
}