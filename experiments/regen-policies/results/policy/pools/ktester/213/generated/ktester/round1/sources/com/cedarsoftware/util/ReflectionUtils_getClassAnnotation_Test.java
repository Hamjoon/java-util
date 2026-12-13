package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.annotation.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getClassAnnotation_Test {

    static class Foo {
    }

    static class Bar extends Foo {
    }

    interface Baz {
    }

    interface Qux extends Baz {
    }

    static class Beta implements Qux {
    }

    static class Alpha extends Beta {
    }

    static class NoAnnotation {
    }

    static class AnnotatedClass {
    }

    static class NonAnnotatedClass {
    }

    interface AnnotatedInterface {
    }

    static class SubClass extends AnnotatedClass {
    }

    static class SuperWithInheritedAnno {
    }

    static class ChildWithInheritedAnno extends SuperWithInheritedAnno {
    }

    static class ClassRetentionAnnotated {
    }

    // placeholder – we will use int.class directly
    static class PrimitiveHolder {
    }

    static class CachedClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean cache before each test
        ReflectionUtils.setClassAnnotationCache(new ConcurrentHashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean the cache again to avoid side‑effects between tests
        ReflectionUtils.setClassAnnotationCache(new ConcurrentHashMap<>());
    }

    /* -------------------------------------------------
     *  Parameterized test for null/primitive/array cases
     * ------------------------------------------------- */
//     private static Stream<Arguments> nullOrSpecialClassProvider() {
//         return Stream.of(Arguments.of(null, MyAnno.class, null, "null class should return null"), Arguments.of(int.class, MyAnno.class, null, "primitive class should return null"), Arguments.of(String[].class, MyAnno.class, null, "array class should return null"));
//     }

    @Test
    void getClassAnnotation_nullAnnotationClass_throwsException() {
        // given
        Class<?> classToCheck = Foo.class;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getClassAnnotation(classToCheck, null));
    }

    @Test
    void getClassAnnotation_nonAnnotationAnnoClass_throwsException() {
        // Passing a non‑annotation type should result in IllegalArgumentException from the reflection API
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getClassAnnotation(AnnotatedClass.class, (Class) String.class));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("nullOrSpecialClassProvider")
    void getClassAnnotation_variousSpecialInputs(Class<?> classToCheck, Class<?> annoClass, Object expected, String description) {
        // The method returns null for all three special inputs
        Object result = ReflectionUtils.getClassAnnotation(classToCheck, (Class) annoClass);
        assertNull(result);
    }

    @Test
    void getClassAnnotation_nonAnnotationAnnoClass_returnsNull() {
        // Passing a non‑annotation type should simply return null (no exception is thrown by the utility)
        Annotation result = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, (Class) String.class);
        assertNull(result);
    }
}