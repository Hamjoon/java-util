package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InaccessibleObjectException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_areAllConstructorsPrivate_Test {

    // 1. Class with a single private no‑arg constructor.
    private static class PrivateConstructorClass {

        private PrivateConstructorClass() {
        }
    }

    // 2. Abstract class whose only constructor is private.
    private abstract static class AbstractPrivateCtor {

        private AbstractPrivateCtor() {
        }
    }

    // 3. Simple interface – no constructors.
    private interface TestInterface {
    }

    /**
     * 1. Class with a single private no‑arg constructor.
     */
    private static final class PrivateOnlyClass {

        private PrivateOnlyClass() {
        }
    }

    /**
     * 2. Class with a public no‑arg constructor.
     */
    private static final class PublicConstructorClass {

        public PublicConstructorClass() {
        }
    }

    /**
     * 3. Class with both private and public constructors.
     */
    private static final class MixedConstructorClass {

        private MixedConstructorClass() {
        }

        public MixedConstructorClass(int ignored) {
        }
    }

    /**
     * 4. Class with *no* explicit constructors – compiler supplies a public default ctor.
     */
    private static final class NoConstructorClass {
        // intentionally empty
    }

    /**
     * 5. Class with several private constructors (different signatures).
     */
    private static final class PrivateMultipleConstructorsClass {

        private PrivateMultipleConstructorsClass() {
        }

        private PrivateMultipleConstructorsClass(int a) {
        }

        private PrivateMultipleConstructorsClass(String s) {
        }
    }

    /**
     * 6. Class with a package‑private (default) constructor.
     */
    static final class PackagePrivateConstructorClass {

        // default (package‑private) visibility
        PackagePrivateConstructorClass() {
        }
    }

    /**
     * 8. Simple interface – no constructors.
     */
    private interface SampleInterface {
    }

    /**
     * 9. Abstract class whose only constructor is private.
     */
    private abstract static class AbstractPrivateConstructor {

        private AbstractPrivateConstructor() {
        }
    }

    /**
     * Provides a stream of test data: the class to examine and the expected boolean result.
     */
//     private static Stream<Arguments> normalCasesProvider() {
//         return Stream.of(// All private constructors → true
//         Arguments.of(PrivateOnlyClass.class, true), // Public constructor → false
//         Arguments.of(PublicConstructorClass.class, false), // Mixed visibility (private + public) → false
//         Arguments.of(MixedConstructorClass.class, false), // No explicit constructors → compiler generates public default ctor → false
//         Arguments.of(NoConstructorClass.class, false), // Multiple private constructors → true
//         Arguments.of(PrivateMultipleConstructorsClass.class, true), // Package‑private constructor → false
//         Arguments.of(PackagePrivateConstructorClass.class, false), // Enum (implicit private ctor) → true
//         Arguments.of(SampleEnum.class, true), // Interface (no constructors) → true
//         Arguments.of(SampleInterface.class, true), // Abstract class with private ctor → true
//         Arguments.of(AbstractPrivateConstructor.class, true), // Array class (no constructors) → true
//         Arguments.of(int[].class, true));
//     }

    @Test
    void allConstructorsArePrivate_ShouldReturnTrue_ForClassWithOnlyPrivateConstructor() {
        // GIVEN
        Class<?> clazz = PrivateConstructorClass.class;
        // WHEN
        boolean result = ClassUtilities.areAllConstructorsPrivate(clazz);
        // THEN
        assertTrue(result, "Class with only a private constructor should return true");
    }

    @Test
    void anyPublicConstructor_ShouldReturnFalse() {
        // GIVEN
        Class<?> clazz = PublicConstructorClass.class;
        // WHEN
        boolean result = ClassUtilities.areAllConstructorsPrivate(clazz);
        // THEN
        assertFalse(result, "Class with a public constructor should return false");
    }

    @Test
    void mixedVisibilityConstructors_ShouldReturnFalse() {
        // GIVEN
        Class<?> clazz = MixedConstructorClass.class;
        // WHEN
        boolean result = ClassUtilities.areAllConstructorsPrivate(clazz);
        // THEN
        assertFalse(result, "Class with both private and public constructors should return false");
    }

    @Test
    void abstractClassWithPrivateConstructor_ShouldReturnTrue() {
        // GIVEN
        Class<?> clazz = AbstractPrivateCtor.class;
        // WHEN
        boolean result = ClassUtilities.areAllConstructorsPrivate(clazz);
        // THEN
        assertTrue(result, "Abstract class whose only constructor is private should return true");
    }

    @Test
    void interfaceHasNoConstructors_ShouldReturnTrue() {
        // GIVEN
        // interfaces have no constructors
        Class<?> clazz = TestInterface.class;
        // WHEN
        boolean result = ClassUtilities.areAllConstructorsPrivate(clazz);
        // THEN
        assertTrue(result, "Interface (no constructors) should be considered as having all constructors private");
    }

    @Test
    void arrayClassHasNoConstructors_ShouldReturnTrue() {
        // GIVEN
        // array types have no declared constructors
        Class<?> clazz = int[].class;
        // WHEN
        boolean result = ClassUtilities.areAllConstructorsPrivate(clazz);
        // THEN
        assertTrue(result, "Array class (no constructors) should return true");
    }

    @ParameterizedTest(name = "[{index}] {0} → expected {1}")
    @MethodSource("normalCasesProvider")
    void areAllConstructorsPrivate_VariousScenarios(Class<?> clazz, boolean expected) {
        // WHEN
        boolean result = ClassUtilities.areAllConstructorsPrivate(clazz);
        // THEN
        assertEquals(expected, result, () -> String.format("Expected %s for class %s", expected, clazz.getName()));
    }

    @Test
    void nullClassInput_ShouldThrowNullPointerException() {
        // GIVEN
        Class<?> clazz = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ClassUtilities.areAllConstructorsPrivate(clazz), "Passing null should result in NullPointerException");
    }

//     @Test
//     void securityExceptionDuringReflection_ShouldPropagate() {
//         // GIVEN – a mock Class that throws SecurityException when getDeclaredConstructors() is called.
//         @SuppressWarnings("unchecked")
//         Class<Object> mockedClass = (Class<Object>) mock(Class.class);
//         when(mockedClass.getDeclaredConstructors()).thenThrow(new SecurityException("access denied"));
//         // WHEN / THEN
//         SecurityException ex = assertThrows(SecurityException.class, () -> ClassUtilities.areAllConstructorsPrivate(mockedClass), "SecurityException should be propagated");
//         assertEquals("access denied", ex.getMessage());
//     }

//     @Test
//     void inaccessibleObjectExceptionDuringReflection_ShouldPropagate() {
//         // GIVEN – a mock Class that throws InaccessibleObjectException.
//         @SuppressWarnings("unchecked")
//         Class<Object> mockedClass = (Class<Object>) mock(Class.class);
//         when(mockedClass.getDeclaredConstructors()).thenThrow(new InaccessibleObjectException("module not open"));
//         // WHEN / THEN
//         InaccessibleObjectException ex = assertThrows(InaccessibleObjectException.class, () -> ClassUtilities.areAllConstructorsPrivate(mockedClass), "InaccessibleObjectException should be propagated");
//         assertEquals("module not open", ex.getMessage());
//     }
}