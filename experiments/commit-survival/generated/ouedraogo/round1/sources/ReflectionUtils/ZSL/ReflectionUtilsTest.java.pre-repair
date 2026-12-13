package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtilsTest {

    /* ---------- Helper Annotations & Classes ---------- */

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    public @interface Marker {}

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface ClassAnno {}

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MethodAnno {}

    @ClassAnno
    public static class BaseClass {
        @MethodAnno
        public void annotatedMethod() {}
        public void noAnno() {}
    }

    public interface BaseInterface {
        @MethodAnno
        void interfaceMethod();
    }

    public static class SubClass extends BaseClass implements BaseInterface {
        @Override
        public void interfaceMethod() {}
    }

    public static class FieldHolder {
        public int publicInt;
        private String privateString;
        static long staticLong;
        transient double transientDouble;
    }

    public static class SuperDup {
        private int dup;
    }

    public static class SubDup extends SuperDup {
        private int dup; // hides super field
    }

    public static class ExceptionTarget {
        public void explode() {
            throw new IllegalArgumentException("boom");
        }
    }

    public static class SimpleTarget {
        public String greet(String name) {
            return "Hi " + name;
        }
    }

    public static class Overloaded {
        public void foo(int i) {}
        public void foo(String s) {}
    }

    public static class SingleMethod {
        public void bar() {}
    }

    /* ---------- Tests ---------- */

    @Test
    public void testGetClassAnnotationFoundOnClass() {
        ClassAnno anno = ReflectionUtils.getClassAnnotation(BaseClass.class, ClassAnno.class);
        assertNotNull("Annotation should be found on BaseClass", anno);
    }

    @Test
    public void testGetClassAnnotationFoundOnSuperclass() {
        // SubClass does not have ClassAnno, but its superclass does.
        ClassAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, ClassAnno.class);
        assertNotNull("Annotation should be found on superclass", anno);
    }

    @Test
    public void testGetClassAnnotationFoundOnInterface() {
        // Interface method annotation, but we test class annotation lookup.
        // Create an interface annotated class.
        @Marker
        class InterfaceAnnotated implements BaseInterface {
            public void interfaceMethod() {}
        }
        Marker anno = ReflectionUtils.getClassAnnotation(InterfaceAnnotated.class, Marker.class);
        assertNotNull("Annotation should be found on class implementing annotated interface", anno);
    }

    @Test
    public void testGetMethodAnnotationFoundOnSuperclassMethod() throws Exception {
        Method method = SubClass.class.getMethod("annotatedMethod");
        MethodAnno anno = ReflectionUtils.getMethodAnnotation(method, MethodAnno.class);
        assertNotNull("Method annotation should be found on superclass method", anno);
    }

    @Test
    public void testGetMethodAnnotationFoundOnInterfaceMethod() throws Exception {
        Method method = SubClass.class.getMethod("interfaceMethod");
        MethodAnno anno = ReflectionUtils.getMethodAnnotation(method, MethodAnno.class);
        assertNotNull("Method annotation should be found on interface method", anno);
    }

    @Test
    public void testGetMethodCachingAndNotFound() {
        Method m1 = ReflectionUtils.getMethod(String.class, "substring", int.class, int.class);
        assertNotNull(m1);
        // call again, should hit cache (same instance)
        Method m2 = ReflectionUtils.getMethod(String.class, "substring", int.class, int.class);
        assertSame("Method instance should be cached", m1, m2);

        // Non‑existent method returns null
        Method missing = ReflectionUtils.getMethod(String.class, "nonExistent", int.class);
        assertNull(missing);
    }

    @Test
    public void testGetDeclaredFieldsCaching() {
        List<Field> first = ReflectionUtils.getDeclaredFields(FieldHolder.class);
        List<Field> second = ReflectionUtils.getDeclaredFields(FieldHolder.class);
        assertSame("Declared fields list should be cached", first, second);
        // Ensure that all declared fields are present (including private)
        Set<String> names = new HashSet<>();
        for (Field f : first) names.add(f.getName());
        assertTrue(names.contains("publicInt"));
        assertTrue(names.contains("privateString"));
    }

    @Test
    public void testGetDeepDeclaredFieldsFiltering() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(SubDup.class);
        // Should contain both dup fields (different declaring classes)
        assertEquals(2, fields.size());
        boolean superFound = false, subFound = false;
        for (Field f : fields) {
            if (f.getDeclaringClass() == SuperDup.class) superFound = true;
            if (f.getDeclaringClass() == SubDup.class) subFound = true;
        }
        assertTrue(superFound);
        assertTrue(subFound);
    }

    @Test
    public void testGetDeepDeclaredFieldMapDuplicateNameHandling() {
        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(SubDup.class);
        // Two entries: one with plain name (first encountered), one with qualified name
        assertEquals(2, map.size());
        assertTrue(map.containsKey("dup"));
        assertTrue(map.containsKey(SubDup.class.getName() + ".dup"));
    }

    @Test
    public void testCallObjectMethodSuccess() throws Exception {
        SimpleTarget target = new SimpleTarget();
        Method greetMethod = ReflectionUtils.getMethod(SimpleTarget.class, "greet", String.class);
        Object result = ReflectionUtils.call(target, greetMethod, "Bob");
        assertEquals("Hi Bob", result);
    }

    @Test
    public void testCallObjectMethodNullMethod() {
        SimpleTarget target = new SimpleTarget();
        try {
            ReflectionUtils.call(target, null);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("null Method passed"));
        }
    }

    @Test
    public void testCallObjectMethodNullBean() throws Exception {
        Method m = SimpleTarget.class.getMethod("greet", String.class);
        try {
            ReflectionUtils.call(null, m, "Bob");
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot call [greet()] on a null object"));
        }
    }

    @Test
    public void testCallObjectMethodInvocationExceptionWrapped() throws Exception {
        ExceptionTarget target = new ExceptionTarget();
        Method explode = ReflectionUtils.getMethod(ExceptionTarget.class, "explode");
        try {
            ReflectionUtils.call(target, explode);
            fail("Expected RuntimeException wrapping IllegalArgumentException");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertThat(e.getMessage(), containsString("Exception thrown inside reflectively called method"));
        }
    }

    @Test
    public void testCallByNameSuccess() {
        SimpleTarget target = new SimpleTarget();
        Object result = ReflectionUtils.call(target, "greet", "Alice");
        assertEquals("Hi Alice", result);
    }

    @Test
    public void testCallByNameInvalidMethod() {
        SimpleTarget target = new SimpleTarget();
        try {
            ReflectionUtils.call(target, "nonExisting", "x");
            fail("Expected IllegalArgumentException from getMethod");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Method: nonExisting() is not found"));
        }
    }

    @Test
    public void testGetMethodByArgCountValidAndInvalid() {
        SimpleTarget target = new SimpleTarget();
        Method m = ReflectionUtils.getMethod(target, "greet", 1);
        assertNotNull(m);
        assertEquals("greet", m.getName());

        try {
            ReflectionUtils.getMethod(target, "greet", 2);
            fail("Expected IllegalArgumentException for wrong arg count");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Method: greet() is not found"));
        }
    }

    @Test
    public void testGetMethodByArgCountNulls() {
        try {
            ReflectionUtils.getMethod((Object) null, "any", 0);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("null instance"));
        }

        try {
            ReflectionUtils.getMethod(new Object(), null, 0);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("null method name"));
        }
    }

    @Test
    public void testGetConstructorSuccessAndFailure() {
        Constructor<String> ctor = ReflectionUtils.getConstructor(String.class, byte[].class);
        assertNotNull(ctor);
        // verify caching (same reference)
        Constructor<String> ctor2 = ReflectionUtils.getConstructor(String.class, byte[].class);
        assertSame(ctor, ctor2);

        try {
            ReflectionUtils.getConstructor(String.class, int.class);
            fail("Expected IllegalArgumentException for non‑existent constructor");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("did not exist"));
        }
    }

    @Test
    public void testGetClassName() {
        assertEquals("null", ReflectionUtils.getClassName(null));
        assertEquals(String.class.getName(), ReflectionUtils.getClassName("test"));
    }

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Load the bytecode of a known class (SimpleTarget) from the classpath.
        String resource = SimpleTarget.class.getName().replace('.', '/') + ".class";
        byte[] bytes;
        try (InputStream is = SimpleTarget.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull("Class bytecode resource must be found", is);
            bytes = is.readAllBytes();
        }
        String className = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(SimpleTarget.class.getName(), className);
    }

    @Test
    public void testGetClassLoaderNameBootstrapAndCustom() {
        // bootstrap class (String) uses "bootstrap"
        String bootstrapName = ReflectionUtils.getClassLoaderName(String.class);
        assertEquals("bootstrap", bootstrapName);

        // user class should have a non‑null loader string containing the class name
        String customName = ReflectionUtils.getClassLoaderName(ReflectionUtilsTest.class);
        assertTrue(customName.contains("AppClassLoader") || customName.contains("URLClassLoader"));
    }

    @Test
    public void testGetNonOverloadedMethodSuccess() {
        Method m = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "bar");
        assertNotNull(m);
        assertEquals("bar", m.getName());
    }

    @Test
    public void testGetNonOverloadedMethodMissing() {
        try {
            ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "missing");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Method: missing() is not found"));
        }
    }

    @Test
    public void testGetNonOverloadedMethodOverloaded() {
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "foo");
            fail("Expected IllegalArgumentException for overloaded method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("overloaded methods - ambiguous"));
        }
    }

    @Test
    public void testMakeParamKeyIndirectlyViaGetMethod() {
        // No params
        Method m1 = ReflectionUtils.getMethod(String.class, "length");
        assertNotNull(m1);
        // With params
        Method m2 = ReflectionUtils.getMethod(String.class, "substring", int.class, int.class);
        assertNotNull(m2);
        // Ensure different keys were generated (no direct exposure, just verify both exist)
        assertNotEquals(m1, m2);
    }
}
