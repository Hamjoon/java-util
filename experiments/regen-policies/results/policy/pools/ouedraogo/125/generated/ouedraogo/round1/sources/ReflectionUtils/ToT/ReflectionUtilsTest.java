package com.cedarsoftware.util;
import com.cedarsoftware.util.ReflectionUtils.ConstructorCacheKey;


import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ReflectionUtils}.
 *
 * The tests cover:
 * <ul>
 *   <li>Cache replacement via the {@code set*Cache} methods.</li>
 *   <li>Annotation lookup on classes and methods (including inheritance).</li>
 *   <li>Field lookup (including private/super‑class fields) and filtering.</li>
 *   <li>Method lookup (by name, by signature, by argument count) and selection strategy.</li>
 *   <li>Constructor lookup and accessibility handling.</li>
 *   <li>Utility methods such as {@code getClassName}, {@code call}, and {@code getClassNameFromByteCode}.</li>
 *   <li>Edge‑case handling (null arguments, overloaded methods, name collisions).</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects are created and the
 * library’s own caches are exercised directly.
 */
public class ReflectionUtilsTest {

    /* ----------------------------------------------------------------------
     *  Helper types used throughout the test suite
     * ---------------------------------------------------------------------- */

    /** Simple annotation for class‑level testing. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    private @interface ClassAnno { }

    /** Simple annotation for method‑level testing. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    private @interface MethodAnno { }

    /** Base class with a private field and annotated method. */
    @ClassAnno
    private static class Base {
        private String baseField = "base";

        @MethodAnno
        public void annotatedBaseMethod() { }

        private void privateBaseMethod() { }
    }

    /** Subclass that inherits from {@link Base}. */
    private static class Sub extends Base {
        private int subField = 42;

        // overloads the name “overloaded” with different visibility
        public void overloaded(String s) { }

        protected void overloaded(Integer i) { }

        // method with same name as in Base but different signature – used for getMethod(Object,…)
        public void annotatedBaseMethod(String dummy) { }
    }

    /** Class with a field name that collides with a superclass field. */
    private static class ParentWithCollision {
        int collide = 1;
    }

    private static class ChildWithCollision extends ParentWithCollision {
        String collide = "child";
    }

    /** Class with a private no‑arg constructor. */
    private static class PrivateCtor {
        private PrivateCtor() { }
    }

    /** Simple interface for method‑annotation inheritance test. */
    private interface AnnotatedInterface {
        @MethodAnno
        void interfaceMethod();
    }

    private static class ImplementsInterface implements AnnotatedInterface {
        public void interfaceMethod() { }
    }

    /* ----------------------------------------------------------------------
     *  Test fixtures
     * ---------------------------------------------------------------------- */

    private Map<Object, Method> originalMethodCache;
    private Map<Object, Collection<Field>> originalFieldsCache;
    private Map<Object, Field> originalFieldNameCache;
    private Map<Object, Annotation> originalClassAnnoCache;
    private Map<Object, Annotation> originalMethodAnnoCache;
    private Map<Object, Constructor<?>> originalConstructorCache;

    @Before
    public void captureOriginalCaches() {
        // Preserve the original caches so that tests are isolated.
        originalMethodCache = ReflectionUtils.METHOD_CACHE;
        originalFieldsCache = ReflectionUtils.FIELDS_CACHE;
        originalFieldNameCache = ReflectionUtils.FIELD_NAME_CACHE;
        originalClassAnnoCache = ReflectionUtils.CLASS_ANNOTATION_CACHE;
        originalMethodAnnoCache = ReflectionUtils.METHOD_ANNOTATION_CACHE;
        originalConstructorCache = ReflectionUtils.CONSTRUCTOR_CACHE;
    }

    @After
    public void restoreOriginalCaches() {
        // Restore the original caches – they are volatile static fields.
        ReflectionUtils.setMethodCache(originalMethodCache);
        ReflectionUtils.setClassFieldsCache(originalFieldsCache);
        ReflectionUtils.setFieldCache(originalFieldNameCache);
        ReflectionUtils.setClassAnnotationCache(originalClassAnnoCache);
        ReflectionUtils.setMethodAnnotationCache(originalMethodAnnoCache);
        ReflectionUtils.setConstructorCache(originalConstructorCache);
    }

