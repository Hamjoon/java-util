package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getMethodAnnotation_Test {

    // Superclass holds the annotation; subclass overrides without annotation
    private static class SuperClass {

//         @TestAnnotation
//         public void inherited() {
//         }
    }

    // Interface method annotated; implementation does not repeat annotation
    private interface AnnotatedInterface {

//         @TestAnnotation
//         void ifaceMethod();
    }

    private static class InterfaceImpl implements AnnotatedInterface {

        @Override
        public void ifaceMethod() {
        }
    }

    // No annotation at all
    private static class NoAnnotation {

        public void plain() {
        }
    }

    /**
     * Base class with a directly annotated method.
     */
    private static class BaseClass {

//         @MyAnno("base")
//         public void annotatedMethod() {
//         }
    }

    /**
     * Sub‑class that overrides the method but does **not** repeat the annotation.
     */
    private static class SubClass extends BaseClass {

        @Override
        public void annotatedMethod() {
        }
    }

    /**
     * Implementation of the above interface – no annotation on the implementation.
     */
    private static class ImplClass implements AnnotatedInterface {

        @Override
        public void ifaceMethod() {
        }
    }

    /**
     * Class with no annotations at all.
     */
    private static class NoAnnoClass {

        public void plainMethod() {
        }
    }

    /**
     * Super‑class that annotates a method.
     */
    private static class SuperAnnotated {

//         @MyAnno("super")
//         public void dualMethod() {
//         }
    }

    /**
     * Interface that also annotates a method with a *different* value.
     */
    private interface DualInterface {

//         @MyAnno("iface")
//         void dualMethod();
    }

    /**
     * Class that inherits the method from {@link SuperAnnotated} and also implements {@link DualInterface}
     * – the utility must prefer the superclass annotation.
     */
    private static class DualAnnotatedClass extends SuperAnnotated implements DualInterface {

        @Override
        public void dualMethod() {
        }
    }

    /**
     * Two interfaces with the same method name but different annotation values.
     */
    private interface InterfaceA {

//         @MyAnno("ifaceA")
//         void ifaceMethod();
    }

    private interface InterfaceB {

//         @MyAnno("ifaceB")
//         void ifaceMethod();
    }

    /**
     * Implementation that implements both interfaces – the first interface declared should win.
     */
    private static class MultiIfaceImpl implements InterfaceA, InterfaceB {

        @Override
        public void ifaceMethod() {
        }
    }

    /**
     * Class with a static, annotated method.
     */
    private static class StaticAnnotated {

//         @MyAnno("static")
//         public static void staticMethod() {
//         }
    }

    /**
     * Class with a method that has primitive parameters.
     */
    private static class PrimitiveParams {

//         @MyAnno("primitive")
//         public void process(int i, boolean flag) {
//         }
    }

    /**
     * Original helper classes from the starter test (kept for completeness).
     */
    private static class Direct {

//         @TestAnnotation
//         public void annotated() {
//         }
    }

    private static class SubClassLegacy extends SuperClass {

        @Override
        public void inherited() {
        }
    }

    private interface AnnotatedInterfaceLegacy {

//         @TestAnnotation
//         void ifaceMethod();
    }

    private static class InterfaceImplLegacy implements AnnotatedInterfaceLegacy {

        @Override
        public void ifaceMethod() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Replace the internal cache with a fresh empty map.
        // ReflectionUtils provides a setter for the cache.
        ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the cache is cleared for any other test suites that may run later.
        ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
    }

    /* -----------------------------------------------------------
     *  Helper method sources for potential parameterized tests
     *  (kept for future extension – not used by the current suite)
     * ----------------------------------------------------------- */
    private static Stream<Method> methodProvider() {
        return Stream.of(getMethod(BaseClass.class, "annotatedMethod"), getMethod(SubClass.class, "annotatedMethod"), getMethod(ImplClass.class, "ifaceMethod"), getMethod(NoAnnoClass.class, "plainMethod"));
    }

    private static Method getMethod(Class<?> clazz, String name, Class<?>... params) {
        try {
            return clazz.getDeclaredMethod(name, params);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

//     @Test
//     void shouldReturnAnnotationWhenMethodIsDirectlyAnnotated() throws NoSuchMethodException {
//         Method m = BaseClass.class.getDeclaredMethod("annotatedMethod");
//         MyAnno ann = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(ann, "Annotation should be found on directly annotated method");
//         assertEquals("base", ann.value());
//     }

//     @Test
//     void shouldFindAnnotationInSuperclassWhenNotPresentOnSubclass() throws NoSuchMethodException {
//         Method m = SubClass.class.getDeclaredMethod("annotatedMethod");
//         MyAnno ann = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(ann, "Annotation should be inherited from superclass");
//         assertEquals("base", ann.value());
//     }

//     @Test
//     void shouldFindAnnotationOnInterfaceMethod() throws NoSuchMethodException {
//         Method m = ImplClass.class.getDeclaredMethod("ifaceMethod");
//         MyAnno ann = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(ann, "Annotation should be discovered on the interface method");
//         assertEquals("iface", ann.value());
//     }

//     @Test
//     void shouldReturnNullWhenNoAnnotationIsPresent() throws NoSuchMethodException {
//         Method m = NoAnnotation.class.getDeclaredMethod("plain");
//         TestAnnotation ann = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertNull(ann, "No annotation should be returned for a method without one");
//     }

//     @Test
//     void shouldThrowWhenMethodArgumentIsNull() {
//         assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethodAnnotation(null, TestAnnotation.class), "Null method argument must cause an IllegalArgumentException");
//     }

    @Test
    void shouldThrowWhenAnnotationClassArgumentIsNull() throws NoSuchMethodException {
        Method m = BaseClass.class.getDeclaredMethod("annotatedMethod");
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethodAnnotation(m, null), "Null annotation class argument must cause an IllegalArgumentException");
    }

//     @Test
//     void cacheShouldStoreAndReuseAnnotation() throws NoSuchMethodException {
//         Method m = Direct.class.getDeclaredMethod("annotated");
//         // First call – cache miss, annotation computed
//         TestAnnotation first = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertNotNull(first);
//         // Second call – should return the same instance (cached)
//         TestAnnotation second = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertSame(first, second, "Subsequent calls should return the cached annotation instance");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldReturnNullWhenRequestingDifferentAnnotationClass() throws NoSuchMethodException {
//         Method m = BaseClass.class.getDeclaredMethod("annotatedMethod");
//         // Requesting the correct annotation works.
//         MyAnno myAnno = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(myAnno);
//         assertEquals("base", myAnno.value());
//         // Requesting a *different* annotation type must return null.
//         OtherAnno other = ReflectionUtils.getMethodAnnotation(m, OtherAnno.class);
//         assertNull(other, "Different annotation class should yield null even though the method is annotated with MyAnno");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldPreferSuperclassAnnotationOverInterface() throws NoSuchMethodException {
//         Method m = DualAnnotatedClass.class.getDeclaredMethod("dualMethod");
//         MyAnno ann = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(ann);
//         assertEquals("super", ann.value(), "Superclass annotation must be preferred to interface annotation");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldReturnAnnotationFromFirstInterfaceWhenMultiplePresent() throws NoSuchMethodException {
//         Method m = MultiIfaceImpl.class.getDeclaredMethod("ifaceMethod");
//         MyAnno ann = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(ann);
//         // InterfaceA is declared first, therefore its annotation wins.
//         assertEquals("ifaceA", ann.value(), "Annotation from the first declared interface should be returned");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldFindAnnotationOnStaticMethod() throws NoSuchMethodException {
//         Method m = StaticAnnotated.class.getDeclaredMethod("staticMethod");
//         MyAnno ann = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(ann);
//         assertEquals("static", ann.value(), "Static method annotation should be discovered just like instance methods");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldMatchMethodWithPrimitiveParameters() throws NoSuchMethodException {
//         Method m = PrimitiveParams.class.getDeclaredMethod("process", int.class, boolean.class);
//         MyAnno ann = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(ann);
//         assertEquals("primitive", ann.value(), "Annotation should be found on method with primitive parameter types");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void cacheMustTreatDifferentAnnotationClassesAsSeparateKeys() throws NoSuchMethodException {
//         Method m = BaseClass.class.getDeclaredMethod("annotatedMethod");
//         // Populate cache with MyAnno.
//         MyAnno myAnno = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
//         assertNotNull(myAnno);
//         assertEquals("base", myAnno.value());
//         // Request a different annotation class – should *not* hit the previous cache entry.
//         OtherAnno otherAnno = ReflectionUtils.getMethodAnnotation(m, OtherAnno.class);
//         assertNull(otherAnno, "Cache must be keyed by both Method and annotation class");
//     }

    // -----------------------------------------------------------------
    @Test
    void shouldThrowWhenAnnotationClassIsNotAnAnnotation_TypeString() throws NoSuchMethodException {
        Method m = BaseClass.class.getDeclaredMethod("annotatedMethod");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethodAnnotation(m, (Class) String.class), "Passing a non‑annotation class should throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("annotation type"));
    }

    @Test
    void shouldThrowWhenAnnotationClassIsNotAnAnnotation_TypePrimitive() throws NoSuchMethodException {
        Method m = BaseClass.class.getDeclaredMethod("annotatedMethod");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethodAnnotation(m, (Class) int.class), "Passing a primitive class should throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("annotation type"));
    }

    // -----------------------------------------------------------------
//     @Test
//     void shouldReturnAnnotationWhenMethodIsDirectlyAnnotated_Legacy() throws NoSuchMethodException {
//         Method m = Direct.class.getDeclaredMethod("annotated");
//         TestAnnotation ann = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertNotNull(ann, "Annotation should be found on directly annotated method");
//     }

//     @Test
//     void shouldFindAnnotationInSuperclassWhenNotPresentOnSubclass_Legacy() throws NoSuchMethodException {
//         Method m = SubClassLegacy.class.getDeclaredMethod("inherited");
//         TestAnnotation ann = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertNotNull(ann, "Annotation should be inherited from superclass");
//     }

//     @Test
//     void shouldFindAnnotationOnInterfaceMethod_Legacy() throws NoSuchMethodException {
//         Method m = InterfaceImplLegacy.class.getDeclaredMethod("ifaceMethod");
//         TestAnnotation ann = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertNotNull(ann, "Annotation should be discovered on the interface method");
//     }

//     @Test
//     void shouldReturnNullWhenNoAnnotationIsPresent_Legacy() throws NoSuchMethodException {
//         Method m = NoAnnotation.class.getDeclaredMethod("plain");
//         TestAnnotation ann = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertNull(ann, "No annotation should be returned for a method without one");
//     }

//     @Test
//     void cacheShouldStoreAndReuseAnnotation_Legacy() throws NoSuchMethodException {
//         Method m = Direct.class.getDeclaredMethod("annotated");
//         // First call – cache miss.
//         TestAnnotation first = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertNotNull(first);
//         // Second call – should return the same instance.
//         TestAnnotation second = ReflectionUtils.getMethodAnnotation(m, TestAnnotation.class);
//         assertSame(first, second, "Subsequent calls should return the cached annotation instance");
//     }
}