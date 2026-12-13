package com.cedarsoftware.util;

import java.lang.reflect.Modifier;
import java.lang.reflect.Constructor;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_areAllConstructorsPrivate_Test {

    /**
     * A class that declares **only** private constructors.
     */
    private static class AllPrivateConstructors {

        private AllPrivateConstructors() {
        }

        private AllPrivateConstructors(String s) {
        }
    }

    /**
     * A class that mixes private and public constructors.
     */
    private static class MixedConstructors {

        private MixedConstructors() {
        }

        public MixedConstructors(int i) {
        }
    }

    /**
     * A class that does not declare any constructor – the compiler
     * supplies a public no‑arg constructor.
     */
    private static class NoDeclaredConstructor {
        // intentionally empty
    }

    /**
     * An abstract class with a single private constructor.
     */
    private abstract static class AbstractWithPrivateCtor {

        private AbstractWithPrivateCtor() {
        }
    }

    /**
     * A class with a single **public** constructor.
     */
    private static class PublicConstructor {

        public PublicConstructor() {
        }
    }

    /**
     * A class with a single **protected** constructor.
     */
    private static class ProtectedConstructor {

        protected ProtectedConstructor() {
        }
    }

    /**
     * A class with a single **package‑private** (default) constructor.
     */
    private static class PackagePrivateConstructor {

        PackagePrivateConstructor() {
        }
    }

    /**
     * An interface – has no constructors.
     */
    private interface SampleInterface {
    }

    /**
     * An abstract class with only private constructors.
     */
    private abstract static class AbstractAllPrivate {

        private AbstractAllPrivate() {
        }
    }

    /**
     * An abstract class with no declared constructors (implicit public default ctor).
     */
    private abstract static class AbstractNoDeclaredConstructors {
        // no explicit ctor
    }

    /**
     * A class with several private constructors.
     */
    private static class MultiplePrivateConstructors {

        private MultiplePrivateConstructors() {
        }

        private MultiplePrivateConstructors(int i) {
        }

        private MultiplePrivateConstructors(String s, int i) {
        }
    }

    /**
     * A class with a private and a protected constructor.
     */
    private static class MixedPrivateProtected {

        private MixedPrivateProtected() {
        }

        protected MixedPrivateProtected(int i) {
        }
    }

    /**
     * Determines if all constructors in a class are declared as {@code private}.
     *
     * @param c the class to check, must not be {@code null}
     * @return {@code true} if every constructor is {@code private};
     *         {@code false} if any constructor has a broader visibility.
     * @throws NullPointerException if {@code c} is {@code null}
     * @throws SecurityException    if the security manager denies reflective access
     */
    public static boolean areAllConstructorsPrivate(Class<?> c) {
        if (c == null)
            throw new NullPointerException("Class argument must not be null");
        // Primitive types, void, interfaces and annotations have no constructors.
        if (c.isPrimitive() || c == void.class || c.isInterface() || c.isAnnotation())
            return true;
        // Retrieve all declared constructors (may throw SecurityException – let it propagate).
        Constructor<?>[] constructors = ReflectionUtils.getAllConstructors(c);
        // If the class (including abstract classes) declares no constructors,
        // the compiler supplies an implicit *public* no‑arg constructor.
        // In that case we must return false.
        if (constructors == null || constructors.length == 0)
            return false;
        // All declared constructors must be private.
        for (Constructor<?> ctor : constructors) {
            if (!Modifier.isPrivate(ctor.getModifiers()))
                return false;
        }
        return true;
    }

//     @Test
//     @DisplayName("All declared constructors are private → true")
//     void testAllConstructorsArePrivate() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(AllPrivateConstructors.class);
//         assertTrue(result, "Expected all constructors to be private");
//     }

//     @Test
//     @DisplayName("Mixed visibility constructors → false")
//     void testMixedVisibilityConstructors() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(MixedConstructors.class);
//         assertFalse(result, "Expected false because a public constructor exists");
//     }

//     @Test
//     @DisplayName("No declared constructors (implicit public) → false")
//     void testImplicitPublicConstructor() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(NoDeclaredConstructor.class);
//         assertFalse(result, "Implicit public constructor should cause false");
//     }

//     @Test
//     @DisplayName("Abstract class with only private constructor → true")
//     void testAbstractClassPrivateConstructor() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(AbstractWithPrivateCtor.class);
//         assertTrue(result, "Abstract class with only private ctor should return true");
//     }

//     @Test
//     @DisplayName("Null argument should throw NullPointerException")
//     void testNullArgument() {
//         assertThrows(NullPointerException.class, () -> ClassUtilities.areAllConstructorsPrivate(null), "Passing null should result in NPE");
//     }

//     @Test
//     @DisplayName("At least one public constructor → false")
//     void testPublicConstructor() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(PublicConstructor.class);
//         assertFalse(result, "A public constructor should make the method return false");
//     }

//     @Test
//     @DisplayName("At least one protected constructor → false")
//     void testProtectedConstructor() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(ProtectedConstructor.class);
//         assertFalse(result, "A protected constructor is not private, so false expected");
//     }

//     @Test
//     @DisplayName("Package‑private (default) constructor → false")
//     void testPackagePrivateConstructor() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(PackagePrivateConstructor.class);
//         assertFalse(result, "Default visibility constructor should cause false");
//     }

//     @ParameterizedTest(name = "Interface/Annotation {0} has no constructors → true")
//     @MethodSource("interfaceAndAnnotationProvider")
//     void testInterfaceAndAnnotationHaveNoConstructors(Class<?> type) {
//         assertTrue(ClassUtilities.areAllConstructorsPrivate(type), type.getSimpleName() + " should be considered as having all (zero) constructors private");
//     }

//     @Test
//     @DisplayName("Abstract class with only private constructors → true")
//     void testAbstractClassAllPrivate() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(AbstractAllPrivate.class);
//         assertTrue(result, "Abstract class with only private ctors should return true");
//     }

//     @Test
//     @DisplayName("Abstract class with implicit public constructor → false")
//     void testAbstractClassImplicitPublic() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(AbstractNoDeclaredConstructors.class);
//         assertFalse(result, "Abstract class without explicit ctors gets a public default ctor");
//     }

//     @Test
//     @DisplayName("Class with multiple private constructors → true")
//     void testMultiplePrivateConstructors() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(MultiplePrivateConstructors.class);
//         assertTrue(result, "All declared constructors are private, even if several");
//     }

//     @Test
//     @DisplayName("Mixed private and protected constructors → false")
//     void testMixedPrivateProtectedConstructors() {
//         boolean result = ClassUtilities.areAllConstructorsPrivate(MixedPrivateProtected.class);
//         assertFalse(result, "Presence of a protected ctor makes the result false");
//     }

//     @Test
//     @DisplayName("Primitive type class (int) → true")
//     void testPrimitiveClass() {
//         assertTrue(ClassUtilities.areAllConstructorsPrivate(int.class), "Primitive class has no constructors, should return true");
//     }

//     @Test
//     @DisplayName("Void type class (void) → true")
//     void testVoidClass() {
//         assertTrue(ClassUtilities.areAllConstructorsPrivate(void.class), "void.class has no constructors, should return true");
//     }

//     @Test
//     @DisplayName("SecurityException when reflective access is denied")
//     void testSecurityExceptionPropagation() {
//         // Preserve the original security manager so we can restore it later.
//         SecurityManager original = System.getSecurityManager();
//         // Install a SecurityManager that denies reflective access to declared members.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Allow everything except reflective access to declared members.
//                 if ("accessDeclaredMembers".equals(perm.getName())) {
//                     throw new SecurityException("Reflective access denied by test SecurityManager");
//                 }
//             }
//         });
//         try {
//             // The call should now throw SecurityException.
//             assertThrows(SecurityException.class, () -> ClassUtilities.areAllConstructorsPrivate(AllPrivateConstructors.class), "Expected SecurityException when reflective access is blocked");
//         } finally {
//             // Restore the original security manager to avoid side‑effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }
}