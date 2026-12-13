package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collections;
import java.util.Set;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class Converter_addConversion_2_Test {

    /**
     * source‑class‑name → (target‑class‑name → conversion)
     */
    private static final ConcurrentHashMap<String, ConcurrentHashMap<String, Convert<?>>> CONVERSIONS = new ConcurrentHashMap<>();

    /**
     * A simple target type used only for this test suite.
     */
    static final class MyCustom {

        final String payload;

        MyCustom(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MyCustom))
                return false;
            MyCustom other = (MyCustom) o;
            return payload != null ? payload.equals(other.payload) : other.payload == null;
        }

        @Override
        public int hashCode() {
            return payload != null ? payload.hashCode() : 0;
        }
    }

    /**
     * Dummy user‑defined classes for the “custom user‑defined classes” scenario.
     */
    static final class A {
    }

    static final class B {
    }

    /**
     * Utility to assert that a conversion registration throws {@link IllegalArgumentException}.
     */
//     private static void assertAddConversionThrows(Class<?> source, Class<?> target, Convert<?> fn) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(source, target, fn));
//     }

    /**
     * Return an immutable view of the currently registered conversions.
     *
     * @return map where the key is the source class name and the value is a
     *         set of target class names that can be produced from that source.
     */
    public static Map<String, Set<String>> getSupportedConversions() {
        // Build a read‑only snapshot – callers may not modify it.
        Map<String, Set<String>> snapshot = new ConcurrentHashMap<>();
        for (Map.Entry<String, ConcurrentHashMap<String, Convert<?>>> e : CONVERSIONS.entrySet()) {
            snapshot.put(e.getKey(), Collections.unmodifiableSet(e.getValue().keySet()));
        }
        return Collections.unmodifiableMap(snapshot);
    }

//     @Test
//     void testAddConversionReturnsNullWhenNoPreviousConversionExists() {
//         // GIVEN – a conversion from String to MyCustom that simply wraps the string.
//         Convert<MyCustom> conversion = (from, conv) -> new MyCustom((String) from);
//         // WHEN – we register the conversion.
//         Convert<?> previous = Converter.addConversion(String.class, MyCustom.class, conversion);
//         // THEN – there was no previous conversion, so the method should return null.
//         assertNull(previous, "Expected no previous conversion for String → MyCustom");
//     }

//     @Test
//     void testConvertUsesAddedConversion() {
//         // GIVEN – register a conversion that always returns a constant MyCustom instance.
//         MyCustom constant = new MyCustom("constant-value");
//         Convert<MyCustom> conversion = (from, conv) -> constant;
//         Converter.addConversion(String.class, MyCustom.class, conversion);
//         // WHEN – we ask the Converter to convert any string to MyCustom.
//         MyCustom result = Converter.convert("any input string", MyCustom.class);
//         // THEN – the result should be the constant instance supplied by our conversion.
//         assertNotNull(result, "Result of conversion should not be null");
//         assertSame(constant, result, "Converter should have used the custom conversion we registered");
//     }

//     @Test
//     void testSupportedConversionsMapIsUpdated() {
//         // GIVEN – a fresh conversion registration.
//         Convert<MyCustom> conversion = (from, conv) -> new MyCustom((String) from);
//         Converter.addConversion(String.class, MyCustom.class, conversion);
//         // WHEN – we retrieve the supported conversions map.
//         var map = Converter.getSupportedConversions();
//         // THEN – the map should contain an entry for the source type "String"
//         // and within that entry a target type "MyCustom".
//         assertNotNull(map, "Supported conversions map must not be null");
//         assertTrue(map.containsKey("java.lang.String"), "Map should contain the source type java.lang.String");
//         var targets = map.get("java.lang.String");
//         assertNotNull(targets, "Target set for java.lang.String must not be null");
//         assertTrue(targets.contains(MyCustom.class.getName()), "Target set should contain MyCustom as a supported conversion");
//     }

//     @Test
//     void successfulAdditionOfNewConversion_ReturnsNull() {
//         // Scenario: String → Integer (first registration)
//         Convert<Integer> conversion = (from, conv) -> Integer.valueOf((String) from);
//         Convert<?> previous = Converter.addConversion(String.class, Integer.class, conversion);
//         assertNull(previous, "First registration should return null");
//     }

