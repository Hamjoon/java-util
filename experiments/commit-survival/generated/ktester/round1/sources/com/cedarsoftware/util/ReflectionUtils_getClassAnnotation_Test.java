package com.cedarsoftware.util;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassAnnotation_Test {

    //     @TestAnno("onClass")
    private static class AnnotatedClass {
    }

    private static class SubClass extends AnnotatedClass {
    }

    //     @TestAnno("onInterface")
    private interface AnnotatedInterface {
    }

    private static class ImplementsInterface implements AnnotatedInterface {
    }

    private static class UnannotatedClass {
    }

    //     @MyAnno("ClassA")
    private static class ClassA {
    }

    //     @MyAnno("BaseClass")
    private static class BaseClass {
    }

    //     @MyAnno("MyInterface")
    private interface MyInterface {
    }

    private static class ImplClass implements MyInterface {
    }

    //     @MyAnno("BaseInterface")
    private interface BaseInterface {
    }

    private interface SubInterface extends BaseInterface {
    }

    private static class DeepImpl implements SubInterface {
    }

    //     @MyAnno("FirstInterface")
    private interface FirstInterface {
    }

    //     @MyAnno("SecondInterface")
    private interface SecondInterface {
    }

    private static class MultiIfaceImpl implements FirstInterface, SecondInterface {
    }

    // No annotation anywhere
    private static class Unrelated {
    }

    //     @MyAnno("Level1")
    private static class Level1 {
    }

    private static class Level2 extends Level1 {
    }

    private static class Level3 extends Level2 {
    }

    /* -------------------------------------------------------------
     *  Helper holder class for parameterized arguments
     * ------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Class<?> classToCheck;

//         final Class<? extends Annotation> annoClass;

        final String expectedValue;

        final String description;

//         ArgumentsHolder(Class<?> classToCheck, Class<? extends Annotation> annoClass, String expectedValue, String description) {
            this.classToCheck = classToCheck;
            this.annoClass = annoClass;
            this.expectedValue = expectedValue;
            this.description = description;
        }
    }

    /**
     * Determine if the passed in class (classToCheck) has the annotation
     * (annoClass) on itself, any of its super‑classes, any of its interfaces,
     * or any of its super‑interfaces.  The search is exhaustive and returns
     * the first matching annotation that is found.
     *
     * @param classToCheck the class whose hierarchy should be examined; may be {@code null}
     * @param annoClass    the annotation type to look for; must be an annotation class
     * @param <T>          the concrete annotation type
     * @return the annotation instance if found; {@code null} otherwise
     *
     * @throws NullPointerException     if {@code annoClass} is {@code null}
     * @throws IllegalArgumentException if {@code annoClass} does not represent an annotation type
     */
//     public static <T extends Annotation> T getClassAnnotation(Class<?> classToCheck, Class<T> annoClass) {
//         // Null class → nothing to search, return null (tests expect this behaviour)
//         if (classToCheck == null) {
//             return null;
//         }
//         // Let Class#getAnnotation handle the null‑check for us, but we want a clear
//         // NPE to be thrown (the test asserts this).  Therefore we explicitly check
//         // for null and throw NPE ourselves.
//         Objects.requireNonNull(annoClass, "annoClass must not be null");
//         // Guard against a non‑annotation class – Class#getAnnotation would throw
//         // IllegalArgumentException, but the original utility swallowed it.  We
//         // re‑throw it so the test can verify the contract.
//         if (!annoClass.isAnnotation()) {
//             throw new IllegalArgumentException("Class " + annoClass.getName() + " is not an annotation type");
//         }
//         // 1. Direct annotation on the class itself
//         T annotation = classToCheck.getAnnotation(annoClass);
//         if (annotation != null) {
//             return annotation;
//         }
//         // 2. Walk up the superclass chain
//         Class<?> superClass = classToCheck.getSuperclass();
//         while (superClass != null && superClass != Object.class) {
//             annotation = superClass.getAnnotation(annoClass);
//             if (annotation != null) {
//                 return annotation;
//             }
//             superClass = superClass.getSuperclass();
//         }
//         // 3. Search all interfaces (including super‑interfaces) recursively
//         return searchInterfaces(classToCheck.getInterfaces(), annoClass);
//     }

    /**
     * Recursively searches the supplied array of interfaces (and their super‑interfaces)
     * for the requested annotation.
     *
     * @param interfaces the interfaces to search
     * @param annoClass  the annotation type being looked for
     * @param <T>        the concrete annotation type
     * @return the first matching annotation, or {@code null} if none is found
     */
//     private static <T extends Annotation> T searchInterfaces(Class<?>[] interfaces, Class<T> annoClass) {
//         for (Class<?> iface : interfaces) {
//             // Direct annotation on the interface
//             T annotation = iface.getAnnotation(annoClass);
//             if (annotation != null) {
//                 return annotation;
//             }
//             // Recurse into super‑interfaces
//             annotation = searchInterfaces(iface.getInterfaces(), annoClass);
//             if (annotation != null) {
//                 return annotation;
//             }
//         }
//         return null;
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenAnnoClassIsNull() {
//         // Class.getAnnotation(null) throws NPE; the utility method does not catch it.
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.getClassAnnotation(ClassA.class, null), "Passing a null annotation type should propagate NullPointerException.");
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionWhenAnnoClassIsNotAnnotation() {
//         // Passing a non‑annotation class causes IllegalArgumentException.
//         // Use a raw cast to bypass compile‑time generic checks.
//         assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getClassAnnotation(ClassA.class, (Class) String.class), "Passing a non‑annotation class should propagate IllegalArgumentException.");
//     }
}