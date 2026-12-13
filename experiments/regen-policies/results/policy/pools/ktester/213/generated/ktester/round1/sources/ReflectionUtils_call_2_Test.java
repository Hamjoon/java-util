package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_call_2_Test {

    /**
     * Class whose method deliberately throws a checked exception to verify exception handling.
     */
    static class Exploding {

        public void boom() {
            throw new IllegalArgumentException("boom!");
        }
    }

    /**
     * Simple class with a few public methods used throughout the tests.
     */
    static class TestClass {

        public String greet(String name) {
            return "Hello " + name;
        }

        private String secret() {
            return "secret";
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }

        public static String staticGreet(String who) {
            return "Static Hello " + who;
        }

        public static String staticNoArgs() {
            return "static";
        }

        public int add(int a, int b) {
            return a + b;
        }

        public String concatAll(String... parts) {
            StringBuilder sb = new StringBuilder();
            for (String p : parts) {
                sb.append(p);
            }
            return sb.toString();
        }

        public String echo(Object o) {
            return String.valueOf(o);
        }

        public int sumArray(int[] arr) {
            int sum = 0;
            for (int i : arr) sum += i;
            return sum;
        }

        protected String protectedMethod() {
            return "protected";
        }

        public void throwsChecked() throws IOException {
            throw new IOException("checked");
        }
    }

    /**
     * Subclass that inherits {@code greet(String)} from {@link TestClass}.
     */
    static class SubTestClass extends TestClass {
        // no additional members – inherits everything
    }

    /**
     * Class with overloaded methods to verify selection by argument count.
     */
    static class OverloadTest {

        public String overload() {
            return "zero";
        }

        public String overload(String s) {
            return "one:" + s;
        }
    }

    /**
     * Container for a single test case definition.
     */
    private static class TestCase {

        final Object instance;

        final String methodName;

        final Object[] args;

        // can be a value, a Class for exception type, or a String fragment
        final Object expected;

        final String description;

        TestCase(Object instance, String methodName, Object[] args, Object expected, String description) {
            this.instance = instance;
            this.methodName = methodName;
            this.args = args;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Simple class used for the “no‑arg” and “with‑args” test cases.
     */
    static class Simple {

        @Override
        public String toString() {
            return "SimpleInstance";
        }

        @Override
        public boolean equals(Object o) {
            // identity equality – useful for the equals test
            return this == o;
        }
    }

    private static Stream<TestCase> normalExecutionProvider() {
        return Stream.of(new TestCase(new TestClass(), "greet", new Object[] { "John" }, "Hello John", "Calls a public method with one argument; expects the method to be invoked successfully and return the concatenated greeting."), new TestCase(new TestClass(), "greet", new Object[] {}, RuntimeException.class, "Calls a public method with the wrong number of arguments (0 instead of 1); getMethod will not find a matching method and the subsequent invoke will throw a RuntimeException (wrapped by ReflectionUtils)."));
    }

    private static Stream<TestCase> illegalAccessProvider() {
        return Stream.of(new TestCase(new TestClass(), "secret", new Object[] {}, RuntimeException.class, "Attempts to invoke a private method; ReflectionUtils obtains the Method object but invoke() throws IllegalAccessException, which is wrapped in a RuntimeException with a descriptive message."));
    }

    private static Stream<TestCase> invocationTargetProvider() {
        return Stream.of(new TestCase(new TestClass(), "explode", new Object[] {}, RuntimeException.class, "Invokes a public method that throws an exception; the exception is wrapped in InvocationTargetException, which ReflectionUtils catches and re‑throws as a RuntimeException whose cause is the original IllegalStateException."));
    }

    private static Stream<TestCase> staticMethodProvider() {
        return Stream.of(new TestCase(null, "staticGreet", new Object[] { "World" }, "Static Hello World", "Invokes a public static method with one argument; instance is null because the method is static."), new TestCase(new TestClass(), "staticNoArgs", new Object[] {}, "static", "Invokes a public static method that takes no arguments. The instance argument is ignored."));
    }

    @Test
    void call_NoArgMethod_ReturnsResult() throws NoSuchMethodException {
        // GIVEN
        Simple instance = new Simple();
        String methodName = "toString";
        // WHEN
        Object result = ReflectionUtils.call(instance, methodName);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof String);
        assertEquals(instance.toString(), result);
    }

    @Test
    void call_MethodWithArguments_ReturnsResult() throws NoSuchMethodException {
        // GIVEN
        Simple instance = new Simple();
        String methodName = "equals";
        Object[] args = new Object[] { instance };
        // WHEN
        Object result = ReflectionUtils.call(instance, methodName, args);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof Boolean);
        assertTrue((Boolean) result, "equals should return true for the same instance");
    }

    @Test
    void call_MethodThrowsException_WrapsInRuntimeException() {
        // GIVEN
        Exploding instance = new Exploding();
        String methodName = "boom";
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, methodName));
        // The cause should be the original IllegalArgumentException
        assertNotNull(thrown.getCause());
        assertTrue(thrown.getCause() instanceof IllegalArgumentException);
        assertEquals("boom!", thrown.getCause().getMessage());
    }

    @Test
    void call_WithMethodObject_InvokesCorrectly() throws NoSuchMethodException {
        // GIVEN
        Simple instance = new Simple();
        Method method = Simple.class.getMethod("toString");
        // WHEN
        Object result = ReflectionUtils.call(instance, method);
        // THEN
        assertEquals(instance.toString(), result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalExecutionProvider")
    void test_NormalExecution(TestCase tc) {
        if (tc.expected instanceof Class && RuntimeException.class.isAssignableFrom((Class<?>) tc.expected)) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(tc.instance, tc.methodName, tc.args), tc.description);
            assertTrue(ex.getMessage().contains("No suitable method"), "Exception message should mention method lookup failure");
        } else {
            Object result = ReflectionUtils.call(tc.instance, tc.methodName, tc.args);
            assertEquals(tc.expected, result, tc.description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("illegalAccessProvider")
    void test_IllegalAccessExceptionHandling(TestCase tc) {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(tc.instance, tc.methodName, tc.args), tc.description);
        assertTrue(ex.getMessage().contains("IllegalAccessException occurred attempting to reflectively call method: secret"), "Message should contain IllegalAccessException info");
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalAccessException, "Cause should be IllegalAccessException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invocationTargetProvider")
    void test_InvocationTargetExceptionHandling(TestCase tc) {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(tc.instance, tc.methodName, tc.args), tc.description);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertEquals("boom", ex.getCause().getMessage());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("staticMethodProvider")
    void test_StaticMethodInvocation(TestCase tc) {
        Object result = ReflectionUtils.call(tc.instance, tc.methodName, tc.args);
        assertEquals(tc.expected, result, tc.description);
    }

    @Test
    void test_InheritedMethodInvocation() {
        SubTestClass sub = new SubTestClass();
        Object result = ReflectionUtils.call(sub, "greet", "Alice");
        assertEquals("Hello Alice", result);
    }

    @Test
    void test_PrimitiveArgumentHandling() {
        TestClass obj = new TestClass();
        Object result = ReflectionUtils.call(obj, "add", 3, 5);
        assertEquals(8, result);
    }

    @Test
    void test_VarargsMethodWithParameters() {
        TestClass obj = new TestClass();
        Object result = ReflectionUtils.call(obj, "concatAll", "a", "b", "c");
        assertEquals("abc", result);
    }

    @Test
    void test_VarargsMethodNoParameters() {
        TestClass obj = new TestClass();
        Object result = ReflectionUtils.call(obj, "concatAll");
        assertEquals("", result);
    }

    @Test
    void test_NullArgsArrayHandling() {
        TestClass obj = new TestClass();
        assertThrows(NullPointerException.class, () -> ReflectionUtils.call(obj, "greet", (Object[]) null), "Passing a null var‑args array should result in NullPointerException");
    }

    @Test
    void test_MethodNotFound() {
        TestClass obj = new TestClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(obj, "doesNotExist"), "Calling a non‑existent method should be wrapped in RuntimeException");
        assertTrue(ex.getMessage().contains("No suitable method"));
    }

    @Test
    void test_Overload_NoArgs() {
        OverloadTest ot = new OverloadTest();
        Object result = ReflectionUtils.call(ot, "overload");
        assertEquals("zero", result);
    }

    @Test
    void test_Overload_OneArg() {
        OverloadTest ot = new OverloadTest();
        Object result = ReflectionUtils.call(ot, "overload", "test");
        assertEquals("one:test", result);
    }

    @Test
    void test_MethodWithNullArgument() {
        TestClass obj = new TestClass();
        Object result = ReflectionUtils.call(obj, "echo", (Object) null);
        assertEquals("null", result);
    }

    @Test
    void test_MethodWithArrayArgument() {
        TestClass obj = new TestClass();
        int[] arr = new int[] { 1, 2, 3 };
        Object result = ReflectionUtils.call(obj, "sumArray", (Object) arr);
        assertEquals(6, result);
    }

    @Test
    void test_ProtectedMethodIllegalAccess() {
        TestClass obj = new TestClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(obj, "protectedMethod"), "Protected method should cause IllegalAccessException when invoked reflectively");
        assertTrue(ex.getMessage().contains("IllegalAccessException occurred attempting to reflectively call method: protectedMethod"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalAccessException);
    }

    @Test
    void test_CheckedExceptionPropagation() {
        TestClass obj = new TestClass();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(obj, "throwsChecked"), "Checked exception should be wrapped in RuntimeException with original cause");
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("checked", ex.getCause().getMessage());
    }

    @Test
    void test_NullInstanceHandling() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.call(null, "greet"), "Calling a non‑static method with a null instance should throw NullPointerException");
    }
}
