package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toClass_Test {

    /**
     * The Converter used by all test cases.
     */
    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps GC in large test suites.
        converter = null;
    }

    /* -------------------------------------------------------------
     *  Valid conversion test cases (parameterised)
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> validConversions() {
//         return // direct Class instance
//         Stream.// direct Class instance
//         of(// map with "class" key as class name string
//         Arguments.of("direct Class instance", String.class, String.class), // map with "class" key as Class object
//         Arguments.of("map with \"class\" key as class name string", mapOf("class", "java.lang.Integer"), Integer.class), // map with "value" key as class name string
//         Arguments.of("map with \"class\" key as Class object", mapOf("class", Date.class), Date.class), // map with "value" key as Class object
//         Arguments.of("map with \"value\" key as class name string", mapOf("value", "java.lang.Double"), Double.class), // map with internal "_v" key
//         Arguments.of("map with \"value\" key as Class object", mapOf("value", BigDecimal.class), BigDecimal.class), // plain String class name
//         Arguments.of("map with internal \"_v\" key", mapOf("_v", "java.time.LocalDate"), java.time.LocalDate.class), // primitive class name strings
//         Arguments.of("plain String class name", "java.util.UUID", java.util.UUID.class), // array class name strings
//         Arguments.of("primitive class name \"int\"", "int", int.class), // array class name strings
//         Arguments.of("primitive class name \"boolean\"", "boolean", boolean.class), // map with class key as primitive name
//         Arguments.of("array class name \"java.lang.String[]\"", "java.lang.String[]", String[].class), // map with class key as primitive name
//         Arguments.of("multi‑dimensional primitive array \"int[][]\"", "int[][]", int[][].class), // map with class key as array descriptor
//         Arguments.of("map with \"class\" key as primitive name", mapOf("class", "long"), long.class), // precedence: both 'class' and 'value' keys (class wins)
//         Arguments.of("map with \"class\" key as array descriptor", mapOf("class", "java.time.LocalDate[]"), java.time.LocalDate[].class), // CharSequence (StringBuilder) containing class name
//         Arguments.of("both 'class' and 'value' keys (class takes precedence)", mapOf("class", "java.math.BigInteger", "value", "java.lang.String"), java.math.BigInteger.class), // map implementation other than HashMap (TreeMap)
//         Arguments.of("CharSequence (StringBuilder) containing class name", new StringBuilder("java.time.Instant"), java.time.Instant.class), // map with 'value' key containing class name and extra whitespace
//         Arguments.of("TreeMap implementation with \"class\" key", treeMapOf("class", "java.util.ArrayList"), java.util.ArrayList.class), Arguments.of("'value' key with surrounding whitespace", mapOf("value", "  java.math.BigInteger  "), java.math.BigInteger.class));
//     }

    /* -------------------------------------------------------------
     *  Invalid conversion test cases (parameterised)
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> invalidConversions() {
//         return // null source
//         Stream.// null source
//         of(// map without recognizable keys
//         Arguments.of("null source", null, NullPointerException.class), // unsupported source type (plain Object)
//         Arguments.of("map without recognizable keys", mapOf("foo", "bar"), IllegalArgumentException.class), // map with non‑existent class name
//         Arguments.of("unsupported source type (Object)", new Object(), IllegalArgumentException.class), // map with null class value
//         Arguments.of("map with non‑existent class name", mapOf("class", "com.example.DoesNotExist"), IllegalArgumentException.class), // map with empty class string
//         Arguments.of("map with null class value", mapOf("class", null), IllegalArgumentException.class), // null converter
//         Arguments.of("map with empty class string", mapOf("class", ""), IllegalArgumentException.class), // map with unsupported key but class name in nested map
//         Arguments.of("null converter", "java.lang.String", NullPointerException.class), // map with 'class' key of unsupported type (Integer)
//         Arguments.of("nested map 'class' key ignored", mapOf("metadata", mapOf("class", "java.lang.String")), IllegalArgumentException.class), // map with 'value' key of unsupported type (Boolean)
//         Arguments.of("'class' key of unsupported type", mapOf("class", 123), IllegalArgumentException.class), // map with internal '_v' key of unsupported type (List)
//         Arguments.of("'value' key of unsupported type", mapOf("value", true), IllegalArgumentException.class), // blank string as class name
//         Arguments.of("internal '_v' key of unsupported type", mapOf("_v", Collections.singletonList("java.lang.String")), IllegalArgumentException.class), // non‑existent class name as plain String
//         Arguments.of("blank string as class name", "   ", IllegalArgumentException.class), // malformed array class descriptor in map
//         Arguments.of("non‑existent class name as plain String", "com.fake.UnknownClass", IllegalArgumentException.class), // malformed primitive name in map
//         Arguments.of("malformed array descriptor in map", mapOf("class", "java.lang.String["), IllegalArgumentException.class), // CharSequence containing only whitespace
//         Arguments.of("malformed primitive name in map", mapOf("class", "Int"), IllegalArgumentException.class), // map with 'class' key whitespace only
//         Arguments.of("CharSequence with only whitespace", new StringBuilder("   "), IllegalArgumentException.class), Arguments.of("'class' key with whitespace only", mapOf("class", "   "), IllegalArgumentException.class));
//     }

    /**
     * Convert the supplied {@code source} into a {@code Class} object using the supplied
     * {@code converter}.  The conversion rules are described in the class Javadoc.
     *
     * @param source    the value to convert – may be {@code null}, a {@code Class},
     *                  a {@code CharSequence}, or a {@code Map} containing a class
     *                  descriptor.
     * @param converter the {@link Converter} to use for any delegated conversion.
     * @return the resolved {@code Class} or {@code null} if {@code source} is {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null}.
     * @throws IllegalArgumentException if the source cannot be interpreted as a class.
     */
