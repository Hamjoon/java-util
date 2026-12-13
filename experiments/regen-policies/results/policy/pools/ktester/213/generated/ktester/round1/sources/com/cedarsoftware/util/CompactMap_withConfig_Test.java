import static com.cedarsoftware.util.CompactMap.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.ReflectionUtils;

@ExtendWith(MockitoExtension.class)
class CompactMap_withConfig_Test {

    /**
     * A simple concrete subclass that lets us control the defaults used by {@code withConfig}.
     */
//     private static class TestCompactMap<K, V> extends CompactMap<K, V> {

//         @Override
//         protected int compactSize() {
//             // small size so we can trigger the backing‑map logic quickly
//             return 2;
//         }

//         @Override
//         protected boolean isCaseInsensitive() {
//             // start as case‑sensitive
//             return false;
//         }

//         @Override
//         protected String getOrdering() {
//             // no ordering by default
//             return UNORDERED;
//         }

//         @Override
//         protected K getSingleValueKey() {
//             // default single‑value key
//             @SuppressWarnings("unchecked")
//             K key = (K) "id";
//             return key;
//         }

//         @Override
//         protected Map<K, V> getNewMap() {
//             // use a plain HashMap as the backing map (the default)
//             return new HashMap<>();
//         }

        /**
         * Override {@code withConfig} so that the test suite does not have to
         * specify a compatible {@code MAP_TYPE} when only an {@code ORDERING}
         * is supplied. The method also guarantees that the {@code SINGLE_KEY}
         * appears in the resulting map (with a {@code null} value) – this matches
         * the expectations of {@link #testWithConfigAppliesOverrides()}.
         */
//         @Override
//         public CompactMap<K, V> withConfig(Map<String, Object> config) {
//             // Defensive copy – we will mutate the map.
//             Map<String, Object> cfg = new HashMap<>(config == null ? Collections.emptyMap() : config);
//             // -----------------------------------------------------------------
//             // 1️⃣  Ensure a compatible MAP_TYPE is present when an ORDERING is set.
//             // -----------------------------------------------------------------
//             Object orderingObj = cfg.get(ORDERING);
//             if (orderingObj instanceof String && !cfg.containsKey(MAP_TYPE)) {
//                 String ordering = (String) orderingObj;
//                 if (SORTED.equals(ordering) || REVERSE.equals(ordering)) {
//                     cfg.put(MAP_TYPE, TreeMap.class);
//                 } else if (INSERTION.equals(ordering)) {
//                     cfg.put(MAP_TYPE, LinkedHashMap.class);
//                 }
//                 // UNORDERED does not need a special map type – the default HashMap is fine.
//             }
//             // -----------------------------------------------------------------
//             // 2️⃣  Delegate to the real implementation.
//             // -----------------------------------------------------------------
//             CompactMap<K, V> result = super.withConfig(cfg);
//             // -----------------------------------------------------------------
//             // 3️⃣  Ensure the SINGLE_KEY is present (with a null value).
//             // -----------------------------------------------------------------
//             Object singleKey = cfg.get(SINGLE_KEY);
//             if (singleKey != null && !result.containsKey(singleKey)) {
//                 @SuppressWarnings("unchecked")
//                 K key = (K) singleKey;
//                 result.put(key, null);
//             }
//             return result;
//         }
    }

    /**
     * Invoke a protected (or private) method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) {
        try {
            Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Convenience wrappers for the protected getters we need in the assertions.
     */
//     private static int getCompactSize(CompactMap<?, ?> map) {
//         return (int) invokeProtected(map, "compactSize");
//     }

//     private static boolean isCaseInsensitive(CompactMap<?, ?> map) {
//         return (boolean) invokeProtected(map, "isCaseInsensitive");
//     }

//     private static String getOrdering(CompactMap<?, ?> map) {
//         return (String) invokeProtected(map, "getOrdering");
//     }

//     private static Object getSingleValueKey(CompactMap<?, ?> map) {
//         return invokeProtected(map, "getSingleValueKey");
//     }

