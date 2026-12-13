import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassName_Test {

    class CustomClass {
    }

    /**
     * Simple interface used to create a dynamic proxy.
     */
    private interface Sample {
    }

    /**
     * Outer class containing a static nested class – used to verify "$" in generated names.
     */
    private static class Outer {

        static class Nested {
        }
    }

    static class Nested {
    }

//     static class Nested {
    }

//     class CustomClass {
    }

    /**
     * Provides a stream of arguments for the {@code getClassName_parameterized} test.
     * Each argument consists of:
     * <ul>
     *   <li>the object to be inspected</li>
     *   <li>the expected class name (or a predicate for special cases)</li>
     * </ul>
     */
//     private static Stream<Arguments> provideObjectsForClassName() {
//         // Simple boxed primitives
//         Integer intObj = 42;
//         Long longObj = 1234567890123L;
//         Boolean boolObj = Boolean.TRUE;
//         // Primitive arrays
//         int[] intArray = new int[] { 1, 2, 3 };
//         boolean[] boolArray = new boolean[] { false, true, false };
//         double[] doubleArray = new double[] { 1.1, 2.2, 3.3 };
//         // Object arrays
//         String[] stringArray = new String[] { "a", "b", "c" };
//         // Multi‑dimensional array
//         int[][] int2DArray = new int[][] { new int[] { 1, 2 }, new int[] { 3, 4 } };
//         // Enum constant
//         MyEnum enumConstant = MyEnum.VALUE;
//         // Static nested class instance
//         Outer.Nested nestedInstance = new Outer.Nested();
//         // Class object (e.g., String.class)
//         Class<?> classObject = String.class;
//         // Dynamic proxy implementing Sample interface
//         Sample proxyInstance = (Sample) Proxy.newProxyInstance(Sample.class.getClassLoader(), new Class[] { Sample.class }, (proxy, method, args) -> null);
//         // Expected values – for the proxy we use the marker "proxy"
//         return Stream.of(Arguments.of(null, "null"), Arguments.of(intObj, Integer.class.getName()), Arguments.of(longObj, Long.class.getName()), Arguments.of(boolObj, Boolean.class.getName()), Arguments.of(intArray, int[].class.getName()), Arguments.of(boolArray, boolean[].class.getName()), Arguments.of(doubleArray, double[].class.getName()), Arguments.of(stringArray, String[].class.getName()), Arguments.of(int2DArray, int[][].class.getName()), Arguments.of(enumConstant, MyEnum.class.getName()), Arguments.of(nestedInstance, Outer.Nested.class.getName()), Arguments.of(classObject, Class.class.getName()), Arguments.of(proxyInstance, "proxy"));
//     }

//     @Test
//     void getClassName_nullObject_returnsStringNull() {
//         assertEquals("null", ReflectionUtils.getClassName(null), "When the argument is null the method should return the literal string \"null\"");
//     }

//     @Test
//     void getClassName_stringObject_returnsStringClassName() {
//         String value = "hello";
//         assertEquals(String.class.getName(), ReflectionUtils.getClassName(value), "Should return the fully‑qualified class name of a String instance");
//     }

//     @Test
//     void getClassName_integerObject_returnsIntegerClassName() {
//         Integer number = 42;
//         assertEquals(Integer.class.getName(), ReflectionUtils.getClassName(number), "Should return the fully‑qualified class name of an Integer instance");
//     }

//     @Test
//     void getClassName_customObject_returnsCustomClassName() {
//         class CustomClass {
//         }
//         CustomClass custom = new CustomClass();
//         assertEquals(CustomClass.class.getName(), ReflectionUtils.getClassName(custom), "Should return the fully‑qualified class name of a user‑defined class instance");
//     }

//     @Test
//     void getClassName_arrayObject_returnsArrayClassName() {
//         int[] array = new int[] { 1, 2, 3 };
//         assertEquals(int[].class.getName(), ReflectionUtils.getClassName(array), "Should return the class name for an array instance (including the leading '[')");
//     }

//     @ParameterizedTest(name = "getClassName({0}) → {1}")
//     @MethodSource("provideObjectsForClassName")
//     void getClassName_parameterized(Object input, String expected) {
//         String actual = ReflectionUtils.getClassName(input);
//         if ("proxy".equals(expected)) {
//             // Proxy class names are generated at runtime and look like "com.sun.proxy.$Proxy0"
//             assertTrue(actual.startsWith("com.sun.proxy.$Proxy"), "Proxy class name should start with 'com.sun.proxy.$Proxy', but was: " + actual);
//         } else {
//             assertEquals(expected, actual, () -> "Expected class name '" + expected + "' but got '" + actual + "'");
//         }
//     }
}