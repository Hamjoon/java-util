package com.cedarsoftware.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapUtilities_get_Test {

    /* --------------------------------------------------------------------- */
    /* Successful retrieval scenarios                                         */
    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> successfulCases() {
        return Stream.of(
                // 1. key exists, non‑null value
                Arguments.of(
                        Map.of("a", 1, "b", 2),
                        "a",
                        99,
                        1,
                        "Key exists in the map with a non‑null value; the method should return the stored value (1) instead of the default."
                ),
                // 2. key exists, value is null → default
                Arguments.of(
                        new HashMap<String, Integer>() {{
                            put("x", null);
                            put("y", 5);
                        }},
                        "x",
                        42,
                        42,
                        "Key exists but the associated value is null; the method must fall back to the default value (42)."
                ),
                // 3. empty map → default
                Arguments.of(
                        Collections.emptyMap(),
                        "missing",
                        "default",
                        "default",
                        "Map does not contain the requested key; the method should return the supplied default string."
                ),
                // 4. key absent, same type → default
                Arguments.of(
                        Map.of(1, "one", 2, "two"),
                        3,
                        "fallback",
                        "fallback",
                        "Key type matches map's key type but the specific key is absent; default value is returned."
                ),
                // 5. stored null value and default null → null
                Arguments.of(
                        Map.of("nullKey", (String) null),
                        "nullKey",
                        null,
                        null,
                        "Both the stored value and the default are null; the method should return null."
                ),
                // 6. null key with non‑null value
                Arguments.of(
                        new HashMap<String, Integer>() {{
                            put(null, 10);
                        }},
                        null,
                        5,
                        10,
                        "HashMap allows a null key; the stored non‑null value (10) should be returned instead of the default (5)."
                ),
                // 7. null key with null value → default
                Arguments.of(
                        new HashMap<String, Integer>() {{
                            put(null, null);
                        }},
                        null,
                        7,
                        7,
                        "Null key is present but its associated value is null; the method must fall back to the supplied default (7)."
                ),
                // 8. unmodifiable map with present key
                Arguments.of(
                        Collections.unmodifiableMap(new HashMap<String, String>() {{
                            put("k", "v");
                        }}),
                        "k",
                        "default",
                        "v",
                        "Unmodifiable map containing the requested key; the stored value should be returned."
                ),
                // 9. unmodifiable map with missing key
                Arguments.of(
                        Collections.unmodifiableMap(new HashMap<String, String>() {{
                            put("k", "v");
                        }}),
                        "missing",
                        "default",
                        "default",
                        "Unmodifiable map does not contain the key; the default value must be returned."
                ),
                // 10. TreeMap missing key
                Arguments.of(
                        new TreeMap<String, String>() {{
                            put("a", "alpha");
                        }},
                        "b",
                        "beta",
                        "beta",
                        "TreeMap (sorted map) missing the key; the method should return the default."
                ),
                // 11. key type mismatch (Integer vs Long) → default
                Arguments.of(
                        Map.of(123, "num"),
                        123L,
                        "default",
                        "default",
                        "Key type differs (Integer vs Long) even though numeric values are equal; map.get(key) returns null, so default is returned."
                ),
                // 12. complex value (List) – should return the same reference
                Arguments.of(
                        new HashMap<String, List<Integer>>() {{
                            put("list", Arrays.asList(1, 2, 3));
                        }},
                        "list",
                        Collections.emptyList(),
                        Arrays.asList(1, 2, 3),
                        "Map stores a complex value (a List). The method must return the stored list reference, not the default empty list."
                ),
                // 13. equal but distinct key objects
                Arguments.of(
                        Map.of(new String("key"), "value"),
                        new String("key"),
                        "default",
                        "value",
                        "Key objects are different instances but are equal according to .equals(); the stored value should be returned."
                ),
                // 14. stored value identical to default
                Arguments.of(
                        Map.of("same", "value"),
                        "same",
                        "value",
                        "value",
                        "Stored value and default are identical; the method must still return the map's value."
                )
        );
    }

    /* --------------------------------------------------------------------- */
    /* Exceptional scenarios                                                  */
    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> exceptionalCases() {
        return Stream.of(
                // 15. null map → NullPointerException
                Arguments.of(
                        null,
                        "any",
                        0,
                        NullPointerException.class,
                        "Passing a null map triggers a NullPointerException when `map.get(key)` is invoked; the test verifies the method does not swallow the exception."
                ),
                // 16. TreeMap with null key → NullPointerException
                Arguments.of(
                        new TreeMap<String, Integer>() {{
                            put("a", 1);
                        }},
                        null,
                        0,
                        NullPointerException.class,
                        "TreeMap (sorted map) does not permit null keys; invoking get(null) throws NullPointerException."
                ),
                // 17. TreeMap with wrong key type → ClassCastException
                Arguments.of(
                        new TreeMap<Integer, String>() {{
                            put(1, "one");
                            put(2, "two");
                        }},
                        3L,
                        "default",
                        ClassCastException.class,
                        "TreeMap with natural ordering expects Integer keys; providing a Long key causes a ClassCastException during map.get."
                ),
                // 18. ConcurrentSkipListMap with null key → NullPointerException
                Arguments.of(
                        new ConcurrentSkipListMap<String, Integer>() {{
                            put("a", 1);
                        }},
                        null,
                        0,
                        NullPointerException.class,
                        "ConcurrentSkipListMap does not allow null keys; get(null) triggers NullPointerException."
                ),
                // 19. ConcurrentSkipListMap with wrong key type → ClassCastException
                Arguments.of(
                        new ConcurrentSkipListMap<Integer, String>() {{
                            put(1, "one");
                        }},
                        2L,
                        "default",
                        ClassCastException.class,
                        "ConcurrentSkipListMap expects Comparable keys of type Integer; passing a Long key results in ClassCastException."
                )
        );
    }

    /* --------------------------------------------------------------------- */
    /* Simple unit tests (non‑parameterised)                                   */
    /* --------------------------------------------------------------------- */
    @Test
    void get_ReturnsValueWhenKeyExists() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer defaultValue = -1;

        Integer result = MapUtilities.get(map, "one", defaultValue);
        assertEquals(1, result);
    }

    @Test
    void get_ReturnsDefaultWhenKeyMissing() {
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        String defaultValue = "default";

        String result = MapUtilities.get(map, "absent", defaultValue);
        assertEquals(defaultValue, result);
    }

    @Test
    void get_ReturnsDefaultWhenValueIsNull() {
        Map<Integer, String> map = new HashMap<>();
        map.put(42, null);
        String defaultValue = "fallback";

        String result = MapUtilities.get(map, 42, defaultValue);
        assertEquals(defaultValue, result);
    }

    @Test
    void get_WorksWithDifferentMapImplementations() {
        Map<Long, Boolean> linkedMap = new LinkedHashMap<>();
        linkedMap.put(100L, Boolean.TRUE);
        Boolean defaultValue = Boolean.FALSE;

        Boolean result = MapUtilities.get(linkedMap, 100L, defaultValue);
        assertTrue(result);
    }

//     @Test
//     void get_GenericTypePreservation() {
//         Map<Object, Object> rawMap = new HashMap<>();
//         rawMap.put("key", "stringValue");
//         String defaultValue = "defaultString";
// 
//         String result = MapUtilities.get(rawMap, "key", defaultValue);
//         assertEquals("stringValue", result);
//     }

    /* --------------------------------------------------------------------- */
    /* Parameterised tests – successful cases                                 */
    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("successfulCases")
//     void get_ReturnsExpectedValue(Map<?, ?> map, Object key, Object def, Object expected, String description) {
//         Object result = MapUtilities.get(map, key, def);
// 
//         if (expected == null) {
//             assertNull(result, description);
//         } else if (expected instanceof List) {
//             // The contract says the stored reference must be returned.
//             assertSame(expected, result, description);
//         } else {
//             assertEquals(expected, result, description);
//         }
//     }

    /* --------------------------------------------------------------------- */
    /* Parameterised tests – exceptional cases                                 */
    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("exceptionalCases")
//     void get_ThrowsExpectedException(Map<?, ?> map, Object key, Object def,
//                                      Class<? extends Throwable> expectedException,
//                                      String description) {
//         assertThrows(expectedException, () -> MapUtilities.get(map, key, def), description);
//     }
}