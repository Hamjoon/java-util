package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.annotation.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ReflectionUtils_getMethodAnnotation_Test {

    private static class SubClass extends SuperClass {
    }

    // Directly annotated method
    private static class DirectClass {
        //         @TestAnno("direct")
        //         public void annotatedMethod() {
        //         }
    }

    private static class SuperClass {
        //         @MyAnno("super")
        //         public void annotatedMethod() {
        //         }
    }

    private static class SubClassNoOverride extends SuperClass {
    }

    // Interface with annotated method, implementation does not override
    private interface AnnotatedInterface {
        //         @TestAnno("interface")
        //         void interfaceMethod();
    }

    private static class InterfaceImpl implements AnnotatedInterface {

        // No explicit @Override – method is inherited from the interface
        public void interfaceMethod() {
        }
    }

    // Class with a method that has no annotation anywhere
    private static class NoAnnoClass {

        public void plainMethod() {
        }
    }

    // 1. Directly annotated method (MyAnno)
    private static class SubClassDirect {
        //         @MyAnno("direct")
        //         public void annotatedMethod() {
        //         }
    }

    // 3. Interface with annotated method (MyAnno)
    private interface MyInterface {
        //         @MyAnno("interface")
        //         void interfaceMethod();
    }

    private static class ImplClass implements MyInterface {

        // No explicit @Override – method is generated from the interface
        public void interfaceMethod() {
        }
    }

    // 5. Overloaded methods – superclass version is annotated
    private static class SuperClassOverload {
        //         @MyAnno("overload")
        //         public void overloadedMethod(String s) {
        //         }
    }

    private static class SubClassOverload extends SuperClassOverload {

        // Overload with a different parameter type, not annotated
        public void overloadedMethod(Integer i) {
        }
    }

    // -----------------------------------------------------------------
    private static class ArgumentsHolder {

        final Method method;

        final Class<? extends Annotation> annoClass;

        final Class<? extends Throwable> expectedException;

        final String description;

        ArgumentsHolder(Method method, Class<? extends Annotation> annoClass, Class<? extends Throwable> expectedException, String description) {
            this.method = method;
            this.annoClass = annoClass;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

    /**
     * Simple class with a non‑annotated method – used to obtain a Method instance.
     */
    private static class PlainClass {

        public void plainMethod() {
        }
    }

    /**
     * Provides arguments for the {@link #shouldThrowNPEWhenArgumentsAreInvalid(ArgumentsHolder)}
     * test.  The stream contains two cases:
     * <ul>
     *   <li>a {@code null} {@link Method} argument</li>
     *   <li>a {@code null} annotation class argument</li>
     * </ul>
     *
     * @return a stream of {@link ArgumentsHolder} instances
     * @throws NoSuchMethodException if the reflected method cannot be found
     */
//     private static Stream<ArgumentsHolder> nullArgumentProvider() throws NoSuchMethodException {
//         return Stream.of(new ArgumentsHolder(null, MyAnno.class, NullPointerException.class, "null Method argument should cause NPE"), new ArgumentsHolder(PlainClass.class.getDeclaredMethod("plainMethod"), null, NullPointerException.class, "null annotation class argument should cause NPE"));
//     }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullArgumentProvider")
    void shouldThrowNPEWhenArgumentsAreInvalid(ArgumentsHolder holder) {
        if (holder.expectedException == NullPointerException.class) {
            assertThrows(NullPointerException.class, () -> ReflectionUtils.getMethodAnnotation(holder.method, holder.annoClass), holder.description);
        } else {
            fail("Unexpected exception type configured for test data");
        }
    }
}