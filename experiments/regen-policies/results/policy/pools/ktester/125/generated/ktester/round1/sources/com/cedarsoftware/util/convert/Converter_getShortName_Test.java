import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_getShortName_Test {

    /**
     * Simple user‑defined class used for array‑of‑custom‑class tests.
     */
    static class MyCustomClass {
    }

    /**
     * Outer class containing a static inner class to test inner‑class name handling.
     */
    static class OuterClass {

        static class InnerClass {
        }
    }

    static class InnerClass {
    }

//     static class InnerClass {
    }

    /**
     * Inserts a custom name for the given array class and returns a Runnable that
     *  removes the entry – useful for try‑finally cleanup.
     */
    private static AutoCloseable withCustomArrayName(Class<?> arrayClass, String customName) throws Exception {
        Map<Class<?>, String> map = getCustomArrayNamesMap();
        String previous = map.put(arrayClass, customName);
        return () -> {
            if (previous != null) {
                map.put(arrayClass, previous);
            } else {
                map.remove(arrayClass);
            }
        };
    }

    /**
     * Parameter source for simple, non‑array types (including primitives).
     */
    private static Stream<Arguments> simpleTypeProvider() {
        return Stream.of(Arguments.of(String.class, "String", "Regular class"), Arguments.of(ArrayList.class, "ArrayList", "Another regular class"), Arguments.of(int.class, "int", "Primitive int"), Arguments.of(boolean.class, "boolean", "Primitive boolean"), Arguments.of(void.class, "void", "Void type"));
    }

    /**
     * Parameter source for default array handling (no custom mapping).
     */
    private static Stream<Arguments> defaultArrayProvider() {
        return Stream.of(Arguments.of(Object[].class, "Object[]", "Object array"), Arguments.of(String[].class, "String[]", "String array"), Arguments.of(int[].class, "int[]", "Primitive int array"), Arguments.of(int[][].class, "int[][]", "Two‑dimensional primitive array"), Arguments.of(String[][].class, "String[][]", "Two‑dimensional String array"), Arguments.of(Converter_getShortName_Test.MyCustomClass[].class, "MyCustomClass[]", "Array of user‑defined class"), Arguments.of(Integer[].class, "Integer[]", "Array of wrapper Integer"), Arguments.of(Boolean[].class, "Boolean[]", "Array of wrapper Boolean"), Arguments.of(Converter_getShortName_Test.OuterClass.InnerClass[].class, "InnerClass[]", "Array of static inner class"));
    }

//     @Test
//     void getShortName_returnsSimpleName_forRegularClass() {
//         String shortName = Converter.getShortName(String.class);
//         Assertions.assertEquals("String", shortName);
//     }

//     @Test
//     void getShortName_returnsFullName_forJavaUtilDate() {
//         // The method has a special case for java.util.Date
//         String shortName = Converter.getShortName(Date.class);
//         Assertions.assertEquals(Date.class.getName(), shortName);
//     }

//     @Test
//     void getShortName_returnsComponentSimpleNamePlusBrackets_forObjectArray() {
//         String shortName = Converter.getShortName(Object[].class);
//         Assertions.assertEquals("Object[]", shortName);
//     }

//     @Test
//     void getShortName_returnsComponentSimpleNamePlusBrackets_forStringArray() {
//         String shortName = Converter.getShortName(String[].class);
//         Assertions.assertEquals("String[]", shortName);
//     }

//     @Test
//     void getShortName_returnsComponentSimpleNamePlusBrackets_forPrimitiveArray() {
//         String shortName = Converter.getShortName(int[].class);
//         Assertions.assertEquals("int[]", shortName);
//     }

//     @Test
//     void getShortName_returnsComponentSimpleNamePlusBrackets_forMultiDimensionalArray() {
//         // Multi‑dimensional arrays are also arrays; the component type is itself an array.
//         // The implementation will return the simple name of the component (which is also an array)
//         // followed by "[]". For int[][] the component type is int[], whose simple name is "int[]".
//         String shortName = Converter.getShortName(int[][].class);
//         Assertions.assertEquals("int[][]", shortName);
//     }

    /**
     * Retrieves the private static {@code CUSTOM_ARRAY_NAMES} map via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<Class<?>, String> getCustomArrayNamesMap() throws Exception {
//         Field f = Converter.class.getDeclaredField("CUSTOM_ARRAY_NAMES");
//         f.setAccessible(true);
//         return ((Map<Class<?>, String>) (f.get(null)));
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("simpleTypeProvider")
//     void getShortName_returnsSimpleName_forNonArray(Class<?> type, String expected, String description) {
//         Assertions.assertEquals(expected, Converter.getShortName(type));
//     }

//     @Test
//     void getShortName_returnsFullName_forJavaSqlDate_perSpecification() {
//         // According to the specification (JSON test case) java.sql.Date should return its fully‑qualified name.
//         // The current implementation does NOT have a special case, so this test documents the expected behaviour.
//         Assertions.assertEquals(java.sql.Date.class.getName(), Converter.getShortName(java.sql.Date.class));
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("defaultArrayProvider")
//     void getShortName_returnsComponentSimpleNamePlusBrackets_forArray(Class<?> type, String expected, String description) {
//         Assertions.assertEquals(expected, Converter.getShortName(type));
//     }

//     @Test
//     void getShortName_usesCustomMapping_whenPresent_forSingleDimensionalArray() throws Exception {
//         try (AutoCloseable ignored = withCustomArrayName(int[].class, "CustomIntArray")) {
//             Assertions.assertEquals("CustomIntArray", Converter.getShortName(int[].class));
//         }
//     }

//     @Test
//     void getShortName_usesCustomMapping_whenPresent_forReferenceArray() throws Exception {
//         try (AutoCloseable ignored = withCustomArrayName(String[].class, "CustomStringArray")) {
//             Assertions.assertEquals("CustomStringArray", Converter.getShortName(String[].class));
//         }
//     }

//     @Test
//     void getShortName_usesCustomMapping_whenPresent_forMultiDimensionalArray() throws Exception {
//         try (AutoCloseable ignored = withCustomArrayName(String[][].class, "CustomString2DArray")) {
//             Assertions.assertEquals("CustomString2DArray", Converter.getShortName(String[][].class));
//         }
//     }

//     @Test
//     void getShortName_throws_NullPointerException_whenTypeIsNull() {
//         Assertions.assertThrows(NullPointerException.class, () -> Converter.getShortName(null));
//     }
}