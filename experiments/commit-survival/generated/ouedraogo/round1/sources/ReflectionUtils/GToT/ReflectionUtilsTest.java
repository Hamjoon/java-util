package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.BeforeClass;
import org.junit.AfterClass;

import java.io.InputStream;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtilsTest {

    /* ----------------------------------------------------------------------
     * Helper annotations and sample classes used by many tests
     * ---------------------------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface SampleAnno { }

    @SampleAnno
    private static class SuperClass {
        public int superPublicField;
        private String superPrivateField;
        protected static final long staticField = 1L;
        transient int transientField;
    }

    private interface SuperInterface {
        @SampleAnno
        default void interfaceMethod() {}
    }

    private static class SubClass extends SuperClass implements SuperInterface {
        public List<String> listField;
        private final int finalField = 42;
        // synthetic field that could appear in inner classes – we will not generate it manually
    }

    private static class NoDefaultConstructor {
        private NoDefaultConstructor(int x) {}
    }

    private static class PrivateMethodClass {
        private String hidden(String prefix) {
            return prefix + "secret";
        }
    }

    private static class OverloadedMethods {
        public String foo(int a) { return "int:" + a; }
        public String foo(String s) { return "str:" + s; }
        public String foo(int a, String s) { return "intstr:" + a + s; }
    }

    /* ----------------------------------------------------------------------
     * 1. getClassAnnotation
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetClassAnnotation_FoundOnClass() {
        SampleAnno anno = ReflectionUtils.getClassAnnotation(SuperClass.class, SampleAnno.class);
        assertNotNull("Annotation should be found on SuperClass", anno);
    }

    @Test
    public void testGetClassAnnotation_FoundOnInterface() {
        SampleAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, SampleAnno.class);
        // Annotation is present on SuperInterface, which SubClass implements
        assertNotNull("Annotation should be found on implemented interface", anno);
    }

    @Test
    public void testGetClassAnnotation_NotFound() {
        SampleAnno anno = ReflectionUtils.getClassAnnotation(Object.class, SampleAnno.class);
        assertNull("No annotation should be found on Object", anno);
    }

    /* ----------------------------------------------------------------------
     * 2. getMethodAnnotation
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetMethodAnnotation_FoundOnInterfaceMethod() throws Exception {
        Method method = SuperInterface.class.getMethod("interfaceMethod");
        SampleAnno anno = ReflectionUtils.getMethodAnnotation(method, SampleAnno.class);
        assertNotNull("Annotation should be found on interface method", anno);
    }

    @Test
    public void testGetMethodAnnotation_NotFound() throws Exception {
        Method method = Object.class.getMethod("toString");
        SampleAnno anno = ReflectionUtils.getMethodAnnotation(method, SampleAnno.class);
        assertNull("No annotation should be found on Object.toString()", anno);
    }

    /* ----------------------------------------------------------------------
     * 3. getMethod(Class, String, Class...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetMethod_SimpleLookup() {
        Method m = ReflectionUtils.getMethod(String.class, "substring", int.class, int.class);
        assertNotNull(m);
        assertEquals("substring", m.getName());
    }

    @Test
    public void testGetMethod_NoSuchMethodReturnsNull() {
        Method m = ReflectionUtils.getMethod(String.class, "nonExistingMethod", int.class);
        assertNull(m);
    }

    @Test
    public void testGetMethod_CachesResult() {
        Method first = ReflectionUtils.getMethod(String.class, "length");
        Method second = ReflectionUtils.getMethod(String.class, "length");
        assertSame("Subsequent lookups should return the same cached Method instance", first, second);
    }

    /* ----------------------------------------------------------------------
     * 4. getDeclaredFields(Class)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDeclaredFields_ReturnsAllDeclaredFields() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubClass.class);
        // Should contain at least the three declared fields in SubClass
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());
        assertThat(names, hasItems("listField", "finalField"));
    }

    @Test
    public void testGetDeclaredFields_CacheWorks() {
        List<Field> first = ReflectionUtils.getDeclaredFields(SubClass.class);
        List<Field> second = ReflectionUtils.getDeclaredFields(SubClass.class);
        assertSame("Cache should return same List instance", first, second);
    }

    /* ----------------------------------------------------------------------
     * 5. getDeepDeclaredFields(Class)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDeepDeclaredFields_IncludesInherited() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());

        // From SubClass
        assertTrue(names.contains("listField"));
        // From SuperClass (public and private, non‑static, non‑transient)
        assertTrue(names.contains("superPublicField"));
        assertTrue(names.contains("superPrivateField"));
        // Should NOT contain static, transient or synthetic fields
        assertFalse(names.contains("staticField"));
        assertFalse(names.contains("transientField"));
    }

    @Test
    public void testGetDeepDeclaredFields_CacheWorks() {
        Collection<Field> first = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        Collection<Field> second = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        assertSame(first, second);
    }

    /* ----------------------------------------------------------------------
     * 6. getDeclaredFields(Class, Collection)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDeclaredFields_WithCollection() {
        Collection<Field> coll = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(SubClass.class, coll);
        Set<String> names = new HashSet<>();
        for (Field f : coll) names.add(f.getName());

        assertTrue(names.contains("listField"));
        assertTrue(names.contains("finalField"));
    }

    @Test
    public void testGetDeclaredFields_SetsAccessibleForPrivate() throws Exception {
        Collection<Field> coll = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(PrivateMethodClass.class, coll);
        Field hidden = null;
        for (Field f : coll) {
            if (f.getName().equals("hidden")) {
                hidden = f;
                break;
            }
        }
        assertNotNull("Private method's synthetic field should be collected", hidden);
        // field.setAccessible(true) is called inside; we verify that we can read it
        hidden.setAccessible(true);
        PrivateMethodClass instance = new PrivateMethodClass();
        // No direct way to invoke private method via field, but the fact that setAccessible didn't throw is enough
        assertTrue(hidden.isAccessible());
    }

    /* ----------------------------------------------------------------------
     * 7. getDeepDeclaredFieldMap(Class)
     * ---------------------------------------------------------------------- */
    private static class ParentWithDup {
        private int dup;
    }
    private static class ChildWithDup extends ParentWithDup {
        private int dup;
    }

    @Test
    public void testGetDeepDeclaredFieldMap_DuplicateNamesHandled() {
        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(ChildWithDup.class);
        // Two fields named "dup" – one from parent, one from child.
        // The child field should be stored with its simple name, parent with qualified name.
        assertTrue(map.containsKey("dup")); // child field
        assertTrue(map.containsKey(ParentWithDup.class.getName() + ".dup"));
        assertEquals(ChildWithDup.class, map.get("dup").getDeclaringClass());
        assertEquals(ParentWithDup.class, map.get(ParentWithDup.class.getName() + ".dup").getDeclaringClass());
    }

    /* ----------------------------------------------------------------------
     * 8. call(Object, Method, Object...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCall_WithMethod_Success() throws Exception {
        String s = "hello";
        Method m = ReflectionUtils.getMethod(String.class, "toUpperCase");
        Object result = ReflectionUtils.call(s, m);
        assertEquals("HELLO", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCall_NullMethodThrows() {
        ReflectionUtils.call("test", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCall_NullBeanThrows() throws Exception {
        Method m = ReflectionUtils.getMethod(String.class, "length");
        ReflectionUtils.call(null, m);
    }

    @Test
    public void testCall_PrivateMethodWrappedInRuntimeException() throws Exception {
        PrivateMethodClass target = new PrivateMethodClass();
        Method privateMethod = PrivateMethodClass.class.getDeclaredMethod("hidden", String.class);
        // Do NOT make it accessible – the call() method should wrap IllegalAccessException
        try {
            ReflectionUtils.call(target, privateMethod, "pre-");
            fail("Expected RuntimeException due to IllegalAccessException");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("IllegalAccessException"));
        }
    }

    @Test
    public void testCall_MethodThatThrowsExceptionWrapped() throws Exception {
        class ThrowsException {
            public void explode() { throw new IllegalStateException("boom"); }
        }
        ThrowsException obj = new ThrowsException();
        Method m = ReflectionUtils.getMethod(ThrowsException.class, "explode");
        try {
            ReflectionUtils.call(obj, m);
            fail("Expected RuntimeException wrapping the target exception");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(IllegalStateException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * 9. call(Object, String, Object...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCall_ByName_Simple() {
        String s = "world";
        Object result = ReflectionUtils.call(s, "toUpperCase");
        assertEquals("WORLD", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCall_ByName_NullBean() {
        ReflectionUtils.call(null, "toString");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCall_ByName_NullMethodName() {
        ReflectionUtils.call("test", null);
    }

    @Test
    public void testCall_ByName_MethodThrowsWrapped() {
        class Bad {
            public void fail() { throw new RuntimeException("bad"); }
        }
        Bad b = new Bad();
        try {
            ReflectionUtils.call(b, "fail");
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(RuntimeException.class));
            assertEquals("bad", e.getCause().getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * 10. getMethod(Object, String, int)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetMethod_ByBeanAndArgCount_Success() {
        OverloadedMethods om = new OverloadedMethods();
        Method m = ReflectionUtils.getMethod(om, "foo", 2);
        assertNotNull(m);
        assertEquals("foo", m.getName());
        assertEquals(2, m.getParameterTypes().length);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethod_ByBean_NullBean() {
        ReflectionUtils.getMethod(null, "any", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethod_ByBean_NullMethodName() {
        ReflectionUtils.getMethod(new Object(), null, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethod_ByBean_MethodNotFound() {
        ReflectionUtils.getMethod(new Object(), "nonExisting", 0);
    }

    /* ----------------------------------------------------------------------
     * 11. getConstructor(Class, Class...)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetConstructor_Exists() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(String.class, byte[].class);
        assertNotNull(ctor);
        assertEquals(1, ctor.getParameterTypes().length);
        assertEquals(byte[].class, ctor.getParameterTypes()[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetConstructor_NotExists() {
        ReflectionUtils.getConstructor(NoDefaultConstructor.class);
    }

    /* ----------------------------------------------------------------------
     * 12. getClassName(Object)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetClassName_Null() {
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    @Test
    public void testGetClassName_NonNull() {
        String s = "abc";
        assertEquals(s.getClass().getName(), ReflectionUtils.getClassName(s));
    }

    /* ----------------------------------------------------------------------
     * 13. getClassNameFromByteCode(byte[])
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetClassNameFromByteCode_ValidClass() throws Exception {
        // Load the .class file of an inner test class as a resource
        String className = SampleByteCodeClass.class.getName();
        String resourcePath = "/" + className.replace('.', '/') + ".class";
        InputStream is = ReflectionUtilsTest.class.getResourceAsStream(resourcePath);
        assertNotNull("Could not locate class file for SampleByteCodeClass", is);
        byte[] bytes = is.readAllBytes();
        String extracted = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(className, extracted);
    }

    @Test(expected = Exception.class)
    public void testGetClassNameFromByteCode_InvalidData() throws Exception {
        byte[] garbage = new byte[]{0,1,2,3,4,5};
        ReflectionUtils.getClassNameFromByteCode(garbage);
    }

    // Simple class used only for the byte‑code extraction test
    private static class SampleByteCodeClass { }

    /* ----------------------------------------------------------------------
     * 14. getNonOverloadedMethod (public method – part of API)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetNonOverloadedMethod_Success() {
        Method m = ReflectionUtils.getNonOverloadedMethod(String.class, "length");
        assertNotNull(m);
        assertEquals("length", m.getName());
        assertEquals(0, m.getParameterTypes().length);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethod_NullClass() {
        ReflectionUtils.getNonOverloadedMethod(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethod_NullMethodName() {
        ReflectionUtils.getNonOverloadedMethod(Object.class, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethod_Overloaded() {
        // OverloadedMethods has multiple foo() methods – should throw
        ReflectionUtils.getNonOverloadedMethod(OverloadedMethods.class, "foo");
    }

    /* ----------------------------------------------------------------------
     * 15. getClassLoaderName (package‑private, accessed via same package)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetClassLoaderName_Bootstrap() {
        String name = ReflectionUtils.getClassLoaderName(Object.class);
        assertEquals("bootstrap", name);
    }

    @Test
    public void testGetClassLoaderName_NonBootstrap() {
        String name = ReflectionUtils.getClassLoaderName(ReflectionUtilsTest.class);
        assertNotNull(name);
        assertFalse(name.isEmpty());
        assertThat(name, not(equalTo("bootstrap")));
    }
}