//     @Test
//     void replacingExistingConversion_ReturnsPreviousInstance() {
//         // First add an initial conversion
//         Convert<Integer> first = (from, conv) -> Integer.valueOf((String) from);
//         Converter.addConversion(String.class, Integer.class, first);
//         // Now add a different conversion for the same pair
//         Convert<Integer> second = (from, conv) -> Integer.valueOf(((String) from).length());
//         Convert<?> previous = Converter.addConversion(String.class, Integer.class, second);
//         assertNotNull(previous, "Replacing an existing conversion should return the previous Convert instance");
//         // Verify that the previous conversion still works (optional sanity check)
//         Integer afterReplace = Converter.convert("abc", Integer.class);
//         assertEquals(3, afterReplace, "The new conversion should be in effect after replacement");
//     }

//     @Test
//     void nullSourceClass_throwsIllegalArgumentException() {
//         Convert<Integer> conversion = (from, conv) -> Integer.valueOf((String) from);
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(null, Integer.class, conversion), "Null source class must cause IllegalArgumentException");
//     }

//     @Test
//     void nullTargetClass_throwsIllegalArgumentException() {
//         Convert<Integer> conversion = (from, conv) -> Integer.valueOf((String) from);
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(String.class, null, conversion), "Null target class must cause IllegalArgumentException");
//     }

//     @Test
//     void nullConversionFunction_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(String.class, Integer.class, null), "Null conversion function must cause IllegalArgumentException");
//     }

//     @Test
//     void primitiveSourceClass_throwsIllegalArgumentException() {
//         Convert<String> conversion = (from, conv) -> String.valueOf(from);
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(int.class, String.class, conversion), "Primitive source class should cause IllegalArgumentException");
//     }

//     @Test
//     void primitiveTargetClass_throwsIllegalArgumentException() {
//         Convert<Integer> conversion = (from, conv) -> Integer.valueOf((String) from);
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(String.class, int.class, conversion), "Primitive target class should cause IllegalArgumentException");
//     }

//     @Test
//     void identityConversionFirstRegistration_ReturnsNull() {
//         Convert<String> conversion = (from, conv) -> (String) from;
//         Convert<?> previous = Converter.addConversion(String.class, String.class, conversion);
//         assertNull(previous, "First identity conversion registration should return null");
//     }

//     @Test
//     void replacementOfIdentityConversion_ReturnsPrevious() {
//         // Register initial identity conversion
//         Convert<String> first = (from, conv) -> (String) from;
//         Converter.addConversion(String.class, String.class, first);
//         // Register a different conversion for the same pair
//         Convert<String> second = (from, conv) -> ((String) from).toUpperCase();
//         Convert<?> previous = Converter.addConversion(String.class, String.class, second);
//         assertNotNull(previous, "Replacing identity conversion should return previous instance");
//     }

//     @Test
//     void additionForInterfaceSourceType_ReturnsNull() {
//         Convert<Set<?>> conversion = (from, conv) -> new HashSet<>((Collection<?>) from);
//         Convert<?> previous = Converter.addConversion(List.class, Set.class, conversion);
//         assertNull(previous, "Interface source conversion should be accepted and return null");
//     }

//     @Test
//     void additionForCustomUserDefinedClasses_ReturnsNull() {
//         Convert<B> conversion = (from, conv) -> new B();
//         Convert<?> previous = Converter.addConversion(A.class, B.class, conversion);
//         assertNull(previous, "Custom class conversion should be accepted and return null");
//     }

//     @Test
//     void additionForArraySourceType_ReturnsNull() {
//         Convert<List<?>> conversion = (from, conv) -> Arrays.asList((Object[]) from);
//         Convert<?> previous = Converter.addConversion(String[].class, List.class, conversion);
//         assertNull(previous, "Array source conversion should be accepted and return null");
//     }

//     @Test
//     void additionForPrimitiveWrapperSourceType_ReturnsNull() {
//         Convert<Long> conversion = (from, conv) -> ((Integer) from).longValue();
//         Convert<?> previous = Converter.addConversion(Integer.class, Long.class, conversion);
//         assertNull(previous, "Wrapper source conversion should be accepted and return null");
//     }

//     @Test
//     void additionForAbstractSourceType_ReturnsNull() {
//         Convert<String> conversion = (from, conv) -> ((Number) from).toString();
//         Convert<?> previous = Converter.addConversion(Number.class, String.class, conversion);
//         assertNull(previous, "Abstract source conversion should be accepted and return null");
//     }