    /* ----------------------------------------------------------------------
     *  Cache replacement tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetMethodCacheReplacesCacheAndIsUsed() throws Exception {
        Map<Object, Method> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodCache(custom);

        // Trigger a cache entry
        Method m = ReflectionUtils.getMethod(Base.class, "annotatedBaseMethod");
        assertNotNull(m);
        assertSame(custom, ReflectionUtils.METHOD_CACHE);
        assertTrue(custom.containsKey(new ReflectionUtils.MethodCacheKey(Base.class, "annotatedBaseMethod")));
    }

    @Test
    public void testSetFieldCacheReplacesCacheAndIsUsed() {
        Map<Object, Field> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setFieldCache(custom);

        Field f = ReflectionUtils.getField(Sub.class, "subField");
        assertNotNull(f);
        assertSame(custom, ReflectionUtils.FIELD_NAME_CACHE);
        assertTrue(custom.containsKey(new ReflectionUtils.FieldNameCacheKey(Sub.class, "subField")));
    }

    @Test
    public void testSetClassFieldsCacheReplacesCache() {
        Map<Object, Collection<Field>> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setClassFieldsCache(custom);

        List<Field> fields = ReflectionUtils.getDeclaredFields(Base.class);
        assertNotNull(fields);
        assertSame(custom, ReflectionUtils.FIELDS_CACHE);
    }

    @Test
    public void testSetAnnotationCachesReplaceAndAreUsed() {
        Map<Object, Annotation> classAnnoCache = new ConcurrentHashMap<>();
        Map<Object, Annotation> methodAnnoCache = new ConcurrentHashMap<>();
        ReflectionUtils.setClassAnnotationCache(classAnnoCache);
        ReflectionUtils.setMethodAnnotationCache(methodAnnoCache);

        // class annotation
        ClassAnno ca = ReflectionUtils.getClassAnnotation(Base.class, ClassAnno.class);
        assertNotNull(ca);
        assertSame(classAnnoCache, ReflectionUtils.CLASS_ANNOTATION_CACHE);
        assertTrue(classAnnoCache.containsKey(
                new ReflectionUtils.ClassAnnotationCacheKey(Base.class, ClassAnno.class)));

        // method annotation
        Method m = Base.class.getDeclaredMethod("annotatedBaseMethod");
        MethodAnno ma = ReflectionUtils.getMethodAnnotation(m, MethodAnno.class);
        assertNotNull(ma);
        assertSame(methodAnnoCache, ReflectionUtils.METHOD_ANNOTATION_CACHE);
        assertTrue(methodAnnoCache.containsKey(
                new ReflectionUtils.MethodAnnotationCacheKey(m, MethodAnno.class)));
    }

    /* ----------------------------------------------------------------------
     *  Class annotation lookup tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetClassAnnotationFindsOnSuperclass() {
        // Sub does not have the annotation directly, but Base does.
        ClassAnno anno = ReflectionUtils.getClassAnnotation(Sub.class, ClassAnno.class);
        assertNotNull(anno);
        assertEquals(ClassAnno.class, anno.annotationType());

        // Verify caching – second call returns the same instance
        ClassAnno cached = ReflectionUtils.getClassAnnotation(Sub.class, ClassAnno.class);
        assertSame(anno, cached);
    }

    @Test
    public void testGetClassAnnotationHandlesNullClassGracefully() {
        // According to Javadoc, null class returns null (no exception)
        assertNull(ReflectionUtils.getClassAnnotation(null, ClassAnno.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassAnnotationRejectsNullAnnotationClass() {
        ReflectionUtils.getClassAnnotation(Base.class, null);
    }

    /* ----------------------------------------------------------------------
     *  Method annotation lookup tests (including interface inheritance)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetMethodAnnotationFindsOnSuperClassMethod() throws Exception {
        Method m = Sub.class.getDeclaredMethod("annotatedBaseMethod", String.class);
        // The annotation is on Base.annotatedBaseMethod()
        MethodAnno anno = ReflectionUtils.getMethodAnnotation(m, MethodAnno.class);
        assertNotNull(anno);
    }

    @Test
    public void testGetMethodAnnotationFindsOnInterface() throws Exception {
        Method ifaceMethod = AnnotatedInterface.class.getMethod("interfaceMethod");
        MethodAnno anno = ReflectionUtils.getMethodAnnotation(ifaceMethod, MethodAnno.class);
        assertNotNull(anno);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationRejectsNullMethod() {
        ReflectionUtils.getMethodAnnotation(null, MethodAnno.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationRejectsNullAnnoClass() throws Exception {
        Method m = Base.class.getDeclaredMethod("annotatedBaseMethod");
        ReflectionUtils.getMethodAnnotation(m, null);
    }

    /* ----------------------------------------------------------------------
     *  Field lookup tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetFieldFindsPrivateSuperFieldAndMakesItAccessible() throws Exception {
        Field f = ReflectionUtils.getField(Sub.class, "baseField");
        assertNotNull(f);
        assertEquals("baseField", f.getName());
        assertTrue(f.isAccessible() || f.canAccess(new Sub()));
        // Verify we can read the value via reflection
        Sub instance = new Sub();
        assertEquals("base", f.get(instance));
    }

    @Test
    public void testGetFieldReturnsNullWhenFieldDoesNotExist() {
        assertNull(ReflectionUtils.getField(Sub.class, "nonExistent"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldRejectsNullClass() {
        ReflectionUtils.getField(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldRejectsNullFieldName() {
        ReflectionUtils.getField(Sub.class, null);
    }

    @Test
    public void testGetDeclaredFieldsWithCustomFilter() {
        // Filter to include only fields of type int
        List<Field> intFields = ReflectionUtils.getDeclaredFields(Sub.class,
                f -> f.getType() == int.class);
        assertThat(intFields, hasSize(1));
        assertEquals("subField", intFields.get(0).getName());
    }

    @Test
    public void testGetAllDeclaredFieldsIncludesSuperClassFields() {
        List<Field> all = ReflectionUtils.getAllDeclaredFields(Sub.class);
        // Expect at least baseField, subField, and the private method fields
        Set<String> names = new HashSet<>();
        for (Field f : all) names.add(f.getName());

        assertTrue(names.contains("baseField"));
        assertTrue(names.contains("subField"));
    }

    @Test
    public void testGetAllDeclaredFieldsMapHandlesNameCollision() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ChildWithCollision.class);
        // Two fields named "collide": one from parent (int) and one from child (String)
        assertEquals(2, map.size());

        // Simple name should map to child's field (most specific)
        Field childField = map.get("collide");
        assertNotNull(childField);
        assertEquals(String.class, childField.getType());

        // Fully qualified name for parent
        Field parentField = map.get(ParentWithCollision.class.getName() + ".collide");
        assertNotNull(parentField);
        assertEquals(int.class, parentField.getType());
    }

    /* ----------------------------------------------------------------------
     *  Constructor lookup tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConstructorFindsPrivateConstructorAndMakesItAccessible() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class);
        assertNotNull(ctor);
        assertTrue(Modifier.isPrivate(ctor.getModifiers()));
        assertTrue(ctor.isAccessible() || ctor.canAccess(null));
    }

    @Test
    public void testGetAllConstructorsCachesEachConstructor() {
        Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(PrivateCtor.class);
        assertEquals(1, ctors.length);
        // The cache should now contain the same instance
        ConstructorCacheKey key = new ReflectionUtils.ConstructorCacheKey(PrivateCtor.class);
        assertSame(ctors[0], ReflectionUtils.CONSTRUCTOR_CACHE.get(key));
    }

    /* ----------------------------------------------------------------------
     *  Method lookup tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetMethodFindsPublicMethod() {
        Method m = ReflectionUtils.getMethod(Base.class, "annotatedBaseMethod");
        assertNotNull(m);
        assertEquals("annotatedBaseMethod", m.getName());
        assertTrue(Modifier.isPublic(m.getModifiers()));
    }

    @Test
    public void testGetMethodFindsPrivateMethodAndMakesItAccessible() {
        Method m = ReflectionUtils.getMethod(Base.class, "privateBaseMethod");
        assertNotNull(m);
        assertEquals("privateBaseMethod", m.getName());
        assertTrue(m.isAccessible() || m.canAccess(new Base()));
    }

    @Test
    public void testGetMethodByArgumentCountSelectsBestCandidate() {
        // Sub has two overloads named "overloaded": public(String) and protected(Integer)
        Method m = ReflectionUtils.getMethod(new Sub(), "overloaded", 1);
        assertNotNull(m);
        // Preference: non‑synthetic, most accessible => public(String)
        assertEquals(String.class, m.getParameterTypes()[0]);
        assertTrue(Modifier.isPublic(m.getModifiers()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgumentCountThrowsWhenNotFound() {
        ReflectionUtils.getMethod(new Sub(), "doesNotExist", 0);
    }

    @Test
    public void testGetNonOverloadedMethodFindsUniqueMethod() {
        Method m = ReflectionUtils.getNonOverloadedMethod(Base.class, "annotatedBaseMethod");
        assertNotNull(m);
        assertEquals("annotatedBaseMethod", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodDetectsOverload() {
        // Base does not have overloads, but Sub does have overloaded methods named "overloaded"
        ReflectionUtils.getNonOverloadedMethod(Sub.class, "overloaded");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodRejectsNullClass() {
        ReflectionUtils.getNonOverloadedMethod(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodRejectsBlankName() {
        ReflectionUtils.getNonOverloadedMethod(Base.class, "   ");
    }

    /* ----------------------------------------------------------------------
     *  call(...) utility tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testCallWithMethodInvokesSuccessfully() throws Exception {
        Method m = Base.class.getDeclaredMethod("annotatedBaseMethod");
        Object result = ReflectionUtils.call(new Base(), m);
        assertNull(result); // void method returns null
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallRejectsNullMethod() {
        ReflectionUtils.call(new Base(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallRejectsNullInstance() throws Exception {
        Method m = Base.class.getDeclaredMethod("annotatedBaseMethod");
        ReflectionUtils.call(null, m);
    }

    @Test
    public void testCallWrapsInvocationTargetException() {
        // Create a method that throws a checked exception
        class Thrower {
            void explode() throws IOException {
                throw new IOException("boom");
            }
        }
        Thrower t = new Thrower();
        Method explode;
        try {
            explode = Thrower.class.getDeclaredMethod("explode");
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }

        try {
            ReflectionUtils.call(t, explode);
            fail("Expected RuntimeException wrapping IOException");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }

    @Test
    public void testCallByNameInvokesMethodAndHandlesMissingMethod() {
        Sub instance = new Sub();
        // Successful call
        Object result = ReflectionUtils.call(instance, "overloaded", "test");
        assertNull(result);

        // Missing method should produce IllegalArgumentException from getMethod(...)
        try {
            ReflectionUtils.call(instance, "nonexistent", "arg");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Method"));
        }
    }

    /* ----------------------------------------------------------------------
     *  getClassName utility tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetClassNameHandlesNull() {
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    @Test
    public void testGetClassNameReturnsCorrectName() {
        assertEquals(Sub.class.getName(), ReflectionUtils.getClassName(new Sub()));
    }

    /* ----------------------------------------------------------------------
     *  getClassNameFromByteCode tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetClassNameFromByteCodeParsesOwnClassCorrectly() throws Exception {
        // Load the .class bytes of an inner test class
        String resourcePath = ReflectionUtilsTest.class.getName().replace('.', '/') + "$ChildWithCollision.class";
        byte[] bytes = ReflectionUtilsTest.class.getClassLoader()
                .getResourceAsStream(resourcePath)
                .readAllBytes();

        String className = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(ChildWithCollision.class.getName(), className);
    }

    @Test(expected = IOException.class)
    public void testGetClassNameFromByteCodePropagatesIOError() throws Exception {
        // Pass an empty array – DataInputStream will throw EOFException (a subclass of IOException)
        ReflectionUtils.getClassNameFromByteCode(new byte[0]);
    }

    @Test
    public void testGetClassNameFromByteCodeDetectsBadConstantPoolTag() throws Exception {
        // Create a minimal but malformed class file with an illegal constant pool tag 0xFF.
        // Magic number + minor + major + constant_pool_count (2) + bad tag (0xFF)
        byte[] malformed = new byte[] {
                0xCA, 0xFE, 0xBA, 0xBE, // magic
                0x00, 0x00, // minor
                0x00, 0x34, // major (Java 52)
                0x00, 0x02, // constant_pool_count = 2 (one entry)
                (byte)0xFF // illegal tag
        };
        try {
            ReflectionUtils.getClassNameFromByteCode(malformed);
            fail("Expected IllegalStateException due to unknown constant pool tag");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Unrecognized constant pool tag"));
        }
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case tests for internal helpers
     * ---------------------------------------------------------------------- */

