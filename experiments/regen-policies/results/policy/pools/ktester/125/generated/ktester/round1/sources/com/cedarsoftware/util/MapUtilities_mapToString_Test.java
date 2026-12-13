import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapToString_Test {

    class Point {

        final int x;

        Point(int x) {
            this.x = x;
        }

        @Override
        public String toString() {
            return "Point" + x;
        }
    }

    /* -----------------------------------------------------------------
       Helper class used by several tests
       ----------------------------------------------------------------- */
//     class Point {

        final int x;

        Point(int x) {
            this.x = x;
        }

        @Override
        public String toString() {
            return "Point" + x;
        }
    }

//     class Point {

        final int x;

        Point(int x) {
            this.x = x;
        }

        @Override
        public String toString() {
            return "Point" + x;
        }
    }

    /* -------------------------------------------------
    Helper class used by several tests
    -------------------------------------------------
     */
    static Stream<Arguments> emptyMapProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> new HashMap<>())), "{}"));
    }

    static Stream<Arguments> singleEntryProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<String, Integer> map = new LinkedHashMap<>();
            map.put("a", 1);
            return map;
        })), "{a=1}"));
    }

    static Stream<Arguments> multipleEntriesProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<String, Integer> map = new LinkedHashMap<>();
            map.put("a", 1);
            map.put("b", 2);
            map.put("c", 3);
            return map;
        })), "{a=1, b=2, c=3}"));
    }

    static Stream<Arguments> selfReferenceKeyProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<Object, String> map = new LinkedHashMap<>();
            map.put(map, "value");
            return map;
        })), "{(this Map)=value}"));
    }

    static Stream<Arguments> selfReferenceValueProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("key", map);
            return map;
        })), "{key=(this Map)}"));
    }

    static Stream<Arguments> selfReferenceBothProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<Object, Object> map = new LinkedHashMap<>();
            map.put(map, map);
            return map;
        })), "{(this Map)=(this Map)}"));
    }

    static Stream<Arguments> nullKeyAndValueProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<Object, Object> map = new LinkedHashMap<>();
            map.put(null, null);
            return map;
        })), "{null=null}"));
    }

//     static Stream<Arguments> emptyEnumMapProvider() {
//         return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
//             // An empty EnumMap using the Dummy enum defined in the same package
//             return new EnumMap<Dummy, Object>(Dummy.class);
//         })), "{}"));
//     }

    static Stream<Arguments> treeMapProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            TreeMap<String, Integer> map = new TreeMap<>();
            map.put("b", 2);
            map.put("a", 1);
            map.put("c", 3);
            return map;
        })), "{a=1, b=2, c=3}"));
    }

    static Stream<Arguments> selfReferenceKeyMixedProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<Object, String> map = new LinkedHashMap<>();
            map.put(map, "v1");
            map.put("k2", "v2");
            return map;
        })), "{(this Map)=v1, k2=v2}"));
    }

    static Stream<Arguments> selfReferenceValueMixedProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("k1", map);
            map.put("k2", "v2");
            return map;
        })), "{k1=(this Map), k2=v2}"));
    }

    static Stream<Arguments> nestedMapProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<String, Map<String, Integer>> outer = new LinkedHashMap<>();
            Map<String, Integer> inner = new LinkedHashMap<>();
            inner.put("x", 9);
            outer.put("inner", inner);
            return outer;
        })), "{inner={x=9}}"));
    }

    static Stream<Arguments> unmodifiableMapProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<String, Integer> mutable = new LinkedHashMap<>();
            mutable.put("a", 1);
            mutable.put("b", 2);
            return Collections.unmodifiableMap(mutable);
        })), "{a=1, b=2}"));
    }

    static Stream<Arguments> customObjectProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            class Point {

                final int x;

                Point(int x) {
                    this.x = x;
                }

                @Override
                public String toString() {
                    return "Point" + x;
                }
            }
            Map<Point, Point> map = new LinkedHashMap<>();
            map.put(new Point(1), new Point(2));
            return map;
        })), "{Point1=Point2}"));
    }

    static Stream<Arguments> nullKeyNonNullValueProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<Object, String> map = new LinkedHashMap<>();
            map.put(null, "value");
            return map;
        })), "{null=value}"));
    }

    static Stream<Arguments> nonNullKeyNullValueProvider() {
        return Stream.of(arguments(((Supplier<Map<?, ?>>) (() -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("key", null);
            return map;
        })), "{key=null}"));
    }

