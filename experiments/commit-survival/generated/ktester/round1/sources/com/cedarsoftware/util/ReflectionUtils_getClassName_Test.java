import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassName_Test {

    class TestHelper {
    }

    class AnotherHelper {
    }

    class Dummy {
    }

    /* --------------------------------------------------------------------- */
//     class TestHelper {
    }

//     class AnotherHelper {
    }

//     class Dummy {
    }

//     class TestHelper {
    }

//     class AnotherHelper {
    }

//     class Dummy {
    }

    /**
     * Helper classes used by the parameterized test data.
     */
    @AfterEach
    void teardownAfterEach() {
        // Reset the (deprecated) security manager after each test.
        System.setSecurityManager(null);
    }

    private static Stream<Arguments> provideObjectsForClassName() {
        // Local helper classes – distinct from the outer ones but behave the same.
        class TestHelper {
        }
        class AnotherHelper {
        }
        return Stream.of(Arguments.of(null, "null"), Arguments.of("sample", String.class.getName()), Arguments.of(new int[] { 1, 2, 3 }, int[].class.getName()), Arguments.of(new TestHelper(), TestHelper.class.getName()), Arguments.of(new AnotherHelper(), AnotherHelper.class.getName()), Arguments.of(Integer.valueOf(42), Integer.class.getName()));
    }

//     @Test
//     @DisplayName("When object is null, method returns the literal string \"null\"")
//     void getClassName_nullObject_returnsNullString() {
//         // given
//         Object input = null;
//         // when
//         String result = ReflectionUtils.getClassName(input);
//         // then
//         assertEquals("null", result, "Expected the string \"null\" when the input object is null");
//     }

//     @Test
//     @DisplayName("When a regular object is supplied, method returns its fully‑qualified class name")
//     void getClassName_regularObject_returnsClassName() {
//         // given
//         String input = "sample";
//         // when
//         String result = ReflectionUtils.getClassName(input);
//         // then
//         assertEquals(String.class.getName(), result, "The class name of a String instance should be java.lang.String");
//     }

//     @Test
//     @DisplayName("When an array object is supplied, method returns the array type name")
//     void getClassName_arrayObject_returnsArrayClassName() {
//         // given
//         int[] input = new int[] { 1, 2, 3 };
//         // when
//         String result = ReflectionUtils.getClassName(input);
//         // then
//         assertEquals(int[].class.getName(), result, "The class name of an int[] should match int[].class.getName()");
//     }

//     @Test
//     @DisplayName("When a custom class instance is supplied, method returns its fully‑qualified name")
//     void getClassName_customObject_returnsClassName() {
//         // given
//         class Dummy {
//         }
//         Dummy input = new Dummy();
//         // when
//         String result = ReflectionUtils.getClassName(input);
//         // then
//         assertEquals(Dummy.class.getName(), result, "The class name should be the fully‑qualified name of the custom class");
//     }

//     @Test
//     @DisplayName("When a boxed primitive is supplied, method returns its wrapper class name")
//     void getClassName_boxedPrimitive_returnsWrapperClassName() {
//         // given
//         Integer input = 42;
//         // when
//         String result = ReflectionUtils.getClassName(input);
//         // then
//         assertEquals(Integer.class.getName(), result, "The class name of an Integer should be java.lang.Integer");
//     }

//     @ParameterizedTest(name = "{index} => object={0}, expected={1}")
//     @MethodSource("provideObjectsForClassName")
//     @DisplayName("ReflectionUtils.getClassName(Object) – assorted inputs")
//     void getClassName_variousInputs(Object input, String expectedClassName) {
//         String result = ReflectionUtils.getClassName(input);
//         assertEquals(expectedClassName, result, () -> "Unexpected class name for input: " + (input == null ? "null" : input.getClass()));
//     }

//     @Test
//     @DisplayName("When a SecurityManager denies package access, getClassName should propagate SecurityException")
//     void getClassName_securityManagerDeniesAccess_throwsSecurityException() {
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // allow everything else
//             }
// 
//             @Override
//             public void checkPackageAccess(String pkg) {
//                 if ("java.lang".equals(pkg)) {
//                     throw new SecurityException("Access to package " + pkg + " is denied by test SecurityManager");
//                 }
//             }
//         });
//         try {
//             assertThrows(SecurityException.class, () -> ReflectionUtils.getClassName("ObjectInstance"), "Expected SecurityException when package access is denied");
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }
}