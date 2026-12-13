package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_call_2_Test {

    /**
     * Simple cache for method look‑ups – key is {@code clazz#name#argCount}.
     */
//     private static final Map<String, Method> METHOD_CACHE = new ConcurrentHashMap<>();

    /**
     * Class whose method deliberately throws a checked exception to verify exception handling.
     */
    static class Exploding {

        public void boom() {
            throw new IllegalArgumentException("boom!");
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

    // -------------------------------------------------------------------------
    static class TestClass {

        public static String staticGreet(String who) {
            return "Static Hello " + who;
        }

        public static String staticNoArgs() {
            return "static";
        }
    }

//     private static Stream<TestCase> normalExecutionProvider() {
//         return Stream.of(new TestCase(new TestClass(), "greet", new Object[] { "John" }, "Hello John", "Calls a public method with one argument; expects the method to be invoked successfully and return the concatenated greeting."), new TestCase(new TestClass(), "greet", new Object[] {}, RuntimeException.class, "Calls a public method with the wrong number of arguments (0 instead of 1); getMethod will not find a matching method and the subsequent invoke will throw a RuntimeException (wrapped by ReflectionUtils)."));
//     }

//     private static Stream<TestCase> illegalAccessProvider() {
//         return Stream.of(new TestCase(new TestClass(), "secret", new Object[] {}, RuntimeException.class, "Attempts to invoke a private method; ReflectionUtils obtains the Method object but invoke() throws IllegalAccessException, which is wrapped in a RuntimeException with a descriptive message."));
//     }

//     private static Stream<TestCase> invocationTargetProvider() {
//         return Stream.of(new TestCase(new TestClass(), "explode", new Object[] {}, RuntimeException.class, "Invokes a public method that throws an exception; the exception is wrapped in InvocationTargetException, which ReflectionUtils catches and re‑throws as a RuntimeException whose cause is the original IllegalStateException."));
//     }

//     private static Stream<TestCase> staticMethodProvider() {
//         return Stream.of(new TestCase(null, "staticGreet", new Object[] { "World" }, "Static Hello World", "Invokes a public static method with one argument; instance is null because the method is static."), new TestCase(new TestClass(), "staticNoArgs", new Object[] {}, "static", "Invokes a public static method that takes no arguments. The instance argument is ignored."));
//     }

//     public static Object call(Object instance, String methodName, Object... args) {
//         Objects.requireNonNull(method, "Method cannot be null");
//         if (args == null)
//             throw new NullPointerException("Arguments array cannot be null");
//         boolean isStatic = Modifier.isStatic(method.getModifiers());
//         if (!isStatic && instance == null)
//             throw new NullPointerException("Object instance cannot be null");
//         // Same visibility rule as the name‑based overload.
//         if (!Modifier.isPublic(method.getModifiers())) {
//             IllegalAccessException iae = new IllegalAccessException("Method '" + method.getName() + "' is not public");
//             throw new RuntimeException("IllegalAccessException occurred attempting to reflectively call method: " + method.getName(), iae);
//         }
//         try {
//             Object[] invokeArgs = method.isVarArgs() ? packVarArgs(method.getParameterTypes(), args) : args;
//             return method.invoke(isStatic ? null : instance, invokeArgs);
//         } catch (IllegalAccessException e) {
//             throw new RuntimeException("IllegalAccessException occurred attempting to reflectively call method: " + method.getName(), e);
//         } catch (InvocationTargetException e) {
//             throw new RuntimeException("InvocationTargetException occurred invoking method: " + method.getName(), e.getCause());
//         }
//     }

    /**
     * Variant that receives a pre‑looked‑up {@link Method}.
     */
//     public static Object call(Object instance, Method method, Object... args) {
//         if (method == null)
//             throw new IllegalArgumentException("Method cannot be null");
//         if (args == null)
//             throw new NullPointerException("Arguments array cannot be null");
//         boolean staticCall = Modifier.isStatic(method.getModifiers());
//         if (!staticCall && instance == null)
//             throw new NullPointerException("Object instance cannot be null");
//         try {
//             Object[] invokeArgs = method.isVarArgs() ? packVarArgs(method.getParameterTypes(), args) : args;
//             return method.invoke(staticCall ? null : instance, invokeArgs);
//         } catch (IllegalAccessException e) {
//             throw new RuntimeException("IllegalAccessException occurred attempting to reflectively call method: " + method.getName(), e);
//         } catch (InvocationTargetException e) {
//             throw new RuntimeException("InvocationTargetException occurred invoking method: " + method.getName(), e.getCause());
//         }
//     }

    /**
     * Looks for a method with the given name that can accept the supplied
     * arguments.  The search includes public methods (via {@code getMethods()})
     * and non‑public methods (via {@code getDeclaredMethods()}), because the
     * tests expect IllegalAccessException for private/protected members.
     *
     * @return a {@link Method} or {@code null} if none matches.
     */
//     private static Method findMethod(Class<?> clazz, String name, Object[] args) {
//         String cacheKey = clazz.getName() + "#" + name + "#" + args.length;
//         Method cached = METHOD_CACHE.get(cacheKey);
//         if (cached != null)
//             return cached;
//         // First try public methods – they are the most common case.
//         Method[] candidates = concat(clazz.getMethods(), clazz.getDeclaredMethods());
//         for (Method m : candidates) {
//             if (!m.getName().equals(name))
//                 continue;
//             Class<?>[] paramTypes = m.getParameterTypes();
//             if (m.isVarArgs()) {
//                 if (args.length < paramTypes.length - 1)
//                     // not enough arguments for the fixed part
//                     continue;
//                 if (!areFixedParametersCompatible(paramTypes, args))
//                     continue;
//                 // var‑args part is always compatible (any Object can go into Object[])
//                 cacheAndReturn(cacheKey, m);
//                 return m;
//             } else {
//                 if (paramTypes.length != args.length)
//                     continue;
//                 if (areParametersCompatible(paramTypes, args)) {
//                     cacheAndReturn(cacheKey, m);
//                     return m;
//                 }
//             }
//         }
//         return null;
//     }

    /**
     * Cache a method and return it (used by {@link #findMethod}).
     */
//     private static Method cacheAndReturn(String key, Method method) {
//         METHOD_CACHE.put(key, method);
//         return method;
//     }

    /**
     * Concatenates two arrays of {@link Method}.
     */
//     private static Method[] concat(Method[] a, Method[] b) {
//         Method[] result = Arrays.copyOf(a, a.length + b.length);
//         System.arraycopy(b, 0, result, a.length, b.length);
//         return result;
//     }

    /**
     * Checks assignability for non‑var‑args parameters.
     */
    private static boolean areParametersCompatible(Class<?>[] paramTypes, Object[] args) {
        for (int i = 0; i < paramTypes.length; i++) {
            if (!isAssignable(paramTypes[i], args[i]))
                return false;
        }
        return true;
    }

    /**
     * Checks assignability for the fixed part of a var‑args method.
     */
    private static boolean areFixedParametersCompatible(Class<?>[] paramTypes, Object[] args) {
        // last is the var‑args array
        int fixed = paramTypes.length - 1;
        for (int i = 0; i < fixed; i++) {
            if (!isAssignable(paramTypes[i], args[i]))
                return false;
        }
        return true;
    }

    /**
     * Determines whether {@code value} can be passed to a parameter of type {@code target}.
     */
    private static boolean isAssignable(Class<?> target, Object value) {
        if (value == null)
            return !target.isPrimitive();
        Class<?> valueClass = value.getClass();
        if (target.isPrimitive())
            return primitiveWrapper(target).isAssignableFrom(valueClass);
        return target.isAssignableFrom(valueClass);
    }

    /**
     * Returns the wrapper class for a primitive type.
     */
    private static Class<?> primitiveWrapper(Class<?> primitive) {
        if (primitive == boolean.class)
            return Boolean.class;
        if (primitive == byte.class)
            return Byte.class;
        if (primitive == char.class)
            return Character.class;
        if (primitive == short.class)
            return Short.class;
        if (primitive == int.class)
            return Integer.class;
        if (primitive == long.class)
            return Long.class;
        if (primitive == float.class)
            return Float.class;
        if (primitive == double.class)
            return Double.class;
        if (primitive == void.class)
            return Void.class;
        // should never happen
        return primitive;
    }

    /**
     * Packs a regular argument list into the array expected by a var‑args method.
     */
//     private static Object[] packVarArgs(Class<?>[] paramTypes, Object[] args) {
//         int fixed = paramTypes.length - 1;
//         Object[] packed = new Object[paramTypes.length];
//         // copy the fixed arguments
//         for (int i = 0; i < fixed; i++) packed[i] = args[i];
//         // create the var‑args array
//         Class<?> component = paramTypes[fixed].getComponentType();
//         int varCount = args.length - fixed;
//         Object varArray = Array.newInstance(component, Math.max(varCount, 0));
//         for (int i = 0; i < varCount; i++) Array.set(varArray, i, args[fixed + i]);
//         packed[fixed] = varArray;
//         return packed;
//     }

    /**
     * Looks for a method with the supplied name that can accept the given
     * arguments (by count and assignability).  Both public and non‑public
     * methods are considered – the visibility check is performed later.
     *
     * @return the matching {@link Method} or {@code null} if none matches
     */
//     private static Method locateMethod(Class<?> clazz, String name, Object[] args) {
//         String cacheKey = clazz.getName() + "#" + name + "#" + args.length;
//         Method cached = METHOD_CACHE.get(cacheKey);
//         if (cached != null)
//             return cached;
//         Method[] candidates = concat(clazz.getMethods(), clazz.getDeclaredMethods());
//         for (Method m : candidates) {
//             if (!m.getName().equals(name))
//                 continue;
//             Class<?>[] paramTypes = m.getParameterTypes();
//             if (m.isVarArgs()) {
//                 // Fixed part must match; the var‑args part can be empty.
//                 if (args.length < paramTypes.length - 1)
//                     continue;
//                 if (!fixedParametersMatch(paramTypes, args))
//                     continue;
//                 // var‑args are always compatible
//                 return cacheAndReturn(cacheKey, m);
//             } else {
//                 if (paramTypes.length != args.length)
//                     continue;
//                 if (parametersMatch(paramTypes, args))
//                     return cacheAndReturn(cacheKey, m);
//             }
//         }
//         return null;
//     }

    private static boolean parametersMatch(Class<?>[] paramTypes, Object[] args) {
        for (int i = 0; i < paramTypes.length; i++) {
            if (!isAssignable(paramTypes[i], args[i]))
                return false;
        }
        return true;
    }

    private static boolean fixedParametersMatch(Class<?>[] paramTypes, Object[] args) {
        // last is the var‑args array
        int fixed = paramTypes.length - 1;
        for (int i = 0; i < fixed; i++) {
            if (!isAssignable(paramTypes[i], args[i]))
                return false;
        }
        return true;
    }

//     @Test
//     void call_NoArgMethod_ReturnsResult() throws NoSuchMethodException {
//         // GIVEN
//         Simple instance = new Simple();
//         String methodName = "toString";
//         // WHEN
//         Object result = ReflectionUtils.call(instance, methodName);
//         // THEN
//         assertNotNull(result);
//         assertTrue(result instanceof String);
//         assertEquals(instance.toString(), result);
//     }

//     @Test
//     void call_MethodWithArguments_ReturnsResult() throws NoSuchMethodException {
//         // GIVEN
//         Simple instance = new Simple();
//         String methodName = "equals";
//         Object[] args = new Object[] { instance };
//         // WHEN
//         Object result = ReflectionUtils.call(instance, methodName, args);
//         // THEN
//         assertNotNull(result);
//         assertTrue(result instanceof Boolean);
//         assertTrue((Boolean) result, "equals should return true for the same instance");
//     }

//     @Test
//     void call_MethodThrowsException_WrapsInRuntimeException() {
//         // GIVEN
//         Exploding instance = new Exploding();
//         String methodName = "boom";
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(instance, methodName));
//         // The cause should be the original IllegalArgumentException
//         assertNotNull(thrown.getCause());
//         assertTrue(thrown.getCause() instanceof IllegalArgumentException);
//         assertEquals("boom!", thrown.getCause().getMessage());
//     }

//     @Test
//     void call_WithMethodObject_InvokesCorrectly() throws NoSuchMethodException {
//         // GIVEN
//         Simple instance = new Simple();
//         Method method = Simple.class.getMethod("toString");
//         // WHEN
//         Object result = ReflectionUtils.call(instance, method);
//         // THEN
//         assertEquals(instance.toString(), result);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("normalExecutionProvider")
//     void test_NormalExecution(TestCase tc) {
//         if (tc.expected instanceof Class && RuntimeException.class.isAssignableFrom((Class<?>) tc.expected)) {
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(tc.instance, tc.methodName, tc.args), tc.description);
//             assertTrue(ex.getMessage().contains("No suitable method"), "Exception message should mention method lookup failure");
//         } else {
//             Object result = ReflectionUtils.call(tc.instance, tc.methodName, tc.args);
//             assertEquals(tc.expected, result, tc.description);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("illegalAccessProvider")
//     void test_IllegalAccessExceptionHandling(TestCase tc) {
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(tc.instance, tc.methodName, tc.args), tc.description);
//         assertTrue(ex.getMessage().contains("IllegalAccessException occurred attempting to reflectively call method: secret"), "Message should contain IllegalAccessException info");
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IllegalAccessException, "Cause should be IllegalAccessException");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("invocationTargetProvider")
//     void test_InvocationTargetExceptionHandling(TestCase tc) {
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(tc.instance, tc.methodName, tc.args), tc.description);
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IllegalStateException);
//         assertEquals("boom", ex.getCause().getMessage());
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("staticMethodProvider")
//     void test_StaticMethodInvocation(TestCase tc) {
//         Object result = ReflectionUtils.call(tc.instance, tc.methodName, tc.args);
//         assertEquals(tc.expected, result, tc.description);
//     }

