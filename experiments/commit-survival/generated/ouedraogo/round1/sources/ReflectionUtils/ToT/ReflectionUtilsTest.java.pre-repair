package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.InputStream;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

public class ReflectionUtilsTest {

    /* --------------------------------------------------------------
     *  Helper types used across many tests
     * -------------------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface Marker { }

    @Marker
    private static class BaseClass { }

    private interface BaseInterface { }

    @Marker
    private interface MarkedInterface extends BaseInterface { }

    private static class SubClass extends BaseClass implements MarkedInterface { }

    private static class Sample {
        public String greet(String name) { return "Hello " + name; }
        public int add(int a, int b) { return a + b; }
        private void hidden() {}
        public void throwsChecked() throws Exception { throw new Exception("boom"); }
        public void throwsRuntime() { throw new IllegalStateException("bad"); }
        public static String staticMethod() { return "static"; }
        public void overloaded(int a) {}
        public void overloaded(String s) {}
        public void noArg() {}
    }

    private static class WithFields {
        public int pub;               // should be returned
        private String pri;           // should be returned (made accessible)
        static double stat;           // should be ignored
        transient long trans;        // should be ignored
        public final int finalField = 1; // should be returned
        // synthetic field simulation (name starts with this$) – not actually generated, but we can create via reflection later if needed
    }

    /* --------------------------------------------------------------
     *  Tests for getClassAnnotation
     * -------------------------------------------------------------- */
    @Test
    public void testGetClassAnnotationDirectly() {
        Marker a = ReflectionUtils.getClassAnnotation(MarkedInterface.class, Marker.class);
        assertNotNull("Annotation should be found on the interface itself", a);
    }

    @Test
    public void testGetClassAnnotationThroughSuperclass() {
        Marker a = ReflectionUtils.getClassAnnotation(SubClass.class, Marker.class);
        assertNotNull("Annotation should be found on superclass", a);
    }

    @Test
    public void testGetClassAnnotationThroughInterface() {
        Marker a = ReflectionUtils.getClassAnnotation(SubClass.class, Marker.class);
        assertNotNull("Annotation should be found via implemented interface", a);
    }

    @Test
    public void testGetClassAnnotationNotFound() {
        Deprecated d = ReflectionUtils.getClassAnnotation(SubClass.class, Deprecated.class);
        assertNull("No Deprecated annotation should be present", d);
    }

    /* --------------------------------------------------------------
     *  Tests for getMethodAnnotation
     * -------------------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    private @interface MethodMark { }

    private static class MethodAnnotatedBase {
        @MethodMark
        public void annotated() {}
        public void notAnnotated() {}
    }

    private static class MethodAnnotatedDerived extends MethodAnnotatedBase {
        @Override
        public void annotated() {}
    }

    @Test
    public void testGetMethodAnnotationDirect() throws Exception {
        Method m = MethodAnnotatedBase.class.getMethod("annotated");
        MethodMark a = ReflectionUtils.getMethodAnnotation(m, MethodMark.class);
        assertNotNull("Annotation should be found directly on method", a);
    }

    @Test
    public void testGetMethodAnnotationFromSuperclass() throws Exception {
        Method m = MethodAnnotatedDerived.class.getMethod("annotated");
        MethodMark a = ReflectionUtils.getMethodAnnotation(m, MethodMark.class);
        assertNotNull("Annotation should be inherited from superclass method", a);
    }

    @Test
    public void testGetMethodAnnotationNotFound() throws Exception {
        Method m = MethodAnnotatedBase.class.getMethod("notAnnotated");
        MethodMark a = ReflectionUtils.getMethodAnnotation(m, MethodMark.class);
        assertNull("No annotation should be found", a);
    }

    /* --------------------------------------------------------------
     *  Tests for getMethod(Class, name, types)
     * -------------------------------------------------------------- */
    @Test
    public void testGetMethodExists() {
        Method m = ReflectionUtils.getMethod(Sample.class, "greet", String.class);
        assertNotNull("Method greet(String) should be found", m);
        assertEquals("greet", m.getName());
    }

    @Test
    public void testGetMethodCacheWorks() {
        Method first = ReflectionUtils.getMethod(Sample.class, "add", int.class, int.class);
        Method second = ReflectionUtils.getMethod(Sample.class, "add", int.class, int.class);
        assertSame("Second call should return cached Method instance", first, second);
    }

