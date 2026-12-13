import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_isConversionSupportedFor_Test {

//     private Converter converter;

    class LocalSubNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0.0F;
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    /* --------------------------------------------------------------------- */
//     class LocalSubNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0.0F;
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    class Foo {
    }

    class Bar {
    }

    class SubNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0.0F;
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

//     class LocalSubNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0.0F;
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh Converter instance to avoid cross‑test cache interference.
//         converter = new Converter(defaultOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the static conversion cache so that tests are isolated.
        clearStaticCache();
    }

    /**
     * Simple options implementation – we only need the defaults for these tests.
     */
//     private static ConverterOptions defaultOptions() {
//         return new ConverterOptions() {
// 
//             @Override
//             public <T> T getCustomOption(String name) {
//                 return null;
//             }
//         };
//     }

    /**
     * Clears the internal static conversion cache via reflection.
     */
//     private static void clearStaticCache() {
//         try {
//             Field cacheField = Converter.class.getDeclaredField("FULL_CONVERSION_CACHE");
//             cacheField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map<?, ?> cache = (Map<?, ?>) cacheField.get(null);
//             cache.clear();
//         } catch (NoSuchFieldException | IllegalAccessException ignored) {
//             // If the internal field name changes, the tests will still run – the cache simply won't be cleared.
//         }
//     }

    /**
     * Returns the private UNSUPPORTED sentinel instance.
     */
//     private static Object getUnsupportedSentinel() throws Exception {
//         Field f = Converter.class.getDeclaredField("UNSUPPORTED");
//         f.setAccessible(true);
//         return f.get(null);
//     }

    /**
     * Convenience wrapper for creating a {@link ConversionPair}.
     */
//     private static Object pair(Class<?> src, Class<?> tgt) {
//         try {
//             Method m = Converter.class.getMethod("pair", Class.class, Class.class);
//             return m.invoke(null, src, tgt);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    static Stream<Arguments> cacheHandlingProvider() {
        return Stream.of(Arguments.of(String.class, Integer.class, true, "A conversion for String→Integer has been cached (via addConversion) with a real Convert implementation."), Arguments.of(String.class, Boolean.class, false, "A conversion for String→Boolean has been cached as the special UNSUPPORTED sentinel."));
    }

    static Stream<Arguments> directDbConversionProvider() {
        return Stream.of(Arguments.of(Long.class, String.class, true, "No cache entry exists, but getConversionFromDBs finds a valid Convert implementation for Long→String."), Arguments.of(Float.class, LocalDate.class, false, "getConversionFromDBs returns null (or an invalid conversion) for Float→LocalDate."));
    }

    static Stream<Arguments> collectionConversionProvider() {
        return Stream.of(Arguments.of(ArrayList.class, HashSet.class, true, "isCollectionConversionSupported reports true for List→Set."));
    }

    static Stream<Arguments> arrayToArrayProvider() {
        return Stream.of(Arguments.of(Integer[].class, Object[].class, true, "Both source and target are arrays. Target component type is Object, which is always accepted."), Arguments.of(Integer[].class, String[].class, true, "Array‑to‑array where component conversion Integer→String is supported (registered via addConversion)."), Arguments.of(Integer[].class, Date[].class, false, "Array‑to‑array where component conversion Integer→Date is not supported."));
    }

    static Stream<Arguments> inheritedConversionProvider() {
        // Simulate a custom subclass for the test
        class LocalSubNumber extends Number {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                return 0L;
            }

            @Override
            public float floatValue() {
                return 0.0F;
            }

            @Override
            public double doubleValue() {
                return 0.0;
            }
        }
        return Stream.of(Arguments.of(LocalSubNumber.class, Number.class, true, "No direct or collection conversion exists, but getInheritedConverter finds a conversion from SubNumber to Number."));
    }

    static Stream<Arguments> identityConversionProvider() {
        return Stream.of(Arguments.of(String.class, String.class, true, "When source and target are the same concrete class, conversion should be supported."), Arguments.of(Integer[].class, Integer[].class, true, "Identity conversion is also true for array types."));
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(int.class, Integer.class, false, "No explicit conversion is registered for primitive int → Integer."), Arguments.of(Integer.class, int.class, false, "Similarly, Integer → primitive int is not supported without a registered converter."));
    }

    static Stream<Arguments> primitiveArrayWrapperProvider() {
        return Stream.of(Arguments.of(int[].class, Integer[].class, false, "int[] → Integer[] requires a component conversion int → Integer which is unsupported."), Arguments.of(Integer[].class, int[].class, false, "Integer[] → int[] also fails because Integer → int conversion is not registered."));
    }

    static Stream<Arguments> arrayCollectionProvider() {
        return Stream.of(Arguments.of(String[].class, List.class, true, "Conversion from an array to a collection is supported when isCollectionConversionSupported reports true."), Arguments.of(List.class, String[].class, true, "Conversion from a collection to an array is also supported via the collection‑conversion path."));
    }

    static Stream<Arguments> multiDimArrayProvider() {
        return Stream.of(Arguments.of(Integer[][].class, Object[][].class, true, "Two‑dimensional Integer[][] → Object[][]: outer array sees Object[] component, inner conversion sees Object component → true."), Arguments.of(Integer[][].class, String[][].class, true, "Integer[][] → String[][] is supported because the inner component conversion Integer → String is registered."));
    }

    /**
     * Direct conversion that is known to be supported (String → Integer).
     */
    @Test
    void shouldReturnTrueForDirectSupportedConversion() {
        assertTrue(converter.isConversionSupportedFor(String.class, Integer.class), "String → Integer should be supported");
    }

    /**
     * A conversion that is not present in the built‑in tables (String → Thread).
     */
    @Test
    void shouldReturnFalseForUnsupportedConversion() {
        assertFalse(converter.isConversionSupportedFor(String.class, Thread.class), "String → Thread should not be supported");
    }

    /**
     * Collection conversion – List to Set is always supported.
     */
    @Test
    void shouldReturnTrueForCollectionConversion() {
        assertTrue(converter.isConversionSupportedFor(ArrayList.class, Set.class), "ArrayList → Set should be supported as a collection conversion");
    }

    /**
     * Array‑to‑array conversion where target component type is Object – always true.
     */
    @Test
    void shouldReturnTrueForArrayToObjectArrayConversion() {
        assertTrue(converter.isConversionSupportedFor(int[].class, Object[].class), "int[] → Object[] should be supported because target component is Object");
    }

    /**
     * Array‑to‑array conversion where component conversion exists (Integer → String).
     */
