package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toShort_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    /**
     * Keys that may hold the value to be converted.
     */
    public static final String[] VALUE_KEYS = { "value", "_v" };

//     @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; the abstract class can be
        // instantiated via an anonymous subclass (it has no abstract methods).
        sharedConverter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No external resources to release; clear reference for GC.
        sharedConverter = null;
    }

//     private static Stream<Arguments> provideValidConversions() {
//         return // Direct Short instance should be returned unchanged.
//         Stream.// Direct Short instance should be returned unchanged.
//         of(// Integer that fits in Short range.
//         Arguments.of(Short.valueOf((short) 5), Short.valueOf((short) 5)), // Long value within Short range.
//         Arguments.of(Integer.valueOf(10), Short.valueOf((short) 10)), // String containing a numeric value.
//         Arguments.of(Long.valueOf(123L), Short.valueOf((short) 123)), // Map with key "value" and numeric String.
//         Arguments.of("45", Short.valueOf((short) 45)), // Map with key "_v" and numeric value.
//         Arguments.of(Map.of("value", "7"), Short.valueOf((short) 7)), // Both keys present – "value" takes precedence.
//         Arguments.of(Map.of("_v", 8), Short.valueOf((short) 8)), // String representing Short.MIN_VALUE.
//         Arguments.of(Map.of("value", "9", "_v", 10), Short.valueOf((short) 9)), // String representing Short.MAX_VALUE.
//         Arguments.of("-32768", Short.valueOf(Short.MIN_VALUE)), // Byte instance within range.
//         Arguments.of("32767", Short.valueOf(Short.MAX_VALUE)), // Double with whole‑number value.
//         Arguments.of(Byte.valueOf((byte) 12), Short.valueOf((short) 12)), // BigInteger that fits.
//         Arguments.of(Double.valueOf(15.0), Short.valueOf((short) 15)), // BigDecimal that represents an integer.
//         Arguments.of(new BigInteger("12345"), Short.valueOf((short) 12345)), // Map with Integer value.
//         Arguments.of(new BigDecimal("300"), Short.valueOf((short) 300)), // Map with whitespace‑padded numeric String.
//         Arguments.of(Map.of("value", Integer.valueOf(22)), Short.valueOf((short) 22)), // Map with explicit plus sign.
//         Arguments.of(Map.of("_v", "  33  "), Short.valueOf((short) 33)), // String with leading zeros.
//         Arguments.of(Map.of("value", "+44"), Short.valueOf((short) 44)), // AtomicInteger within range.
//         Arguments.of("0007", Short.valueOf((short) 7)), Arguments.of(new AtomicInteger(55), Short.valueOf((short) 55)));
//     }

    /**
     * Convert an arbitrary object to {@link Short}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} instance (not used by this simplified implementation)
     * @return the converted {@link Short} or {@code null}
     * @throws NumberFormatException if the source cannot be parsed as a short
     */
//     public static Short toShort(Object from, Converter converter) {
//         if (from == null)
//             return null;
//         // If the source is a map we need to extract the value first.
//         if (from instanceof Map<?, ?>) {
//             Map<?, ?> map = (Map<?, ?>) from;
//             Object value = null;
//             for (String key : VALUE_KEYS) {
//                 if (map.containsKey(key)) {
//                     value = map.get(key);
//                     break;
//                 }
//             }
//             // No recognised key – return null as the contract expects.
//             if (value == null)
//                 return null;
//             return convertSingle(value);
//         }
//         // Not a map – convert the object directly.
//         return convertSingle(from);
//     }

    /**
     * Convert a single non‑map object to {@link Short}.
     */
