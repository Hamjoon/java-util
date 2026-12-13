package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DeepEquals_hasCustomHashCode_Test {

    /**
     * A class that does not override {@code hashCode()}.
     */
    static class WithoutCustomHash {
        // No hashCode() implementation.
    }

    /**
     * Abstract class that provides its own hashCode implementation.
     */
    abstract static class AbstractWithHash {

        @Override
        public int hashCode() {
            return 1;
        }
    }

    /**
     * Simple interface – cannot declare a concrete hashCode.
     */
    interface SampleInterface {
        // no hashCode implementation
    }

    /**
     * Class that overrides hashCode.
     */
    static class WithCustomHash {

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /**
     * Subclass of ArrayList – inherits ArrayList.hashCode().
     */
    static class MyArrayList extends ArrayList<Object> {
        /* inherits ArrayList.hashCode() */
    }

    /**
     * Subclass of HashMap – inherits HashMap.hashCode().
     */
    static class SubHashMap extends HashMap<Object, Object> {
        /* inherits HashMap.hashCode() */
    }

    /**
     * Class that overrides hashCode only (no custom equals).
     */
    static class CustomEqualsOnly {

        @Override
        public int hashCode() {
            return super.hashCode();
        }
    }

    /**
     * Class that inherits Object.hashCode().
     */
    static class NoHashCodeOverride {
        /* inherits Object.hashCode() */
    }

    /**
     * Empty interface – cannot have a concrete hashCode.
     */
    interface EmptyInterface {
    }

    /**
     * Interface with no default hashCode (default methods cannot override Object methods).
     */
    interface InterfaceWithDefaultHashCode {
        // No hashCode default method
    }

    /**
     * Abstract class with its own hashCode implementation.
     */
    abstract static class AbstractCustomHash {

        @Override
        public int hashCode() {
            return 1;
        }
    }

    // --------------------------------------------------------------------- //
//     static Stream<Arguments> trueCases() {
//         return Stream.of(Arguments.of(String.class, "String overrides hashCode()"), Arguments.of(ArrayList.class, "ArrayList provides its own hashCode()"), Arguments.of(BigDecimal.class, "BigDecimal overrides hashCode()"), Arguments.of(MyArrayList.class, "Subclass inherits ArrayList's custom hashCode"), Arguments.of(SubHashMap.class, "Subclass inherits HashMap's custom hashCode"), Arguments.of(CustomEqualsOnly.class, "Class overrides hashCode() directly"), Arguments.of(Integer.class, "Integer wrapper overrides hashCode()"), Arguments.of(Boolean.class, "Boolean wrapper overrides hashCode()"), Arguments.of(SampleEnum.class, "Enum inherits hashCode() from java.lang.Enum"), Arguments.of(PointRecord.class, "Java record generates its own hashCode()"));
//     }

    // --------------------------------------------------------------------- //
    static Stream<Arguments> falseCases() {
        return Stream.of(Arguments.of(Object.class, "Object has the default hashCode()"), Arguments.of(NoHashCodeOverride.class, "User class without hashCode() override"), Arguments.of(EmptyInterface.class, "Interface cannot declare a concrete hashCode()"), Arguments.of(InterfaceWithDefaultHashCode.class, "Default method in interface does not affect class hashCode lookup"));
    }

    // --------------------------------------------------------------------- //
    static Stream<Arguments> illegalArgumentCases() {
        return Stream.of(Arguments.of(int.class, IllegalArgumentException.class, "Primitive int.class should trigger IllegalArgumentException"), Arguments.of(boolean.class, IllegalArgumentException.class, "Primitive boolean.class should trigger IllegalArgumentException"), Arguments.of(int[].class, IllegalArgumentException.class, "Array type int[].class should trigger IllegalArgumentException"), Arguments.of(String[].class, IllegalArgumentException.class, "Array type String[].class should trigger IllegalArgumentException"));
    }

    // --------------------------------------------------------------------- //
    static Stream<Arguments> nullArgumentCases() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Null class reference should result in NullPointerException"));
    }

    @Test
    void customHashCodeIsDetected() {
        assertTrue(DeepEquals.hasCustomHashCode(WithCustomHash.class), "Class that overrides hashCode() should be reported as having a custom hashCode");
    }

    @Test
    void defaultHashCodeIsNotDetected() {
        assertFalse(DeepEquals.hasCustomHashCode(WithoutCustomHash.class), "Class that does not override hashCode() should not be reported as having a custom hashCode");
    }

//     @Test
//     void enumHasCustomHashCode() {
//         // Enum types inherit a concrete hashCode() from java.lang.Enum.
//         assertTrue(DeepEquals.hasCustomHashCode(TestEnum.class), "Enum types have a custom hashCode implementation (from Enum) and should return true");
//     }

    @Test
    void arrayClassHasNoCustomHashCode() {
        // Array classes do not declare a hashCode method; they rely on Object's implementation.
        assertFalse(DeepEquals.hasCustomHashCode(int[].class), "Array classes should not be reported as having a custom hashCode");
    }

    @Test
    void abstractClassWithCustomHashCode() {
        // Abstract class that provides its own implementation.
        assertTrue(DeepEquals.hasCustomHashCode(AbstractCustomHash.class), "Abstract class that overrides hashCode() should be reported as having a custom hashCode");
    }

    @Test
    void interfaceHasNoCustomHashCode() {
        // Interfaces cannot have a concrete hashCode method.
        assertFalse(DeepEquals.hasCustomHashCode(SampleInterface.class), "Interface should not be reported as having a custom hashCode");
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("trueCases")
    void shouldDetectCustomHashCode(Class<?> clazz, String description) {
        assertTrue(DeepEquals.hasCustomHashCode(clazz), () -> "Expected true for class " + clazz.getName() + ": " + description);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("falseCases")
    void shouldDetectNoCustomHashCode(Class<?> clazz, String description) {
        assertFalse(DeepEquals.hasCustomHashCode(clazz), () -> "Expected false for class " + clazz.getName() + ": " + description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("illegalArgumentCases")
    void shouldThrowIllegalArgumentException(Class<?> clazz, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> DeepEquals.hasCustomHashCode(clazz), () -> "Expected " + expected.getSimpleName() + " for " + description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("nullArgumentCases")
    void shouldThrowNullPointerException(Class<?> clazz, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> DeepEquals.hasCustomHashCode(clazz), () -> "Expected " + expected.getSimpleName() + " when " + description);
    }

    /**
     * Simulates a {@link SecurityManager} that forbids reflective access to the
     * {@code hashCode} method.  We achieve this by mocking the static
     * {@link ReflectionUtils#getMethod(Class, String)} call to throw a
     * {@link SecurityException}.
     */
    @Test
    void shouldPropagateSecurityExceptionWhenReflectionIsBlocked() {
        try (MockedStatic<ReflectionUtils> mocked = mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(String.class, "hashCode")).thenThrow(new SecurityException("Access denied by SecurityManager"));
            assertThrows(SecurityException.class, () -> DeepEquals.hasCustomHashCode(String.class), "SecurityException should be propagated when reflective access is denied");
        }
    }
}