//     @Test
//     void shouldReturnTrueForArrayComponentConversion() {
//         // Register Integer → String conversion first.
//         Converter.addConversion(Integer.class, String.class, (from, conv) -> from.toString());
//         assertTrue(converter.isConversionSupportedFor(Integer[].class, String[].class), "Integer[] → String[] should be supported because Integer → String is supported");
//     }

    /**
     * Register a custom conversion and verify that the method recognises it.
     */
//     @Test
//     void shouldRecogniseCustomAddedConversion() {
//         // Register a dummy conversion from Foo to Bar.
//         Converter.addConversion(Foo.class, Bar.class, (from, conv) -> new Bar());
//         assertTrue(converter.isConversionSupportedFor(Foo.class, Bar.class), "Custom conversion Foo → Bar should be recognised as supported");
//     }

    /**
     * Verify that inheritance based conversion works – e.g., ArrayList (source) → List (target).
     */
    @Test
    void shouldReturnTrueForInheritedConversion() {
        assertTrue(converter.isConversionSupportedFor(ArrayList.class, List.class), "ArrayList → List should be supported via inheritance handling");
    }

    /**
     * Ensure that a conversion that is supported only through the collection path works for
     *  a generic Collection → List conversion.
     */
    @Test
    void shouldReturnTrueForGenericCollectionConversion() {
        assertTrue(converter.isConversionSupportedFor(HashSet.class, List.class), "HashSet → List should be supported as a generic collection conversion");
    }

    /**
     * Confirm that the method does not throw when null arguments are supplied – it should simply return false.
     */
    @Test
    void shouldReturnFalseWhenSourceOrTargetIsNull() {
        assertFalse(converter.isConversionSupportedFor(null, String.class), "null source should result in false");
        assertFalse(converter.isConversionSupportedFor(String.class, null), "null target should result in false");
    }

