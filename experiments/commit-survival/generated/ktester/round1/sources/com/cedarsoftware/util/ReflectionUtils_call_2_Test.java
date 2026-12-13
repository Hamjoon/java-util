package com.cedarsoftware.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_call_2_Test {

    /**
     * Holds a MockedStatic for {@link ReflectionUtils} when we need to stub static methods.
     */
    private MockedStatic<ReflectionUtils> reflectionUtilsMockedStatic;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean MockedStatic for each test that needs it.
        reflectionUtilsMockedStatic = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Close any MockedStatic created during a test to avoid leakage.
        if (reflectionUtilsMockedStatic != null) {
            reflectionUtilsMockedStatic.close();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test data providers                                                   */
    /* --------------------------------------------------------------------- */

    private static Stream<Arguments> provideOverloadedMethodCases() {
        return Stream.of(
                Arguments.of(new Object[]{1, 2}, 3),
                Arguments.of(new Object[]{1.5, 2.5}, 4.0)
        );
    }

    private static Stream<Arguments> providePrimitiveReturnCases() {
        return Stream.of(
                Arguments.of(new Object[]{5}, true),
                Arguments.of(new Object[]{-5}, false)
        );
    }

    private static Stream<Arguments> provideStaticMethodCases() {
        return Stream.of(
                Arguments.of(SampleBean.class, new Object[]{"Bob"}, "Static Hello, Bob"),
                Arguments.of(null, new Object[]{"Alice"}, "Static Hello, Alice")
        );
    }

    /* --------------------------------------------------------------------- */
    /* Helper beans used in the tests                                         */
    /* --------------------------------------------------------------------- */

    static class GreetingBean {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void fail() {
            throw new IllegalStateException("boom");
        }
    }

    static class SampleBean {
        public String greet(String name) {
            return "Hello, " + name + "!";
        }

        private String privateMethod() {
            return "secret";
        }

        public void throwsChecked() {
            throw new IllegalStateException("boom");
        }

        public int add(int a, int b) {
            return a + b;
        }

        public double add(double a, double b) {
            return a + b;
        }

        public boolean isPositive(int value) {
            return value > 0;
        }

        public int increment(int value) {
            return value + 1;
        }

        public static String staticGreet(String name) {
            return "Static Hello, " + name;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests                                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    void testCallInvokesPublicMethodAndReturnsResult() {
        GreetingBean bean = new GreetingBean();
        Object result = ReflectionUtils.call(bean, "greet", "World");
        assertEquals("Hello World", result);
    }

    @Test
    void testCallHandlesInvocationTargetException() {
        GreetingBean bean = new GreetingBean();
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ReflectionUtils.call(bean, "fail"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertEquals("boom", ex.getCause().getMessage());
    }

//     @Test
//     void testCallHandlesIllegalAccessException() throws Exception {
//         // Create a mock Method that throws IllegalAccessException on invoke()
//         Method illegalMethod = mock(Method.class);
//         when(illegalMethod.invoke(any(), any())).thenThrow(new IllegalAccessException("not allowed"));
// 
//         // Stub the static getMethod(...) to return the mock method
//         reflectionUtilsMockedStatic = Mockito.mockStatic(ReflectionUtils.class);
//         reflectionUtilsMockedStatic.when(() ->
//                 ReflectionUtils.getMethod(any(), eq("privateMethod"), anyInt()))
//                 .thenReturn(illegalMethod);
// 
//         // The bean can be any object; the mock method will be used regardless.
//         Object dummyBean = new Object();
//         RuntimeException ex = assertThrows(RuntimeException.class,
//                 () -> ReflectionUtils.call(dummyBean, "privateMethod"));
//         assertTrue(ex.getCause() instanceof IllegalAccessException);
//         assertEquals("not allowed", ex.getCause().getMessage());
//     }

    @ParameterizedTest
    @MethodSource("provideOverloadedMethodCases")
    void testCallOverloadedMethodSelection(Object[] args, Object expected) {
        SampleBean bean = new SampleBean();
        Object result = ReflectionUtils.call(bean, "add", args);
        assertEquals(expected, result);
    }

    @ParameterizedTest
    @MethodSource("providePrimitiveReturnCases")
    void testCallPrimitiveReturnHandling(Object[] args, Object expected) {
        SampleBean bean = new SampleBean();
        Object result = ReflectionUtils.call(bean, "isPositive", args);
        assertEquals(expected, result);
    }

    @ParameterizedTest
    @MethodSource("provideStaticMethodCases")
    void testCallStaticMethodInvocation(Object bean, Object[] args, String expected) {
        Object result = ReflectionUtils.call(bean, "staticGreet", args);
        assertEquals(expected, result);
    }

    @Test
    void testCallNullBeanThrowsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> ReflectionUtils.call(null, "greet", "World"));
    }

    @Test
    void testCallNullArgsArrayThrowsNullPointerException() {
        SampleBean bean = new SampleBean();
        assertThrows(NullPointerException.class,
                () -> ReflectionUtils.call(bean, "greet", (Object[]) null));
    }

    @Test
    void testCallNullMethodNameThrowsNullPointerException() {
        SampleBean bean = new SampleBean();
        assertThrows(NullPointerException.class,
                () -> ReflectionUtils.call(bean, (String) null, "World"));
    }

    @Test
    void testCallMethodNotFoundThrowsRuntimeException() {
        SampleBean bean = new SampleBean();
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ReflectionUtils.call(bean, "nonExistentMethod"));
        assertTrue(ex.getMessage().contains("No such method") || ex.getMessage().contains("cannot find"));
    }
}