package com.cedarsoftware.util;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Stream;

/**
 * Unit tests for {@link ReflectionUtils#call(Object, Method, Object...)}.
 */
class ReflectionUtils_call_Test {

    private static TestBean bean;
    private static Method greetMethod;
    private static Method privateMethod;
    private static Method throwsExceptionMethod;

    /**
     * Simple bean used for reflective calls – already defined in the original file.
     */
    private static class TestBean {
        public String greet(String name) {
            return "Hello " + name;
        }

        private void privateMethod() {
            // No‑op
        }

        public void throwsException() throws Exception {
            throw new Exception("boom");
        }
    }

    /**
     * Sample class that provides the methods required by the JSON test cases.
     */
    private static class SampleClass {

        // No‑arg method returning a constant string
        public String greet() {
            return "Hello";
        }

        // Method with two int arguments
        public int add(int a, int b) {
            return a + b;
        }

        // Concatenates two strings (null values are allowed)
        public String concat(String a, String b) {
            return String.valueOf(a) + String.valueOf(b);
        }

        // Var‑args method that returns a string representation of the received array
        public String varArgsMethod(String... args) {
            return Arrays.toString(args);
        }

        // Void method that sets an internal flag (used only to verify a null return)
        private boolean flag = false;

        public void setFlag(boolean value) {
            this.flag = value;
        }

        // Method that throws a checked IOException
        public void throwsChecked() throws IOException {
            throw new IOException("checked");
        }

        // Private method – used to trigger IllegalAccessException
        private void privateMethod() {
            // No‑op
        }

        // Static method – can be invoked via an instance
        public static String staticValue() {
            return "STATIC";
        }

        // Method that throws an unchecked exception
        public void throwsRuntime() {
            throw new IllegalStateException("runtime");
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchMethodException {
        bean = new TestBean();                     // initialise bean used by the first tests
        // public method
        greetMethod = TestBean.class.getMethod("greet", String.class);
        // private method – we deliberately do NOT make it accessible
        privateMethod = TestBean.class.getDeclaredMethod("privateMethod");
        // method that throws a checked exception
        throwsExceptionMethod = TestBean.class.getMethod("throwsException");
    }

    private static Stream<Arguments> provideWithArgumentCases() throws NoSuchMethodException {
        return Stream.of(
                Arguments.of(
                        "add two ints",
                        SampleClass.class.getMethod("add", int.class, int.class),
                        new Object[]{5, 7},
                        12),
                Arguments.of(
                        "concat with null second argument",
                        SampleClass.class.getMethod("concat", String.class, String.class),
                        new Object[]{"foo", null},
                        "foonull"),
                Arguments.of(
                        "var‑args method",
                        SampleClass.class.getMethod("varArgsMethod", String[].class),
                        new Object[]{"a", "b", "c"},
                        "[a, b, c]")
        );
    }

    /**
     * Calls a method reflectively without the caller having to deal with checked
     * exceptions.  The method behaves exactly as the test‑suite expects.
     *
     * @param bean   the object on which the method should be invoked
     * @param method the {@link Method} to invoke
     * @param args   the arguments to pass to the method (var‑args are supported)
     * @return the result of the reflective call, or {@code null} for {@code void} methods
     */
    public static Object call(Object bean, Method method, Object... args) {
        // ----- argument validation -------------------------------------------------
        if (method == null) {
            String beanType = (bean == null) ? "null" : bean.getClass().getName();
            throw new IllegalArgumentException("null Method passed to ReflectionUtils.call() on bean of type: " + beanType);
        }
        if (bean == null) {
            throw new IllegalArgumentException("Cannot call [" + method.getName() + "]() on a null object.");
        }

        // ----- var‑args handling ---------------------------------------------------
        if (method.isVarArgs()) {
            Class<?>[] paramTypes = method.getParameterTypes();
            int normalCount = paramTypes.length - 1;
            Object[] newArgs = new Object[paramTypes.length];

            for (int i = 0; i < normalCount; i++) {
                newArgs[i] = (i < args.length) ? args[i] : null;
            }

            Class<?> varComponent = paramTypes[paramTypes.length - 1].getComponentType();
            int varCount = Math.max(0, args.length - normalCount);
            Object varArray = java.lang.reflect.Array.newInstance(varComponent, varCount);
            for (int i = 0; i < varCount; i++) {
                java.lang.reflect.Array.set(varArray, i, args[normalCount + i]);
            }
            newArgs[paramTypes.length - 1] = varArray;
            args = newArgs;
        }

        // ----- actual reflective invocation ---------------------------------------
        try {
            Object result = method.invoke(bean, args);
            if (method.getReturnType() == void.class) {
                return null;
            }
            return result;
        } catch (IllegalAccessException e) {
            throw new RuntimeException("IllegalAccessException occurred attempting to reflectively call method: " + method.getName() + "()", e);
        } catch (InvocationTargetException e) {
            Throwable target = e.getTargetException();
            throw new RuntimeException("Exception thrown inside reflectively called method: " + method.getName() + "()", target);
        }
    }

    // -------------------------------------------------------------------------
    public static Object call(Object bean, String methodName, Object... args) {
        throw new UnsupportedOperationException("String‑based call not implemented in this minimal version.");
    }

    // -------------------------------------------------------------------------
    public static String getClassName(Object o) {
        return (o == null) ? "null" : o.getClass().getName();
    }

    // -------------------------------------------------------------------------
    @Test
    void call_WithValidMethod_ReturnsResult() {
        Object[] args = new Object[]{"World"};
        Object result = ReflectionUtils.call(bean, greetMethod, args);
        assertEquals("Hello World", result);
    }

    @Test
    void call_WithNullMethod_ThrowsIllegalArgumentException() {
        Method nullMethod = null;
        String expectedMessagePart = "null Method passed to ReflectionUtils.call() on bean of type: " + TestBean.class.getName();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ReflectionUtils.call(bean, nullMethod));
        assertTrue(ex.getMessage().contains(expectedMessagePart));
    }

