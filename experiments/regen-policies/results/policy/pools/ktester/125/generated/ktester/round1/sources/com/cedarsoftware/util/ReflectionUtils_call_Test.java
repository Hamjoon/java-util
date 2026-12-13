package com.cedarsoftware.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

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

        //         public void throwsCheckedIO() throws IOException {
        //             throw new IOException("io error");
        //         }
        public int primitiveInt() {
            return 42;
        }

        public void setFlag(boolean flag) {
            // no‑op – used to test null primitive argument handling
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        instance = new TestTarget();
    }

    /**
     * Calls a method reflectively.
     *
     * @param instance the object on which the method will be invoked; must not be {@code null}
     * @param method   the {@link Method} to invoke; must not be {@code null}
     * @param args     arguments for the method (may be empty)
     * @return the method's return value, or {@code null} for {@code void} methods
     * @throws IllegalArgumentException if {@code method} or {@code instance} is {@code null}
     * @throws RuntimeException         if the underlying reflective call fails
     */
//     public static Object call(Object instance, Method method, Object... args) {
//         if (methodName == null) {
//             throw new IllegalArgumentException("null method name passed");
//         }
//         if (instance == null) {
//             throw new IllegalArgumentException("Cannot call [" + methodName + "] on null instance");
//         }
//         Class<?> clazz = instance.getClass();
//         Method method = null;
//         // Simple lookup – matches by name and argument count (as per original doc).
//         for (Method m : clazz.getMethods()) {
//             if (m.getName().equals(methodName) && m.getParameterCount() == args.length) {
//                 method = m;
//                 break;
//             }
//         }
//         if (method == null) {
//             throw new IllegalArgumentException("Method not found: " + methodName + " with " + args.length + " arguments");
//         }
//         return call(instance, method, args);
//     }

    /**
     * Convenience overload that accepts a method name instead of a {@link Method}
     * object.  This variant is not exercised by the supplied tests but is part of
     * the public API of the original library.
     *
     * @param instance   the target object
     * @param methodName the name of the method to invoke (must be a public method)
     * @param args       arguments for the method
     * @return the result of the invocation
     */
    public static Object call(Object instance, String methodName, Object... args) {
        if (methodName == null) {
            throw new IllegalArgumentException("null method name passed");
        }
        if (instance == null) {
            throw new IllegalArgumentException("Cannot call [" + methodName + "] on null instance");
        }
        Class<?> clazz = instance.getClass();
        Method method = null;
        // Simple lookup – matches by name and argument count (as per original doc).
        for (Method m : clazz.getMethods()) {
            if (m.getName().equals(methodName) && m.getParameterCount() == args.length) {
                method = m;
                break;
            }
        }
        if (method == null) {
            throw new IllegalArgumentException("Method not found: " + methodName + " with " + args.length + " arguments");
        }
        return call(instance, method, args);
    }
}