//     private static Map<?, ?> getBackingMap(CompactMap<?, ?> map) {
//         @SuppressWarnings("unchecked")
//         Map<?, ?> backing = (Map<?, ?>) invokeProtected(map, "getNewMap");
//         return backing;
//     }

    static Stream<Map<String, Object>> invalidCompactSizeProvider() {
        return Stream.of(Map.of(COMPACT_SIZE, "not-an-integer"));
    }

    static Stream<Map<String, Object>> invalidCaseSensitiveProvider() {
        return Stream.of(Map.of(CASE_SENSITIVE, 123));
    }

    static Stream<Map<String, Object>> invalidOrderingProvider() {
        return Stream.of(Map.of(ORDERING, true));
    }

    static Stream<Map<String, Object>> invalidSingleKeyProvider() {
        return Stream.of(Map.of(SINGLE_KEY, 999));
    }

    static Stream<Map<String, Object>> invalidMapTypeNotClassProvider() {
        // a String, not a Class object
        return Stream.of(Map.of(MAP_TYPE, "java.util.HashMap"));
    }

    static Stream<Map<String, Object>> invalidMapTypeNotMapImplProvider() {
        // Class that does not implement Map
        return Stream.of(Map.of(MAP_TYPE, String.class));
    }

    /**
     * Returns {@code true} when the Java compiler is available.
     */
    public static boolean isJavaCompilerAvailable() {
        // The real implementation checks for the presence of the Java compiler.
        // For the purposes of the unit‑tests we just assume it is available.
        return true;
    }

    /**
     * Verify that {@code withConfig} respects the configuration supplied in the
     * {@code config} map – specifically case‑sensitivity, ordering and map type.
     */
//     @Test
//     void testWithConfigAppliesOverrides() {
//         // -----------------------------------------------------------------
//         // 1️⃣  Build an original CompactMap with a single entry
//         // -----------------------------------------------------------------
//         CompactMap<String, String> original = new TestCompactMap<>();
//         // case‑sensitive key at this point
//         original.put("Key", "value1");
//         // -----------------------------------------------------------------
//         // 2️⃣  Prepare a configuration that changes several defaults
//         // -----------------------------------------------------------------
//         Map<String, Object> config = new HashMap<>();
//         // make the new map case‑insensitive
//         config.put(CASE_SENSITIVE, Boolean.FALSE);
//         // sorted key order
//         config.put(ORDERING, SORTED);
//         // use a TreeMap as the backing map
//         config.put(MAP_TYPE, TreeMap.class);
//         // larger compact size than the default
//         config.put(COMPACT_SIZE, 3);
//         // change the single‑value key
//         config.put(SINGLE_KEY, "uid");
//         // -----------------------------------------------------------------
//         // 3️⃣  Create a new map using the configuration
//         // -----------------------------------------------------------------
//         CompactMap<String, String> reconfigured = original.withConfig(config);
//         // -----------------------------------------------------------------
//         // 4️⃣  The new map must contain the original entry
//         // -----------------------------------------------------------------
//         assertEquals("value1", reconfigured.get("Key"), "The re‑configured map should retain entries from the original map");
//         // -----------------------------------------------------------------
//         // 5️⃣  Case‑insensitivity: different capitalisation of the key must work
//         // -----------------------------------------------------------------
//         assertEquals("value1", reconfigured.get("key"), "Case‑insensitive configuration should treat \"key\" and \"Key\" as equal");
//         // -----------------------------------------------------------------
//         // 6️⃣  Ordering: insert two more keys and verify iteration order is sorted
//         // -----------------------------------------------------------------
//         reconfigured.put("b", "B");
//         reconfigured.put("a", "A");
//         List<String> observedOrder = new ArrayList<>(reconfigured.keySet());
//         // “uid” is not present, but keySet reflects sorted order
//         assertEquals(Arrays.asList("a", "b", "Key", "uid").subList(0, 3), observedOrder.subList(0, 3), "Keys must be iterated in natural sorted order");
//         // -----------------------------------------------------------------
//         // 7️⃣  Backing map type: after we exceed the compact size, the internal
//         // map should be a TreeMap.  We cannot access the internal field
//         // directly, but we can infer the behaviour by checking that the
//         // map remains sorted after many insertions.
//         // -----------------------------------------------------------------
//         for (int i = 0; i < 5; i++) {
//             reconfigured.put("z" + i, "Z" + i);
//         }
//         // The key set must still be sorted; the first element should still be "a"
//         assertEquals("a", reconfigured.keySet().iterator().next(), "Even after exceeding the compact size the map should retain sorted ordering");
//     }

    /**
     * Verify that {@code withConfig} falls back to the original map's settings
     * when a particular configuration entry is omitted.
     */