    @Test
    public void testMakeParamKeyProducesExpectedString() throws Exception {
        // Use reflection to invoke the private static method
        Method mk = ReflectionUtils.class.getDeclaredMethod("makeParamKey", Class[].class);
        mk.setAccessible(true);
        String key = (String) mk.invoke(null, (Object) new Class<?>[] { String.class, int.class });
        assertEquals(":String|int", key);
    }

    @Test
    public void testFieldsCacheKeyEqualityUsesIdentityForPredicate() {
        Predicate<Field> p1 = f -> true;
        Predicate<Field> p2 = f -> true; // different instance, same logic

        ReflectionUtils.FieldsCacheKey key1 = new ReflectionUtils.FieldsCacheKey(Sub.class, p1, false);
        ReflectionUtils.FieldsCacheKey key2 = new ReflectionUtils.FieldsCacheKey(Sub.class, p1, false);
        ReflectionUtils.FieldsCacheKey key3 = new ReflectionUtils.FieldsCacheKey(Sub.class, p2, false);

        assertEquals(key1, key2);
        assertNotEquals(key1, key3); // identity, not equals()
    }

    @Test
    public void testMethodCacheKeyHashCodeIsConsistent() {
        ReflectionUtils.MethodCacheKey k1 = new ReflectionUtils.MethodCacheKey(Base.class, "annotatedBaseMethod");
        ReflectionUtils.MethodCacheKey k2 = new ReflectionUtils.MethodCacheKey(Base.class, "annotatedBaseMethod");
        assertEquals(k1, k2);
        assertEquals(k1.hashCode(), k2.hashCode());
    }

