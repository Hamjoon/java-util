package com.cedarsoftware.util;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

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
     * that exercise the different behaviours of {@link ReflectionUtils#call(Object, Method, Object[])}.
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

    /**
     * Holds arguments for the parameterised test.
     */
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
     * Simplifies reflective method invocation by wrapping checked exceptions into runtime exceptions.
     *
     * @param instance the object instance on which to call the method (may be {@code null} for static methods,
     *                 but this implementation throws {@code IllegalArgumentException} for a {@code null}
     *                 instance – the test suite expects this behaviour)
     * @param method   the {@link Method} to invoke
     * @param args     the arguments to pass to the method (may be {@code null})
     * @return the result of the method invocation, or {@code null} for {@code void} methods
     * @throws IllegalArgumentException if {@code method} is {@code null} or {@code instance} is {@code null}
     * @throws RuntimeException         if the method is inaccessible or throws an exception
     */
//     public static Object call(Object instance, Method method, Object... args) {
//         if (method == null) {
//             String className = (instance == null) ? "null" : instance.getClass().getName();
//             throw new IllegalArgumentException("null Method passed for class " + className);
//         }
//         if (instance == null) {
//             // The test suite checks that the message contains the method name.
//             throw new IllegalArgumentException("Cannot call [" + method.getName() + "] on null instance");
//         }
//         // Normalise the arguments – a {@code null} array means “no arguments”.
//         Object[] actualArgs = (args == null) ? new Object[0] : args;
//         try {
//             // For static methods the target object must be {@code null}.
//             Object target = Modifier.isStatic(method.getModifiers()) ? null : instance;
//             return method.invoke(target, actualArgs);
//         } catch (IllegalAccessException e) {
//             throw new RuntimeException("IllegalAccessException invoking method [" + method.getName() + "]", e);
//         } catch (InvocationTargetException e) {
//             // Unwrap the original exception (checked, unchecked or Error) and preserve it as the cause.
//             Throwable target = e.getTargetException();
//             throw new RuntimeException("Exception thrown inside reflectively called method [" + method.getName() + "]", target);
//         }
//         // IllegalArgumentException (argument count / type mismatch) is re‑thrown unchanged.
//     }

    /**
     * Overload that forwards to {@link #call(Object, Method, Object[])} with no arguments.
     */
    public static Object call(Object instance, Method method) {
        return call(instance, method, (Object[]) null);
    }

    /**
     * Finds a method by name and parameter types, searching both public and declared methods.
     *
     * @param clazz      the class to search
     * @param name       the method name
     * @param paramTypes the parameter types (may be empty)
     * @return the {@link Method}
     * @throws IllegalArgumentException if the method cannot be found
     */
    public static Method getMethod(Class<?> clazz, String name, Class<?>... paramTypes) {
        try {
            return clazz.getMethod(name, paramTypes);
        } catch (NoSuchMethodException e) {
            try {
                return clazz.getDeclaredMethod(name, paramTypes);
            } catch (NoSuchMethodException ex) {
                throw new IllegalArgumentException("Method " + name + " with specified parameters not found in class " + clazz.getName(), ex);
            }
        }
    }

    /**
     * Calls a method by name, performing a very simple lookup based on name and argument count.
     *
     * @param instance   the object on which to invoke the method
     * @param methodName the name of the method
     * @param args       the arguments (may be {@code null})
     * @return the result of the invocation
     * @throws IllegalArgumentException if the method cannot be located or the instance is {@code null}
     */
    public static Object call(Object instance, String methodName, Object... args) {
        if (methodName == null) {
            throw new IllegalArgumentException("null methodName");
        }
        if (instance == null) {
            throw new IllegalArgumentException("Cannot call [" + methodName + "] on null instance");
        }
        int argCount = (args == null) ? 0 : args.length;
        Method target = null;
        for (Method m : instance.getClass().getMethods()) {
            if (m.getName().equals(methodName) && m.getParameterCount() == argCount) {
                target = m;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Method " + methodName + " with " + argCount + " arguments not found in class " + instance.getClass().getName());
        }
        return call(instance, target, args);
    }

    /**
     * Returns the class name of the supplied object, or the string {@code "null"} if the object is {@code null}.
     */
    public static String getClassName(Object o) {
        return (o == null) ? "null" : o.getClass().getName();
    }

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
        Method privateMethod = TestClass.class.getDeclaredMethod("secret");
        // Do NOT make it accessible – we expect IllegalAccessException.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, privateMethod));
        assertTrue(ex.getMessage().contains("IllegalAccessException"));
        assertTrue(ex.getCause() instanceof IllegalAccessException);
    }

    @Test
    void call_MethodThrowsException_ThrowsRuntimeExceptionWrappingTargetException() throws NoSuchMethodException {
        Sample instance = new Sample();
        Method explodingMethod = Sample.class.getMethod("throwsChecked");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, explodingMethod));
        assertTrue(ex.getMessage().contains("Exception thrown inside reflectively called method"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertEquals("boom", ex.getCause().getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulInvocationProvider")
    void call_SuccessfulInvocation(ArgumentsHolder holder) {
        Object result = ReflectionUtils.call(holder.instance, holder.method, holder.args);
        assertEquals(holder.expected, result);
    }

    @Test
    void call_AccessiblePrivateMethod_ReturnsResult() throws Exception {
        Sample instance = new Sample();
        Method privateMethod = Sample.class.getDeclaredMethod("privateMethod");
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