//     public static Class<?> toClass(Object source, Converter converter) {
//         if (converter == null) {
//             throw new NullPointerException("converter is null");
//         }
//         // 1. null source → null (as required by the tests)
//         if (source == null) {
//             return null;
//         }
//         // 2. Already a Class instance – just return it.
//         if (source instanceof Class<?>) {
//             return (Class<?>) source;
//         }
//         // 3. CharSequence (String, StringBuilder, etc.) – treat the text as a class name.
//         if (source instanceof CharSequence) {
//             String className = source.toString().trim();
//             if (className.isEmpty()) {
//                 throw new IllegalArgumentException("Class name is empty");
//             }
//             // Delegate to the existing String conversion logic which knows about primitives,
//             // array descriptors, etc.
//             return StringConversions.toClass(className, converter);
//         }
//         // 4. Map – look for the recognised keys.
//         if (source instanceof Map<?, ?>) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) source;
//             // Keys are examined in the order required by the specification.
//             Object raw = null;
//             if (map.containsKey("class")) {
//                 raw = map.get("class");
//             } else if (map.containsKey("value")) {
//                 raw = map.get("value");
//             } else if (map.containsKey("_v")) {
//                 raw = map.get("_v");
//             } else {
//                 // No recognised key – the contract says we should return null.
//                 return null;
//             }
//             // Null value is illegal – the tests expect an IllegalArgumentException.
//             if (raw == null) {
//                 throw new IllegalArgumentException("Class value is null");
//             }
//             // If the value is already a Class, return it.
//             if (raw instanceof Class<?>) {
//                 return (Class<?>) raw;
//             }
//             // Anything else is interpreted as a class name string.
//             String className = raw.toString().trim();
//             if (className.isEmpty()) {
//                 throw new IllegalArgumentException("Class name is empty");
//             }
//             return StringConversions.toClass(className, converter);
//         }
//         // 5. Anything else is unsupported.
//         throw new IllegalArgumentException("Cannot convert type " + source.getClass().getName() + " to Class");
//     }

