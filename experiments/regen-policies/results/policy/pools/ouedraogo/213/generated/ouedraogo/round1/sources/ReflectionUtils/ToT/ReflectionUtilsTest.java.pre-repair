package com.cedarsoftware.util;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ReflectionUtilsTest {

    /* -------------------------------------------------------------
     *  Helper annotations and test classes used throughout the suite
     * ------------------------------------------------------------- */

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface TestAnno {}

    @TestAnno
    private static class AnnotatedBase {
        @TestAnno
        public void annotatedMethod() {}

        public int id = 1;                // field to be hidden
        private static final String STATIC = "static";
        private String hidden = "hidden";
    }

    private static class AnnotatedSub extends AnnotatedBase {
        private int id = 2;               // hides AnnotatedBase.id
    }

    private static class NoAnnotations {}

    private static class OverloadedMethods {
        public String foo() { return "zero"; }

        public String foo(String s) { return "one:" + s; }

        public String foo(Object o) { return "object"; }

        private String foo(Integer i) { return "int"; }

        protected String foo(Double d) { return "double"; }
    }

    private static class ConstructorsDemo {
        public ConstructorsDemo() {}

        protected ConstructorsDemo(String s) {}

        ConstructorsDemo(int i, String s) {}

        private ConstructorsDemo(int i) {}
    }

    private static class ClassWithStaticAndInstanceFields {
        public static int staticField = 10;
        public int instanceField = 20;
        private String privateField = "secret";
    }

    /* -------------------------------------------------------------
     *  Reset caches before each test to avoid cross‑test interference
     * ------------------------------------------------------------- */
    @Before
    public void resetCaches() {
        ReflectionUtils.setMethodCache(new HashMap<>());
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
        ReflectionUtils.setFieldCache(new HashMap<>());
        ReflectionUtils.setClassAnnotationCache(new HashMap<>());
        ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
        ReflectionUtils.setConstructorCache(new HashMap<>());
        ReflectionUtils.setSortedConstructorsCache(new HashMap<>());
    }

    /* -------------------------------------------------------------
     *  Tests for class‑level annotation lookup and caching
     * ------------------------------------------------------------- */
    @Test
    public void testGetClassAnnotationFoundAndCached() {
        TestAnno anno1 = ReflectionUtils.getClassAnnotation(AnnotatedSub.class, TestAnno.class);
        assertNotNull("Annotation should be found on subclass (inherited)", anno1);
        // second call should hit the cache and return the same instance
        TestAnno anno2 = ReflectionUtils.getClassAnnotation(AnnotatedSub.class, TestAnno.class);
        assertSame("Second lookup should return the cached annotation instance", anno1, anno2);
    }

    @Test
    public void testGetClassAnnotationNotFoundReturnsNull() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(NoAnnotations.class, TestAnno.class);
        assertNull("No annotation present – should return null", anno);
    }

    /* -------------------------------------------------------------
     *  Tests for method‑level annotation lookup and caching
     * ------------------------------------------------------------- */
    @Test
    public void testGetMethodAnnotationFoundAndCached() throws NoSuchMethodException {
        Method subMethod = AnnotatedSub.class.getMethod("annotatedMethod");
        TestAnno anno1 = ReflectionUtils.getMethodAnnotation(subMethod, TestAnno.class);
        assertNotNull("Annotation should be found on inherited method", anno1);
        // second call – cached result
        TestAnno anno2 = ReflectionUtils.getMethodAnnotation(subMethod, TestAnno.class);
        assertSame("Cached method annotation should be returned", anno1, anno2);
    }

    @Test
    public void testGetMethodAnnotationNotFoundReturnsNull() throws NoSuchMethodException {
        Method method = NoAnnotations.class.getMethod("toString");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
        assertNull("Method has no TestAnno – should return null", anno);
    }

    /* -------------------------------------------------------------
     *  Tests for field lookup (including caching of null results)
     * ------------------------------------------------------------- */
    @Test
    public void testGetFieldFoundAndCached() {
        Field f1 = ReflectionUtils.getField(AnnotatedBase.class, "hidden");
        assertNotNull("Field 'hidden' should be found", f1);
        assertEquals("Field name must match", "hidden", f1.getName());

        // second call – same Field instance from cache
        Field f2 = ReflectionUtils.getField(AnnotatedBase.class, "hidden");
        assertSame("Cached Field instance should be returned", f1, f2);
    }

    @Test
    public void testGetFieldNotFoundReturnsNullAndCachesNull() {
        Field f1 = ReflectionUtils.getField(AnnotatedBase.class, "nonExistent");
        assertNull("Non‑existent field should return null", f1);
        // second call – still null (cached)
        Field f2 = ReflectionUtils.getField(AnnotatedBase.class, "nonExistent");
        assertNull("Cached null result should be returned", f2);
    }

    /* -------------------------------------------------------------
     *  Tests for getDeclaredFields with custom predicate
     * ------------------------------------------------------------- */
    @Test
    public void testGetDeclaredFieldsCustomFilter() {
        List<Field> staticFields = ReflectionUtils.getDeclaredFields(
                ClassWithStaticAndInstanceFields.class,
                f -> Modifier.isStatic(f.getModifiers()));
        assertEquals("Only one static field expected", 1, staticFields.size());
        assertEquals("staticField", staticFields.get(0).getName());
    }

    @Test
    public void testGetDeclaredFieldsDefaultFilterExcludesStatic() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(ClassWithStaticAndInstanceFields.class);
        // default filter excludes static fields, so we should only see instanceField and privateField
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());
        assertTrue(names.contains("instanceField"));
        assertTrue(names.contains("privateField"));
        assertFalse(names.contains("staticField"));
    }

    /* -------------------------------------------------------------
     *  Tests for getAllDeclaredFieldsMap – handling of name collisions
     * ------------------------------------------------------------- */
    @Test
    public void testGetAllDeclaredFieldsMapCollisionHandling() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(AnnotatedSub.class);
        // Should contain subclass's "id" (simple name) and parent "AnnotatedBase.id" (qualified)
        assertTrue("Map must contain simple name for subclass field", map.containsKey("id"));
        assertTrue("Map must contain qualified name for parent field", map.containsKey(AnnotatedBase.class.getName() + ".id"));
        assertEquals("Subclass field should be the one with simple name",
                AnnotatedSub.class, map.get("id").getDeclaringClass());
        assertEquals("Parent field should be qualified",
                AnnotatedBase.class, map.get(AnnotatedBase.class.getName() + ".id").getDeclaringClass());
    }

    /* -------------------------------------------------------------
     *  Tests for getNonOverloadedMethod – success and error paths
     * ------------------------------------------------------------- */
    @Test
    public void testGetNonOverloadedMethodSuccess() {
        Method m = ReflectionUtils.getNonOverloadedMethod(AnnotatedBase.class, "annotatedMethod");
        assertNotNull(m);
        assertEquals("annotatedMethod", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodAmbiguousThrows() {
        // OverloadedMethods has two public no‑arg methods? Actually only one; we need a class with two methods of same name.
        class Ambiguous {
            public void dup() {}
            public void dup(int x) {}
        }
        // This will cause the method name to appear twice in getMethods() when only one is no‑arg, but we need overloaded with same name and no args? Not possible.
        // Instead we deliberately create two methods with same name and no args via inheritance:
        class Parent {
            public void dup() {}
        }
        class Child extends Parent {
            public void dup() {}
        }
        ReflectionUtils.getNonOverloadedMethod(Child.class, "dup");
    }

    /* -------------------------------------------------------------
     *  Tests for the generic call(...) helpers
     * ------------------------------------------------------------- */
    @Test
    public void testCallMethodWithPublicMethod() throws Exception {
        class Greeter {
            public String greet(String name) { return "Hello " + name; }
        }
        Greeter g = new Greeter();
        Method m = Greeter.class.getMethod("greet", String.class);
        Object result = ReflectionUtils.call(g, m, "World");
        assertEquals("Hello World", result);
    }

    @Test
    public void testCallMethodWithPrivateMethodMadeAccessible() throws Exception {
        class Secret {
            private String whisper() { return "shhh"; }
        }
        Secret s = new Secret();
        Method m = ReflectionUtils.getMethod(Secret.class, "whisper");
        assertNotNull("Private method should be found via getMethod", m);
        Object result = ReflectionUtils.call(s, m);
        assertEquals("shhh", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullMethodThrows() {
        ReflectionUtils.call(new Object(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullInstanceThrows() throws Exception {
        Method m = Object.class.getMethod("toString");
        ReflectionUtils.call(null, m);
    }

    /* -------------------------------------------------------------
     *  Tests for getMethod(Object, name, argCount) – selection strategy
     * ------------------------------------------------------------- */
    @Test
    public void testGetMethodByArgCountSelectsMostAccessible() {
        OverloadedMethods om = new OverloadedMethods();
        Method m = ReflectionUtils.getMethod(om, "foo", 1);
        // Expect the public method with Object parameter (more accessible than private/protected)
        assertEquals("public method should be selected", OverloadedMethods.class, m.getDeclaringClass());
        assertEquals("foo", m.getName());
        assertEquals(1, m.getParameterCount());
        assertEquals(Object.class, m.getParameterTypes()[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNotFoundThrows() {
        ReflectionUtils.getMethod(new Object(), "nonexistent", 2);
    }

    /* -------------------------------------------------------------
     *  Tests for constructor lookup and sorting
     * ------------------------------------------------------------- */
    @Test
    public void testGetConstructorFoundAndCached() {
        Constructor<?> c1 = ReflectionUtils.getConstructor(ConstructorsDemo.class, int.class);
        assertNotNull(c1);
        assertTrue("Constructor should be accessible", c1.isAccessible());

        // second call – same instance from cache
        Constructor<?> c2 = ReflectionUtils.getConstructor(ConstructorsDemo.class, int.class);
        assertSame(c1, c2);
    }

    @Test
    public void testGetConstructorNotFoundReturnsNull() {
        Constructor<?> c = ReflectionUtils.getConstructor(ConstructorsDemo.class, double.class);
        assertNull("No matching constructor – should return null", c);
    }

    @Test
    public void testGetAllConstructorsSortedOrder() {
        Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(ConstructorsDemo.class);
        assertEquals(4, ctors.length);

        // Expected order: public (0‑arg), protected (String), package‑private (int,String), private (int)
        assertTrue(Modifier.isPublic(ctors[0].getModifiers()));
        assertEquals(0, ctors[0].getParameterCount());

        assertTrue(Modifier.isProtected(ctors[1].getModifiers()));
        assertEquals(1, ctors[1].getParameterCount());

        // package‑private (no modifier) comes next
        assertFalse(Modifier.isPublic(ctors[2].getModifiers()));
        assertFalse(Modifier.isProtected(ctors[2].getModifiers()));
        assertFalse(Modifier.isPrivate(ctors[2].getModifiers()));
        assertEquals(2, ctors[2].getParameterCount());

        assertTrue(Modifier.isPrivate(ctors[3].getModifiers()));
        assertEquals(1, ctors[3].getParameterCount());
    }

    /* -------------------------------------------------------------
     *  Tests for getClassName utility
     * ------------------------------------------------------------- */
    @Test
    public void testGetClassNameHandlesNull() {
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    @Test
    public void testGetClassNameReturnsCorrectName() {
        String name = ReflectionUtils.getClassName(this);
        assertEquals(ReflectionUtilsTest.class.getName(), name);
    }

    /* -------------------------------------------------------------
     *  Tests for getClassNameFromByteCode – read own class file
     * ------------------------------------------------------------- */
    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        String resource = ReflectionUtilsTest.class.getName().replace('.', '/') + ".class";
        InputStream is = getClass().getClassLoader().getResourceAsStream(resource);
        assertNotNull("Class file resource must be found", is);
        byte[] bytes = is.readAllBytes();
        String className = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(ReflectionUtilsTest.class.getName(), className);
    }

    /* -------------------------------------------------------------
     *  Tests for isJavaCompilerAvailable – forced JRE simulation
     * ------------------------------------------------------------- */
    @Test
    public void testIsJavaCompilerAvailableForcedFalse() {
        System.setProperty("java.util.force.jre", "true");
        try {
            assertFalse("When forced JRE flag is true, compiler should be reported unavailable",
                    ReflectionUtils.isJavaCompilerAvailable());
        } finally {
            System.clearProperty("java.util.force.jre");
        }
    }

    @Test
    public void testIsJavaCompilerAvailableDefault() {
        // This test does not assert true/false because the environment may be JDK or JRE.
        // It only verifies that the method executes without throwing.
        ReflectionUtils.isJavaCompilerAvailable();
    }

    /* -------------------------------------------------------------
     *  Tests for custom cache injection and verification
     * ------------------------------------------------------------- */
    @Test
    public void testCustomMethodCacheIsUsed() throws Exception {
        Map<Object, Method> customCache = new HashMap<>();
        ReflectionUtils.setMethodCache(customCache);

        // Trigger a cache population
        Method m = ReflectionUtils.getMethod(String.class, "substring", int.class, int.class);
        assertNotNull(m);
        assertTrue(customCache.containsKey(new ReflectionUtils.MethodCacheKey(String.class, "substring", int.class, int.class)));
    }

    @Test
    public void testCustomFieldCacheIsUsed() {
        Map<Object, Field> customCache = new HashMap<>();
        ReflectionUtils.setFieldCache(customCache);

        Field f = ReflectionUtils.getField(AnnotatedBase.class, "hidden");
        assertNotNull(f);
        // The key is an instance of FieldNameCacheKey – we cannot construct it directly,
        // but we can verify that the cache now contains a single entry.
        assertEquals(1, customCache.size());
    }
}
