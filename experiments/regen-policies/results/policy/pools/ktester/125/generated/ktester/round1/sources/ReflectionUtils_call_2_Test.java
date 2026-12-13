package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;

class ReflectionUtils_call_2_Test {

    /**
     * Simple class with a public method that returns a string.
     */
    static class SimpleTarget {

        public String greet() {
            return "hello";
        }

        public String echo(String msg) {
            return msg;
        }
    }

    /**
     * Class that contains a private method – invoking it should cause
     *  an IllegalAccessException which the utility wraps in a RuntimeException.
     */
    static class PrivateMethodTarget {

        @SuppressWarnings("unused")
        private String hidden() {
            return "secret";
        }
    }

    /**
     * Class whose method deliberately throws an exception; the utility
     *  should wrap the underlying exception (InvocationTargetException) in a
     *  RuntimeException with the original exception as its cause.
     */
    static class ThrowingTarget {

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Sample class used for the extensive JSON‑driven test matrix.
     */
    static class SampleClass {

        // ----- regular instance methods -----
        public String greet(String name) {
            return "Hello " + name;
        }

        public int instanceOnly() {
            return 7;
        }

        public void doNothing() {
            // intentionally empty – void return
        }

        public int add(int a, int b) {
            return a + b;
        }

        public String join(String[] parts) {
            return String.join(",", parts);
        }

        public String echo(String s) {
            return "String:" + s;
        }

        public String echo(Object o) {
            return "Object:" + o;
        }

        // ----- static methods -----
        public static int staticValue() {
            return 42;
        }

        // ----- private method (for IllegalAccessException test) -----
        private String privateMethod() {
            return "private";
        }

        // ----- method that throws an exception (for InvocationTargetException test) -----
        public void explode() {
            throw new IllegalStateException("Boom!");
        }
    }

    @Test
    void callInvokesPublicMethodWithoutArguments() {
        SimpleTarget target = new SimpleTarget();
        // invoke the public no‑arg method "greet"
        Object result = ReflectionUtils.call(target, "greet");
        assertNotNull(result);
        assertEquals("hello", result);
    }

    @Test
    void callInvokesPublicMethodWithArguments() {
        SimpleTarget target = new SimpleTarget();
        // invoke the public method "echo" with a single argument
        Object result = ReflectionUtils.call(target, "echo", "test");
        assertNotNull(result);
        assertEquals("test", result);
    }

    @Test
    void callWrapsIllegalAccessExceptionInRuntimeException() {
        PrivateMethodTarget target = new PrivateMethodTarget();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(target, "hidden"));
        // The cause should be IllegalAccessException
        assertTrue(ex.getCause() instanceof IllegalAccessException, "Expected cause to be IllegalAccessException but was " + ex.getCause());
        assertTrue(ex.getMessage().contains("IllegalAccessException"), "Exception message should mention IllegalAccessException");
    }

    @Test
    void callWrapsInvocationTargetExceptionInRuntimeException() {
        ThrowingTarget target = new ThrowingTarget();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(target, "explode"));
        // The cause should be the original IllegalStateException thrown by the method
        assertTrue(ex.getCause() instanceof IllegalStateException, "Expected cause to be IllegalStateException but was " + ex.getCause());
        assertEquals("boom", ex.getCause().getMessage());
        assertTrue(ex.getMessage().contains("Exception thrown inside reflectively called method"), "Exception message should mention reflective call failure");
    }

    @Test
    void successfulInvocationWithArgument() {
        SampleClass target = new SampleClass();
        Object result = ReflectionUtils.call(target, "greet", "World");
        assertEquals("Hello World", result);
    }

    @Test
    void successfulInvocationStaticMethodWithoutInstance() {
        // instance is null, method is static
        Object result = ReflectionUtils.call(null, "staticValue");
        assertEquals(42, result);
    }

    @Test
    void illegalAccessExceptionHandling() {
        SampleClass target = new SampleClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(target, "privateMethod"));
        assertTrue(ex.getCause() instanceof IllegalAccessException, "Cause should be IllegalAccessException");
        assertTrue(ex.getMessage().contains("IllegalAccessException occurred attempting to reflectively call method: privateMethod()"));
    }

    @Test
    void invocationTargetExceptionHandling() {
        SampleClass target = new SampleClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(target, "explode"));
        assertTrue(ex.getCause() instanceof IllegalStateException, "Cause should be IllegalStateException");
        assertEquals("Boom!", ex.getCause().getMessage());
        assertTrue(ex.getMessage().contains("Exception thrown inside reflectively called method: explode()"));
    }

    @Test
    void methodNotFoundShouldThrowRuntimeException() {
        SampleClass target = new SampleClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(target, "nonExistentMethod"));
        assertTrue(ex.getMessage().contains("No such method") || ex.getMessage().contains("cannot find method"), "Exception message should indicate method not found");
    }

    @Test
    void nullInstanceForInstanceMethodThrowsNullPointerException() {
        // instance is null but method is non‑static
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ReflectionUtils.call(null, "instanceOnly"));
        assertTrue(ex.getMessage().contains("cannot invoke instance method on null"));
    }

    @Test
    void voidMethodReturnsNull() {
        SampleClass target = new SampleClass();
        Object result = ReflectionUtils.call(target, "doNothing");
        assertNull(result, "Void methods should return null");
    }

    @Test
    void staticMethodWithInstanceProvidedWorks() {
        SampleClass target = new SampleClass();
        Object result = ReflectionUtils.call(target, "staticValue");
        assertEquals(42, result);
    }

    @Test
    void primitiveArgumentHandling() {
        SampleClass target = new SampleClass();
        Object result = ReflectionUtils.call(target, "add", 5, 7);
        assertEquals(12, result);
    }

    @Test
    void arrayArgumentHandling() {
        SampleClass target = new SampleClass();
        String[] arr = new String[] { "a", "b", "c" };
        Object result = ReflectionUtils.call(target, "join", (Object) arr);
        assertEquals("a,b,c", result);
    }

    @Test
    void overloadedMethodSelection_StringArgument() {
        SampleClass target = new SampleClass();
        Object result = ReflectionUtils.call(target, "echo", "text");
        assertEquals("String:text", result);
    }

    @Test
    void overloadedMethodSelection_ObjectArgument() {
        SampleClass target = new SampleClass();
        Object arg = new Object();
        Object result = ReflectionUtils.call(target, "echo", arg);
        assertTrue(((String) result).startsWith("Object:"), "Result should start with 'Object:'");
    }

    @Test
    void nullArgsVarargsHandling() {
        SampleClass target = new SampleClass();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ReflectionUtils.call(target, "greet", (Object[]) null));
        assertTrue(ex.getMessage().contains("args"), "Exception message should mention 'args'");
    }

    @Test
    void nullMethodNameHandling() {
        SampleClass target = new SampleClass();
        // Cast null to String to disambiguate the overloaded ReflectionUtils.call methods
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ReflectionUtils.call(target, (String) null));
        assertTrue(ex.getMessage().contains("methodName"), "Exception message should mention 'methodName'");
    }
}
