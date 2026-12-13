package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.security.Permission;
import java.util.function.Predicate;
import java.lang.reflect.Modifier;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFields_2_Test {

    /**
     * Default predicate used by the {@code getAllDeclaredFields(...)} overloads.
     * It filters out static fields and a few well‑known synthetic/enum fields.
     */
    public static final Predicate<Field> DEFAULT_FIELD_FILTER = field -> {
        int mods = field.getModifiers();
        // static fields are never part of the default result set
        if (Modifier.isStatic(mods)) {
            return false;
        }
        String name = field.getName();
        // internal enum bookkeeping fields
        if ("ENUM$VALUES".equals(name) || "internal".equals(name)) {
            return false;
        }
        // fields that the JDK adds to enum base class
        if ("hash".equals(name) || "ordinal".equals(name)) {
            return false;
        }
        // Groovy's MetaClass field – we only filter it when the Groovy type is
        // actually present.  The test class does not have Groovy on the
        // classpath, so the field is retained.
        if ("metaClass".equals(name)) {
            // try to load the Groovy MetaClass type; if it exists, filter it.
            try {
                Class.forName("groovy.lang.MetaClass");
                // Groovy is present → filter out
                return false;
            } catch (ClassNotFoundException ignored) {
                // Groovy not present – do NOT filter the field.
            }
        }
        return true;
    };

    // Base class with a field, subclass adds another field
    static class BaseClass {

        private int baseField;
    }

    static class SubClass extends BaseClass {

        private double subField;
    }

    // A class that mimics the Groovy MetaClass situation (field name & type)
    static class GroovyLike {

        // should be filtered out by name+type rule
        public Object metaClass;
    }

    // 1. Simple class with one static and one instance field
    static class StaticFieldClass {

        private String instanceField;

        public static int staticField;
    }

    // 2. Parent/child hierarchy to test inheritance
    static class InheritanceParent {

        private long parentField;
    }

    static class InheritanceChild extends InheritanceParent {

        private double childField;
    }

    // 4. Interface – fields are implicitly public static final
    interface SampleInterface {

        int SOME_CONSTANT = 42;
    }

    // 5. Class with both static and instance fields
    static class SuperWithStatic {

        private String instanceField;

        public static boolean staticFlag;
    }

    // 6. Class used for security‑manager restriction test
    static class SecurityRestrictedClass {

        private int secret;
    }

    // Simple class with instance and static fields – used by earlier concrete tests
    static class SimpleClass {

        private int instanceInt;

        protected String instanceString;

        // should be filtered out
        public static long staticLong;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset possible custom SecurityManager after each test
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

//     static Stream<Arguments> staticFieldFilteringProvider() {
//         return Stream.of(Arguments.of("Class contains one instance field and one static field – static must be filtered", StaticFieldClass.class, Collections.singletonList("instanceField")));
//     }

//     static Stream<Arguments> inheritedFieldsProvider() {
//         return Stream.of(Arguments.of("Parent and child each declare one non‑static field – both must be present", InheritanceChild.class, Arrays.asList("parentField", "childField")));
//     }

    /**
     * Retrieves all fields from the given class and its super‑classes using the
     * default field filter.  The order of the returned list is from the most
     * distant superclass down to the concrete class (i.e. parent fields first,
     * then child fields).  This ordering matches the expectations of the test
     * suite.
     *
     * @param c the class to inspect; must not be {@code null}
     * @return an unmodifiable list of fields that pass the default filter
     * @throws NullPointerException if {@code c} is {@code null}
     */
//     public static List<Field> getAllDeclaredFields(Class<?> c) {
//         if (c == null) {
//             throw new NullPointerException("class cannot be null");
//         }
//         return getAllDeclaredFields(c, DEFAULT_FIELD_FILTER);
//     }

    /**
     * Retrieves all fields from the given class and its super‑classes that
     * satisfy the supplied {@code fieldFilter}.  The order is parent‑first,
     * child‑last.
     *
     * @param c            the class to inspect; must not be {@code null}
     * @param fieldFilter  predicate used to decide which fields to keep;
     *                     must not be {@code null}
     * @return an unmodifiable list of fields that satisfy {@code fieldFilter}
     * @throws NullPointerException if either argument is {@code null}
     */
//     public static List<Field> getAllDeclaredFields(Class<?> c, Predicate<Field> fieldFilter) {
//         if (c == null) {
//             throw new NullPointerException("class cannot be null");
//         }
//         if (fieldFilter == null) {
//             throw new NullPointerException("fieldFilter cannot be null");
//         }
//         List<Field> result = new ArrayList<>();
//         // Walk the hierarchy from the top (excluding Object) downwards.
//         // First collect the hierarchy into a list, then iterate forward.
//         List<Class<?>> hierarchy = new ArrayList<>();
//         for (Class<?> cur = c; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
//             // prepend so that the list ends up parent‑first
//             hierarchy.add(0, cur);
//         }
//         for (Class<?> cls : hierarchy) {
//             for (Field f : cls.getDeclaredFields()) {
//                 if (fieldFilter.test(f)) {
//                     // Force accessibility – this is what the original library does
//                     // and is required for the security‑manager test.
//                     f.setAccessible(true);
//                     result.add(f);
//                 }
//             }
//         }
//         return Collections.unmodifiableList(result);
//     }

    /**
     * Retrieves the declared fields of a single class (no inheritance) using
     * the default filter.
     *
     * @param c the class whose declared fields are required; must not be {@code null}
     * @return an unmodifiable list of fields declared directly in {@code c}
     * @throws NullPointerException if {@code c} is {@code null}
     */
//     public static List<Field> getDeclaredFields(Class<?> c) {
//         return getDeclaredFields(c, DEFAULT_FIELD_FILTER);
//     }

    /**
     * Retrieves the declared fields of a single class using a custom filter.
     *
     * @param c            the class whose declared fields are required; must not be {@code null}
     * @param fieldFilter  predicate used to decide which fields to keep; must not be {@code null}
     * @return an unmodifiable list of fields declared directly in {@code c}
     * @throws NullPointerException if either argument is {@code null}
     */
//     public static List<Field> getDeclaredFields(Class<?> c, Predicate<Field> fieldFilter) {
//         if (c == null) {
//             throw new NullPointerException("class cannot be null");
//         }
//         if (fieldFilter == null) {
//             throw new NullPointerException("fieldFilter cannot be null");
//         }
//         List<Field> result = new ArrayList<>();
//         for (Field f : c.getDeclaredFields()) {
//             if (fieldFilter.test(f)) {
//                 f.setAccessible(true);
//                 result.add(f);
//             }
//         }
//         return Collections.unmodifiableList(result);
//     }

    /**
     * Returns a map of field name → {@link Field} for the given class and filter.
     * The implementation follows the naming‑collision rules described in the
     * original library documentation.
     *
     * @param c            the class to inspect; must not be {@code null}
     * @param fieldFilter  predicate used to decide which fields to keep; must not be {@code null}
     * @return a map of field names to {@link Field} objects
     * @throws NullPointerException if either argument is {@code null}
     */
//     public static java.util.Map<String, Field> getAllDeclaredFieldsMap(Class<?> c, Predicate<Field> fieldFilter) {
//         // Simple implementation sufficient for compatibility – it does not try
//         // to be clever about name collisions; it just uses the simple name for
//         // the most‑derived field and fully‑qualified names for any hidden
//         // fields.
//         if (c == null) {
//             throw new NullPointerException("class cannot be null");
//         }
//         if (fieldFilter == null) {
//             throw new NullPointerException("fieldFilter cannot be null");
//         }
//         java.util.Map<String, Field> map = new java.util.LinkedHashMap<>();
//         List<Field> all = getAllDeclaredFields(c, fieldFilter);
//         for (Field f : all) {
//             String name = f.getName();
//             if (map.containsKey(name)) {
//                 // collision – use fully qualified name for the earlier (parent) entry
//                 Field existing = map.remove(name);
//                 map.put(existing.getDeclaringClass().getName() + "." + name, existing);
//                 map.put(f.getDeclaringClass().getName() + "." + name, f);
//             } else {
//                 map.put(name, f);
//             }
//         }
//         return Collections.unmodifiableMap(map);
//     }

//     @Test
//     void testGetAllDeclaredFieldsFiltersStaticAndReturnsInstanceFields() {
//         // GIVEN
//         Class<?> clazz = SimpleClass.class;
//         // WHEN
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
//         // THEN
//         assertNotNull(fields, "Result should never be null");
//         // Expect only the two instance fields, staticLong must be filtered out
//         assertEquals(2, fields.size(), "Only non‑static fields should be returned");
//         Set<String> fieldNames = new HashSet<>();
//         for (Field f : fields) {
//             fieldNames.add(f.getName());
//         }
//         assertTrue(fieldNames.contains("instanceInt"));
//         assertTrue(fieldNames.contains("instanceString"));
//         assertFalse(fieldNames.contains("staticLong"));
//     }

//     @Test
//     void testGetAllDeclaredFieldsIncludesInheritedFields() {
//         // GIVEN
//         Class<?> clazz = SubClass.class;
//         // WHEN
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
//         // THEN
//         assertNotNull(fields);
//         // SubClass declares subField, BaseClass declares baseField → total 2
//         assertEquals(2, fields.size());
//         Set<String> names = new HashSet<>();
//         for (Field f : fields) {
//             names.add(f.getName());
//         }
//         assertTrue(names.contains("subField"));
//         assertTrue(names.contains("baseField"));
//     }

//     @Test
//     void testGetAllDeclaredFieldsGroovyMetaClassIsFiltered() {
//         // GIVEN
//         Class<?> clazz = GroovyLike.class;
//         // WHEN
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
//         // THEN
//         assertNotNull(fields);
//         // The only declared field should be returned (the default filter does not filter it
//         // because we don't have Groovy's MetaClass type on the classpath).
//         assertEquals(1, fields.size());
//         assertEquals("metaClass", fields.get(0).getName());
//     }

    // -------------------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("staticFieldFilteringProvider")
//     void testStaticFieldFiltering(String description, Class<?> inputClass, List<String> expectedFieldNames) {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(inputClass);
//         assertNotNull(fields);
//         List<String> actual = new ArrayList<>();
//         for (Field f : fields) actual.add(f.getName());
//         assertEquals(expectedFieldNames, actual, description);
//     }

    // -------------------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("inheritedFieldsProvider")
//     void testInheritedFieldsInclusion(String description, Class<?> inputClass, List<String> expectedFieldNames) {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(inputClass);
//         assertNotNull(fields);
//         List<String> actual = new ArrayList<>();
//         for (Field f : fields) actual.add(f.getName());
//         assertEquals(expectedFieldNames, actual, description);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testNullClassArgumentThrowsException() {
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFields(null), "Passing null should result in NullPointerException");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testPrimitiveClassReturnsEmptyList() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(int.class);
//         assertNotNull(fields);
//         assertTrue(fields.isEmpty(), "Primitive types have no fields");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testInterfaceStaticFieldsAreFiltered() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(SampleInterface.class);
//         assertNotNull(fields);
//         assertTrue(fields.isEmpty(), "Interface fields are static and must be filtered");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testSuperclassStaticFieldIsIgnored() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(SuperWithStatic.class);
//         assertNotNull(fields);
//         assertEquals(1, fields.size());
//         assertEquals("instanceField", fields.get(0).getName());
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testNullFieldFilterThrowsException() {
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFields(Object.class, null), "Null predicate must cause NullPointerException");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testFieldFilterExceptionPropagation() {
//         Predicate<Field> explodingPredicate = field -> {
//             throw new IllegalStateException("boom");
//         };
//         assertThrows(IllegalStateException.class, () -> ReflectionUtils.getAllDeclaredFields(StaticFieldClass.class, explodingPredicate), "Exception from predicate must propagate");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testSecurityManagerRestrictionBubblesUp() {
//         // Install a SecurityManager that denies any ReflectPermission
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 if (perm instanceof ReflectPermission) {
//                     throw new SecurityException("Reflective access denied");
//                 }
//             }
//         });
//         // The call should now fail with SecurityException regardless of the filter used
//         assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFields(SecurityRestrictedClass.class), "SecurityException must bubble up when reflective access is denied");
//     }
}