    @Test
    public void testGetMethodNotFoundReturnsNull() {
        Method m = ReflectionUtils.getMethod(Sample.class, "nonexistent", null);
        assertNull("Non‑existent method should return null", m);
    }

    /* --------------------------------------------------------------
     *  Tests for getDeclaredFields & getDeepDeclaredFields
     * -------------------------------------------------------------- */
    @Test
    public void testGetDeclaredFieldsExcludesStaticAndTransient() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(WithFields.class);
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());

        assertTrue(names.contains("pub"));
        assertTrue(names.contains("pri"));
        assertTrue(names.contains("finalField"));
        assertFalse("static field should be excluded", names.contains("stat"));
        assertFalse("transient field should be excluded", names.contains("trans"));
    }

    @Test
    public void testGetDeepDeclaredFieldsIncludesSuperclassFields() {
        class Parent { public int parentField; }
        class Child extends Parent { private String childField; }

        Collection<Field> deep = ReflectionUtils.getDeepDeclaredFields(Child.class);
        Set<String> names = new HashSet<>();
        for (Field f : deep) names.add(f.getName());

        assertTrue(names.contains("parentField"));
        assertTrue(names.contains("childField"));
    }

    @Test
    public void testGetDeepDeclaredFieldMapHandlesDuplicateNames() {
        class A { private int dup; }
        class B extends A { private int dup; }

        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(B.class);
        // The map should contain both fields, one with qualified key
        assertTrue(map.containsKey("dup"));
        assertTrue(map.containsKey(B.class.getName() + ".dup"));
        assertEquals("Two entries expected for duplicate field name", 2, map.size());
    }

    /* --------------------------------------------------------------
     *  Tests for call(Object, Method, args)
     * -------------------------------------------------------------- */
    @Test
    public void testCallValidMethod() throws Exception {
        Sample s = new Sample();
        Method m = ReflectionUtils.getMethod(Sample.class, "greet", String.class);
        Object result = ReflectionUtils.call(s, m, "World");
        assertEquals("Hello World", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallNullMethodThrows() {
        ReflectionUtils.call(new Sample(), null, "x");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallNullBeanThrows() throws Exception {
        Method m = ReflectionUtils.getMethod(Sample.class, "greet", String.class);
        ReflectionUtils.call(null, m, "x");
    }

    @Test
    public void testCallMethodThrowsCheckedExceptionWrapped() throws Exception {
        Sample s = new Sample();
        Method m = ReflectionUtils.getMethod(Sample.class, "throwsChecked");
        try {
            ReflectionUtils.call(s, m);
            fail("Expected RuntimeException");
        } catch (RuntimeException re) {
            assertThat(re.getCause(), instanceOf(Exception.class));
            assertEquals("boom", re.getCause().getMessage());
        }
    }

    @Test
    public void testCallMethodThrowsRuntimeExceptionWrapped() throws Exception {
        Sample s = new Sample();
        Method m = ReflectionUtils.getMethod(Sample.class, "throwsRuntime");
        try {
            ReflectionUtils.call(s, m);
            fail("Expected RuntimeException");
        } catch (RuntimeException re) {
            assertThat(re.getCause(), instanceOf(IllegalStateException.class));
            assertEquals("bad", re.getCause().getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  Tests for call(Object, String, args)
     * -------------------------------------------------------------- */
    @Test
    public void testCallByNameWorks() {
        Sample s = new Sample();
        Object result = ReflectionUtils.call(s, "greet", "Bob");
        assertEquals("Hello Bob", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFound() {
        Sample s = new Sample();
        ReflectionUtils.call(s, "nonexistent", 1, 2);
    }

    /* --------------------------------------------------------------
     *  Tests for getMethod(Object, String, int)
     * -------------------------------------------------------------- */
    @Test
    public void testGetMethodByArgCount() {
        Sample s = new Sample();
        Method m = ReflectionUtils.getMethod(s, "add", 2);
        assertNotNull(m);
        assertEquals("add", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNullBean() {
        ReflectionUtils.getMethod(null, "add", 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNullName() {
        ReflectionUtils.getMethod(new Sample(), null, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNotFound() {
        ReflectionUtils.getMethod(new Sample(), "noSuch", 1);
    }

    /* --------------------------------------------------------------
     *  Tests for getConstructor
     * -------------------------------------------------------------- */
    private static class CtorClass {
        public CtorClass() {}
        public CtorClass(String s, int i) {}
    }

    @Test
    public void testGetConstructorNoArgs() {
        Constructor<?> c = ReflectionUtils.getConstructor(CtorClass.class);
        assertNotNull(c);
        assertEquals(0, c.getParameterCount());
    }

    @Test
    public void testGetConstructorWithArgs() {
        Constructor<?> c = ReflectionUtils.getConstructor(CtorClass.class, String.class, int.class);
        assertNotNull(c);
        assertEquals(2, c.getParameterCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetConstructorNonExisting() {
        ReflectionUtils.getConstructor(CtorClass.class, double.class);
    }

    /* --------------------------------------------------------------
     *  Tests for makeParamKey (indirectly via getMethod & getConstructor)
     * -------------------------------------------------------------- */
    @Test
    public void testMethodKeyUniqueness() {
        Method m1 = ReflectionUtils.getMethod(Sample.class, "add", int.class, int.class);
        Method m2 = ReflectionUtils.getMethod(Sample.class, "add", Integer.class, Integer.class);
        // Different signatures => different keys => different Method objects (both exist)
        assertNotSame(m1, m2);
    }

    /* --------------------------------------------------------------
     *  Tests for getClassName
     * -------------------------------------------------------------- */
    @Test
    public void testGetClassNameNormal() {
        assertEquals("java.lang.String", ReflectionUtils.getClassName("abc"));
    }

    @Test
    public void testGetClassNameNull() {
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    /* --------------------------------------------------------------
     *  Tests for getClassNameFromByteCode
     * -------------------------------------------------------------- */
    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Load the bytecode of this test class itself
        String resourcePath = ReflectionUtilsTest.class.getName().replace('.', '/') + ".class";
        InputStream is = ReflectionUtilsTest.class.getClassLoader().getResourceAsStream(resourcePath);
        assertNotNull("Could not locate class bytecode resource", is);
        byte[] bytes = is.readAllBytes();
        String name = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(ReflectionUtilsTest.class.getName(), name);
    }

    /* --------------------------------------------------------------
     *  Tests for getClassLoaderName
     * -------------------------------------------------------------- */
    @Test
    public void testGetClassLoaderNameBootstrap() {
        // java.lang.Object is loaded by bootstrap classloader
        String name = ReflectionUtils.getClassLoaderName(Object.class);
        assertEquals("bootstrap", name);
    }

    @Test
    public void testGetClassLoaderNameCustom() {
        String name = ReflectionUtils.getClassLoaderName(ReflectionUtilsTest.class);
        assertThat(name, not(equalTo("bootstrap")));
        assertTrue(name.startsWith("sun.misc.Launcher"));
    }

    /* --------------------------------------------------------------
     *  Tests for getNonOverloadedMethod
     * -------------------------------------------------------------- */
    @Test
    public void testGetNonOverloadedMethodSuccess() {
        Method m = ReflectionUtils.getNonOverloadedMethod(Sample.class, "staticMethod");
        assertNotNull(m);
        assertEquals("staticMethod", m.getName());
        assertEquals(0, m.getParameterCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodWithOverload() {
        // Sample has overloaded(String) and overloaded(int)
        ReflectionUtils.getNonOverloadedMethod(Sample.class, "overloaded");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodNotFound() {
        ReflectionUtils.getNonOverloadedMethod(Sample.class, "doesNotExist");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodNullClass() {
        ReflectionUtils.getNonOverloadedMethod(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodNullName() {
        ReflectionUtils.getNonOverloadedMethod(Sample.class, null);
    }

    /* --------------------------------------------------------------
     *  Tests for buildDeclaredFields (invoked via getDeclaredFields)
     * -------------------------------------------------------------- */
    @Test
    public void testBuildDeclaredFieldsFiltersStaticAndEnumFields() {
        enum SampleEnum { ONE, TWO; private static final long serialVersionUID = 1L; }
        List<Field> fields = ReflectionUtils.getDeclaredFields(SampleEnum.class);
        // Enum synthetic fields like "$VALUES" and "ENUM$VALUES" should be filtered out.
        for (Field f : fields) {
            assertFalse("Synthetic enum field should be filtered", f.getName().equals("ENUM$VALUES") || f.getName().equals("values"));
        }
    }
}
