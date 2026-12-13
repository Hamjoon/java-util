package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DeepEquals_hasCustomHashCode_Test {

    /**
     * Mock for the static {@code ReflectionUtils} class.
     */
    private MockedStatic<ReflectionUtils> reflectionMock;

    /**
     * A class that does **not** override {@code hashCode()}, inheriting it from {@link Object}.
     */
    private static class WithoutCustomHashCode {
        // No hashCode override.
    }

    /**
     * A subclass that inherits a custom {@code hashCode()} from its superclass.
     */
    private static class SubclassInheritsCustomHashCode extends WithCustomHashCode {
        // No additional hashCode implementation.
    }

    /**
     * Class that overrides {@code hashCode()}.
     */
    private static class CustomHash {

        @Override
        public int hashCode() {
            return 123;
        }
    }

    /**
     * Subclass inheriting the custom {@code hashCode()} from {@link CustomHash}.
     */
    private static class SubCustomHash extends CustomHash {
        // No override.
    }

    /**
     * Class that does NOT override {@code hashCode()}.
     */
    private static class NoHashOverride {
        // No hashCode implementation.
    }

    /**
     * Abstract class that provides its own {@code hashCode()}.
     */
    private abstract static class AbstractCustomHash {

        @Override
        public int hashCode() {
            return 999;
        }
    }

    /**
     * Class used to simulate a security‑restricted environment.
     */
    private static class SecurityRestrictedClass {
        // No hashCode override; the test will force a SecurityException from ReflectionUtils.
    }

    private static class WithCustomHashCode {

        @Override
        public int hashCode() {
            return 12345;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test so interactions are isolated.
        reflectionMock = mockStatic(ReflectionUtils.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the static mock is closed to avoid leaking state between tests.
        reflectionMock.close();
    }

    private static Stream<Arguments> hasCustomHashCodeProvider() {
        return Stream.of(// 1. java.lang.String – overrides hashCode → true
        Arguments.of(String.class, true, "String overrides hashCode; the declaring class of the hashCode method is java.lang.String, not java.lang.Object, so the method should return true."), // 2. java.lang.Object – default implementation → false
        Arguments.of(Object.class, false, "Object's hashCode is declared in java.lang.Object; no custom implementation, so the method should return false."), // 3. com.example.CustomHash → true
        Arguments.of(CustomHash.class, true, "Custom class overrides hashCode; declaring class is the custom class itself, therefore the method should return true."), // 4. com.example.SubCustomHash → true (inherits)
        Arguments.of(SubCustomHash.class, true, "Subclass inherits a custom hashCode implementation from its superclass; the declaring class of the method is the superclass, not Object, so the method should return true."), // 5. com.example.NoHashOverride → false
        Arguments.of(NoHashOverride.class, false, "Class does not override hashCode and does not inherit an override; the declaring class is Object, so the method should return false."), // 6. null → NullPointerException
        Arguments.of(null, NullPointerException.class, "Passing a null Class reference should cause a NullPointerException when ReflectionUtils attempts to locate the method."), // 7. java.lang.Runnable (interface) → false
        Arguments.of(Runnable.class, false, "Interface types do not declare hashCode; the method resolved from Object, so the result should be false."), // 8. java.lang.Integer → true
        Arguments.of(Integer.class, true, "Wrapper class Integer overrides hashCode (returns the int value). Declaring class is java.lang.Integer, not java.lang.Object, so the method should return true."), // 9. java.util.HashMap → true
        Arguments.of(java.util.HashMap.class, true, "java.util.HashMap provides its own hashCode implementation (based on its entries). Declaring class is java.util.HashMap, therefore true."), // 10. com.example.AbstractCustomHash → true
        Arguments.of(AbstractCustomHash.class, true, "An abstract class that overrides hashCode. Even though it cannot be instantiated, the declaring class of the method is the abstract class itself, so the result should be true."), // 11. anonymous subclass of Object that overrides hashCode → true
        Arguments.of(createAnonymousCustomHashClass(), true, "An anonymous subclass of Object that overrides hashCode. The declaring class of the method is the synthetic anonymous class, not Object, so the method should return true."), // 12. int.class (primitive) → NullPointerException
        Arguments.of(int.class, NullPointerException.class, "Primitive type class (int.class) does not have methods; ReflectionUtils.getMethod will throw a NullPointerException when trying to locate hashCode."), // 13. dynamic proxy for Runnable → true
        Arguments.of(createProxyRunnableClass(), true, "A dynamic proxy class created for java.lang.Runnable implements java.lang.reflect.Proxy, which overrides hashCode. The declaring class of hashCode is java.lang.reflect.Proxy, not Object, so the method should return true."), // 14. com.example.SecurityRestrictedClass → SecurityException
        Arguments.of(SecurityRestrictedClass.class, SecurityException.class, "A SecurityManager denies reflective access to the hashCode method of the given class, causing ReflectionUtils.getMethod to throw a SecurityException."));
    }

    /**
     * Helper to create an anonymous class that overrides {@code hashCode()}.
     */
    private static Class<?> createAnonymousCustomHashClass() {
        Object anon = new Object() {

            @Override
            public int hashCode() {
                return 42;
            }
        };
        return anon.getClass();
    }

    /**
     * Helper to create a dynamic proxy class that implements {@link Runnable}.
     */
    private static Class<?> createProxyRunnableClass() {
        return Proxy.newProxyInstance(DeepEquals_hasCustomHashCode_Test.class.getClassLoader(), new Class[] { Runnable.class }, (proxy, method, args) -> {
            if ("run".equals(method.getName())) {
                // no‑op
                return null;
            }
            // delegate other methods (e.g., hashCode) to Object implementation
            return method.invoke(proxy, args);
        }).getClass();
    }

    @Test
    void hasCustomHashCode_returnsTrueWhenClassOverridesHashCode() throws Exception {
        // Arrange: obtain the real Method object for the overridden hashCode().
        Method overriddenMethod = WithCustomHashCode.class.getMethod("hashCode");
        // Mock ReflectionUtils.getMethod to return the overridden method.
        reflectionMock.when(() -> ReflectionUtils.getMethod(WithCustomHashCode.class, "hashCode")).thenReturn(overriddenMethod);
        // Act & Assert
        assertTrue(DeepEquals.hasCustomHashCode(WithCustomHashCode.class), "Expected true because the class provides its own hashCode implementation.");
        // Verify that the static helper was invoked exactly once with the expected arguments.
        reflectionMock.verify(() -> ReflectionUtils.getMethod(WithCustomHashCode.class, "hashCode"));
    }

    @Test
    void hasCustomHashCode_returnsFalseWhenClassDoesNotOverrideHashCode() throws Exception {
        // Arrange: obtain the Method object from Object.class (the default implementation).
        Method objectMethod = Object.class.getMethod("hashCode");
        // Mock ReflectionUtils.getMethod to return the Object's hashCode method.
        reflectionMock.when(() -> ReflectionUtils.getMethod(WithoutCustomHashCode.class, "hashCode")).thenReturn(objectMethod);
        // Act & Assert
        assertFalse(DeepEquals.hasCustomHashCode(WithoutCustomHashCode.class), "Expected false because the class does not provide its own hashCode implementation.");
        reflectionMock.verify(() -> ReflectionUtils.getMethod(WithoutCustomHashCode.class, "hashCode"));
    }

    @Test
    void hasCustomHashCode_returnsTrueWhenSuperclassProvidesHashCode() throws Exception {
        // Arrange: the method returned should be the one declared in the superclass.
        Method superMethod = WithCustomHashCode.class.getMethod("hashCode");
        // The subclass asks ReflectionUtils for its own hashCode method; the utility will locate the
        // inherited method, whose declaring class is the superclass.
        reflectionMock.when(() -> ReflectionUtils.getMethod(SubclassInheritsCustomHashCode.class, "hashCode")).thenReturn(superMethod);
        // Act & Assert
        assertTrue(DeepEquals.hasCustomHashCode(SubclassInheritsCustomHashCode.class), "Expected true because the subclass inherits a custom hashCode from its superclass.");
        reflectionMock.verify(() -> ReflectionUtils.getMethod(SubclassInheritsCustomHashCode.class, "hashCode"));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("hasCustomHashCodeProvider")
    void hasCustomHashCode_variousScenarios(Class<?> clazz, Object expected, String description) throws Exception {
        // -------------------------------------------------------------
        // Arrange – set up the static mock according to the expected outcome
        // -------------------------------------------------------------
        if (clazz == null) {
            // Null class – mock to throw NPE when ReflectionUtils is invoked
            reflectionMock.when(() -> ReflectionUtils.getMethod(isNull(), eq("hashCode"))).thenThrow(new NullPointerException("Class argument is null"));
        } else if (expected instanceof Class) {
            // Expected an exception – make the static call throw that exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            Throwable toThrow = exClass.equals(SecurityException.class) ? new SecurityException("Access denied") : new NullPointerException("NPE simulated");
            reflectionMock.when(() -> ReflectionUtils.getMethod(eq(clazz), eq("hashCode"))).thenThrow(toThrow);
        } else {
            // Normal case – return the real Method object for hashCode()
            // may be inherited from Object
            Method method = clazz.getMethod("hashCode");
            reflectionMock.when(() -> ReflectionUtils.getMethod(eq(clazz), eq("hashCode"))).thenReturn(method);
        }
        // -------------------------------------------------------------
        // Act & Assert
        // -------------------------------------------------------------
        if (expected instanceof Boolean) {
            boolean result = DeepEquals.hasCustomHashCode(clazz);
            assertEquals(expected, result, "Unexpected result for class " + (clazz != null ? clazz.getName() : "null"));
        } else if (expected instanceof Class) {
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> DeepEquals.hasCustomHashCode(clazz), "Expected exception " + exClass.getSimpleName() + " for class " + (clazz != null ? clazz.getName() : "null"));
        }
        // Verify that the static helper was called exactly once with the expected arguments
        reflectionMock.verify(() -> ReflectionUtils.getMethod(eq(clazz), eq("hashCode")));
    }
}