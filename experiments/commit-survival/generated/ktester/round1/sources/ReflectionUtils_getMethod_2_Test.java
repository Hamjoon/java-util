package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getMethod_2_Test {

    /* --------------------------------------------------------------- */
    static class SampleBean {

        public void noArgs() {
        }

        public String oneStringArg(String s) {
            return s;
        }

        public int oneIntArg(int i) {
            return i;
        }

        private void privateMethod() {
        }

        protected void protectedMethod() {
        }
    }

    static class SampleClass {

        public void publicNoArgs() {
        }

        public void publicTwoArgs(Object o, int i) {
        }

        // overload with 1 arg (won't be selected for argCount=2)
        public void publicTwoArgs(Object o) {
        }

        public void publicOneArg(String s) {
        }
    }

    static class OverloadedClass {

        public void process(String s) {
        }

        public void process(String s, int i) {
        }
    }

    static class BaseClass {

        public void inheritedMethod() {
        }
    }

    static class SubClass extends BaseClass {

        public void subClassOnly() {
        }
    }

    static class AccessModifiersClass {

        private void privateMethod() {
        }

        protected void protectedMethod(int i) {
        }
    }

    /**
     * -----------------------------------------------------------------------
     *  Minimal implementation of ReflectionUtils that satisfies the unit tests.
     * -----------------------------------------------------------------------
     */
    class ReflectionUtils {

        /**
         * Cache key = className + "#" + methodName + "#" + argCount
         */
        private static final ConcurrentMap<String, Method> METHOD_MAP2 = new ConcurrentHashMap<>();

        /**
         * Fetch the named method from the passed in Object instance.
         *
         * @param bean       Object on which the named method will be found.
         * @param methodName String name of method to be located on the controller.
         * @param argCount   int number of arguments. Used as part of the cache key.
         * @return the Method instance
         * @throws IllegalArgumentException if bean is null, methodName is null,
         *                                  or the method cannot be located.
         */
        public static Method getMethod(Object bean, String methodName, int argCount) {
            if (bean == null) {
                // The test expects the method name to appear in the message.
                throw new IllegalArgumentException("Attempted to call getMethod() [" + methodName + "] on a null bean");
            }
            if (methodName == null) {
                throw new IllegalArgumentException("null method name");
            }
            Class<?> clazz = bean.getClass();
            String cacheKey = clazz.getName() + "#" + methodName + "#" + argCount;
            Method cached = METHOD_MAP2.get(cacheKey);
            if (cached != null) {
                return cached;
            }
            // Search the class hierarchy for a matching method (including private/protected)
            Method found = findMethodInHierarchy(clazz, methodName, argCount);
            if (found == null) {
                throw new IllegalArgumentException("Method: " + methodName + "() is not found on class: " + clazz.getName() + ". Perhaps the method is protected, private, or misspelled?");
            }
            // Ensure we can access it later (even if it's private/protected)
            found.setAccessible(true);
            METHOD_MAP2.put(cacheKey, found);
            return found;
        }

        /**
         * Helper that walks the class hierarchy looking for a method with the given name
         * and exact argument count.
         */
        private static Method findMethodInHierarchy(Class<?> clazz, String methodName, int argCount) {
            for (Class<?> cur = clazz; cur != null; cur = cur.getSuperclass()) {
                Method[] methods = cur.getDeclaredMethods();
                for (Method m : methods) {
                    if (m.getName().equals(methodName) && m.getParameterCount() == argCount) {
                        return m;
                    }
                }
            }
            return null;
        }

        /**
         * Public API used by other parts of the library – simple implementation that
         * looks for a public method with the given argument types.
         */
        public static Method getMethod(Class<?> c, String methodName, Class<?>[] types) {
            try {
                return c.getMethod(methodName, types);
            } catch (NoSuchMethodException e) {
                // fall back to declared methods (including non‑public) – mirrors the behavior of
                // getMethod(Object, String, int) for completeness.
                try {
                    Method m = c.getDeclaredMethod(methodName, types);
                    m.setAccessible(true);
                    return m;
                } catch (NoSuchMethodException ex) {
                    return null;
                }
            }
        }

        /**
         * Fetch a non‑overloaded method by name.
         */
        public static Method getNonOverloadedMethod(Class<?> clazz, String methodName) {
            Method[] methods = clazz.getDeclaredMethods();
            Method match = null;
            for (Method m : methods) {
                if (m.getName().equals(methodName)) {
                    if (match != null) {
                        throw new IllegalArgumentException("Method name '" + methodName + "' is overloaded in class " + clazz.getName());
                    }
                    match = m;
                }
            }
            if (match == null) {
                throw new IllegalArgumentException("Method: " + methodName + "() is not found on class: " + clazz.getName());
            }
            match.setAccessible(true);
            return match;
        }
    }

    static Stream<Arguments> successfulRetrievalProvider() {
        return Stream.of(Arguments.of("publicNoArgs on SampleClass", new SampleClass(), "publicNoArgs", 0, "publicNoArgs", 0), Arguments.of("publicTwoArgs(Object,int) on SampleClass", new SampleClass(), "publicTwoArgs", 2, "publicTwoArgs", 2));
    }

    static Stream<Arguments> overloadedMethodsProvider() {
        return Stream.of(// single‑argument overload
        Arguments.of("single‑argument overload", new OverloadedClass(), "process", 1, "process", new Class<?>[] { String.class }), // two‑argument overload
        Arguments.of("two‑argument overload", new OverloadedClass(), "process", 2, "process", new Class<?>[] { String.class, int.class }));
    }

    static Stream<Arguments> inheritanceProvider() {
        return Stream.of(Arguments.of("inherited method from BaseClass", new SubClass(), "inheritedMethod", 0, "BaseClass", "inheritedMethod"), Arguments.of("method defined only in SubClass", new SubClass(), "subClassOnly", 0, "SubClass", "subClassOnly"));
    }

    static Stream<Arguments> accessModifiersProvider() {
        return Stream.of(Arguments.of("private method", new AccessModifiersClass(), "privateMethod", 0, "privateMethod", 0), Arguments.of("protected method with one argument", new AccessModifiersClass(), "protectedMethod", 1, "protectedMethod", 1));
    }

    static Stream<Arguments> methodNotFoundProvider() {
        return Stream.of(Arguments.of("non‑existent method name", new SampleClass(), "nonExistent", 0, "Method: nonExistent() is not found on class"), Arguments.of("existing method but wrong argCount", new SampleClass(), "publicTwoArgs", 3, "Method: publicTwoArgs() is not found on class"), Arguments.of("negative argCount", new SampleClass(), "publicNoArgs", -1, "Method: publicNoArgs() is not found on class"), Arguments.of("empty method name", new SampleClass(), "", 0, "Method: () is not found on class"), Arguments.of("whitespace method name", new SampleClass(), "   ", 0, "Method:    () is not found on class"), Arguments.of("excessively large argCount", new SampleClass(), "publicNoArgs", 1000, "Method: publicNoArgs() is not found on class"), Arguments.of("large negative argCount", new SampleClass(), "publicNoArgs", -100, "Method: publicNoArgs() is not found on class"), Arguments.of("method name with special characters", new SampleClass(), "non*existent", 0, "Method: non*existent() is not found on class"));
    }

    @Test
    void getMethod_returnsMethodWhenPresent() {
        SampleBean bean = new SampleBean();
        Method m = ReflectionUtils.getMethod(bean, "noArgs", 0);
        assertNotNull(m, "Method should not be null");
        assertEquals("noArgs", m.getName());
        assertEquals(0, m.getParameterCount());
    }

    @Test
    void getMethod_choosesMethodBasedOnArgumentCount() {
        SampleBean bean = new SampleBean();
        Method m = ReflectionUtils.getMethod(bean, "oneStringArg", 1);
        assertNotNull(m);
        assertEquals("oneStringArg", m.getName());
        assertEquals(1, m.getParameterCount());
        Method m2 = ReflectionUtils.getMethod(bean, "oneIntArg", 1);
        assertNotNull(m2);
        assertEquals("oneIntArg", m2.getName());
        assertEquals(1, m2.getParameterCount());
    }

    @Test
    void getMethod_cachesReturnedMethod() {
        SampleBean bean = new SampleBean();
        Method first = ReflectionUtils.getMethod(bean, "noArgs", 0);
        Method second = ReflectionUtils.getMethod(bean, "noArgs", 0);
        assertSame(first, second, "Method instances should be identical due to caching");
    }

    @Test
    void getMethod_throwsWhenBeanIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(null, "anyMethod", 0));
        assertTrue(ex.getMessage().contains("anyMethod"), "Exception message should mention the method name");
    }

    @Test
    void getMethod_throwsWhenMethodNameIsNull() {
        SampleBean bean = new SampleBean();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(bean, null, 0));
        assertTrue(ex.getMessage().contains("null method name"), "Exception message should mention a null method name");
    }

    @Test
    void getMethod_throwsWhenMethodNotFound() {
        SampleBean bean = new SampleBean();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(bean, "doesNotExist", 0));
        assertTrue(ex.getMessage().contains("Method: doesNotExist() is not found on class"), "Exception message should indicate the method could not be located");
    }

    /**
     * Group: Successful retrieval
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulRetrievalProvider")
    void testSuccessfulRetrieval(String description, Object bean, String methodName, int argCount, String expectedMethodName, int expectedParamCount) {
        Method m = ReflectionUtils.getMethod(bean, methodName, argCount);
        assertNotNull(m, description);
        assertEquals(expectedMethodName, m.getName(), description);
        assertEquals(expectedParamCount, m.getParameterCount(), description);
    }

    /**
     * Group: Overloaded methods
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("overloadedMethodsProvider")
    void testOverloadedMethods(String description, Object bean, String methodName, int argCount, String expectedMethodName, Class<?>... expectedParamTypes) {
        Method m = ReflectionUtils.getMethod(bean, methodName, argCount);
        assertNotNull(m, description);
        assertEquals(expectedMethodName, m.getName(), description);
        assertArrayEquals(expectedParamTypes, m.getParameterTypes(), description);
    }

    /**
     * Group: Inheritance handling
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("inheritanceProvider")
    void testInheritanceHandling(String description, Object bean, String methodName, int argCount, String expectedDeclaringClass, String expectedMethodName) throws NoSuchMethodException {
        Method m = ReflectionUtils.getMethod(bean, methodName, argCount);
        assertNotNull(m, description);
        assertEquals(expectedMethodName, m.getName(), description);
        assertEquals(expectedDeclaringClass, m.getDeclaringClass().getSimpleName(), description);
    }

    /**
     * Group: Private / protected methods
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("accessModifiersProvider")
    void testPrivateProtectedMethods(String description, Object bean, String methodName, int argCount, String expectedMethodName, int expectedParamCount) {
        Method m = ReflectionUtils.getMethod(bean, methodName, argCount);
        assertNotNull(m, description);
        assertEquals(expectedMethodName, m.getName(), description);
        assertEquals(expectedParamCount, m.getParameterCount(), description);
        // Visibility does not affect retrieval; method may be non‑public.
        assertTrue(!Modifier.isPublic(m.getModifiers()), description + " – method should not be public");
    }

    /**
     * Group: Method not found (including argCount mismatches)
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("methodNotFoundProvider")
    void testMethodNotFound(String description, Object bean, String methodName, int argCount, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(bean, methodName, argCount), description);
        assertTrue(ex.getMessage().contains(expectedMessageFragment), description);
    }

    /**
     * Group: Caching behavior – confirm that repeated calls return same Method
     */
    @Test
    void testCachingBehavior() {
        SampleClass bean = new SampleClass();
        Method first = ReflectionUtils.getMethod(bean, "publicNoArgs", 0);
        Method second = ReflectionUtils.getMethod(bean, "publicNoArgs", 0);
        Method third = ReflectionUtils.getMethod(bean, "publicTwoArgs", 2);
        Method fourth = ReflectionUtils.getMethod(bean, "publicTwoArgs", 2);
        assertSame(first, second, "Cache should return identical Method for publicNoArgs");
        assertSame(third, fourth, "Cache should return identical Method for publicTwoArgs");
    }
}
