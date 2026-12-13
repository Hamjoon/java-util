package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtilsTest {

    /* --------------------------------------------------------------
     *  Helper annotation and test classes used throughout the tests
     * -------------------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    public @interface TestAnno {
        String value() default "";
    }

    @TestAnno("base")
    public static class BaseClass {
        public int publicBase;
        private String privateBase;
        static int staticBase;
        transient int transientBase;
        public BaseClass() {}
        public String greet() { return "base"; }
        @TestAnno("method")
        public void annotatedMethod() {}
        public void exceptionMethod() { throw new IllegalStateException("boom"); }
        private void privateMethod() {}
    }

    public interface BaseInterface {
        @TestAnno("interface")
        default void ifaceMethod() {}
    }

    @TestAnno("sub")
    public static class SubClass extends BaseClass implements BaseInterface {
        public int publicSub;
        private double privateSub;
        static int staticSub;
        transient int transientSub;
        public SubClass() {}
        public String greet() { return "sub"; } // overrides
        public void overloaded(int a) {}
        public void overloaded(String s) {}
    }

    public static class NoDefaultCtor {
        private NoDefaultCtor(int x) {}
    }

    public static class SimpleClass {
        public String echo(String s) { return s; }
        public int add(int a, int b) { return a + b; }
        private String privateEcho(String s) { return "private:" + s; }
    }

    /* --------------------------------------------------------------
     *  1. getClassAnnotation
     * -------------------------------------------------------------- */
    @Test
    public void testGetClassAnnotationDirect() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(BaseClass.class, TestAnno.class);
        assertNotNull(anno);
        assertEquals("base", anno.value());
    }

    @Test
    public void testGetClassAnnotationFromSuperclass() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull(anno);
        // SubClass itself is annotated with @TestAnno("sub") – should return that one
        assertEquals("sub", anno.value());
    }

    @Test
    public void testGetClassAnnotationFromInterface() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull(anno);
        // The first found in the search order is the class annotation, not the interface one.
        // To verify interface search, use a class without its own annotation.
        class Impl implements BaseInterface {}
        TestAnno ifaceAnno = ReflectionUtils.getClassAnnotation(Impl.class, TestAnno.class);
        assertNotNull(ifaceAnno);
        assertEquals("interface", ifaceAnno.value());
    }

    @Test
    public void testGetClassAnnotationNotFound() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(String.class, TestAnno.class);
        assertNull(anno);
    }

    /* --------------------------------------------------------------
     *  2. getMethodAnnotation
     * -------------------------------------------------------------- */
    @Test
    public void testGetMethodAnnotationDirect() throws Exception {
        Method m = BaseClass.class.getMethod("annotatedMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
        assertNotNull(anno);
        assertEquals("method", anno.value());
    }

    @Test
    public void testGetMethodAnnotationFromSuperclass() throws Exception {
        Method m = SubClass.class.getMethod("greet");
        // No annotation on greet, should be null
        TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
        assertNull(anno);
    }

    @Test
    public void testGetMethodAnnotationFromInterfaceDefault() throws Exception {
        Method m = BaseInterface.class.getMethod("ifaceMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
        assertNotNull(anno);
        assertEquals("interface", anno.value());
    }

    /* --------------------------------------------------------------
     *  3. getMethod(Class, name, types)
     * -------------------------------------------------------------- */
    @Test
    public void testGetMethodFound() {
        Method m = ReflectionUtils.getMethod(BaseClass.class, "greet");
        assertNotNull(m);
        assertEquals("greet", m.getName());
        assertEquals(BaseClass.class, m.getDeclaringClass());
    }

    @Test
    public void testGetMethodWithParameters() {
        Method m = ReflectionUtils.getMethod(SimpleClass.class, "add", int.class, int.class);
        assertNotNull(m);
        assertEquals(2, m.getParameterCount());
    }

    @Test
    public void testGetMethodNotFoundReturnsNull() {
        Method m = ReflectionUtils.getMethod(String.class, "nonExistingMethod");
        assertNull(m);
    }

    @Test
    public void testGetMethodCaching() {
        Method first = ReflectionUtils.getMethod(SimpleClass.class, "echo", String.class);
        Method second = ReflectionUtils.getMethod(SimpleClass.class, "echo", String.class);
        assertSame(first, second);
    }

    /* --------------------------------------------------------------
     *  4. getDeclaredFields(Class)
     * -------------------------------------------------------------- */
    @Test
    public void testGetDeclaredFieldsCaching() {
        List<Field> first = ReflectionUtils.getDeclaredFields(SubClass.class);
        List<Field> second = ReflectionUtils.getDeclaredFields(SubClass.class);
        assertSame(first, second);
        // Verify that private fields are present
        boolean foundPrivate = first.stream().anyMatch(f -> f.getName().equals("privateSub"));
        assertTrue(foundPrivate);
    }

    /* --------------------------------------------------------------
     *  5. getDeepDeclaredFields(Class)
     * -------------------------------------------------------------- */
    @Test
    public void testGetDeepDeclaredFieldsIncludesSuper() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        // Should contain fields from SubClass and BaseClass (excluding static/transient)
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());

        assertTrue(names.contains("publicSub"));
        assertTrue(names.contains("privateSub"));
        assertTrue(names.contains("publicBase"));
        assertTrue(names.contains("privateBase"));
        // static and transient fields must be absent
        assertFalse(names.contains("staticBase"));
        assertFalse(names.contains("transientBase"));
    }

    @Test
    public void testGetDeepDeclaredFieldsCaching() {
        Collection<Field> first = ReflectionUtils.getDeepDeclaredFields(BaseClass.class);
        Collection<Field> second = ReflectionUtils.getDeepDeclaredFields(BaseClass.class);
        assertSame(first, second);
    }

    /* --------------------------------------------------------------
     *  6. getDeclaredFields(Class, Collection)
     * -------------------------------------------------------------- */
    @Test
    public void testGetDeclaredFieldsIntoCollection() {
        List<Field> list = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(SubClass.class, list);
        // List should contain all non-static, non-transient fields of SubClass only
        Set<String> names = new HashSet<>();
        for (Field f : list) names.add(f.getName());

        assertTrue(names.contains("publicSub"));
        assertTrue(names.contains("privateSub"));
        assertFalse(names.contains("staticSub"));
        assertFalse(names.contains("transientSub"));
    }

    /* --------------------------------------------------------------
     *  7. getDeepDeclaredFieldMap(Class)
     * -------------------------------------------------------------- */
    @Test
    public void testGetDeepDeclaredFieldMapHandlesDuplicateNames() {
        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(SubClass.class);
        // BaseClass and SubClass both have a field named "publicBase"/"publicSub" – they are distinct
        // No duplicate names, but we test qualified key when duplicate exists.
        // Create a subclass that hides a field name from superclass.
        class HideField extends BaseClass {
            public int publicBase; // hides BaseClass.publicBase
        }
        Map<String, Field> hideMap = ReflectionUtils.getDeepDeclaredFieldMap(HideField.class);
        // Should contain both "publicBase" (from HideField) and qualified key for hidden one.
        assertTrue(hideMap.containsKey("publicBase"));
        assertTrue(hideMap.containsKey(HideField.class.getName() + ".publicBase"));
    }

    /* --------------------------------------------------------------
     *  8. call(Object, Method, args)
     * -------------------------------------------------------------- */
    @Test
    public void testCallMethodSuccess() throws Exception {
        SimpleClass obj = new SimpleClass();
        Method m = SimpleClass.class.getMethod("echo", String.class);
        Object result = ReflectionUtils.call(obj, m, "hi");
        assertEquals("hi", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallMethodNullMethod() {
        ReflectionUtils.call(new SimpleClass(), null, "x");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallMethodNullBean() throws Exception {
        Method m = SimpleClass.class.getMethod("echo", String.class);
        ReflectionUtils.call(null, m, "x");
    }

    @Test
    public void testCallMethodWrapsInvocationTargetException() throws Exception {
        BaseClass obj = new BaseClass();
        Method m = BaseClass.class.getMethod("exceptionMethod");
        try {
            ReflectionUtils.call(obj, m);
            fail("Expected RuntimeException");
        } catch (RuntimeException re) {
            assertThat(re.getCause(), instanceOf(IllegalStateException.class));
            assertEquals("boom", re.getCause().getMessage());
        }
    }

    /* --------------------------------------------------------------
     *  9. call(Object, String, args)
     * -------------------------------------------------------------- */
    @Test
    public void testCallByNameSuccess() {
        SimpleClass obj = new SimpleClass();
        Object result = ReflectionUtils.call(obj, "add", 3, 4);
        assertEquals(7, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFound() {
        SimpleClass obj = new SimpleClass();
        ReflectionUtils.call(obj, "doesNotExist", 1);
    }

    /* --------------------------------------------------------------
     * 10. getMethod(Object, String, int)
     * -------------------------------------------------------------- */
    @Test
    public void testGetMethodByArgCountSuccess() {
        SimpleClass obj = new SimpleClass();
        Method m = ReflectionUtils.getMethod(obj, "add", 2);
        assertNotNull(m);
        assertEquals("add", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountBeanNull() {
        ReflectionUtils.getMethod(null, "any", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNameNull() {
        ReflectionUtils.getMethod(new SimpleClass(), null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNotFound() {
        ReflectionUtils.getMethod(new SimpleClass(), "nonExisting", 0);
    }

    /* --------------------------------------------------------------
     * 11. getConstructor(Class, parameterTypes)
     * -------------------------------------------------------------- */
    @Test
    public void testGetConstructorSuccess() throws Exception {
        Constructor<?> ctor = ReflectionUtils.getConstructor(BaseClass.class);
        assertNotNull(ctor);
        Object instance = ctor.newInstance();
        assertTrue(instance instanceof BaseClass);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetConstructorNoSuchMethod() {
        ReflectionUtils.getConstructor(NoDefaultCtor.class);
    }

    /* --------------------------------------------------------------
     * 12. getClassName(Object)
     * -------------------------------------------------------------- */
    @Test
    public void testGetClassName() {
        assertEquals("java.lang.String", ReflectionUtils.getClassName("hello"));
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    /* --------------------------------------------------------------
     * 13. getClassNameFromByteCode(byte[])
     * -------------------------------------------------------------- */
    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Load the bytecode of a known class (ReflectionUtilsTest itself)
        String className = this.getClass().getName();
        String resourcePath = "/" + className.replace('.', '/') + ".class";
        byte[] bytes = this.getClass().getResourceAsStream(resourcePath).readAllBytes();

        String result = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(className, result);
    }

    @Test(expected = Exception.class)
    public void testGetClassNameFromByteCodeInvalidData() throws Exception {
        // Empty array should cause an exception when reading the magic number
        ReflectionUtils.getClassNameFromByteCode(new byte[0]);
    }

    /* --------------------------------------------------------------
     * 14. getNonOverloadedMethod(Class, String)
     * -------------------------------------------------------------- */
    @Test
    public void testGetNonOverloadedMethodSuccess() {
        Method m = ReflectionUtils.getNonOverloadedMethod(SimpleClass.class, "echo");
        assertNotNull(m);
        assertEquals("echo", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodOverloaded() {
        ReflectionUtils.getNonOverloadedMethod(SubClass.class, "overloaded");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodNullClass() {
        ReflectionUtils.getNonOverloadedMethod(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodNullName() {
        ReflectionUtils.getNonOverloadedMethod(SimpleClass.class, null);
    }
}
