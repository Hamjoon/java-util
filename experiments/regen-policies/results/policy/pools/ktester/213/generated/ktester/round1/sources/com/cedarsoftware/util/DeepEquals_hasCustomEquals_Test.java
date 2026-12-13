import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.security.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeepEquals_hasCustomEquals_Test {

    // No equals implementation.
    static class ClassWithoutCustomEquals {
    }

    /**
     * Class that overrides {@code equals(Object)}.
     */
    static class ClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Abstract class that overrides {@code equals(Object)}.
     */
    static abstract class AbstractClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Private static nested class with a custom {@code equals}.
     */
    private static class PrivateStaticNestedClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Final class with a custom {@code equals}.
     */
    static final class FinalClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Class that overrides {@code equals(Object)}.
     */
    static class WithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            // Simple identity check – the actual logic is irrelevant for the test.
            return this == obj;
        }
    }

    // No equals implementation.
    static class WithoutCustomEquals {
    }

    // No additional equals implementation.
    static class SubclassInheritingCustomEquals extends WithCustomEquals {
    }

    /**
     * Helper container for the various nested test classes.
     */
    static class DeepEqualsTestHelper {

        /**
         * Class that overrides {@code equals(Object)}.
         */
        static class ClassWithCustomEquals {

            @Override
            public boolean equals(Object obj) {
                return this == obj;
            }
        }

        /**
         * Sub‑class that inherits the custom {@code equals} from its parent.
         */
        static class SubclassInheritingCustomEquals extends ClassWithCustomEquals {
        }

        /**
         * Class that does NOT override {@code equals(Object)}.
         */
        // No equals implementation.
        static class ClassWithoutCustomEquals {
        }

        /**
         * Abstract class that overrides {@code equals(Object)}.
         */
        static abstract class AbstractClassWithCustomEquals {

            @Override
            public boolean equals(Object obj) {
                return this == obj;
            }
        }

        /**
         * Private static nested class with a custom {@code equals}.
         */
        private static class PrivateStaticNestedClassWithCustomEquals {

            @Override
            public boolean equals(Object obj) {
                return this == obj;
            }
        }

        /**
         * Final class with a custom {@code equals}.
         */
        static final class FinalClassWithCustomEquals {

            @Override
            public boolean equals(Object obj) {
                return this == obj;
            }
        }
    }

    /**
     * Class that overrides {@code equals(Object)}.
     */
//     static class ClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Sub‑class that inherits the custom {@code equals} from its parent.
     */
//     static class SubclassInheritingCustomEquals extends ClassWithCustomEquals {
    }

    // No equals implementation.
//     static class ClassWithoutCustomEquals {
    }

    /**
     * Abstract class that overrides {@code equals(Object)}.
     */
//     static abstract class AbstractClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Private static nested class with a custom {@code equals}.
     */
//     private static class PrivateStaticNestedClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Final class with a custom {@code equals}.
     */
//     static final class FinalClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Class that overrides {@code equals(Object)}.
     */
//     static class ClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Sub‑class that inherits the custom {@code equals} from its parent.
     */
//     static class SubclassInheritingCustomEquals extends ClassWithCustomEquals {
    }

    // No equals implementation.
//     static class ClassWithoutCustomEquals {
    }

    /**
     * Abstract class that overrides {@code equals(Object)}.
     */
//     static abstract class AbstractClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Private static nested class with a custom {@code equals}.
     */
//     private static class PrivateStaticNestedClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Final class with a custom {@code equals}.
     */
//     static final class FinalClassWithCustomEquals {

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Supplies test data where {@code hasCustomEquals} is expected to return
     * {@code true} or {@code false}.
     *
     * <p>The {@code className} values are the fully‑qualified names used in the
     * original JSON test cases.  For array types we use the internal name
     * (e.g. {@code "[I"} for {@code int[].class}).</p>
     */
    private static Stream<Arguments> booleanResultProvider() {
        return Stream.of(Arguments.of("com.cedarsoftware.util.DeepEqualsTestHelper$ClassWithCustomEquals", true, "Class directly overrides Object.equals(Object); should be detected as custom."), Arguments.of("com.cedarsoftware.util.DeepEqualsTestHelper$SubclassInheritingCustomEquals", true, "Subclass inherits custom equals from superclass."), Arguments.of("java.lang.String", true, "JDK class java.lang.String overrides equals."), Arguments.of("java.time.DayOfWeek", true, "Enum types inherit equals from java.lang.Enum which overrides Object.equals."), Arguments.of("java.lang.Integer", true, "Wrapper class Integer provides its own equals implementation."), Arguments.of("com.cedarsoftware.util.DeepEqualsTestHelper$AbstractClassWithCustomEquals", true, "Abstract class overrides equals."), Arguments.of("com.cedarsoftware.util.DeepEqualsTestHelper$PrivateStaticNestedClassWithCustomEquals", true, "Private static nested class overrides equals."), Arguments.of("com.cedarsoftware.util.DeepEqualsTestHelper$FinalClassWithCustomEquals", true, "Final class overrides equals."), Arguments.of("java.util.Collections$UnmodifiableList", true, "JDK internal class UnmodifiableList overrides equals."), Arguments.of("java.lang.Object", false, "Object itself uses the default equals implementation."), Arguments.of("com.cedarsoftware.util.DeepEqualsTestHelper$ClassWithoutCustomEquals", false, "Class does not override equals and does not inherit a custom implementation."), Arguments.of("[I", false, "Array class int[] does not override equals."));
    }

    /**
     * Supplies test data where {@code hasCustomEquals} is expected to throw
     * an exception.  The {@code expectedException} is the exact class that
     * should be thrown.
     */
    private static Stream<Arguments> exceptionResultProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Passing null should result in NullPointerException."), Arguments.of(int.class, NullPointerException.class, "Primitive int class should cause NullPointerException."), Arguments.of(void.class, NullPointerException.class, "void class should cause NullPointerException."), Arguments.of("com.cedarsoftware.util.DeepEqualsTestHelper$ClassWithCustomEquals", SecurityException.class, "SecurityManager denies reflective access, causing SecurityException."));
    }