//     @Test
//     void testMapToStringEmptyMap() {
//         Map<String, Integer> empty = new HashMap<>();
//         assertEquals("{}", MapUtilities.mapToString(empty));
//     }

//     @Test
//     void testMapToStringSingleEntry() {
//         Map<String, Integer> map = new LinkedHashMap<>();
//         map.put("a", 1);
//         assertEquals("{a=1}", MapUtilities.mapToString(map));
//     }

//     @Test
//     void testMapToStringMultipleEntries() {
//         Map<String, String> map = new LinkedHashMap<>();
//         map.put("foo", "bar");
//         map.put("baz", "qux");
//         assertEquals("{foo=bar, baz=qux}", MapUtilities.mapToString(map));
//     }

//     @Test
//     void testMapToStringWithNulls() {
//         Map<String, String> map = new LinkedHashMap<>();
//         map.put("a", null);
//         map.put(null, "b");
//         assertEquals("{a=null, null=b}", MapUtilities.mapToString(map));
//     }

//     @Test
//     void testMapToStringSelfReferenceKeyAndValue() {
//         // Use a LinkedHashMap to guarantee iteration order for the test.
//         Map<Object, Object> map = new LinkedHashMap<>();
//         // key is the map itself
//         map.put(map, "value");
//         // value is the map itself
//         map.put("key", map);
//         String result = MapUtilities.mapToString(map);
//         // Expected format: {(this Map)=value, key=(this Map)}
//         assertTrue(result.startsWith("{"));
//         assertTrue(result.endsWith("}"));
//         assertTrue(result.contains("(this Map)"));
//         // Verify both self‑reference markers appear.
//         assertTrue(result.contains("(this Map)=value") || result.contains("{(this Map)=value"));
//         assertTrue(result.contains("key=(this Map)"));
//     }

//     @ParameterizedTest(name = "[{index}] Empty Map")
//     @MethodSource("emptyMapProvider")
//     void testEmptyMap(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Single Entry")
//     @MethodSource("singleEntryProvider")
//     void testSingleEntry(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Multiple Entries")
//     @MethodSource("multipleEntriesProvider")
//     void testMultipleEntries(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Self‑Reference as Key")
//     @MethodSource("selfReferenceKeyProvider")
//     void testSelfReferenceKey(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Self‑Reference as Value")
//     @MethodSource("selfReferenceValueProvider")
//     void testSelfReferenceValue(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Self‑Reference as Both Key and Value")
//     @MethodSource("selfReferenceBothProvider")
//     void testSelfReferenceBoth(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Null Key and Null Value")
//     @MethodSource("nullKeyAndValueProvider")
//     void testNullKeyAndValue(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Empty EnumMap")
//     @MethodSource("emptyEnumMapProvider")
//     void testEmptyEnumMap(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] TreeMap Natural Ordering")
//     @MethodSource("treeMapProvider")
//     void testTreeMapNaturalOrdering(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Self‑Reference Key Mixed with Other Entries")
//     @MethodSource("selfReferenceKeyMixedProvider")
//     void testSelfReferenceKeyMixed(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Self‑Reference Value Mixed with Other Entries")
//     @MethodSource("selfReferenceValueMixedProvider")
//     void testSelfReferenceValueMixed(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Nested Map as Value")
//     @MethodSource("nestedMapProvider")
//     void testNestedMapAsValue(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Unmodifiable Map")
//     @MethodSource("unmodifiableMapProvider")
//     void testUnmodifiableMap(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Custom Object Keys and Values")
//     @MethodSource("customObjectProvider")
//     void testCustomObjectKeysAndValues(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Null Key with Non‑Null Value")
//     @MethodSource("nullKeyNonNullValueProvider")
//     void testNullKeyNonNullValue(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }

//     @ParameterizedTest(name = "[{index}] Non‑Null Key with Null Value")
//     @MethodSource("nonNullKeyNullValueProvider")
//     void testNonNullKeyNullValue(Supplier<Map<?, ?>> mapSupplier, String expected) {
//         Map<?, ?> map = mapSupplier.get();
//         assertEquals(expected, MapUtilities.mapToString(map));
//     }
}