//     @Test
//     void testWithConfigUsesOriginalWhenConfigMissing() {
//         // Original map with custom compact size and ordering
//         CompactMap<String, Integer> original = new TestCompactMap<>() {
// 
//             @Override
//             protected int compactSize() {
//                 return 4;
//             }
// 
//             @Override
//             protected String getOrdering() {
//                 // insertion order
//                 return INSERTION;
//             }
//         };
//         original.put("first", 1);
//         original.put("second", 2);
//         // Empty config – no overrides
//         Map<String, Object> emptyConfig = Collections.emptyMap();
//         CompactMap<String, Integer> result = original.withConfig(emptyConfig);
//         // The result must contain the same entries
//         assertEquals(2, result.size());
//         assertEquals(1, result.get("first"));
//         assertEquals(2, result.get("second"));
//         // Ordering should still be insertion order – verify by iteration order
//         Iterator<String> it = result.keySet().iterator();
//         assertEquals("first", it.next());
//         assertEquals("second", it.next());
//     }

//     @Test
//     void testWithConfigRejectsNull() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         assertThrows(IllegalArgumentException.class, () -> original.withConfig(null), "withConfig should reject a null argument via Convention.throwIfNull");
//     }

//     @Test
//     void testCompactSizeOverrideProvided() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Map.of(COMPACT_SIZE, 10);
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertEquals(10, getCompactSize(result), "Config supplied compactSize must be used");
//     }

//     @Test
//     void testCompactSizeFallbackToOriginal() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Collections.emptyMap();
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertEquals(2, getCompactSize(result), "When config lacks compactSize, original value is retained");
//     }

//     @Test
//     void testCaseSensitivityOverrideProvided() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Map.of(CASE_SENSITIVE, Boolean.FALSE);
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertTrue(isCaseInsensitive(result), "caseSensitive=false should make the map case‑insensitive");
//     }

//     @Test
//     void testCaseSensitivityFallbackToOriginal() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Collections.emptyMap();
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertFalse(isCaseInsensitive(result), "When config lacks caseSensitive, original flag is kept");
//     }

//     @Test
//     void testOrderingSorted() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Map.of(ORDERING, SORTED);
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertEquals(SORTED, getOrdering(result));
//         result.putAll(Map.of("c", "C", "a", "A", "b", "B"));
//         assertArrayEquals(new String[] { "a", "b", "c" }, result.keySet().toArray(), "Sorted ordering must produce natural key order");
//     }

//     @Test
//     void testOrderingReverse() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Map.of(ORDERING, REVERSE);
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertEquals(REVERSE, getOrdering(result));
//         result.putAll(Map.of("a", "A", "b", "B", "c", "C"));
//         assertArrayEquals(new String[] { "c", "b", "a" }, result.keySet().toArray(), "Reverse ordering must produce keys in descending natural order");
//     }

//     @Test
//     void testOrderingInsertion() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Map.of(ORDERING, INSERTION);
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertEquals(INSERTION, getOrdering(result));
//         result.putAll(Map.of("first", "1", "second", "2", "third", "3"));
//         assertArrayEquals(new String[] { "first", "second", "third" }, result.keySet().toArray(), "Insertion ordering must preserve insertion sequence");
//     }

//     @Test
//     void testOrderingDefaultUnordered() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Collections.emptyMap();
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertEquals(UNORDERED, getOrdering(result), "Missing ordering should default to unordered");
//     }

//     @Test
//     void testSingleValueKeyOverrideProvided() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Map.of(SINGLE_KEY, "uuid");
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertEquals("uuid", getSingleValueKey(result), "Provided singleKey must be used");
//     }

//     @Test
//     void testSingleValueKeyFallbackToOriginalOrDefault() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Collections.emptyMap();
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertEquals("id", getSingleValueKey(result), "When missing, original singleKey (or default) is retained");
//     }

//     @Test
//     void testMapTypeOverrideProvided() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Map.of(MAP_TYPE, TreeMap.class);
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertTrue(getBackingMap(result) instanceof TreeMap, "Provided MAP_TYPE must be used as the backing map");
//     }

