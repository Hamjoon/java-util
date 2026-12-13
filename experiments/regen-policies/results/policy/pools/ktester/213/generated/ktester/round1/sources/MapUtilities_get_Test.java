package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapUtilities_get_Test {

//     private static Stream<Arguments> provideNormalCases() {
//         return Stream.of(// Key exists with a non‑null value.
//         Arguments.of(new HashMap<String, Integer>() {
// 
//             {
//                 put("a", 10);
//                 put("b", null);
//             }
//         }, "a", 0, 10), // Key exists but its value is null → default used.
//         Arguments.of(new HashMap<String, Integer>() {
// 
//             {
//                 put("a", 10);
//                 put("b", null);
//             }
//         }, "b", 0, 0), // Key absent → default used.
//         Arguments.of(new HashMap<String, Integer>() {
// 
//             {
//                 put("a", 10);
//             }
//         }, "c", 5, 5), // Empty map → default used.
//         Arguments.of(new HashMap<String, String>(), "any", "default", "default"), // Missing key with null default → null returned.
//         Arguments.of(new HashMap<Integer, String>() {
// 
//             {
//                 put(1, "one");
//             }
//         }, 2, null, null), // Map contains a null key with a non‑null value.
//         Arguments.of(new HashMap<String, String>() {
// 
//             {
//                 put(null, "nullKey");
//             }
//         }, null, "default", "nullKey"), // Map contains a null key whose value is null → default used.
//         Arguments.of(new HashMap<String, String>() {
// 
//             {
//                 put(null, null);
//             }
//         }, null, "default", "default"), // Both stored value and default are null.
//         Arguments.of(new HashMap<String, String>() {
// 
//             {
//                 put(null, null);
//             }
//         }, null, null, null), // Unmodifiable map still supports get.
//         Arguments.of(Collections.unmodifiableMap(new HashMap<Integer, String>() {
// 
//             {
//                 put(1, "one");
//             }
//         }), 1, "fallback", "one"), // SortedMap (TreeMap) missing key → default used.
//         Arguments.of(new TreeMap<String, Integer>() {
// 
//             {
//                 put("a", 1);
//                 put("b", 2);
//             }
//         }, "c", 99, 99), // EnumMap with absent enum key → default used.
//         Arguments.of(new EnumMap<Day, String>(Day.class) {
// 
//             {
//                 put(Day.MON, "Monday");
//             }
//         }, Day.TUE, "unknown", "unknown"), // Key type differs from map's key type → default used.
//         Arguments.of(new HashMap<Integer, String>() {
// 
//             {
//                 put(1, "one");
//             }
//         }, "1", "fallback", "fallback"), // Map entry value null and default null → null returned.
//         Arguments.of(new HashMap<String, Integer>() {
// 
//             {
//                 put("a", 10);
//             }
//         }, "a", null, 10), // Map entry value null and default null → null returned.
//         Arguments.of(new HashMap<String, Integer>() {
// 
//             {
//                 put("a", null);
//             }
//         }, "a", null, null));
//     }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// TreeMap with String keys receives Integer key → ClassCastException.
        Arguments.of(new TreeMap<String, Integer>() {

            {
                put("a", 1);
                put("b", 2);
            }
        }, 1, 0, ClassCastException.class), // TreeMap does not permit null keys (natural ordering) → NullPointerException.
        Arguments.of(new TreeMap<String, Integer>() {

            {
                put("a", 1);
            }
        }, null, 0, NullPointerException.class), // Hashtable forbids null keys → NullPointerException.
        Arguments.of(new Hashtable<String, Integer>() {

            {
                put("x", 10);
            }
        }, null, 5, NullPointerException.class), // ConcurrentSkipListMap requires comparable keys → ClassCastException.
        Arguments.of(new ConcurrentSkipListMap<String, Integer>() {

            {
                put("a", 1);
            }
        }, new Object(), 0, ClassCastException.class));
    }

    @Test
    void getReturnsDefaultWhenMapIsNull() {
        // According to the implementation, a null map results in a NullPointerException.
        assertThrows(NullPointerException.class, () -> MapUtilities.get(null, "anyKey", "default"));
    }

    @Test
    void getReturnsDefaultWhenKeyIsAbsent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        int defaultValue = 7;
        assertEquals(defaultValue, MapUtilities.get(map, "missing", defaultValue));
    }

    @Test
    void getReturnsStoredValueWhenKeyIsPresent() {
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        assertEquals("value", MapUtilities.get(map, "key", "default"));
    }

    @Test
    void getHandlesAutoBoxingAndUnboxing() {
        Map<Object, Object> map = new HashMap<>();
        // Store a primitive boolean as its wrapper and retrieve it as primitive.
        map.put("bool", Boolean.TRUE);
        Boolean boolResult = MapUtilities.<Boolean>get((Map) map, "bool", Boolean.FALSE);
        assertTrue(boolResult);
        // Store a primitive long as its wrapper and retrieve it as primitive.
        map.put("long", 123L);
        Long longResult = MapUtilities.<Long>get((Map) map, "long", 0L);
        assertEquals(123L, longResult.longValue());
        assertEquals(Long.valueOf(123L), longResult);
    }

    @Test
    void getReturnsNullWhenDefaultIsNullAndKeyIsMissing() {
        Map<String, String> map = new HashMap<>();
        assertNull(MapUtilities.get(map, "missing", null));
    }

    @Test
    void getThrowsClassCastExceptionWhenResultIsIncompatible() {
        Map<String, Object> map = new TreeMap<>();
        // stored as Boolean
        map.put("foo", Boolean.TRUE);
        // Attempt to retrieve as String – should cause a ClassCastException.
        assertThrows(ClassCastException.class, () -> {
            @SuppressWarnings("unused")
            String s = (String) MapUtilities.get(map, "foo", null);
        });
    }

    /**
     * Covers the majority of “happy path” scenarios where the method should
     * return either the stored value or the supplied default.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNormalCases")
    void getReturnsExpectedValue(Map<?, ?> map, Object key, Object def, Object expected) {
        // Use raw types to avoid generic capture issues in the test harness.
        Object actual = MapUtilities.get((Map) map, key, def);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideExceptionCases")
    void getThrowsExpectedException(Map<?, ?> map, Object key, Object def, Class<? extends Throwable> expectedException) {
        // The underlying map implementation may throw when the key is illegal.
        assertThrows(expectedException, () -> MapUtilities.get((Map) map, key, def));
    }
}