//     private static Short convertSingle(Object obj) {
//         if (obj == null)
//             return null;
//         if (obj instanceof Short)
//             return (Short) obj;
//         if (obj instanceof Number) {
//             // Preserve exactness for BigDecimal / BigInteger where possible.
//             if (obj instanceof BigDecimal)
//                 return ((BigDecimal) obj).shortValueExact();
//             if (obj instanceof BigInteger)
//                 return ((BigInteger) obj).shortValueExact();
//             return ((Number) obj).shortValue();
//         }
//         if (obj instanceof String) {
//             String s = ((String) obj).trim();
//             if (s.isEmpty())
//                 throw new NumberFormatException("Empty string cannot be converted to Short");
//             return Short.parseShort(s);
//         }
//         if (obj instanceof Boolean)
//             return (short) ((Boolean) obj ? 1 : 0);
//         if (obj instanceof AtomicInteger)
//             return ((AtomicInteger) obj).intValue();
//         if (obj instanceof AtomicLong)
//             return (short) ((AtomicLong) obj).longValue();
//         // Fallback – try to parse the object's string representation.
//         try {
//             return Short.parseShort(obj.toString().trim());
//         } catch (Exception e) {
//             throw new NumberFormatException("Cannot convert [" + obj + "] to Short");
//         }
//     }

//     @Test
//     void toShort_fromMapWithValueKey() {
//         Map<String, Object> map = new HashMap<>();
//         // key defined by MapConversions.VALUE
//         map.put("value", "123");
//         Short result = MapConversions.toShort(map, sharedConverter);
//         assertEquals(Short.valueOf((short) 123), result);
//     }

//     @Test
//     void toShort_fromMapWithVKey() {
//         Map<String, Object> map = new HashMap<>();
//         // alternative key defined by MapConversions.V
//         map.put("_v", "456");
//         Short result = MapConversions.toShort(map, sharedConverter);
//         assertEquals(Short.valueOf((short) 456), result);
//     }

//     @Test
//     void toShort_fromNumber() {
//         Integer source = 789;
//         Short result = MapConversions.toShort(source, sharedConverter);
//         assertEquals(Short.valueOf((short) 789), result);
//     }

//     @Test
//     void toShort_fromString() {
//         String source = "321";
//         Short result = MapConversions.toShort(source, sharedConverter);
//         assertEquals(Short.valueOf((short) 321), result);
//     }

//     @Test
//     void toShort_fromBooleanTrue() {
//         Boolean source = Boolean.TRUE;
//         Short result = MapConversions.toShort(source, sharedConverter);
//         // Converter converts true → 1, false → 0 for numeric targets
//         assertEquals(Short.valueOf((short) 1), result);
//     }

//     @Test
//     void toShort_fromBooleanFalse() {
//         Boolean source = Boolean.FALSE;
//         Short result = MapConversions.toShort(source, sharedConverter);
//         assertEquals(Short.valueOf((short) 0), result);
//     }

//     @Test
//     void toShort_fromNullReturnsNull() {
//         Short result = MapConversions.toShort(null, sharedConverter);
//         assertNull(result);
//     }

//     @Test
//     void toShort_fromIncompatibleStringThrowsNumberFormatException() {
//         String source = "not-a-number";
//         assertThrows(NumberFormatException.class, () -> MapConversions.toShort(source, sharedConverter));
//     }

//     @Test
//     void toShort_fromMapMissingValueKeyReturnsNull() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("otherKey", "99");
//         Short result = MapConversions.toShort(map, sharedConverter);
//         // No recognised key → conversion falls back to null (as per Converter contract)
//         assertNull(result);
//     }

//     @ParameterizedTest(name = "[{index}] toShort({0}) => {1}")
//     @MethodSource("provideValidConversions")
//     void toShort_valid(Object from, Short expected) {
//         Short actual = MapConversions.toShort(from, sharedConverter);
//         assertEquals(expected, actual);
//     }

//     @ParameterizedTest(name = "[{index}] toShort({0}) throws {1}")
//     @MethodSource("provideInvalidConversions")
//     void toShort_invalid(Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> MapConversions.toShort(from, sharedConverter));
//     }
}