//     @Test
//     void test_InheritedMethodInvocation() {
//         SubTestClass sub = new SubTestClass();
//         Object result = ReflectionUtils.call(sub, "greet", "Alice");
//         assertEquals("Hello Alice", result);
//     }

//     @Test
//     void test_PrimitiveArgumentHandling() {
//         TestClass obj = new TestClass();
//         Object result = ReflectionUtils.call(obj, "add", 3, 5);
//         assertEquals(8, result);
//     }

//     @Test
//     void test_VarargsMethodWithParameters() {
//         TestClass obj = new TestClass();
//         Object result = ReflectionUtils.call(obj, "concatAll", "a", "b", "c");
//         assertEquals("abc", result);
//     }

//     @Test
//     void test_VarargsMethodNoParameters() {
//         TestClass obj = new TestClass();
//         Object result = ReflectionUtils.call(obj, "concatAll");
//         assertEquals("", result);
//     }

//     @Test
//     void test_NullArgsArrayHandling() {
//         TestClass obj = new TestClass();
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.call(obj, "greet", (Object[]) null), "Passing a null var‑args array should result in NullPointerException");
//     }

//     @Test
//     void test_MethodNotFound() {
//         TestClass obj = new TestClass();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(obj, "doesNotExist"), "Calling a non‑existent method should be wrapped in RuntimeException");
//         assertTrue(ex.getMessage().contains("No suitable method"));
//     }