//     @ParameterizedTest(name = "{index}: Cache [{0}] → [{1}] expected={2}")
//     @MethodSource("cacheHandlingProvider")
//     void cacheHandlingTests(Class<?> source, Class<?> target, boolean expected, String description) throws Exception {
//         if (expected) {
//             // Register a real conversion; addConversion will populate the cache.
//             Converter.addConversion(source, target, (from, conv) -> null);
//         } else {
//             // Insert the UNSUPPORTED sentinel directly into the static cache.
//             Object pair = pair(source, target);
//             Field cacheField = Converter.class.getDeclaredField("FULL_CONVERSION_CACHE");
//             cacheField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> cache = (Map<Object, Object>) cacheField.get(null);
//             cache.put(pair, getUnsupportedSentinel());
//         }
//         boolean actual = converter.isConversionSupportedFor(source, target);
//         assertEquals(expected, actual, description);
//     }

    @ParameterizedTest(name = "{index}: DB [{0}] → [{1}] expected={2}")
    @MethodSource("directDbConversionProvider")
    void directDbConversionTests(Class<?> source, Class<?> target, boolean expected, String description) {
        boolean actual = converter.isConversionSupportedFor(source, target);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: Collection [{0}] → [{1}] expected={2}")
    @MethodSource("collectionConversionProvider")
    void collectionConversionTests(Class<?> source, Class<?> target, boolean expected, String description) {
        boolean actual = converter.isConversionSupportedFor(source, target);
        assertEquals(expected, actual, description);
    }

//     @ParameterizedTest(name = "{index}: Array [{0}] → [{1}] expected={2}")
//     @MethodSource("arrayToArrayProvider")
//     void arrayToArrayTests(Class<?> source, Class<?> target, boolean expected, String description) throws Exception {
//         // Register component conversion when needed
//         if (source == Integer[].class && target == String[].class && expected) {
//             Converter.addConversion(Integer.class, String.class, (from, conv) -> from.toString());
//         }
//         if (source == Integer[].class && target == String[].class && !expected) {
//             // Insert UNSUPPORTED sentinel for component conversion
//             Object compPair = pair(Integer.class, String.class);
//             Field cacheField = Converter.class.getDeclaredField("FULL_CONVERSION_CACHE");
//             cacheField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> cache = (Map<Object, Object>) cacheField.get(null);
//             cache.put(compPair, getUnsupportedSentinel());
//         }
//         boolean actual = converter.isConversionSupportedFor(source, target);
//         assertEquals(expected, actual, description);
//     }

    @ParameterizedTest(name = "{index}: Inherited [{0}] → [{1}] expected={2}")
    @MethodSource("inheritedConversionProvider")
    void inheritedConversionTests(Class<?> source, Class<?> target, boolean expected, String description) {
        boolean actual = converter.isConversionSupportedFor(source, target);
        assertEquals(expected, actual, description);
    }

    @Test
    void shouldReturnFalseWhenNoConversionIsSupported() {
        assertFalse(converter.isConversionSupportedFor(Thread.class, Instant.class), "All lookup steps (cache, DB, collection, inheritance) fail → false.");
    }

    @Test
    void shouldThrowNPEWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> converter.isConversionSupportedFor(null, String.class), "Passing a null source class should cause NullPointerException.");
    }

    @Test
    void shouldThrowNPEWhenTargetIsNull() {
        assertThrows(NullPointerException.class, () -> converter.isConversionSupportedFor(Integer.class, null), "Passing a null target class should cause NullPointerException.");
    }

    @ParameterizedTest(name = "{index}: Identity [{0}] → [{1}] expected={2}")
    @MethodSource("identityConversionProvider")
    void identityConversionTests(Class<?> source, Class<?> target, boolean expected, String description) {
        boolean actual = converter.isConversionSupportedFor(source, target);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: Primitive/Wrapper [{0}] → [{1}] expected={2}")
    @MethodSource("primitiveWrapperProvider")
    void primitiveWrapperTests(Class<?> source, Class<?> target, boolean expected, String description) {
        boolean actual = converter.isConversionSupportedFor(source, target);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: PrimitiveArray/WrapperArray [{0}] → [{1}] expected={2}")
    @MethodSource("primitiveArrayWrapperProvider")
    void primitiveArrayWrapperTests(Class<?> source, Class<?> target, boolean expected, String description) {
        boolean actual = converter.isConversionSupportedFor(source, target);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: Array/Collection [{0}] → [{1}] expected={2}")
    @MethodSource("arrayCollectionProvider")
    void arrayCollectionTests(Class<?> source, Class<?> target, boolean expected, String description) {
        boolean actual = converter.isConversionSupportedFor(source, target);
        assertEquals(expected, actual, description);
    }

//     @ParameterizedTest(name = "{index}: MultiDimArray [{0}] → [{1}] expected={2}")
//     @MethodSource("multiDimArrayProvider")
//     void multiDimArrayTests(Class<?> source, Class<?> target, boolean expected, String description) throws Exception {
//         if (source == Integer[][].class && target == String[][].class && expected) {
//             Converter.addConversion(Integer.class, String.class, (from, conv) -> from.toString());
//         }
//         boolean actual = converter.isConversionSupportedFor(source, target);
//         assertEquals(expected, actual, description);
//     }

    @Test
    void shouldSupportEnumToStringConversion() {
        assertTrue(converter.isConversionSupportedFor(java.time.DayOfWeek.class, String.class), "Enum values (e.g., DayOfWeek) can be converted to their name strings via a built‑in conversion.");
    }

//     @Test
//     void shouldRejectArrayConversionWhenComponentIsSentinelUnsupported() throws Exception {
//         // Register component conversion as UNSUPPORTED sentinel
//         Object compPair = pair(Integer.class, String.class);
//         Field cacheField = Converter.class.getDeclaredField("FULL_CONVERSION_CACHE");
//         cacheField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> cache = (Map<Object, Object>) cacheField.get(null);
//         cache.put(compPair, getUnsupportedSentinel());
//         // Now Integer[] → String[] should be false
//         assertFalse(converter.isConversionSupportedFor(Integer[].class, String[].class), "Component conversion Integer → String cached as UNSUPPORTED makes the array‑to‑array conversion unsupported.");
//     }

    @Test
    void shouldSupportConversionToObject() {
        assertTrue(converter.isConversionSupportedFor(String.class, Object.class), "Any concrete type can be assigned to Object; the method should treat this as a supported conversion.");
    }
}