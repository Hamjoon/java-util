package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.annotation.*;
import java.util.*;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getMethodAnnotation_Test {

    /* -----------------------------------------------------------
     *  Helper classes / interfaces for the tests
     * ----------------------------------------------------------- */
    static class SuperClass {

//         @TestAnnotation
//         public void annotatedMethod() {
//         }
    }

    static class NoAnnotationClass {

        public void plainMethod() {
        }
    }

    /* -----------------------------------------------------------------
     *  Helper classes / interfaces for the various scenarios
     * ----------------------------------------------------------------- */
    static class BaseClass {

//         @MyAnno("super")
//         public void foo() {
//         }

//         @MyAnno("params")
//         public void withParams(String s, int i) {
//         }
    }

    static class SubClass extends BaseClass {

        @Override
        public // overrides without annotation
        // overrides without annotation
        void foo() {
        }

        @Override
        public // overrides without annotation
        // overrides without annotation
        // overrides without annotation
        void // overrides without annotation
        withParams(String s, int i) {
        }

        public void unannotated() {
        }
    }

    // Does not override foo(); inherits the annotated method directly
    static class SubClassNoOverride extends BaseClass {
    }

    static class AnnotatedClass {

//         @MyAnno("direct")
//         public void annotatedMethod() {
//         }

//         @MyAnno("private")
//         private void privateAnnotated() {
//         }
    }

    interface InterfaceWithAnnotation {

//         @MyAnno("iface")
//         void ifaceMethod();

//         @MyAnno("default")
//         default void defaultMethod() {
//         }
    }

    static class ImplClass implements InterfaceWithAnnotation {

        @Override
        public void ifaceMethod() {
        }
        // inherits defaultMethod()
    }

    static class NoAnnoClass {

        public void plainMethod() {
        }
    }

    static class ParamClass {

//         @MyAnno("params")
//         public void withParams(String s, int i) {
//         }
    }

    static class ParamSubClass extends ParamClass {

        @Override
        public void withParams(String s, int i) {
        }
    }

    /* -----------------------------------------------------------------
     *  Reset the static cache before each test to avoid cross‑test pollution.
     * ----------------------------------------------------------------- */
    @BeforeEach
    void resetCache() {
        // Use a simple thread‑safe map; the concrete type is irrelevant for the test.
        ReflectionUtils.setMethodAnnotationCache(new ConcurrentHashMap<>());
    }

//     static Stream<Arguments> nullCheckProvider() throws NoSuchMethodException {
//         return Stream.of(Arguments.of("Method argument is null", null, MyAnno.class, "method cannot be null"), Arguments.of("Annotation class argument is null", BaseClass.class.getDeclaredMethod("foo"), null, "annotation class cannot be null"));
//     }

    static Stream<Arguments> directAnnotationProvider() throws NoSuchMethodException {
        Method direct = AnnotatedClass.class.getDeclaredMethod("annotatedMethod");
        Method privateMethod = AnnotatedClass.class.getDeclaredMethod("privateAnnotated");
        return Stream.of(Arguments.of("Annotation directly present on public method", direct, "direct"), Arguments.of("Annotation present on private method (found via getDeclaredMethod)", privateMethod, "private"));
    }

    static Stream<Arguments> superclassAnnotationProvider() throws NoSuchMethodException {
        Method subFoo = SubClass.class.getDeclaredMethod("foo");
        Method subNoOverrideFoo = SubClassNoOverride.class.getDeclaredMethod("foo");
        return Stream.of(Arguments.of("Superclass annotation when subclass overrides without annotation", subFoo, "super"), Arguments.of("Superclass annotation when subclass does not override", subNoOverrideFoo, "super"));
    }

    static Stream<Arguments> interfaceAnnotationProvider() throws NoSuchMethodException {
        Method ifaceMethod = ImplClass.class.getDeclaredMethod("ifaceMethod");
        Method defaultMethod = ImplClass.class.getDeclaredMethod("defaultMethod");
        return Stream.of(Arguments.of("Annotation on implemented interface method", ifaceMethod, "iface"), Arguments.of("Annotation on default method from interface", defaultMethod, "default"));
    }

    static Stream<Arguments> noAnnotationProvider() throws NoSuchMethodException {
        Method plain = NoAnnoClass.class.getDeclaredMethod("plainMethod");
        Method unannotated = SubClass.class.getDeclaredMethod("unannotated");
        return Stream.of(Arguments.of("Method with no annotation anywhere", plain), Arguments.of("Method and its hierarchy have no annotation", unannotated));
    }

    static Stream<Arguments> parameterizedMethodProvider() throws NoSuchMethodException {
        Method base = ParamClass.class.getDeclaredMethod("withParams", String.class, int.class);
        Method sub = ParamSubClass.class.getDeclaredMethod("withParams", String.class, int.class);
        return Stream.of(Arguments.of("Annotation present on method with parameters in same class", base, "params"), Arguments.of("Annotation inherited from superclass for parameterized method", sub, "params"));
    }

//     @Test
//     void shouldReturnAnnotationWhenPresentOnMethodItself() throws NoSuchMethodException {
//         Method method = SuperClass.class.getMethod("annotatedMethod");
//         TestAnnotation annotation = ReflectionUtils.getMethodAnnotation(method, TestAnnotation.class);
//         assertNotNull(annotation, "Annotation should be found on the method itself");
//     }

//     @Test
//     void shouldFindAnnotationInSuperclassWhenMethodIsInherited() throws NoSuchMethodException {
//         Method method = SubClass.class.getMethod("annotatedMethod");
//         TestAnnotation annotation = ReflectionUtils.getMethodAnnotation(method, TestAnnotation.class);
//         assertNotNull(annotation, "Annotation should be discovered in the superclass hierarchy");
//     }

//     @Test
//     void shouldFindAnnotationDeclaredOnInterface() throws NoSuchMethodException {
//         Method method = ImplClass.class.getMethod("ifaceMethod");
//         TestAnnotation annotation = ReflectionUtils.getMethodAnnotation(method, TestAnnotation.class);
//         assertNotNull(annotation, "Annotation should be discovered on the implemented interface");
//     }

//     @Test
//     void shouldReturnNullWhenNoAnnotationIsPresent() throws NoSuchMethodException {
//         Method method = NoAnnotationClass.class.getMethod("plainMethod");
//         TestAnnotation annotation = ReflectionUtils.getMethodAnnotation(method, TestAnnotation.class);
//         assertNull(annotation, "No annotation should be returned for a method without the target annotation");
//     }

//     @Test
//     void shouldThrowWhenMethodIsNull() {
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.getMethodAnnotation(null, TestAnnotation.class), "Null method argument should cause a NullPointerException");
//     }

    @Test
    void shouldThrowWhenAnnotationClassIsNull() throws NoSuchMethodException {
        Method method = SuperClass.class.getMethod("annotatedMethod");
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getMethodAnnotation(method, null), "Null annotation class argument should cause a NullPointerException");
    }

    /* -----------------------------------------------------------------
     *  Null‑check group
     * ----------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nullCheckProvider")
//     void nullChecks(String description, Method method, Class<?> annoClass, String expectedMessage) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethodAnnotation(method, annoClass), description);
//         assertTrue(ex.getMessage().contains(expectedMessage), () -> "Exception message should contain '" + expectedMessage + "'");
//     }

    /* -----------------------------------------------------------------
     *  Direct annotation on method (including private method)
     * ----------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("directAnnotationProvider")
//     void directAnnotation(String description, Method method, String expectedValue) {
//         MyAnno anno = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);
//         assertNotNull(anno, description);
//         assertEquals(expectedValue, anno.value(), () -> "Expected annotation value '" + expectedValue + "'");
//     }

    /* -----------------------------------------------------------------
     *  Annotation inherited from superclass
     * ----------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("superclassAnnotationProvider")
//     void annotationFromSuperclass(String description, Method method, String expectedValue) {
//         MyAnno anno = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);
//         assertNotNull(anno, description);
//         assertEquals(expectedValue, anno.value(), () -> "Expected annotation value '" + expectedValue + "'");
//     }

    /* -----------------------------------------------------------------
     *  Annotation inherited from interface (including default method)
     * ----------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("interfaceAnnotationProvider")
//     void annotationFromInterface(String description, Method method, String expectedValue) {
//         MyAnno anno = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);
//         assertNotNull(anno, description);
//         assertEquals(expectedValue, anno.value(), () -> "Expected annotation value '" + expectedValue + "'");
//     }

    /* -----------------------------------------------------------------
     *  No annotation present
     * ----------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("noAnnotationProvider")
//     void noAnnotationFound(String description, Method method) {
//         MyAnno anno = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);
//         assertNull(anno, description);
//     }

    /* -----------------------------------------------------------------
     *  Methods with parameters – matching by signature
     * ----------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("parameterizedMethodProvider")
//     void annotationWithParameters(String description, Method method, String expectedValue) {
//         MyAnno anno = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);
//         assertNotNull(anno, description);
//         assertEquals(expectedValue, anno.value(), () -> "Expected annotation value '" + expectedValue + "'");
//     }

    /* -----------------------------------------------------------------
     *  Cache reuse verification – same reference on repeated calls
     * ----------------------------------------------------------------- */
//     @Test
//     void cacheReuseReturnsSameAnnotationInstance() throws NoSuchMethodException {
//         Method method = AnnotatedClass.class.getDeclaredMethod("annotatedMethod");
//         MyAnno first = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);
//         MyAnno second = ReflectionUtils.getMethodAnnotation(method, MyAnno.class);
//         assertNotNull(first, "First lookup should return an annotation");
//         assertSame(first, second, "Second lookup should return the cached annotation instance");
//     }

    /* -----------------------------------------------------------------
     *  Invalid annotation class (not an annotation type)
     * ----------------------------------------------------------------- */
    @Test
    void invalidAnnotationClassThrowsException() throws NoSuchMethodException {
        Method toString = Object.class.getMethod("toString");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethodAnnotation(toString, (Class) String.class), "Providing a non‑annotation class should cause IllegalArgumentException");
        assertTrue(ex.getMessage().toLowerCase().contains("annotation"), "Exception message should indicate the problem with annotation type");
    }
}