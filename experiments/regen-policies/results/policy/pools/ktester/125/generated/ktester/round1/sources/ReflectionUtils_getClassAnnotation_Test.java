package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.annotation.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassAnnotation_Test {

    /* -----------------------------------------------------------
     *  Cache handling – make each test start with a clean cache
     * ----------------------------------------------------------- */
    private static Map<Object, Annotation> originalCache;

//     @ControllerClass
    static class Foo {
    }

    static class Bar extends Foo {
    }

//     @ControllerClass
    static interface Baz {
    }

    static interface Qux extends Baz {
    }

    static class Beta implements Qux {
    }

    static class Alpha extends Beta {
    }

    static class Bogus {
    }

    /**
     * Class directly annotated with {@link RuntimeAnno}.
     */
//     @RuntimeAnno
    static class DirectAnnotatedClass {
    }

    /**
     * Super‑class annotated with {@link InheritedAnno}.
     */
//     @InheritedAnno
    static class BaseWithInherited {
    }

    /**
     * Sub‑class that does not redeclare the annotation.
     */
    static class SubClassOfInherited extends BaseWithInherited {
    }

    /**
     * Plain class – no annotations at all.
     */
    static class PlainClass {
    }

    /**
     * Interface annotated with {@link RuntimeAnno} (non‑inherited).
     */
//     @RuntimeAnno
    interface AnnotatedInterface {
    }

    /**
     * Class implementing the above interface.
     */
    static class ImplementsAnnotatedInterface implements AnnotatedInterface {
    }

    /**
     * Class annotated with {@link ValueAnno} having a specific attribute value.
     */
//     @ValueAnno("expectedValue")
    static class ClassWithValueAnno {
    }

    /**
     * Class annotated with a source‑level annotation.
     */
//     @SourceAnno
    static class ClassWithSourceAnno {
    }

    /**
     * Class used for cache‑type‑mismatch scenario.
     */
//     @RuntimeAnno
    static class DirectAnnotatedForMismatch {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original cache (if any) so we can restore it later.
        originalCache = new HashMap<>();
        ReflectionUtils.setClassAnnotationCache(originalCache);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Clear the cache before each test to avoid cross‑test contamination.
        ReflectionUtils.setClassAnnotationCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test as a safety net.
        ReflectionUtils.setClassAnnotationCache(new HashMap<>());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original cache – the original content is not required for the unit‑tests,
        // but we leave the system in a clean state.
        ReflectionUtils.setClassAnnotationCache(originalCache);
    }

//     @Test
//     void testNullClassReturnsNull() {
//         // When the class to inspect is null the method should simply return null.
//         assertNull(ReflectionUtils.getClassAnnotation(null, ControllerClass.class));
//     }

    @Test
    void testNullAnnotationClassThrowsException() {
        // Convention.throwIfNull throws an IllegalArgumentException (or NPE);
        // we only need to assert that *some* RuntimeException is thrown.
        assertThrows(RuntimeException.class, () -> ReflectionUtils.getClassAnnotation(Foo.class, null));
    }

//     @Test
//     void testDirectAnnotationFound() {
//         // Foo is directly annotated with @ControllerClass.
//         ControllerClass anno = ReflectionUtils.getClassAnnotation(Foo.class, ControllerClass.class);
//         assertNotNull(anno);
//         // The returned annotation must be the same instance that the JVM provides.
//         assertEquals(Foo.class.getAnnotation(ControllerClass.class), anno);
//     }

//     @Test
//     void testInheritedAnnotationFromSuperclass() {
//         // Bar extends Foo; @ControllerClass is @Inherited, so Bar should inherit it.
//         ControllerClass anno = ReflectionUtils.getClassAnnotation(Bar.class, ControllerClass.class);
//         assertNotNull(anno);
//         assertEquals(Foo.class.getAnnotation(ControllerClass.class), anno);
//     }

//     @Test
//     void testAnnotationOnInterfaceImplemented() {
//         // Alpha implements Qux which extends Baz that is annotated.
//         // Annotations on interfaces are *not* inherited by implementing classes,
//         // but getClassAnnotation searches the whole hierarchy (including interfaces).
//         ControllerClass anno = ReflectionUtils.getClassAnnotation(Alpha.class, ControllerClass.class);
//         assertNotNull(anno);
//         // The annotation should be the one declared on Baz.
//         assertEquals(Baz.class.getAnnotation(ControllerClass.class), anno);
//     }

//     @Test
//     void testNoAnnotationReturnsNull() {
//         // Bogus has no annotation and does not implement any annotated interface.
//         assertNull(ReflectionUtils.getClassAnnotation(Bogus.class, ControllerClass.class));
//     }

//     @Test
//     void testCacheBehaviour() {
//         // The method should cache the result; we verify that a second call
//         // returns the *same* instance (including null) from the cache.
//         ControllerClass first = ReflectionUtils.getClassAnnotation(Foo.class, ControllerClass.class);
//         assertNotNull(first);
//         // Direct second call – should hit the cache and return the same object.
//         ControllerClass second = ReflectionUtils.getClassAnnotation(Foo.class, ControllerClass.class);
//         assertSame(first, second);
//         // For a class with no annotation, the cache stores null.
//         assertNull(ReflectionUtils.getClassAnnotation(Bogus.class, ControllerClass.class));
//         // Second call should also return null (cached).
//         assertNull(ReflectionUtils.getClassAnnotation(Bogus.class, ControllerClass.class));
//     }

//     @Test
//     void parameterValidation_nullClassReturnsNull() {
//         // classToCheck == null → immediate null, annoClass is NOT validated.
//         assertNull(ReflectionUtils.getClassAnnotation(null, RuntimeAnno.class));
//     }

    @Test
    void parameterValidation_nullAnnotationClassThrows() {
        // annoClass == null → Convention.throwIfNull should raise a RuntimeException.
        assertThrows(RuntimeException.class, () -> ReflectionUtils.getClassAnnotation(DirectAnnotatedClass.class, null));
    }

//     @Test
//     void directAnnotationFound() {
//         RuntimeAnno anno = ReflectionUtils.getClassAnnotation(DirectAnnotatedClass.class, RuntimeAnno.class);
//         assertNotNull(anno);
//         assertEquals(DirectAnnotatedClass.class.getAnnotation(RuntimeAnno.class), anno);
//     }

//     @Test
//     void inheritedAnnotationFromSuperclass() {
//         InheritedAnno anno = ReflectionUtils.getClassAnnotation(SubClassOfInherited.class, InheritedAnno.class);
//         assertNotNull(anno);
//         // The annotation instance should be the one declared on the superclass.
//         assertEquals(BaseWithInherited.class.getAnnotation(InheritedAnno.class), anno);
//     }

//     @Test
//     void noAnnotationReturnsNull() {
//         assertNull(ReflectionUtils.getClassAnnotation(PlainClass.class, RuntimeAnno.class));
//     }

//     @Test
//     void interfaceAnnotationNotInherited() {
//         // AnnotatedInterface has RuntimeAnno, but it is NOT @Inherited.
//         // Implementing class should NOT receive the annotation.
//         assertNull(ReflectionUtils.getClassAnnotation(ImplementsAnnotatedInterface.class, RuntimeAnno.class));
//     }

//     @Test
//     void cacheReuseReturnsSameInstance() {
//         RuntimeAnno first = ReflectionUtils.getClassAnnotation(DirectAnnotatedClass.class, RuntimeAnno.class);
//         RuntimeAnno second = ReflectionUtils.getClassAnnotation(DirectAnnotatedClass.class, RuntimeAnno.class);
//         assertSame(first, second);
//     }

//     @Test
//     void annotationAttributeValuesArePreserved() {
//         ValueAnno anno = ReflectionUtils.getClassAnnotation(ClassWithValueAnno.class, ValueAnno.class);
//         assertNotNull(anno);
//         assertEquals("expectedValue", anno.value());
//     }

//     @Test
//     void sourceRetentionAnnotationIsIgnored() {
//         // Even though the class is annotated, the annotation is not retained at runtime.
//         assertNull(ReflectionUtils.getClassAnnotation(ClassWithSourceAnno.class, SourceAnno.class));
//     }

//     @Test
//     void cacheSetToNullCausesNullPointerException() {
//         ReflectionUtils.setClassAnnotationCache(null);
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.getClassAnnotation(PlainClass.class, RuntimeAnno.class));
//     }

