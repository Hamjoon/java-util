package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// import java.lang.reflect.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class ReflectionUtils_getField_Test {

    /**
     * Cache for field look‑ups (including misses).
     */
//     private static volatile Map<FieldNameCacheKey, Field> FIELD_NAME_CACHE = new ConcurrentHashMap<>();

    /**
     * Key used for caching field look‑ups.
     */
    private static final class FieldNameCacheKey {

        private final Class<?> clazz;

        private final String fieldName;

        private final int hash;

        FieldNameCacheKey(Class<?> clazz, String fieldName) {
            this.clazz = clazz;
            this.fieldName = fieldName;
//             this.hash = Objects.hash(clazz, fieldName);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof FieldNameCacheKey))
                return false;
            FieldNameCacheKey that = (FieldNameCacheKey) o;
            return clazz.equals(that.clazz) && fieldName.equals(that.fieldName);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    /* --------------------------------------------------------------------- */
    static class SuperClass {

        protected double superField;

        // not used directly, just to ensure it is present
        private String hiddenSuper;
    }

    static class SubClass extends SuperClass {

        private int subField;

        public String publicField;
    }

    static class SimpleClass {

        public String publicField;

        private int privateField;
    }

    static class BaseClass {

        protected String protectedBaseField;

        private int baseField;
    }

    static class SubClassWithShadow extends BaseClass {

        // Shadow the field from BaseClass
        private String duplicateField;
    }

    interface InterfaceWithStaticField {

        String CONST_VALUE = "CONST";
    }

    static class SecureClass {

        public int anyField;
    }

    //     @BeforeAll
//     static void setupBeforeAll() {
//         // Ensure a fresh cache before the suite runs.
//         ReflectionUtils.setFieldCache(new HashMap<>());
//     }

    //     @BeforeEach
//     void beforeEach() {
//         // Reset the cache before each test to guarantee isolation.
//         ReflectionUtils.setFieldCache(new HashMap<>());
//     }

    //     @AfterAll
//     static void teardownAfterAll() {
//         // Clean up after all tests.
//         ReflectionUtils.setFieldCache(new HashMap<>());
//     }

    /**
     * Retrieves a specific field from a class by name, searching through the entire class hierarchy
     * (including super‑classes and interfaces). Results are cached for performance.
     *
     * @param c         The class to search for the field
     * @param fieldName The name of the field to find
     * @return The {@link Field} object if found, {@code null} otherwise
     * @throws IllegalArgumentException if {@code c} or {@code fieldName} is {@code null},
     *                                  or if {@code c} is a primitive or array type
     */
//     public static Field getField(Class<?> c, String fieldName) {
//         if (c == null)
//             throw new IllegalArgumentException("Class must not be null");
//         if (fieldName == null)
//             throw new IllegalArgumentException("Field name must not be null");
//         if (fieldName.isEmpty())
//             return null;
//         if (c.isPrimitive() || c.isArray())
//             throw new IllegalArgumentException("Primitive or array types are not supported");
//         FieldNameCacheKey key = new FieldNameCacheKey(c, fieldName);
//         // Return cached result (including a cached null)
//         if (FIELD_NAME_CACHE.containsKey(key))
//             return FIELD_NAME_CACHE.get(key);
//         Field result = null;
//         // 1️⃣  Walk the class hierarchy (class → super‑class → … → Object)
//         Class<?> search = c;
//         while (search != null && search != Object.class) {
//             try {
//                 result = search.getDeclaredField(fieldName);
//                 result.setAccessible(true);
//                 break;
//             } catch (NoSuchFieldException ignored) {
//                 // continue searching in the super‑class
//                 search = search.getSuperclass();
//             }
//         }
//         // 2️⃣  If not found yet, look at all interfaces the class (or any of its super‑classes)
//         //     implements.  This is needed for static fields declared in interfaces.
//         if (result == null) {
//             Set<Class<?>> visited = new HashSet<>();
//             Deque<Class<?>> queue = new ArrayDeque<>();
//             queue.add(c);
//             while (!queue.isEmpty()) {
//                 Class<?> cur = queue.poll();
//                 if (!visited.add(cur))
//                     continue;
//                 // examine interfaces of the current type
//                 for (Class<?> iface : cur.getInterfaces()) {
//                     try {
//                         Field f = iface.getDeclaredField(fieldName);
//                         f.setAccessible(true);
//                         result = f;
//                         break;
//                     } catch (NoSuchFieldException ignored) {
//                     }
//                     queue.add(iface);
//                 }
//                 // also walk up the super‑class chain (so interfaces of super‑classes are examined)
//                 Class<?> sup = cur.getSuperclass();
//                 if (sup != null)
//                     queue.add(sup);
//             }
//         }
//         // Cache the outcome (null if not found) and return
//         FIELD_NAME_CACHE.put(key, result);
//         return result;
//     }

    static Stream<Arguments> successfulRetrievalProvider() {
        return Stream.of(Arguments.of(SimpleClass.class, "publicField", SimpleClass.class), Arguments.of(SubClass.class, "protectedBaseField", BaseClass.class), Arguments.of(InterfaceWithStaticField.class, "CONST_VALUE", InterfaceWithStaticField.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getField_returnsFieldDeclaredInClass() throws Exception {
        Field f = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull(f, "Field should be found");
        assertEquals("subField", f.getName());
        assertEquals(SubClass.class, f.getDeclaringClass());
        SubClass instance = new SubClass();
        f.setAccessible(true);
        f.setInt(instance, 42);
        assertEquals(42, f.getInt(instance));
    }

    @Test
    void getField_returnsFieldDeclaredInSuperclass() throws Exception {
        Field f = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull(f, "Superclass field should be found");
        assertEquals("superField", f.getName());
        assertEquals(SuperClass.class, f.getDeclaringClass());
        SubClass instance = new SubClass();
        f.setAccessible(true);
        f.setDouble(instance, 3.14);
        assertEquals(3.14, f.getDouble(instance));
    }

    @Test
    void getField_returnsNullWhenFieldDoesNotExist() {
        Field f = ReflectionUtils.getField(SubClass.class, "nonExistent");
        assertNull(f, "Should return null for a missing field");
    }

    @Test
    void getField_throwsWhenClassIsNull() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(null, "anyName"), "Null class argument should cause IllegalArgumentException");
    }

    @Test
    void getField_throwsWhenFieldNameIsNull() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(SubClass.class, null), "Null fieldName argument should cause IllegalArgumentException");
    }

    @Test
    void getField_cachesResult() {
        Field first = ReflectionUtils.getField(SubClass.class, "publicField");
        assertNotNull(first);
        Field second = ReflectionUtils.getField(SubClass.class, "publicField");
        assertSame(first, second, "Subsequent calls should return the cached Field instance");
    }

    @Test
    void getField_returnsPublicFieldDeclaredInClass() {
        Field f = ReflectionUtils.getField(SimpleClass.class, "publicField");
        assertNotNull(f);
        assertEquals("publicField", f.getName());
        assertEquals(SimpleClass.class, f.getDeclaringClass());
    }

    @Test
    void getField_returnsPrivateFieldFromSuperclass() {
        Field f = ReflectionUtils.getField(SubClass.class, "baseField");
        assertNotNull(f);
        assertEquals("baseField", f.getName());
        assertEquals(BaseClass.class, f.getDeclaringClass());
    }

    @Test
    void getField_returnsStaticFieldFromInterface() {
        Field f = ReflectionUtils.getField(InterfaceWithStaticField.class, "CONST_VALUE");
        assertNotNull(f);
        assertEquals("CONST_VALUE", f.getName());
        assertEquals(InterfaceWithStaticField.class, f.getDeclaringClass());
    }

    @Test
    void getField_findsProtectedFieldInSuperclass() {
        Field f = ReflectionUtils.getField(SubClass.class, "protectedBaseField");
        assertNotNull(f);
        assertEquals("protectedBaseField", f.getName());
        assertEquals(BaseClass.class, f.getDeclaringClass());
    }

    @Test
    void getField_returnsNullForObjectClass() {
        Field f = ReflectionUtils.getField(Object.class, "anyField");
        assertNull(f);
    }

    @Test
    void getField_returnsSubclassShadowedField() {
        Field f = ReflectionUtils.getField(SubClassWithShadow.class, "duplicateField");
        assertNotNull(f);
        assertEquals("duplicateField", f.getName());
        assertEquals(SubClassWithShadow.class, f.getDeclaringClass(), "Shadowed field should be the one declared in the subclass");
    }

    @Test
    void getField_returnsNullForEmptyFieldName() {
        Field f = ReflectionUtils.getField(SimpleClass.class, "");
        assertNull(f, "Empty field name should result in a null return value");
    }

    @Test
    void getField_primitiveClassThrows() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(int.class, "VALUE"), "Primitive types do not have fields and should cause IllegalArgumentException");
    }

    @Test
    void getField_arrayClassThrows() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(String[].class, "length"), "Array classes do not expose declared fields via reflection");
    }

//     @Test
//     void getField_propagatesSecurityExceptionFromGetAllDeclaredFields() {
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // permissive
//             }
// 
//             @Override
//             public void checkMemberAccess(Class<?> clazz, int which) {
//                 if (clazz == SecureClass.class) {
//                     throw new SecurityException("Access denied to SecureClass");
//                 }
//             }
//         });
//         try {
//             assertThrows(SecurityException.class, () -> ReflectionUtils.getField(SecureClass.class, "anyField"), "SecurityException should be propagated when access is denied");
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}.{1}")
    @MethodSource("successfulRetrievalProvider")
    void getField_successfulRetrievalParameterized(Class<?> clazz, String fieldName, Class<?> expectedDeclaringClass) {
        Field f = ReflectionUtils.getField(clazz, fieldName);
        assertNotNull(f);
        assertEquals(fieldName, f.getName());
        assertEquals(expectedDeclaringClass, f.getDeclaringClass());
    }
}