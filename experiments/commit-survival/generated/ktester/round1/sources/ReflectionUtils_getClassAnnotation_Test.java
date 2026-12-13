package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.annotation.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassAnnotation_Test {

    /* -------------------------------------------------------------
     *  Helper classes for the various scenarios
     * ------------------------------------------------------------- */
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

    // Direct annotation on class
//     @MyAnno("ClassA")
    private static class ClassA {
    }

    // Superclass annotation
//     @MyAnno("BaseClass")
    private static class BaseClass {
    }

    // Interface annotation
//     @MyAnno("MyInterface")
    private interface MyInterface {
    }

    private static class ImplClass implements MyInterface {
    }

    // Interface hierarchy annotation
//     @MyAnno("BaseInterface")
    private interface BaseInterface {
    }

    private interface SubInterface extends BaseInterface {
    }

    private static class DeepImpl implements SubInterface {
    }

    // Multiple interfaces with annotation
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

    // Deep inheritance chain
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

        final Class<? extends Annotation> annoClass;

        final String expectedValue;

        final String description;

        ArgumentsHolder(Class<?> classToCheck, Class<? extends Annotation> annoClass, String expectedValue, String description) {
            this.classToCheck = classToCheck;
            this.annoClass = annoClass;
            this.expectedValue = expectedValue;
            this.description = description;
        }
    }

    /* -------------------------------------------------------------
     *  Parameterized test data provider
     * ------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> annotationProvider() {
//         return Stream.of(// Direct annotation on class
//         new ArgumentsHolder(ClassA.class, MyAnno.class, "ClassA", "Direct annotation on class should be returned."), // Annotation on superclass
//         new ArgumentsHolder(SubClass.class, MyAnno.class, "BaseClass", "Annotation should be found on the direct superclass."), // Annotation on implemented interface
//         new ArgumentsHolder(ImplClass.class, MyAnno.class, "MyInterface", "Annotation should be discovered on an implemented interface."), // Annotation on interface hierarchy
//         new ArgumentsHolder(DeepImpl.class, MyAnno.class, "BaseInterface", "Annotation should be found on a super‑interface."), // Multiple interfaces – first discovered wins
//         new ArgumentsHolder(MultiIfaceImpl.class, MyAnno.class, "FirstInterface", "When multiple interfaces have the annotation, the first discovered should be returned."), // Deep inheritance chain
//         new ArgumentsHolder(Level3.class, MyAnno.class, "Level1", "Annotation should be found after traversing several super‑classes."), // No annotation found
//         new ArgumentsHolder(Unrelated.class, MyAnno.class, null, "When no annotation exists in the hierarchy, null should be returned."), // Null class input
//         new ArgumentsHolder(null, MyAnno.class, null, "Null class argument should result in null return."));
//     }

//     @Test
//     void shouldReturnAnnotationWhenPresentDirectlyOnClass() {
//         TestAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, TestAnno.class);
//         assertNotNull(anno, "Annotation should be found on the class itself");
//         assertEquals("onClass", anno.value());
//     }

//     @Test
//     void shouldFindAnnotationOnSuperclass() {
//         TestAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
//         assertNotNull(anno, "Annotation should be inherited from superclass");
//         assertEquals("onClass", anno.value());
//     }

//     @Test
//     void shouldFindAnnotationOnImplementedInterface() {
//         TestAnno anno = ReflectionUtils.getClassAnnotation(ImplementsInterface.class, TestAnno.class);
//         assertNotNull(anno, "Annotation should be found on an implemented interface");
//         assertEquals("onInterface", anno.value());
//     }

//     @Test
//     void shouldReturnNullWhenNoAnnotationExists() {
//         TestAnno anno = ReflectionUtils.getClassAnnotation(UnannotatedClass.class, TestAnno.class);
//         assertNull(anno, "No annotation should be found for an unannotated class");
//     }

//     @Test
//     void shouldReturnNullWhenClassParameterIsNull() {
//         TestAnno anno = ReflectionUtils.getClassAnnotation(null, TestAnno.class);
//         assertNull(anno, "Null class argument should result in null return");
//     }

    /* -------------------------------------------------------------
     *  Parameterized tests covering the majority of cases
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("annotationProvider")
//     void testGetClassAnnotation(ArgumentsHolder holder) {
//         if (holder.classToCheck == null) {
//             // Null class input – method should simply return null without throwing
//             MyAnno result = ReflectionUtils.getClassAnnotation(null, MyAnno.class);
//             assertNull(result, holder.description);
//             return;
//         }
//         MyAnno result = ReflectionUtils.getClassAnnotation(holder.classToCheck, holder.annoClass);
//         if (holder.expectedValue == null) {
//             assertNull(result, holder.description);
//         } else {
//             assertNotNull(result, holder.description);
//             assertEquals(holder.expectedValue, result.value(), "Returned annotation value should match expected.");
//         }
//     }

    @Test
    void shouldThrowNullPointerExceptionWhenAnnoClassIsNull() {
        // Class.getAnnotation(null) throws NPE; the utility method does not catch it.
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getClassAnnotation(ClassA.class, null), "Passing a null annotation type should propagate NullPointerException.");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenAnnoClassIsNotAnnotation() {
        // Passing a non‑annotation class causes IllegalArgumentException.
        // Use a raw cast to bypass compile‑time generic checks.
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getClassAnnotation(ClassA.class, (Class) String.class), "Passing a non‑annotation class should propagate IllegalArgumentException.");
    }
}