//     @Test
//     void unmodifiableCacheThrowsUnsupportedOperationException() {
//         ReflectionUtils.setClassAnnotationCache(Collections.unmodifiableMap(new HashMap<>()));
//         assertThrows(UnsupportedOperationException.class, () -> ReflectionUtils.getClassAnnotation(PlainClass.class, RuntimeAnno.class));
//     }

//     @Test
//     void cacheTypeMismatchLeadsToClassCastException() throws Exception {
//         // Prepare a mutable cache we control.
//         Map<Object, Annotation> mutableCache = new HashMap<>();
//         ReflectionUtils.setClassAnnotationCache(mutableCache);
//         // Obtain the private key class via reflection.
//         Class<?> keyClass = Class.forName("com.cedarsoftware.util.ReflectionUtils$ClassAnnotationCacheKey");
//         java.lang.reflect.Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, Class.class);
//         ctor.setAccessible(true);
//         Object key = ctor.newInstance(DirectAnnotatedForMismatch.class, RuntimeAnno.class);
//         // Insert a wrong type (plain Object) under the same key.
//         mutableCache.put(key, (Annotation) (Object) new Object());
//         // The call should now attempt to cast the stored Object to RuntimeAnno and fail.
//         assertThrows(ClassCastException.class, () -> ReflectionUtils.getClassAnnotation(DirectAnnotatedForMismatch.class, RuntimeAnno.class));
//     }
}