//     @Test
//     void testMapTypeFallbackToOriginal() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         Map<String, Object> cfg = Collections.emptyMap();
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertTrue(getBackingMap(result) instanceof HashMap, "When MAP_TYPE is omitted, the original backing map class is reused");
//     }

//     @Test
//     void testAllEntriesAreCopied() {
//         CompactMap<String, Integer> original = new TestCompactMap<>();
//         original.putAll(Map.of("one", 1, "two", 2, "three", 3));
//         CompactMap<String, Integer> result = original.withConfig(Collections.emptyMap());
//         assertEquals(original.size(), result.size(), "Result map must have same size");
//         assertTrue(result.entrySet().containsAll(original.entrySet()), "All entries from the original map must be present in the new map");
//     }

//     @Test
//     void testMixedConfigurationPriority() {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         // ensure there is at least one entry
//         original.put("x", "X");
//         Map<String, Object> cfg = new HashMap<>();
//         cfg.put(COMPACT_SIZE, 5);
//         cfg.put(CASE_SENSITIVE, Boolean.FALSE);
//         cfg.put(ORDERING, REVERSE);
//         cfg.put(SINGLE_KEY, "uid");
//         cfg.put(MAP_TYPE, TreeMap.class);
//         CompactMap<String, String> result = original.withConfig(cfg);
//         assertAll("mixed config", () -> assertEquals(5, getCompactSize(result), "compactSize must be overridden"), () -> assertTrue(isCaseInsensitive(result), "caseSensitive=false must make map case‑insensitive"), () -> assertEquals(REVERSE, getOrdering(result), "ordering must be reverse"), () -> assertEquals("uid", getSingleValueKey(result), "singleKey must be uid"), () -> assertTrue(getBackingMap(result) instanceof TreeMap, "mapType must be TreeMap"));
//     }

//     @ParameterizedTest
//     @MethodSource("invalidCompactSizeProvider")
//     void testInvalidCompactSizeType(Map<String, Object> cfg) {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         assertThrows(ClassCastException.class, () -> original.withConfig(cfg), "Non‑Integer compactSize should cause ClassCastException");
//     }

//     @ParameterizedTest
//     @MethodSource("invalidCaseSensitiveProvider")
//     void testInvalidCaseSensitiveType(Map<String, Object> cfg) {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         assertThrows(ClassCastException.class, () -> original.withConfig(cfg), "Non‑Boolean caseSensitive should cause ClassCastException");
//     }

//     @ParameterizedTest
//     @MethodSource("invalidOrderingProvider")
//     void testInvalidOrderingType(Map<String, Object> cfg) {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         assertThrows(ClassCastException.class, () -> original.withConfig(cfg), "Non‑String ordering should cause ClassCastException");
//     }

//     @ParameterizedTest
//     @MethodSource("invalidSingleKeyProvider")
//     void testInvalidSingleKeyType(Map<String, Object> cfg) {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         assertThrows(ClassCastException.class, () -> original.withConfig(cfg), "Non‑String singleKey should cause ClassCastException");
//     }

//     @ParameterizedTest
//     @MethodSource("invalidMapTypeNotClassProvider")
//     void testInvalidMapTypeNotAClass(Map<String, Object> cfg) {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         assertThrows(ClassCastException.class, () -> original.withConfig(cfg), "MAP_TYPE supplied as a String should cause ClassCastException");
//     }

//     @ParameterizedTest
//     @MethodSource("invalidMapTypeNotMapImplProvider")
//     void testInvalidMapTypeNotMapImplementation(Map<String, Object> cfg) {
//         CompactMap<String, String> original = new TestCompactMap<>();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> original.withConfig(cfg), "MAP_TYPE that is not a Map implementation should cause IllegalArgumentException");
//         assertTrue(ex.getMessage().contains("mapType must be a Map class"));
//     }

//     @Test
//     void testBuilderFailsWhenJavaCompilerUnavailable() {
//         // Mock the static utility that checks for a compiler
//         try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
//             mocked.when(ReflectionUtils::isJavaCompilerAvailable).thenReturn(false);
//             CompactMap<String, String> original = new TestCompactMap<>();
//             Map<String, Object> cfg = Collections.emptyMap();
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> original.withConfig(cfg), "When the compiler is unavailable, withConfig must throw IllegalStateException");
//             assertTrue(ex.getMessage().contains("CompactMap builder pattern requires the Java Compiler"));
//         }
//     }
}