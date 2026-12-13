import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
// import java.security.ReflectPermission;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
// import java.security.ReflectPermission;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_areAllConstructorsPrivate_Test {

    abstract class AbstractWithProtected {

        protected AbstractWithProtected() {
        }
    }

    /**
     * Simple abstract class with a protected constructor.
     */
    abstract class LocalAbstractWithProtected {

        protected LocalAbstractWithProtected() {
        }
    }

    /**
     * All constructors are private – should return true.
     */
    private static class AllPrivateConstructors {

        private AllPrivateConstructors() {
        }

        private AllPrivateConstructors(String s) {
        }
    }

    /**
     * At least one constructor is public – should return false.
     */
    private static class MixedConstructors {

        private MixedConstructors() {
        }

        public MixedConstructors(int i) {
        }
    }

    /**
     * No explicit constructor – compiler supplies a public no‑arg constructor.
     */
    private static class NoExplicitConstructor {
    }

    /**
     * Single private no‑arg constructor – should return true.
     */
    private static class SinglePrivateNoArg {

        private SinglePrivateNoArg() {
        }
    }

    /**
     * All constructors are private – should return {@code true}.
     */
    private static class PrivateOnlyClass {

        private PrivateOnlyClass() {
        }

        private PrivateOnlyClass(String s) {
        }
    }

    /**
     * Explicit public no‑arg constructor – should return {@code false}.
     */
    private static class PublicConstructorClass {

        public PublicConstructorClass() {
        }
    }

    /**
     * One private and one public constructor – should return {@code false}.
     */
    private static class MixedConstructorClass {

        private MixedConstructorClass() {
        }

        public MixedConstructorClass(int i) {
        }
    }

    /**
     * Multiple private constructors with different signatures – should return {@code true}.
     */
    private static class MultiplePrivateConstructorsClass {

        private MultiplePrivateConstructorsClass() {
        }

        private MultiplePrivateConstructorsClass(int i) {
        }

        private MultiplePrivateConstructorsClass(String s) {
        }
    }

    /**
     * Protected constructor – not private, therefore {@code false}.
     */
    private static class ProtectedConstructorClass {

        protected ProtectedConstructorClass() {
        }
    }

    /**
     * Package‑private (default) constructor – not private, therefore {@code false}.
     */
    private static class PackagePrivateConstructorClass {

        PackagePrivateConstructorClass() {
        }
    }

    /**
     * Abstract class with a private constructor – should return {@code true}.
     */
    private static abstract class AbstractPrivateConstructorClass {

        private AbstractPrivateConstructorClass() {
        }
    }

    /**
     * No explicit constructor – compiler supplies a public no‑arg constructor.
     */
    private static class ImplicitPublicConstructorClass {
    }

    /**
     * Class used to trigger a {@link SecurityException} when reflection is attempted.
     * The security manager installed in the test will deny reflective access.
     */
    private static class SecurityRestrictedClass {

        public SecurityRestrictedClass() {
        }
    }

//     @Test
//     @DisplayName("All constructors are private => true")
//     void testAllConstructorsPrivate() {
//         assertTrue(ClassUtilities.areAllConstructorsPrivate(AllPrivateConstructors.class), "All constructors are private, method should return true");
//     }

//     @Test
//     @DisplayName("Mixed visibility constructors => false")
//     void testMixedConstructors() {
//         assertFalse(ClassUtilities.areAllConstructorsPrivate(MixedConstructors.class), "Presence of a public constructor should cause false");
//     }

//     @Test
//     @DisplayName("No explicit constructor (public default) => false")
//     void testNoExplicitConstructor() {
//         assertFalse(ClassUtilities.areAllConstructorsPrivate(NoExplicitConstructor.class), "Compiler‑generated public constructor should cause false");
//     }

//     @Test
//     @DisplayName("Single private no‑arg constructor => true")
//     void testSinglePrivateNoArg() {
//         assertTrue(ClassUtilities.areAllConstructorsPrivate(SinglePrivateNoArg.class), "Only a private constructor present, should return true");
//     }

//     @Test
//     @DisplayName("Primitive type class (no constructors) => true")
//     void testPrimitiveClass() {
//         assertTrue(ClassUtilities.areAllConstructorsPrivate(int.class), "Primitive classes have no constructors; method should return true");
//     }

//     @Test
//     @DisplayName("Array class (no constructors) => true")
//     void testArrayClass() {
//         assertTrue(ClassUtilities.areAllConstructorsPrivate(String[].class), "Array classes have no constructors; method should return true");
//     }

//     @Test
//     @DisplayName("Interface (no constructors) => true")
//     void testInterfaceClass() {
//         assertTrue(ClassUtilities.areAllConstructorsPrivate(Runnable.class), "Interfaces have no constructors; method should return true");
//     }

//     @Test
//     @DisplayName("Abstract class with protected constructor => false")
//     void testAbstractClassProtectedConstructor() {
//         assertFalse(ClassUtilities.areAllConstructorsPrivate(LocalAbstractWithProtected.class), "Protected constructor is not private, should return false");
//     }

//     @Test
//     @DisplayName("Null argument should throw NullPointerException")
//     void testNullArgument() {
//         assertThrows(NullPointerException.class, () -> ClassUtilities.areAllConstructorsPrivate(null), "Passing null should result in NullPointerException");
//     }

//     @Test
//     @DisplayName("Security manager blocks reflective access, expecting SecurityException")
//     void testSecurityManagerBlocksReflection() {
//         // Preserve the original security manager to restore after the test
//         SecurityManager original = System.getSecurityManager();
//         // Install a restrictive security manager that denies reflective access
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Disallow ReflectPermission which is needed for getDeclaredConstructors()
//                 if (perm instanceof ReflectPermission) {
//                     throw new SecurityException("Reflective access denied by test SecurityManager");
//                 }
//                 // Allow everything else
//             }
//         });
//         try {
//             // The method should propagate the SecurityException thrown by the security manager
//             assertThrows(SecurityException.class, () -> ClassUtilities.areAllConstructorsPrivate(SecurityRestrictedClass.class), "Expected SecurityException when reflection is blocked");
//         } finally {
//             // Restore the original security manager to avoid side‑effects on other tests
//             System.setSecurityManager(original);
//         }
//     }
}