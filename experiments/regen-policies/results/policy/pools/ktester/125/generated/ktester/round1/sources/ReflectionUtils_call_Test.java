package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_call_Test {

    private TestTarget instance;

    /**
     * Simple target class used for the reflective calls in the original tests
     */
    static class TestTarget {

        public String echo(String msg) {
            return "echo:" + msg;
        }

        public boolean isSame(Object o) {
            return this == o;
        }

        private void secret() {
            // never called – used to trigger IllegalAccessException
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Dummy class that provides the methods required by the extended test matrix
     */
    static class Dummy {

        public String publicMethod() {
            return "publicResult";
        }

        public int add(int a, int b) {
            return a + b;
        }

        private void privateMethod() {
            // intentionally empty – used to provoke IllegalAccessException
        }

        public void throwsChecked() {
            throw new IllegalStateException("checked");
        }

        public void throwsCheckedIO() throws IOException {
            throw new IOException("io error");
        }

        public int primitiveInt() {
            return 42;
        }

        public void setFlag(boolean flag) {
            // no‑op – used to test null primitive argument handling
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        instance = new TestTarget();
    }

    static Stream<Arguments> successfulInvocationProvider() throws NoSuchMethodException {
        return Stream.of(// public no‑arg method returning a String
        Arguments.of("publicMethod() returns \"publicResult\"", Dummy.class.getMethod("publicMethod"), new Object[] {}, "publicResult"), // public method with two int arguments returning their sum
        Arguments.of("add(3,5) returns 8", Dummy.class.getMethod("add", int.class, int.class), new Object[] { 3, 5 }, 8));
    }

    /**
     * Normal reflective call without arguments
     */
    @Test
    void callToString() throws NoSuchMethodException {
        Method toString = TestTarget.class.getMethod("toString");
        Object result = ReflectionUtils.call(instance, toString);
        assertEquals(instance.toString(), result);
    }

    /**
     * Reflective call with arguments
     */
    @Test
    void callWithArguments() throws NoSuchMethodException {
        Method echo = TestTarget.class.getMethod("echo", String.class);
        Object result = ReflectionUtils.call(instance, echo, "hello");
        assertEquals("echo:hello", result);
    }

    /**
     * Null Method argument should raise IllegalArgumentException
     */
    @Test
    void callNullMethod() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(instance, (Method) null));
        assertTrue(ex.getMessage().contains("null Method passed"));
    }

    /**
     * Null instance should raise IllegalArgumentException
     */
    @Test
    void callNullInstance() throws NoSuchMethodException {
        Method echo = TestTarget.class.getMethod("echo", String.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(null, echo, "x"));
        assertTrue(ex.getMessage().contains("Cannot call [echo]"));
    }

    /**
     * Invocation of a private method without making it accessible should be wrapped in RuntimeException
     */
    @Test
    void callPrivateMethodTriggersIllegalAccess() throws NoSuchMethodException {
        Method secret = TestTarget.class.getDeclaredMethod("secret");
        RuntimeException re = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, secret));
        assertTrue(re.getCause() instanceof IllegalAccessException);
    }

    /**
     * InvocationTargetException from a method that throws should be wrapped in RuntimeException
     */
    @Test
    void callMethodThatThrows() throws NoSuchMethodException {
        Method explode = TestTarget.class.getMethod("explode");
        RuntimeException re = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, explode));
        // The cause should be the original IllegalStateException
        assertTrue(re.getCause() instanceof IllegalStateException);
        assertEquals("boom", re.getCause().getMessage());
    }

    /**
     * Null Method parameter – should throw IllegalArgumentException
     */
    @Test
    void callNullMethodParameter() {
        Dummy dummy = new Dummy();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(dummy, (Method) null));
        assertTrue(ex.getMessage().contains("null Method passed"));
    }

    /**
     * Null instance parameter – should throw IllegalArgumentException
     */
    @Test
    void callNullInstanceParameter() throws NoSuchMethodException {
        Method publicMethod = Dummy.class.getMethod("publicMethod");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(null, publicMethod));
        assertTrue(ex.getMessage().contains("Cannot call [publicMethod]"));
    }

    /**
     * Successful invocations (no‑arg and with arguments)
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulInvocationProvider")
    void callSuccessfulInvocation(String description, Method method, Object[] args, Object expected) throws Exception {
        Dummy dummy = new Dummy();
        Object result = ReflectionUtils.call(dummy, method, args);
        assertEquals(expected, result);
    }

    /**
     * IllegalAccessException handling – invoking a private method
     */
    @Test
    void callIllegalAccessExceptionHandling() throws NoSuchMethodException {
        Dummy dummy = new Dummy();
        Method privateMethod = Dummy.class.getDeclaredMethod("privateMethod");
        RuntimeException re = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(dummy, privateMethod));
        assertTrue(re.getCause() instanceof IllegalAccessException, "Cause should be IllegalAccessException");
        assertTrue(re.getMessage().contains("IllegalAccessException occurred attempting to reflectively call method: privateMethod"));
    }

    /**
     * InvocationTargetException handling – method throws unchecked exception
     */
    @Test
    void callInvocationTargetExceptionHandling() throws NoSuchMethodException {
        Dummy dummy = new Dummy();
        Method throwsChecked = Dummy.class.getMethod("throwsChecked");
        RuntimeException re = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(dummy, throwsChecked));
        assertTrue(re.getCause() instanceof IllegalStateException, "Cause should be the IllegalStateException thrown by the method");
        assertTrue(re.getMessage().contains("Exception thrown inside reflectively called method: throwsChecked"));
    }

    /**
     * Primitive return type – int should be boxed to Integer
     */
    @Test
    void callPrimitiveReturnType() throws NoSuchMethodException {
        Dummy dummy = new Dummy();
        Method primitiveInt = Dummy.class.getMethod("primitiveInt");
        Object result = ReflectionUtils.call(dummy, primitiveInt);
        assertEquals(Integer.valueOf(42), result);
    }

    /**
     * Argument mismatch – incorrect argument count
     */
    @Test
    void callArgumentCountMismatch() throws NoSuchMethodException {
        Dummy dummy = new Dummy();
        Method add = Dummy.class.getMethod("add", int.class, int.class);
        // Supply only one argument – Method.invoke should throw IllegalArgumentException
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(dummy, add, 3));
        assertTrue(ex.getMessage().contains("argument type mismatch"));
    }

    /**
     * Argument mismatch – type mismatch (String instead of int)
     */
    @Test
    void callArgumentTypeMismatch() throws NoSuchMethodException {
        Dummy dummy = new Dummy();
        Method add = Dummy.class.getMethod("add", int.class, int.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(dummy, add, 3, "notAnInt"));
        assertTrue(ex.getMessage().contains("argument type mismatch"));
    }

    /**
     * Null primitive argument – should result in IllegalArgumentException
     */
    @Test
    void callNullPrimitiveArgument() throws NoSuchMethodException {
        Dummy dummy = new Dummy();
        Method setFlag = Dummy.class.getMethod("setFlag", boolean.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.call(dummy, setFlag, (Object) null));
        assertTrue(ex.getMessage().contains("argument type mismatch"));
    }

    /**
     * Checked exception propagation – IOException wrapped in RuntimeException
     */
    @Test
    void callCheckedExceptionPropagation() throws NoSuchMethodException {
        Dummy dummy = new Dummy();
        Method throwsCheckedIO = Dummy.class.getMethod("throwsCheckedIO");
        RuntimeException re = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(dummy, throwsCheckedIO));
        assertTrue(re.getCause() instanceof IOException, "Cause should be the original IOException");
        assertTrue(re.getMessage().contains("Exception thrown inside reflectively called method: throwsCheckedIO"));
    }
}