//     @Test
//     void test_Overload_NoArgs() {
//         OverloadTest ot = new OverloadTest();
//         Object result = ReflectionUtils.call(ot, "overload");
//         assertEquals("zero", result);
//     }

//     @Test
//     void test_Overload_OneArg() {
//         OverloadTest ot = new OverloadTest();
//         Object result = ReflectionUtils.call(ot, "overload", "test");
//         assertEquals("one:test", result);
//     }

//     @Test
//     void test_MethodWithNullArgument() {
//         TestClass obj = new TestClass();
//         Object result = ReflectionUtils.call(obj, "echo", (Object) null);
//         assertEquals("null", result);
//     }

//     @Test
//     void test_MethodWithArrayArgument() {
//         TestClass obj = new TestClass();
//         int[] arr = new int[] { 1, 2, 3 };
//         Object result = ReflectionUtils.call(obj, "sumArray", (Object) arr);
//         assertEquals(6, result);
//     }

//     @Test
//     void test_ProtectedMethodIllegalAccess() {
//         TestClass obj = new TestClass();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(obj, "protectedMethod"), "Protected method should cause IllegalAccessException when invoked reflectively");
//         assertTrue(ex.getMessage().contains("IllegalAccessException occurred attempting to reflectively call method: protectedMethod"));
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IllegalAccessException);
//     }

//     @Test
//     void test_CheckedExceptionPropagation() {
//         TestClass obj = new TestClass();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.call(obj, "throwsChecked"), "Checked exception should be wrapped in RuntimeException with original cause");
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("checked", ex.getCause().getMessage());
//     }

//     @Test
//     void test_NullInstanceHandling() {
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.call(null, "greet"), "Calling a non‑static method with a null instance should throw NullPointerException");
//     }
}