    @Test
    public void testConstructorCacheKeyEqualityAndHash() {
        ReflectionUtils.ConstructorCacheKey k1 = new ReflectionUtils.ConstructorCacheKey(PrivateCtor.class);
        ReflectionUtils.ConstructorCacheKey k2 = new ReflectionUtils.ConstructorCacheKey(PrivateCtor.class);
        assertEquals(k1, k2);
        assertEquals(k1.hashCode(), k2.hashCode());
    }

    @Test
    public void testClassAnnotationCacheKeyEqualityAndHash() {
        ReflectionUtils.ClassAnnotationCacheKey k1 = new ReflectionUtils.ClassAnnotationCacheKey(Base.class, ClassAnno.class);
        ReflectionUtils.ClassAnnotationCacheKey k2 = new ReflectionUtils.ClassAnnotationCacheKey(Base.class, ClassAnno.class);
        assertEquals(k1, k2);
        assertEquals(k1.hashCode(), k2.hashCode());
    }

    @Test
    public void testMethodAnnotationCacheKeyEqualityAndHash() throws Exception {
        Method m = Base.class.getDeclaredMethod("annotatedBaseMethod");
        ReflectionUtils.MethodAnnotationCacheKey k1 = new ReflectionUtils.MethodAnnotationCacheKey(m, MethodAnno.class);
        ReflectionUtils.MethodAnnotationCacheKey k2 = new ReflectionUtils.MethodAnnotationCacheKey(m, MethodAnno.class);
        assertEquals(k1, k2);
        assertEquals(k1.hashCode(), k2.hashCode());
    }
}