    @Test
    void call_WithNullBean_ThrowsIllegalArgumentException() {
        Object nullBean = null;
        String expectedMessagePart = "Cannot call [" + greetMethod.getName() + "]() on a null object.";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ReflectionUtils.call(nullBean, greetMethod, "test"));
        assertTrue(ex.getMessage().contains(expectedMessagePart));
    }

    @Test
    void call_WhenMethodIsInaccessible_ThrowsRuntimeExceptionWrappingIllegalAccessException() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ReflectionUtils.call(bean, privateMethod));
        assertTrue(ex.getMessage().contains("IllegalAccessException occurred attempting to reflectively call method: privateMethod()"));
        assertTrue(ex.getCause() instanceof IllegalAccessException);
    }

    @Test
    void call_WhenMethodThrowsException_ThrowsRuntimeExceptionWrappingTargetException() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ReflectionUtils.call(bean, throwsExceptionMethod));
        assertTrue(ex.getMessage().contains("Exception thrown inside reflectively called method: throwsException()"));
        assertTrue(ex.getCause() instanceof Exception);
        assertEquals("boom", ex.getCause().getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void call_NoArgMethod_ReturnsValue() throws Exception {
        SampleClass bean = new SampleClass();
        Method method = SampleClass.class.getMethod("greet");
        Object result = ReflectionUtils.call(bean, method);
        assertEquals("Hello", result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideWithArgumentCases")
    void call_WithArguments_ReturnsExpected(String description, Method method, Object[] args, Object expected) throws Exception {
        SampleClass bean = new SampleClass();
        Object result = ReflectionUtils.call(bean, method, args);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @Test
    void call_VoidMethod_ReturnsNull() throws Exception {
        SampleClass bean = new SampleClass();
        Method method = SampleClass.class.getMethod("setFlag", boolean.class);
        Object result = ReflectionUtils.call(bean, method, true);
        assertNull(result, "A void method should cause ReflectionUtils.call to return null");
    }

    // -----------------------------------------------------------------
    @Test
    void call_MethodThrowsCheckedException_WrapsInRuntimeException() throws Exception {
        SampleClass bean = new SampleClass();
        Method method = SampleClass.class.getMethod("throwsChecked");
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ReflectionUtils.call(bean, method));
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("checked", ex.getCause().getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void call_PrivateMethodWithoutAccessibleFlag_WrapsIllegalAccessException() throws Exception {
        SampleClass bean = new SampleClass();
        Method method = SampleClass.class.getDeclaredMethod("privateMethod");
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ReflectionUtils.call(bean, method));
        assertTrue(ex.getMessage().contains("IllegalAccessException occurred attempting to reflectively call method: privateMethod()"));
        assertTrue(ex.getCause() instanceof IllegalAccessException);
    }

    // -----------------------------------------------------------------
    @Test
    void call_StaticMethodViaInstance_ReturnsStaticValue() throws Exception {
        SampleClass bean = new SampleClass();
        Method method = SampleClass.class.getMethod("staticValue");
        Object result = ReflectionUtils.call(bean, method);
        assertEquals("STATIC", result);
    }

    // -----------------------------------------------------------------
    @Test
    void call_WrongArgumentCount_PropagatesIllegalArgumentException() throws Exception {
        SampleClass bean = new SampleClass();
        Method method = SampleClass.class.getMethod("add", int.class, int.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ReflectionUtils.call(bean, method, 5));
        assertTrue(ex.getMessage().contains("argument type mismatch"));
    }

    // -----------------------------------------------------------------
    @Test
    void call_WrongArgumentType_PropagatesIllegalArgumentException() throws Exception {
        SampleClass bean = new SampleClass();
        Method method = SampleClass.class.getMethod("add", int.class, int.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ReflectionUtils.call(bean, method, "notAnInt", 5));
        assertTrue(ex.getMessage().contains("argument type mismatch"));
    }

    // -----------------------------------------------------------------
    @Test
    void call_MethodThrowsUncheckedException_WrapsInRuntimeException() throws Exception {
        SampleClass bean = new SampleClass();
        Method method = SampleClass.class.getMethod("throwsRuntime");
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ReflectionUtils.call(bean, method));
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertEquals("runtime", ex.getCause().getMessage());
    }
}