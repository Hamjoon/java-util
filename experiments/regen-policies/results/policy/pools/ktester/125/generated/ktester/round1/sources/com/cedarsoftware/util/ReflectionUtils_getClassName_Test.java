import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// import org.mockito.Answer;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassName_Test {

    class MethodLocalClass {
    }

    /**
     * Mimics a fully‑qualified user class: com.example.CustomClass.SubClass
     */
    public static class com {

        public static class example {

            public static class CustomClass {

                static class SubClass {

                    SubClass() {
                    }
                }
            }
        }
    }

    public static class example {

        public static class CustomClass {

            static class SubClass {

                SubClass() {
                }
            }
        }
    }

    public static class CustomClass {

        static class SubClass {

            SubClass() {
            }
        }
    }

    static class SubClass {

        SubClass() {
        }
    }

//     public static class example {

        public static class CustomClass {

            static class SubClass {

                SubClass() {
                }
            }
        }
    }

//     public static class CustomClass {

        static class SubClass {

            SubClass() {
            }
        }
    }

//     static class SubClass {

        SubClass() {
        }
    }

//     public static class CustomClass {

        static class SubClass {

            SubClass() {
            }
        }
    }

//     static class SubClass {

        SubClass() {
        }
    }

//     static class SubClass {

        SubClass() {
        }
    }

    /**
     * Simple inner class – not used directly in the parameterised test.
     */
//     class MethodLocalClass {
    }

    /**
     * Simple static user‑defined class.
     */
    static class LocalTestClass {
    }

//     class MethodLocalClass {
    }

    static Stream<Arguments> provideObjectsAndExpectedNames() {
        // Method‑local class – its fully‑qualified name includes the enclosing method name.
        class MethodLocalClass {
        }
        MethodLocalClass methodLocalInstance = new MethodLocalClass();
        return Stream.of(arguments("null argument", null, "null"), arguments("String instance", "sample", String.class.getName()), arguments("Integer wrapper", Integer.valueOf(42), Integer.class.getName()), arguments("int array", new int[] { 1, 2, 3 }, int[].class.getName()), arguments("local test class", new LocalTestClass(), ReflectionUtils_getClassName_Test.LocalTestClass.class.getName()), arguments("static nested subclass", new com.example.CustomClass.SubClass(), ReflectionUtils_getClassName_Test.com.example.CustomClass.SubClass.class.getName()), arguments("method‑local class", methodLocalInstance, MethodLocalClass.class.getName()));
    }

//     @Test
//     @DisplayName("getClassName returns \"null\" for a null argument")
//     void testGetClassName_NullArgument() {
//         String result = ReflectionUtils.getClassName(null);
//         assertEquals("null", result, "Expected the literal string \"null\" when the argument is null");
//     }

//     @Test
//     @DisplayName("getClassName returns the fully‑qualified name for a regular object")
//     void testGetClassName_RegularObject() {
//         String sample = "sample string";
//         String result = ReflectionUtils.getClassName(sample);
//         assertEquals(String.class.getName(), result, "The class name of a String instance should be java.lang.String");
//     }

//     @Test
//     @DisplayName("getClassName works with primitive wrapper types")
//     void testGetClassName_PrimitiveWrapper() {
//         Integer number = 42;
//         String result = ReflectionUtils.getClassName(number);
//         assertEquals(Integer.class.getName(), result, "The class name of an Integer instance should be java.lang.Integer");
//     }

//     @Test
//     @DisplayName("getClassName works with array objects")
//     void testGetClassName_Array() {
//         int[] intArray = new int[] { 1, 2, 3 };
//         String result = ReflectionUtils.getClassName(intArray);
//         assertEquals(intArray.getClass().getName(), result, "Array class names include the leading '[' and type descriptor");
//     }

//     @Test
//     @DisplayName("getClassName works with user‑defined classes")
//     void testGetClassName_CustomClass() {
//         LocalTestClass instance = new LocalTestClass();
//         String result = ReflectionUtils.getClassName(instance);
//         assertEquals(ReflectionUtils_getClassName_Test.LocalTestClass.class.getName(), result, "The class name should match the fully‑qualified name of the custom class");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideObjectsAndExpectedNames")
//     @DisplayName("ReflectionUtils.getClassName(Object) – standard and edge cases")
//     void testGetClassName_VariousInputs(String description, Object input, String expected) {
//         String actual = ReflectionUtils.getClassName(input);
//         assertEquals(expected, actual, () -> "Unexpected class name for case: " + description);
//     }

//     @Test
//     @DisplayName("ReflectionUtils.getClassName propagates SecurityException")
//     void testGetClassName_PropagatesSecurityException() {
//         Object mock = Mockito.mock(Object.class, (Answer<Object>) invocation -> {
//             if ("getClass".equals(invocation.getMethod().getName())) {
//                 throw new SecurityException("Access to class information denied");
//             }
//             return invocation.callRealMethod();
//         });
//         SecurityException thrown = assertThrows(SecurityException.class, () -> ReflectionUtils.getClassName(mock), "The method should propagate the SecurityException thrown by getClass()");
//         assertEquals("Access to class information denied", thrown.getMessage(), "Exception message should be preserved");
//     }
}