//     @Test
//     void hasCustomEquals_returnsTrueWhenClassOverridesEquals() {
//         assertTrue(DeepEquals.hasCustomEquals(DeepEquals_hasCustomEquals_Test.DeepEqualsTestHelper.ClassWithCustomEquals.class), "Class that overrides equals() should be reported as having a custom equals.");
//     }

//     @Test
//     void hasCustomEquals_returnsFalseWhenClassDoesNotOverrideEquals() {
//         assertFalse(DeepEquals.hasCustomEquals(DeepEquals_hasCustomEquals_Test.DeepEqualsTestHelper.ClassWithoutCustomEquals.class), "Class that does not override equals() should be reported as not having a custom equals.");
//     }

//     @Test
//     void hasCustomEquals_returnsTrueWhenSubclassInheritsCustomEquals() {
//         assertTrue(DeepEquals.hasCustomEquals(DeepEquals_hasCustomEquals_Test.DeepEqualsTestHelper.SubclassInheritingCustomEquals.class), "Subclass that inherits a custom equals() implementation should be reported as having a custom equals.");
//     }

//     @Test
//     void hasCustomEquals_throwsNullPointerExceptionWhenClassIsNull() {
//         assertThrows(NullPointerException.class, () -> DeepEquals.hasCustomEquals(null), "Passing null as the class argument should throw NullPointerException.");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("booleanResultProvider")
//     void hasCustomEquals_returnsExpectedBoolean(String className, boolean expected, String description) throws Exception {
//         // Resolve the class name – handle the special array internal name.
//         Class<?> clazz;
//         if (className.equals("[I")) {
//             clazz = int[].class;
//         } else {
//             clazz = Class.forName(className);
//         }
//         // Exercise the method under test.
//         boolean result = DeepEquals.hasCustomEquals(clazz);
//         // Verify the outcome matches the expectation.
//         assertEquals(expected, result, () -> "Unexpected result for class [" + className + "]: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("exceptionResultProvider")
//     void hasCustomEquals_throwsExpectedException(Object classOrName, Class<? extends Throwable> expectedException, String description) throws Exception {
//         // Resolve the Class instance when a String is supplied.
//         final Class<?> targetClass;
//         if (classOrName == null) {
//             targetClass = null;
//         } else if (classOrName instanceof String) {
//             targetClass = Class.forName((String) classOrName);
//         } else if (classOrName instanceof Class) {
//             targetClass = (Class<?>) classOrName;
//         } else {
//             throw new IllegalArgumentException("Unsupported test data type");
//         }
//         // For the SecurityException case we need to install a restrictive SecurityManager.
//         SecurityManager originalSm = System.getSecurityManager();
//         if (expectedException == SecurityException.class) {
//             System.setSecurityManager(new SecurityManager() {
// 
//                 @Override
//                 public void checkPermission(Permission perm) {
//                     // Allow everything else.
//                 }
// 
//                 @Override
//                 public void checkMemberAccess(Class<?> cls, int which) {
//                     // Deny any reflective member access to trigger SecurityException.
//                     throw new SecurityException("Reflective access denied by test SecurityManager");
//                 }
// 
//                 @Override
//                 public void checkPermission(Permission perm, Object context) {
//                     // No‑op – keep default behaviour.
//                 }
//             });
//         }
//         try {
//             // The method under test is expected to throw.
//             assertThrows(expectedException, () -> DeepEquals.hasCustomEquals(targetClass), () -> "Expected " + expectedException.getSimpleName() + " for class [" + classOrName + "]: " + description);
//         } finally {
//             // Restore the original SecurityManager to avoid side effects on other tests.
//             if (expectedException == SecurityException.class) {
//                 System.setSecurityManager(originalSm);
//             }
//         }
//     }
}