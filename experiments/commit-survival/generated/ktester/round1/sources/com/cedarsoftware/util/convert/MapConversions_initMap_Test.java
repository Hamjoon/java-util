package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class MapConversions_initMap_Test {

    /**
     * The mock Converter passed to {@code initMap}.
     */
//     @Mock
    private Converter mockConverter;

    // "_v"
    private static final String V_KEY = MapConversions.V;

    /**
     * The key used to store the source object in the map.
     */
    public static final String V = "_v";

    /**
     * Simple POJO used to verify that arbitrary user‑defined objects are stored unchanged.
     */
    static class CustomObject {

        private final String id;

        private final int number;

        CustomObject(String id, int number) {
            this.id = id;
            this.number = number;
        }
        // getters, equals, hashCode omitted – not needed for the test
    }

    /**
     * User‑defined class that deliberately overrides {@code equals} and {@code hashCode}
     * to ensure {@code initMap} does not invoke them.
     */
    static class CustomEqualityObject {

        private final String key;

        private final int value;

        CustomEqualityObject(String key, int value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            // Intentionally broken – we do not want {@code initMap} to call this.
            return false;
        }

        @Override
        public int hashCode() {
            // Intentionally broken.
            return 0;
        }
    }

    /**
     * Provides test data for {@link #initMap_WithNullConverter(Object, Object, String)}.
     */
//     private static Stream<Arguments> provideInitMapWithNullConverter() {
//         return // basic types
//         // basic types
//         Stream.// date / custom object
//         of(// date / custom object
//         Arguments.of("sample string", "sample string", "Pass a regular String as the source object."), // date / custom object
//         Arguments.of(12345, 12345, "Pass an Integer (autoboxed) as the source object."), // primitive wrapper types
//         Arguments.of(null, null, "Pass null as the source object."), // primitive wrapper types
//         Arguments.of(new Date(0L), new Date(0L), "Pass a Date instance (epoch 0)."), // array types
//         Arguments.of(new CustomObject("id", 42), new CustomObject("id", 42), "Pass a user‑defined object."), // array types
//         Arguments.of(Boolean.TRUE, Boolean.TRUE, "Store a Boolean wrapper."), // array types
//         Arguments.of(Double.valueOf(3.1415), Double.valueOf(3.1415), "Store a Double wrapper."), // array types
//         Arguments.of(Long.valueOf(9999999999L), Long.valueOf(9999999999L), "Store a Long wrapper."), // array types
//         Arguments.of(Character.valueOf('Z'), Character.valueOf('Z'), "Store a Character wrapper."), // array types
//         Arguments.of(Short.valueOf((short) 7), Short.valueOf((short) 7), "Store a Short wrapper."), // collection types
//         Arguments.of(Byte.valueOf((byte) 5), Byte.valueOf((byte) 5), "Store a Byte wrapper."), // collection types
//         Arguments.of(new int[] { 1, 2, 3 }, new int[] { 1, 2, 3 }, "Pass a primitive int array."), // map type
//         Arguments.of(new String[] { "a", "b" }, new String[] { "a", "b" }, "Pass a String array."), // map type
//         Arguments.of(Arrays.asList("x", "y", "z"), Arrays.asList("x", "y", "z"), "Pass a List implementation."), // enum
//         Arguments.of(new HashSet<>(Arrays.asList(10, 20, 30)), new HashSet<>(Arrays.asList(10, 20, 30)), "Pass a Set implementation."), // lambda (Runnable)
//         Arguments.of(Collections.singletonMap("key", 42), Collections.singletonMap("key", 42), "Pass a Map instance."), // atomic type
//         Arguments.of(DayOfWeek.MONDAY, DayOfWeek.MONDAY, "Pass an enum constant."), // custom object that overrides equals/hashCode
//         Arguments.of((Runnable) () -> System.out.println("run"), (Runnable) () -> System.out.println("run"), "Pass a lambda expression implementing Runnable."), Arguments.of(new AtomicInteger(10), new AtomicInteger(10), "Pass an AtomicInteger."), Arguments.of(new CustomEqualityObject("key", 99), new CustomEqualityObject("key", 99), "Pass a user‑defined object that overrides equals() and hashCode()."));
//     }

    /**
     * Provides test data for {@link #initMap_WithNonNullConverter(Object, Object, String)}.
     */
//     private static Stream<Arguments> provideInitMapWithNonNullConverter() {
//         return Stream.of(Arguments.of("non‑null string", "non‑null string", "String together with a non‑null Converter."), Arguments.of(new Date(123456789L), new Date(123456789L), "Date object with a non‑null Converter."));
//     }

    /**
     * Initialise a map that contains a single entry – the supplied {@code source}
     * object stored under the {@link #V} key.
     *
     * @param source    the object to be stored; may be {@code null}
     * @param converter a {@link Converter} that is ignored; retained only for
     *                  backward compatibility with the original API
     * @return a {@link CompactLinkedMap} containing exactly one entry:
     *         {@code V -> source}
     */
    public static Map<String, Object> initMap(Object source, Converter converter) {
        // The converter is intentionally not used – the contract is to keep the
        // original instance unchanged.
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(V, source);
        return map;
    }

//     @Test
//     void initMapShouldContainProvidedObjectUnderVKey() {
//         // GIVEN
//         String original = "test-value";
//         // WHEN
//         Map<String, ?> result = MapConversions.initMap(original, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey(V_KEY), "Map must contain the key defined by MapConversions.V");
//         assertSame(original, result.get(V_KEY), "The value stored under the V key must be the original object");
//     }

//     @Test
//     void initMapShouldHandleNullInputObject() {
//         // GIVEN
//         Object original = null;
//         // WHEN
//         Map<String, ?> result = MapConversions.initMap(original, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null even when the input is null");
//         assertEquals(1, result.size(), "Map should still contain exactly one entry");
//         assertTrue(result.containsKey(V_KEY), "Map must contain the V key even for null input");
//         assertNull(result.get(V_KEY), "The value stored under the V key should be null when the input is null");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideInitMapWithNullConverter")
//     void initMap_WithNullConverter(Object from, Object expectedValue, String description) {
//         // WHEN
//         Map<String, ?> result = MapConversions.initMap(from, null);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey(V_KEY), "Map must contain the key defined by MapConversions.V");
//         assertSame(expectedValue, result.get(V_KEY), "The stored value must be the exact same instance that was supplied");
//         assertEquals(CompactLinkedMap.class, result.getClass(), "Map should be an instance of CompactLinkedMap");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideInitMapWithNonNullConverter")
//     void initMap_WithNonNullConverter(Object from, Object expectedValue, String description) {
//         // WHEN
//         Map<String, ?> result = MapConversions.initMap(from, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey(V_KEY), "Map must contain the key defined by MapConversions.V");
//         assertSame(expectedValue, result.get(V_KEY), "The stored value must be the exact same instance that was supplied");
//         assertEquals(CompactLinkedMap.class, result.getClass(), "Map should be an instance of CompactLinkedMap");
//     }
}