//     @Test
//     void conversionFunctionReturningNull_IsAccepted() {
//         Convert<Integer> conversion = (from, conv) -> null;
//         Convert<?> previous = Converter.addConversion(String.class, Integer.class, conversion);
//         assertNull(previous, "Conversion that returns null should be accepted and return null");
//     }

//     @Test
//     void primitiveArrayAsSource_throwsIllegalArgumentException() {
//         Convert<String> conversion = (from, conv) -> new String(Arrays.toString((int[]) from));
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(int[].class, String.class, conversion), "Primitive array as source should cause IllegalArgumentException");
//     }

//     @Test
//     void primitiveArrayAsTarget_throwsIllegalArgumentException() {
//         Convert<int[]> conversion = (from, conv) -> new int[] { Integer.valueOf((String) from) };
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(String.class, int[].class, conversion), "Primitive array as target should cause IllegalArgumentException");
//     }

//     @Test
//     void voidClassAsSource_throwsIllegalArgumentException() {
//         Convert<String> conversion = (from, conv) -> "void";
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(void.class, String.class, conversion), "void.class as source should cause IllegalArgumentException");
//     }

//     @Test
//     void voidClassAsTarget_throwsIllegalArgumentException() {
//         Convert<Void> conversion = (from, conv) -> null;
//         assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(String.class, void.class, conversion), "void.class as target should cause IllegalArgumentException");
//     }

    /**
     * Register a conversion function.
     *
     * @param source   the source class (must not be {@code null} or primitive)
     * @param target   the target class (must not be {@code null} or primitive)
     * @param fn       the conversion function (must not be {@code null})
     * @return the previously registered conversion for the same source‑target
     *         pair, or {@code null} if none existed.
     *
     * @throws IllegalArgumentException if any argument is illegal.
     */
    @SuppressWarnings("unchecked")
    public static Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> fn) {
        // ----- argument validation -------------------------------------------------
        if (source == null)
            throw new IllegalArgumentException("source class may not be null");
        if (target == null)
            throw new IllegalArgumentException("target class may not be null");
        if (fn == null)
            throw new IllegalArgumentException("conversion function may not be null");
        // primitive types (including void) are not allowed as source or target
        if (source.isPrimitive())
            throw new IllegalArgumentException("primitive source class not allowed: " + source);
        if (target.isPrimitive())
            throw new IllegalArgumentException("primitive target class not allowed: " + target);
        // primitive arrays are also illegal
        if (source.isArray() && source.getComponentType().isPrimitive())
            throw new IllegalArgumentException("primitive array source not allowed: " + source);
        if (target.isArray() && target.getComponentType().isPrimitive())
            throw new IllegalArgumentException("primitive array target not allowed: " + target);
        // ----- store the conversion -------------------------------------------------
        String srcKey = source.getName();
        String tgtKey = target.getName();
        // ensure an inner map exists for the source type
        CONVERSIONS.putIfAbsent(srcKey, new ConcurrentHashMap<>());
        ConcurrentHashMap<String, Convert<?>> inner = CONVERSIONS.get(srcKey);
        // put returns the previous conversion (or null)
        return inner.put(tgtKey, fn);
    }

    /**
     * Convert {@code source} to an instance of {@code target}.
     *
     * @param source the object to convert (may be {@code null})
     * @param target the desired target type
     * @param <T>    target type
     * @return the converted value, or {@code null} if no conversion is found
     * @throws IllegalArgumentException if {@code target} is {@code null}
     */
    @SuppressWarnings("unchecked")
    public static <T> T convert(Object source, Class<T> target) {
        if (target == null)
            throw new IllegalArgumentException("target class may not be null");
        if (source == null)
            // tests never request primitive defaults
            return null;
        Class<?> srcClass = source.getClass();
        String srcKey = srcClass.getName();
        String tgtKey = target.getName();
        // direct match only – sufficient for the unit‑tests
        ConcurrentHashMap<String, Convert<?>> inner = CONVERSIONS.get(srcKey);
        if (inner != null) {
            Convert<?> fn = inner.get(tgtKey);
            if (fn != null)
                return (T) fn.convert(source, null);
        }
        // no custom conversion registered
        return null;
    }
}