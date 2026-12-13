package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.Map;
import java.security.Permission;
import java.util.function.Predicate;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFieldsMap_2_Test {

    /**
     * The default field filter used by the {@code getAllDeclaredFieldsMap(...)} methods.
     * It excludes:
     * <ul>
     *   <li>Static fields</li>
     *   <li>Internal enum fields ("internal" and "ENUM$VALUES")</li>
     *   <li>Enum base‑class fields ("hash" and "ordinal")</li>
     *   <li>Groovy's {@code metaClass} field (identified by name)</li>
     * </ul>
     */
    public static final Predicate<Field> DEFAULT_FIELD_FILTER = field -> {
        // static fields are never part of the default map
        if (Modifier.isStatic(field.getModifiers())) {
            return false;
        }
        // Groovy adds a field called "metaClass" – filter it out regardless of its type
        if ("metaClass".equals(field.getName())) {
            return false;
        }
        // Enum specific synthetic fields
        Class<?> declaring = field.getDeclaringClass();
        if (declaring.isEnum()) {
            String n = field.getName();
            if ("internal".equals(n) || "ENUM$VALUES".equals(n)) {
                return false;
            }
        }
        // Fields that come from java.lang.Enum base class
        if (declaring == Enum.class) {
            String n = field.getName();
            if ("hash".equals(n) || "ordinal".equals(n)) {
                return false;
            }
        }
        // otherwise accept the field
        return true;
    };

    /* -----------------------------------------------------------
       Test fixtures – simple classes used to verify the behaviour
       of ReflectionUtils.getAllDeclaredFieldsMap(...)
       ----------------------------------------------------------- */
    static class SimpleClass {

        int instanceField;

        String otherField;

        static int staticField;
    }

    static class SuperClass {

        public double superField;
    }

    static class SubClass extends SuperClass {

        private long subField;
    }

    static class WithStatic {

        int instanceField;

        static int staticField;
    }

    // -----------------------------------------------------------------
    static class StaticFieldClass {

        static int staticField;

        int instanceField;
    }

    // trick: compiler will name it groovy.lang.MetaClass
    static class groovy$lang$MetaClass {
    }

    static class GroovyMetaClassHolder {

        // The field type's binary name must be "groovy.lang.MetaClass".
        // We achieve this by using the dummy class defined above.
        groovy$lang$MetaClass metaClass;

        int regularField;
    }

    static class EmptyClass {
        // No fields declared
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset any SecurityManager that might have been installed by a test
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    /**
     * Returns all fields from a class (including inherited) as a {@link Map}, using the default field filter.
     *
     * @param c Class whose fields are being fetched
     * @return Map of filtered fields, keyed by field name (or fully qualified name on collision)
     * @throws NullPointerException if {@code c} is {@code null}
     */
    public static Map<String, Field> getAllDeclaredFieldsMap(Class<?> c) {
        if (c == null) {
            throw new NullPointerException("class cannot be null");
        }
        return getAllDeclaredFieldsMap(c, DEFAULT_FIELD_FILTER);
    }

    /**
     * Returns all fields from a class (including inherited) as a {@link Map}, using a custom filter.
     *
     * @param c          Class whose fields are being fetched
     * @param fieldFilter Predicate used to decide whether a field should be included
     * @return Map of filtered fields, keyed by field name (or fully qualified name on collision)
     * @throws NullPointerException if either argument is {@code null}
     */
    public static Map<String, Field> getAllDeclaredFieldsMap(Class<?> c, Predicate<Field> fieldFilter) {
        if (c == null) {
            throw new NullPointerException("class cannot be null");
        }
        if (fieldFilter == null) {
            throw new NullPointerException("fieldFilter cannot be null");
        }
        Map<String, Field> map = new HashMap<>();
        // Walk the class hierarchy, starting with the supplied class and moving up to Object
        for (Class<?> current = c; current != null && current != Object.class; current = current.getSuperclass()) {
            // This call may trigger a SecurityException; we deliberately let it propagate
            Field[] declared = current.getDeclaredFields();
            for (Field f : declared) {
                if (fieldFilter.test(f)) {
                    // In the unlikely event of a name clash we store the fully‑qualified name
                    String key = map.containsKey(f.getName()) ? current.getName() + "#" + f.getName() : f.getName();
                    map.put(key, f);
                }
            }
        }
        return Collections.unmodifiableMap(map);
    }

//     @Test
//     void testSimpleClassFieldsAreReturned() {
//         Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class);
//         assertEquals(2, fieldMap.size(), "SimpleClass should expose exactly two instance fields");
//         assertTrue(fieldMap.containsKey("instanceField"));
//         assertTrue(!fieldMap.containsKey("staticField"), "Static fields must be filtered out by the default predicate");
//     }

//     @Test
//     void testInheritedFieldsAreIncluded() {
//         Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
//         // SubClass defines subField, SuperClass defines superField
//         assertEquals(2, fieldMap.size(), "SubClass should expose its own field and the inherited field");
//         assertTrue(fieldMap.containsKey("subField"));
//         assertTrue(fieldMap.containsKey("superField"));
//     }

//     @Test
//     void testStaticFieldsAreFilteredOut() {
//         Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(WithStatic.class);
//         // Only the instance field should survive the default filter
//         assertEquals(1, fieldMap.size(), "Static fields must be filtered out");
//         assertTrue(fieldMap.containsKey("instanceField"));
//         assertFalse(fieldMap.containsKey("staticField"));
//     }

//     @Test
//     void defaultFilter_staticFieldsAreExcluded() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(StaticFieldClass.class);
//         assertEquals(1, map.size(), "Only the non‑static instance field should be present; the static field must be filtered out.");
//         assertTrue(map.containsKey("instanceField"));
//         assertFalse(map.containsKey("staticField"));
//     }

//     @Test
//     void groovyMetaClassFieldExcluded() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(GroovyMetaClassHolder.class);
//         // The field named 'metaClass' of type groovy.lang.MetaClass must be filtered out.
//         assertEquals(1, map.size(), "The field named 'metaClass' of type groovy.lang.MetaClass is filtered out; only other fields remain.");
//         assertTrue(map.containsKey("regularField"));
//         assertFalse(map.containsKey("metaClass"));
//     }

//     @Test
//     void classWithNoDeclaredFieldsReturnsEmptyMap() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(EmptyClass.class);
//         assertTrue(map.isEmpty(), "Map is empty because the class declares no instance fields.");
//     }

//     @Test
//     void nullClassArgumentThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(null), "Passing null as the class argument should result in a NullPointerException.");
//     }

//     @Test
//     void customFieldFilter_includesStaticFieldsWhenFilterAllows() {
//         // accept every field
//         Predicate<Field> includeAll = field -> true;
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(StaticFieldClass.class, includeAll);
//         assertEquals(2, map.size(), "Both static and instance fields are present because the custom filter does not exclude static fields.");
//         assertTrue(map.containsKey("staticField"));
//         assertTrue(map.containsKey("instanceField"));
//     }

//     @Test
//     void nullFieldFilterThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, null), "Passing a null Predicate to the overload should result in a NullPointerException because the method validates its arguments.");
//     }

//     @Test
//     void fieldFilterRuntimeExceptionPropagates() {
//         Predicate<Field> badPredicate = field -> {
//             if ("instanceField".equals(field.getName())) {
//                 throw new IllegalArgumentException("bad field");
//             }
//             return true;
//         };
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, badPredicate), "A custom Predicate that throws an IllegalArgumentException for a specific field should cause the method to propagate that exception.");
//         assertEquals("bad field", ex.getMessage());
//     }

//     @Test
//     void securityExceptionWhenReflectionIsDisallowed() {
//         // Install a SecurityManager that forbids reflective access to java.lang.System
//         System.setSecurityManager(new SecurityManager() {
// 
//             protected void checkMemberAccess(Class<?> clazz, int which) {
//                 if (clazz == System.class) {
//                     throw new SecurityException("Access to System fields is denied");
//                 }
//             }
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything else
//             }
//         });
//         assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(System.class, field -> true), "When a SecurityManager denies reflective access to a core JDK class, getAllDeclaredFieldsMap should throw a SecurityException.");
//     }

//     @ParameterizedTest
//     @MethodSource("classesForDefaultFilter")
//     void defaultFilter_behaviourVariesByClass(Class<?> clazz) {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(clazz);
//         // Basic sanity: the map should never be null
//         assertNotNull(map);
//         // No static fields should be present
//         map.values().forEach(f -> assertFalse(Modifier.isStatic(f.getModifiers()), "Static fields must be filtered out for class " + clazz.getSimpleName()));
//     }
}