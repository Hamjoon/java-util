package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getMethod_Test {

    static class SubClass extends SuperClass {

        // inherits publicSuperMethod and privateSuperMethod (private not visible)
        public String publicSubMethod() {
            return "sub";
        }
    }

    class Overload {

        public String foo() {
            return "no-arg";
        }

        public String foo(String s) {
            return s;
        }
    }

    /**
     * Superclass containing a protected method used for inheritance tests.
     */
    static class SuperClass {

        public String publicSuperMethod() {
            return "super";
        }

        private String privateSuperMethod() {
            return "privateSuper";
        }

        protected String protectedInherited() {
            return "protected";
        }
    }

    /**
     * Simple class with a variety of method signatures for the parameterised tests.
     */
    static class SampleClass extends SuperClass {

        public void publicNoArg() {
        }

        private void privateOneArg(String s) {
        }

        public void overloaded(int i) {
        }

        public void overloaded(String s) {
        }

        public void primitiveInt(int i) {
        }

        public void wrapperInteger(Integer i) {
        }
    }

    /**
     * Class without any methods – used for “method not found” tests.
     */
    static class NoMethodClass {
    }

    private static Stream<Arguments> overloadResolutionProvider() {
        return Stream.of(Arguments.of("int overload", int.class, int.class), Arguments.of("String overload", String.class, String.class));
    }

    /**
     * Verify that a public method declared directly on the class is returned.
     */
    @Test
    void shouldReturnPublicMethodDeclaredOnClass() {
        Method m = ReflectionUtils.getMethod(SubClass.class, "publicSubMethod");
        assertNotNull(m, "Method should be found");
        assertEquals("publicSubMethod", m.getName());
        assertTrue(Modifier.isPublic(m.getModifiers()));
    }

    /**
     * Verify that a public method inherited from a superclass is found.
     */
    @Test
    void shouldFindInheritedPublicMethod() {
        Method m = ReflectionUtils.getMethod(SubClass.class, "publicSuperMethod");
        assertNotNull(m, "Inherited method should be found");
        assertEquals("publicSuperMethod", m.getName());
        assertTrue(Modifier.isPublic(m.getModifiers()));
    }

    /**
     * Verify that a private method (non‑public) is still returned and made accessible.
     */
    @Test
    void shouldReturnPrivateMethodAndMakeAccessible() {
        Method m = ReflectionUtils.getMethod(SuperClass.class, "privateSuperMethod");
        assertNotNull(m, "Private method should be found");
        assertEquals("privateSuperMethod", m.getName());
        // The method is not public; after ReflectionUtils processing it should be accessible.
        // In Java 9+ setAccessible may be ignored, but the flag will be true if the call succeeded.
        // We simply assert that the method is not public and that calling it does not throw.
        assertFalse(Modifier.isPublic(m.getModifiers()));
        assertDoesNotThrow(() -> {
            // ensure we can invoke it
            m.setAccessible(true);
            Object result = m.invoke(new SuperClass());
            assertEquals("privateSuper", result);
        });
    }

    /**
     * Verify that a lookup for a non‑existent method returns null.
     */
    @Test
    void shouldReturnNullWhenMethodDoesNotExist() {
        Method m = ReflectionUtils.getMethod(NoMethodClass.class, "doesNotExist");
        assertNull(m, "Non‑existent method should yield null");
    }

    /**
     * Verify that the cache returns the same Method instance on subsequent calls.
     */
    @Test
    void shouldCacheMethodInstances() {
        Method first = ReflectionUtils.getMethod(SubClass.class, "publicSuperMethod");
        Method second = ReflectionUtils.getMethod(SubClass.class, "publicSuperMethod");
        assertSame(first, second, "Method instances should be cached and identical");
    }

    /**
     * Verify that overload resolution works when parameter types are supplied.
     */
    @Test
    void shouldFindMethodWithParameterTypes() throws NoSuchMethodException {
        // Using a class that overloads a method
        class Overload {

            public String foo() {
                return "no-arg";
            }

            public String foo(String s) {
                return s;
            }
        }
        Method mNoArg = ReflectionUtils.getMethod(Overload.class, "foo");
        Method expectedNoArg = Overload.class.getDeclaredMethod("foo");
        assertEquals(expectedNoArg, mNoArg);
        Method mWithArg = ReflectionUtils.getMethod(Overload.class, "foo", String.class);
        Method expectedWithArg = Overload.class.getDeclaredMethod("foo", String.class);
        assertEquals(expectedWithArg, mWithArg);
    }

    /**
     * Verify that passing a null class triggers the null‑check.
     */
    @Test
    void shouldThrowWhenClassIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(null, "any"));
        assertTrue(ex.getMessage().contains("class cannot be null"));
    }

    /**
     * Verify that passing a null method name triggers the null‑check.
     */
    @Test
    void shouldThrowWhenMethodNameIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(String.class, null));
        assertTrue(ex.getMessage().contains("methodName cannot be null"));
    }

    /**
     * Verify that a private method with a single argument is returned and made accessible.
     */
    @Test
    void shouldReturnPrivateMethodWithArgumentAndMakeAccessible() throws Exception {
        Method m = ReflectionUtils.getMethod(SampleClass.class, "privateOneArg", String.class);
        assertNotNull(m, "Private method should be found");
        assertEquals("privateOneArg", m.getName());
        // The method is private – after processing it should be accessible
        assertFalse(Modifier.isPublic(m.getModifiers()));
        assertDoesNotThrow(() -> {
            m.setAccessible(true);
            SampleClass instance = new SampleClass();
            m.invoke(instance, "test");
        });
    }

    /**
     * Verify that a protected method inherited from a superclass is located.
     */
    @Test
    void shouldFindInheritedProtectedMethod() {
        Method m = ReflectionUtils.getMethod(SubClass.class, "protectedInherited");
        assertNotNull(m, "Inherited protected method should be found");
        assertEquals("protectedInherited", m.getName());
        assertEquals(SuperClass.class, m.getDeclaringClass());
        // Protected methods are not public, but should be made accessible
        assertFalse(Modifier.isPublic(m.getModifiers()));
    }

    /**
     * Parameterised test for overload resolution with exact parameter types.
     * The {@link SampleClass} defines two overloads of {@code overloaded(...)}.
     */
    @ParameterizedTest(name = "overloaded({0}) should resolve to method with parameter {1}")
    @MethodSource("overloadResolutionProvider")
    void shouldResolveOverloadedMethods(String description, Class<?> paramType, Class<?> expectedParam) throws Exception {
        Method m = ReflectionUtils.getMethod(SampleClass.class, "overloaded", paramType);
        assertNotNull(m, description);
        assertEquals(1, m.getParameterCount(), description);
        assertEquals(expectedParam, m.getParameterTypes()[0], description);
    }

    /**
     * Verify that a method lookup with mismatched primitive/wrapper types returns null.
     */
    @Test
    void shouldReturnNullWhenPrimitiveWrapperMismatch() {
        // primitive declared, wrapper supplied
        Method m1 = ReflectionUtils.getMethod(SampleClass.class, "primitiveInt", Integer.class);
        assertNull(m1, "Wrapper Integer should not match primitive int");
        // wrapper declared, primitive supplied
        Method m2 = ReflectionUtils.getMethod(SampleClass.class, "wrapperInteger", int.class);
        assertNull(m2, "Primitive int should not match wrapper Integer");
    }

    /**
     * Verify that a method that exists but with a different signature returns null.
     */
    @Test
    void shouldReturnNullWhenSignatureDoesNotMatch() {
        Method m = ReflectionUtils.getMethod(SampleClass.class, "publicNoArg", int.class);
        assertNull(m, "Method exists but with different parameter list – should return null");
    }

    /**
     * Verify that a completely non‑existent method name returns null.
     */
    @Test
    void shouldReturnNullForCompletelyMissingMethod() {
        Method m = ReflectionUtils.getMethod(SampleClass.class, "nonExistent");
        assertNull(m, "Method name does not exist – should return null");
    }

    /**
     * Verify that the cache returns the same Method instance for repeated lookups (different class).
     */
    @Test
    void shouldCacheMethodInstancesForSampleClass() {
        Method first = ReflectionUtils.getMethod(SampleClass.class, "publicNoArg");
        Method second = ReflectionUtils.getMethod(SampleClass.class, "publicNoArg");
        assertSame(first, second, "Method instances should be cached and identical for SampleClass");
    }

    /**
     * Verify that an explicit empty types array correctly finds a zero‑argument method.
     */
    @Test
    void shouldFindNoArgMethodWithEmptyTypesArray() {
        Method m = ReflectionUtils.getMethod(SampleClass.class, "publicNoArg", new Class<?>[0]);
        assertNotNull(m, "Zero‑arg method should be found with empty types array");
        assertEquals(0, m.getParameterCount());
    }

    /**
     * Verify that passing a null varargs array for the parameter types triggers NPE.
     */
    @Test
    void shouldThrowWhenTypesArrayIsNull() {
        // The varargs parameter is null – the implementation creates a MethodCacheKey which will NPE.
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getMethod(String.class, "length", (Class<?>[]) null));
    }
}