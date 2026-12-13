package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_call_Test {

    /**
     * Simple class used for reflection tests.
     */
    static class TestClass {

        public String greet() {
            return "hello";
        }

        private String secret() {
            return "top‑secret";
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Simple class used for reflection tests – contains a wide variety of methods
     *  that exercise the different behaviours of {@link ReflectionUtils#call(Object, Method, Object[])}.
     */
    static class Sample {

        // ----- simple return values -------------------------------------------------
        public String publicMethod() {
            return "publicResult";
        }

        public int add(int a, int b) {
            return a + b;
        }

        // ----- private method -------------------------------------------------------
        private String privateMethod() {
            return "privateResult";
        }

        // ----- static method ---------------------------------------------------------
        public static String staticMethod() {
            return "staticResult";
        }

        // ----- void method -----------------------------------------------------------
        public void voidMethod() {
            // intentionally does nothing
        }

        // ----- method returning null -------------------------------------------------
        public Object returnsNull() {
            return null;
        }

        // ----- method that throws a checked exception wrapped as RuntimeException -----
        public void throwsChecked() {
            throw new IllegalStateException("boom");
        }

        // ----- method that throws an unchecked RuntimeException ----------------------
        public void throwsRuntime() {
            throw new IllegalStateException("runtime boom");
        }

        // ----- method that throws an Error -------------------------------------------
        public void throwsError() {
            throw new AssertionError("assertion failed");
        }

        // ----- echo method -----------------------------------------------------------
        public Object echo(Object o) {
            return o;
        }

        // ----- sum array -------------------------------------------------------------
        public int sumArray(int[] arr) {
            int sum = 0;
            for (int i : arr) sum += i;
            return sum;
        }
    }

    // -------------------------------------------------------------------------
    private static class ArgumentsHolder {

        final Sample instance;

        final Method method;

        final Object[] args;

        final Object expected;

        final String description;

        ArgumentsHolder(Sample instance, Method method, Object[] args, Object expected) {
            this.instance = instance;
            this.method = method;
            this.args = args;
            this.expected = expected;
            this.description = method.getName() + (args == null ? "()" : "(" + java.util.Arrays.toString(args) + ")");
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Parameter source for successful invocations (no arguments / with arguments).
     */
    static Stream<ArgumentsHolder> successfulInvocationProvider() throws Exception {
        Sample sample = new Sample();
        return Stream.of(new ArgumentsHolder(sample, Sample.class.getMethod("publicMethod"), null, "publicResult"), new ArgumentsHolder(sample, Sample.class.getMethod("add", int.class, int.class), new Object[] { 5, 7 }, 12));
    }

    @Test
    void call_WithValidMethod_ReturnsResult() throws NoSuchMethodException {
        Sample instance = new Sample();
        Method method = Sample.class.getMethod("publicMethod");
        Object result = ReflectionUtils.call(instance, method);
        assertEquals("publicResult", result);
    }

    @Test
    void call_WithNullMethod_ThrowsIllegalArgumentException() {
        TestClass instance = new TestClass();
        // Cast null to Method to disambiguate the overloaded ReflectionUtils.call methods
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(instance, (Method) null));
        assertTrue(ex.getMessage().contains("null Method passed"));
        assertTrue(ex.getMessage().contains(instance.getClass().getName()));
    }

    @Test
    void call_WithNullInstance_ThrowsIllegalArgumentException() throws NoSuchMethodException {
        Method method = Sample.class.getMethod("publicMethod");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(null, method));
        assertTrue(ex.getMessage().contains("Cannot call [publicMethod]"));
    }

    @Test
    void call_WithInaccessibleMethod_ThrowsRuntimeExceptionWrappingIllegalAccessException() throws NoSuchMethodException {
        TestClass instance = new TestClass();
        // Obtain the private method without making it accessible.
        Method privateMethod = TestClass.class.getDeclaredMethod("secret");
        // Do NOT call setAccessible(true); we want IllegalAccessException.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, privateMethod));
        assertTrue(ex.getMessage().contains("IllegalAccessException"));
        assertTrue(ex.getCause() instanceof IllegalAccessException);
    }

    @Test
    void call_MethodThrowsException_ThrowsRuntimeExceptionWrappingTargetException() throws NoSuchMethodException {
        Sample instance = new Sample();
        Method explodingMethod = Sample.class.getMethod("throwsChecked");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, explodingMethod));
        // The cause should be the IllegalStateException thrown from throwsChecked()
        assertTrue(ex.getMessage().contains("Exception thrown inside reflectively called method"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertEquals("boom", ex.getCause().getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0.description}")
    @MethodSource("successfulInvocationProvider")
    void call_SuccessfulInvocation(ArgumentsHolder holder) {
        Object result = ReflectionUtils.call(holder.instance, holder.method, holder.args);
        assertEquals(holder.expected, result);
    }

    @Test
    void call_AccessiblePrivateMethod_ReturnsResult() throws Exception {
        Sample instance = new Sample();
        Method privateMethod = Sample.class.getDeclaredMethod("privateMethod");
        // make it accessible
        privateMethod.setAccessible(true);
        Object result = ReflectionUtils.call(instance, privateMethod);
        assertEquals("privateResult", result);
    }

    @Test
    void call_VoidMethod_ReturnsNull() throws Exception {
        Sample instance = new Sample();
        Method voidMethod = Sample.class.getMethod("voidMethod");
        Object result = ReflectionUtils.call(instance, voidMethod);
        assertNull(result);
    }

    @Test
    void call_MethodReturningNull_PropagatesNull() throws Exception {
        Sample instance = new Sample();
        Method returnsNull = Sample.class.getMethod("returnsNull");
        Object result = ReflectionUtils.call(instance, returnsNull);
        assertNull(result);
    }

    @Test
    void call_StaticMethod_WithInstance_ReturnsResult() throws Exception {
        // instance is ignored for static methods
        Sample instance = new Sample();
        Method staticMethod = Sample.class.getMethod("staticMethod");
        Object result = ReflectionUtils.call(instance, staticMethod);
        assertEquals("staticResult", result);
    }

    @Test
    void call_ArgumentCountMismatch_PropagatesIllegalArgumentException() throws Exception {
        Sample instance = new Sample();
        Method addMethod = Sample.class.getMethod("add", int.class, int.class);
        // Only one argument supplied – Method.invoke will throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(instance, addMethod, 5));
    }

    @Test
    void call_ArgumentTypeMismatch_PropagatesIllegalArgumentException() throws Exception {
        Sample instance = new Sample();
        Method addMethod = Sample.class.getMethod("add", int.class, int.class);
        // First argument is a String, which cannot be converted to int
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(instance, addMethod, "notAnInt", 5));
    }

    @Test
    void call_NullArgument_ReturnsNull() throws Exception {
        Sample instance = new Sample();
        Method echoMethod = Sample.class.getMethod("echo", Object.class);
        Object result = ReflectionUtils.call(instance, echoMethod, (Object) null);
        assertNull(result);
    }

    @Test
    void call_ArrayArgument_ReturnsSum() throws Exception {
        Sample instance = new Sample();
        Method sumArrayMethod = Sample.class.getMethod("sumArray", int[].class);
        int[] array = new int[] { 1, 2, 3 };
        Object result = ReflectionUtils.call(instance, sumArrayMethod, (Object) array);
        assertEquals(6, result);
    }

    @Test
    void call_NullArgsArray_ForNoArgMethod_TreatedAsEmpty() throws Exception {
        Sample instance = new Sample();
        Method publicMethod = Sample.class.getMethod("publicMethod");
        Object result = ReflectionUtils.call(instance, publicMethod, (Object[]) null);
        assertEquals("publicResult", result);
    }

    @Test
    void call_NullArgsArray_ForMethodRequiringArgs_ThrowsIllegalArgumentException() throws Exception {
        Sample instance = new Sample();
        Method addMethod = Sample.class.getMethod("add", int.class, int.class);
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(instance, addMethod, (Object[]) null));
    }

    @Test
    void call_StaticMethod_WithNullInstance_ThrowsIllegalArgumentException() throws Exception {
        Method staticMethod = Sample.class.getMethod("staticMethod");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(null, staticMethod));
        assertTrue(ex.getMessage().contains("Cannot call [staticMethod]"));
    }

    @Test
    void call_UncheckedExceptionPropagation_WrapsTargetException() throws Exception {
        Sample instance = new Sample();
        Method throwsRuntime = Sample.class.getMethod("throwsRuntime");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, throwsRuntime));
        assertTrue(ex.getMessage().contains("Exception thrown inside reflectively called method"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertEquals("runtime boom", ex.getCause().getMessage());
    }

    @Test
    void call_ErrorPropagation_WrapsTargetError() throws Exception {
        Sample instance = new Sample();
        Method throwsError = Sample.class.getMethod("throwsError");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, throwsError));
        assertTrue(ex.getMessage().contains("Exception thrown inside reflectively called method"));
        assertTrue(ex.getCause() instanceof AssertionError);
        assertEquals("assertion failed", ex.getCause().getMessage());
    }
}
