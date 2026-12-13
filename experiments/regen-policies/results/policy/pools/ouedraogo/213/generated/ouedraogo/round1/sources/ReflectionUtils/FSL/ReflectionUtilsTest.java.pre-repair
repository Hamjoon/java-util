package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.After;
import org.junit.Test;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtilsTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper annotations used by several tests                               */
    /* ---------------------------------------------------------------------- */

    @Retention(RetentionPolicy.RUNTIME)
    private @interface ClassAnno {}

    @Retention(RetentionPolicy.RUNTIME)
    private @interface MethodAnno {}

    /* ---------------------------------------------------------------------- */
    /*  Reset all caches after each test to avoid cross‑test contamination      */
    /* ---------------------------------------------------------------------- */
    @After
    public void resetCaches() {
        // All caches accept any thread‑safe Map; a plain ConcurrentHashMap works.
        ReflectionUtils.setMethodCache(new ConcurrentHashMap<>());
        ReflectionUtils.setClassFieldsCache(new ConcurrentHashMap<>());
        ReflectionUtils.setFieldCache(new ConcurrentHashMap<>());
        ReflectionUtils.setClassAnnotationCache(new ConcurrentHashMap<>());
        ReflectionUtils.setMethodAnnotationCache(new ConcurrentHashMap<>());
        ReflectionUtils.setConstructorCache(new ConcurrentHashMap<>());
        ReflectionUtils.setSortedConstructorsCache(new ConcurrentHashMap<>());
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Custom cache injection & verification                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSetMethodCacheAndLookup() throws Exception {
        ConcurrentHashMap<Object, Method> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodCache(custom);

        // Trigger a cache entry
        Method m = ReflectionUtils.getMethod(Sample.class, "publicMethod");
        assertNotNull(m);
        assertEquals("publicMethod", m.getName());

        // Verify that the custom map received a key/value pair
        assertTrue(custom.size() > 0);
        // The key type is the private inner class MethodCacheKey; we cannot reference it directly,
        // but we can be sure the map contains exactly one entry whose value is the method we asked for.
        assertTrue(custom.containsValue(m));

        // Verify that the static field actually points to our map
        Field field = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Method>> ref = (AtomicReference<Map<Object, Method>>) field.get(null);
        assertSame(custom, ref.get());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Class annotation lookup (including caching)                           */
    /* ---------------------------------------------------------------------- */
    @ClassAnno
    private static class AnnotatedParent {}

    private static class AnnotatedChild extends AnnotatedParent {}

    @Test
    public void testGetClassAnnotationCaching() {
        // First call – should locate the annotation on the parent class
        ClassAnno a1 = ReflectionUtils.getClassAnnotation(AnnotatedChild.class, ClassAnno.class);
        assertNotNull(a1);
        // Second call – should return the same instance (cached)
        ClassAnno a2 = ReflectionUtils.getClassAnnotation(AnnotatedChild.class, ClassAnno.class);
        assertSame(a1, a2);
    }

    @Test
    public void testGetClassAnnotationNullClass() {
        assertNull(ReflectionUtils.getClassAnnotation(null, ClassAnno.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Method annotation lookup (including caching)                           */
    /* ---------------------------------------------------------------------- */
    private interface InterfaceWithAnno {
        @MethodAnno
        void annotatedMethod();
    }

    private static class ImplementsInterface implements InterfaceWithAnno {
        public void annotatedMethod() { /* no body needed */ }
    }

    @Test
    public void testGetMethodAnnotationFromInterface() throws Exception {
        Method ifaceMethod = InterfaceWithAnno.class.getMethod("annotatedMethod");
        Method implMethod = ImplementsInterface.class.getMethod("annotatedMethod");

        // The method we pass can be the one from the implementation; the lookup should find the annotation on the interface.
        MethodAnno anno = ReflectionUtils.getMethodAnnotation(implMethod, MethodAnno.class);
        assertNotNull(anno);
        // Cached result should be identical
        MethodAnno anno2 = ReflectionUtils.getMethodAnnotation(implMethod, MethodAnno.class);
        assertSame(anno, anno2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationNullMethod() {
        ReflectionUtils.getMethodAnnotation(null, MethodAnno.class);
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Field lookup (including hierarchy & static exclusion)                 */
    /* ---------------------------------------------------------------------- */
    private static class SuperClass {
        private int secret = 42;
        public static String staticField = "ignore";
    }

    private static class SubClass extends SuperClass {
        protected String name = "test";
    }

    @Test
    public void testGetFieldFromHierarchy() throws Exception {
        Field secret = ReflectionUtils.getField(SubClass.class, "secret");
        assertNotNull(secret);
        assertEquals("secret", secret.getName());

        SubClass instance = new SubClass();
        secret.setAccessible(true);
        assertEquals(42, secret.getInt(instance));

        // static fields are filtered out by the default field filter
        assertNull(ReflectionUtils.getField(SubClass.class, "staticField"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullClass() {
        ReflectionUtils.getField(null, "any");
    }

    /* ---------------------------------------------------------------------- */
    /*  5. getDeclaredFields with custom predicate & immutability                */
    /* ---------------------------------------------------------------------- */
    private static class Foo {
        public int a;
        private String b;
        static double c;
    }

    @Test
    public void testGetDeclaredFieldsWithPredicate() {
        List<Field> publicFields = ReflectionUtils.getDeclaredFields(Foo.class,
                f -> Modifier.isPublic(f.getModifiers()));
        assertEquals(1, publicFields.size());
        assertEquals("a", publicFields.get(0).getName());

        // The list must be unmodifiable
        try {
            publicFields.add(null);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  6. getAllDeclaredFields (default filter) – hierarchy ordering           */
    /* ---------------------------------------------------------------------- */
    private static class Parent {
        private int p;
        protected String s;
    }

    private static class Child extends Parent {
        private int c;
    }

    @Test
    public void testGetAllDeclaredFieldsOrder() {
        List<Field> all = ReflectionUtils.getAllDeclaredFields(Child.class);
        // Expected order: Child fields first, then Parent fields (declaration order preserved)
        assertEquals(3, all.size());
        assertEquals("c", all.get(0).getName());
        // Parent fields order is as declared in Parent
        assertEquals("p", all.get(1).getName());
        assertEquals("s", all.get(2).getName());
    }

    /* ---------------------------------------------------------------------- */
    /*  7. getAllDeclaredFieldsMap – name collision handling                  */
    /* ---------------------------------------------------------------------- */
    private static class BaseCollision {
        private int value = 1;
    }

    private static class ChildCollision extends BaseCollision {
        private int value = 2;
    }

    @Test
    public void testGetAllDeclaredFieldsMapCollision() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ChildCollision.class);
        assertEquals(2, map.size());
        // Simple name should map to child's field
        assertEquals(2, map.get("value").getInt(new ChildCollision()));
        // Fully qualified name should map to parent's field
        String parentKey = BaseCollision.class.getName() + ".value";
        assertTrue(map.containsKey(parentKey));
        assertEquals(1, map.get(parentKey).getInt(new ChildCollision()));
    }

    /* ---------------------------------------------------------------------- */
    /*  8. call(Object, Method, ...) – normal and exceptional paths            */
    /* ---------------------------------------------------------------------- */
    private static class Divider {
        public int divide(int a, int b) { return a / b; }
    }

    @Test
    public void testCallMethodNormal() throws Exception {
        Divider d = new Divider();
        Method m = Divider.class.getMethod("divide", int.class, int.class);
        Object result = ReflectionUtils.call(d, m, 6, 2);
        assertEquals(3, result);
    }

    @Test
    public void testCallMethodExceptionWrapped() throws Exception {
        Divider d = new Divider();
        Method m = Divider.class.getMethod("divide", int.class, int.class);
        try {
            ReflectionUtils.call(d, m, 1, 0);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof ArithmeticException);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallMethodNullMethod() {
        ReflectionUtils.call(new Object(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallMethodNullInstance() throws Exception {
        Method m = Divider.class.getMethod("divide", int.class, int.class);
        ReflectionUtils.call(null, m);
    }

    /* ---------------------------------------------------------------------- */
    /*  9. call(Object, String, ...) – method name resolution                     */
    /* ---------------------------------------------------------------------- */
    private static class Greeter {
        public String greet(String name) { return "Hello " + name; }
    }

    @Test
    public void testCallByName() {
        Greeter g = new Greeter();
        Object result = ReflectionUtils.call(g, "greet", "Bob");
        assertEquals("Hello Bob", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFound() {
        ReflectionUtils.call(new Object(), "nonexistent");
    }

    /* ---------------------------------------------------------------------- */
    /* 10. getMethod(Class, name, types) – private method accessibility          */
    /* ---------------------------------------------------------------------- */
    private static class PrivateMethodHolder {
        private String secret() { return "hidden"; }
    }

    @Test
    public void testGetMethodPrivate() {
        Method m = ReflectionUtils.getMethod(PrivateMethodHolder.class, "secret");
        assertNotNull(m);
        assertTrue(m.isAccessible()); // trySetAccessible should have been called
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodNullClass() {
        ReflectionUtils.getMethod(null, "any");
    }

    /* ---------------------------------------------------------------------- */
    /* 11. getMethod(Object, name, argCount) – selection strategy                */
    /* ---------------------------------------------------------------------- */
    private static class Selector {
        public void test() {}
        protected void test(String s) {}
        private void test(Integer i) {}
    }

    @Test
    public void testGetMethodByArgCountSelectsMostAccessible() {
        Selector sel = new Selector();
        Method m = ReflectionUtils.getMethod(sel, "test", 1);
        assertNotNull(m);
        // Should select the protected method (more accessible than private)
        assertTrue(Modifier.isProtected(m.getModifiers()));
        assertEquals(String.class, m.getParameterTypes()[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNotFound() {
        ReflectionUtils.getMethod(new Object(), "missing", 2);
    }

    /* ---------------------------------------------------------------------- */
    /* 12. getConstructor – private constructor handling                           */
    /* ---------------------------------------------------------------------- */
    private static class PrivateCtor {
        private PrivateCtor(String s) {}
    }

    @Test
    public void testGetConstructorPrivate() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class, String.class);
        assertNotNull(ctor);
        assertTrue(ctor.isAccessible());
    }

    @Test
    public void testGetConstructorCache() {
        // First call caches the constructor
        Constructor<?> first = ReflectionUtils.getConstructor(PrivateCtor.class, String.class);
        // Second call should retrieve the same instance from cache
        Constructor<?> second = ReflectionUtils.getConstructor(PrivateCtor.class, String.class);
        assertSame(first, second);
    }

    /* ---------------------------------------------------------------------- */
    /* 13. getAllConstructors – ordering rules                                    */
    /* ---------------------------------------------------------------------- */
    private static class MultiCtor {
        public MultiCtor() {}
        protected MultiCtor(int a) {}
        MultiCtor(double d) {} // package-private
        private MultiCtor(String s, int i) {}
    }

    @Test
    public void testGetAllConstructorsOrdering() {
        Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(MultiCtor.class);
        assertEquals(4, ctors.length);
        // Expected order: public, protected, package-private, private
        assertTrue(Modifier.isPublic(ctors[0].getModifiers()));
        assertTrue(Modifier.isProtected(ctors[1].getModifiers()));
        assertFalse(Modifier.isPublic(ctors[2].getModifiers()));
        assertFalse(Modifier.isProtected(ctors[2].getModifiers()));
        assertTrue(Modifier.isPrivate(ctors[3].getModifiers()));
        // Within same visibility, more parameters first – check private ctor has 2 params
        assertEquals(2, ctors[3].getParameterCount());
    }

    /* ---------------------------------------------------------------------- */
    /* 14. getClassName – null handling                                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetClassName() {
        assertEquals("null", ReflectionUtils.getClassName(null));
        assertEquals(String.class.getName(), ReflectionUtils.getClassName("hello"));
    }

    /* ---------------------------------------------------------------------- */
    /* 15. getClassNameFromByteCode – read own class bytecode                     */
    /* ---------------------------------------------------------------------- */
    private static class ByteClass {}

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Load the .class file for the inner class defined above
        String resource = "/" + ByteClass.class.getName().replace('.', '/') + ".class";
        byte[] bytes = ByteClass.class.getResourceAsStream(resource).readAllBytes();

        String className = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(ByteClass.class.getName(), className);
    }

    @Test(expected = IllegalStateException.class)
    public void testGetClassNameFromByteCodeInvalidTag() throws IOException {
        // Corrupt the constant pool tag to force an error
        byte[] bad = new byte[]{0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 0, 0, 0}; // nonsense
        ReflectionUtils.getClassNameFromByteCode(bad);
    }

    /* ---------------------------------------------------------------------- */
    /* 16. isJavaCompilerAvailable – forced JRE simulation                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsJavaCompilerAvailableForcedJre() {
        System.setProperty("java.util.force.jre", "true");
        try {
            assertFalse(ReflectionUtils.isJavaCompilerAvailable());
        } finally {
            System.clearProperty("java.util.force.jre");
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 17. Private getClassLoaderName – bootstrap vs application loader        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetClassLoaderNameBootstrap() throws Exception {
        Method m = ReflectionUtils.class.getDeclaredMethod("getClassLoaderName", Class.class);
        m.setAccessible(true);
        String name = (String) m.invoke(null, String.class);
        assertEquals("bootstrap", name);
    }

    @Test
    public void testGetClassLoaderNameApplication() throws Exception {
        Method m = ReflectionUtils.class.getDeclaredMethod("getClassLoaderName", Class.class);
        m.setAccessible(true);
        String name = (String) m.invoke(null, ReflectionUtilsTest.class);
        assertNotNull(name);
        assertFalse(name.isEmpty());
        assertFalse("bootstrap".equals(name));
        // The name should contain the class loader's class name
        assertTrue(name.contains(ReflectionUtilsTest.class.getClassLoader().getClass().getName()));
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper sample class used by cache‑injection test                         */
    /* ---------------------------------------------------------------------- */
    private static class Sample {
        public void publicMethod() {}
    }
}