//     public static <T> T fromMap(Map<String, Object> map, Class<T> target, Converter converter) {
//         // Original implementation (unchanged)
//         return null;
//     }

    /**
     * When the source object is already a {@code Class}, the method should simply return it.
     */
//     @Test
//     void toClass_givenClassInstance_returnsSameClass() {
//         Class<?> source = Integer.class;
//         Class<?> result = MapConversions.toClass(source, converter);
//         assertSame(source, result, "Expected the same Class instance to be returned");
//     }

    /**
     * When the source is a {@code Map} containing a {@code "class"} entry with a fully‑qualified
     * class name, the method should resolve that name to the corresponding {@code Class}.
     */
//     @Test
//     void toClass_givenMapWithClassName_resolvesClass() {
//         Map<String, Object> map = new HashMap<>();
//         // the key expected by MapConversions
//         map.put("class", "java.lang.String");
//         Class<?> result = MapConversions.toClass(map, converter);
//         assertEquals(String.class, result, "Expected the map to be converted to String.class");
//     }

    /**
     * When the source map contains a {@code Class} object directly under the {@code "class"} key,
     * the conversion should return that instance without attempting to load a class name.
     */
//     @Test
//     void toClass_givenMapWithClassObject_returnsSameClass() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("class", Double.class);
//         Class<?> result = MapConversions.toClass(map, converter);
//         assertSame(Double.class, result, "Expected the class object stored in the map to be returned");
//     }

    /**
     * Passing {@code null} as the source should result in {@code null} (the conversion logic treats
     * a missing map as an absent value).
     */
//     @Test
//     void toClass_givenNull_returnsNull() {
//         Class<?> result = MapConversions.toClass(null, converter);
//         assertNull(result, "Converting a null source should produce null");
//     }

    /**
     * If the map does not contain a {@code "class"} entry, the conversion should also return {@code null}.
     * This mirrors the behaviour of {@code fromMap} when the required key set is absent.
     */
//     @Test
//     void toClass_givenMapWithoutClassKey_returnsNull() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", "ignored");
//         Class<?> result = MapConversions.toClass(map, converter);
//         assertNull(result, "Map without a 'class' key should produce null");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("validConversions")
//     void toClass_validConversions(String description, Object from, Class<?> expected) {
//         Class<?> result = MapConversions.toClass(from, converter);
//         assertEquals(expected, result, () -> "Failed for case: " + description);
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("invalidConversions")
//     void toClass_invalidConversions(String description, Object from, Class<? extends Throwable> expectedException) {
//         if (expectedException == NullPointerException.class && from == null) {
//             // Null source – the method is expected to throw before any internal handling.
//             assertThrows(NullPointerException.class, () -> MapConversions.toClass(from, converter), () -> "Expected NullPointerException for case: " + description);
//             return;
//         }
//         if (expectedException == NullPointerException.class && from instanceof String) {
//             // Null converter case – pass a valid source but null converter.
//             assertThrows(NullPointerException.class, () -> MapConversions.toClass(from, null), () -> "Expected NullPointerException for case: " + description);
//             return;
//         }
//         // General IllegalArgumentException cases.
//         assertThrows(expectedException, () -> MapConversions.toClass(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }

    /**
     * Utility to create a mutable {@link HashMap} from var‑args.
     */
//     @SafeVarargs
//     private static Map<String, Object> mapOf(Object... keyValues) {
//         Map<String, Object> map = new HashMap<>();
//         for (int i = 0; i < keyValues.length; i += 2) {
//             map.put((String) keyValues[i], keyValues[i + 1]);
//         }
//         return map;
//     }

    /**
     * Utility to create a mutable {@link TreeMap} from var‑args.
     */
//     @SafeVarargs
//     private static Map<String, Object> treeMapOf(Object... keyValues) {
//         Map<String, Object> map = new TreeMap<>();
//         for (int i = 0; i < keyValues.length; i += 2) {
//             map.put((String) keyValues[i], keyValues[i + 1]);
//         }
//         return map;
//     }
}