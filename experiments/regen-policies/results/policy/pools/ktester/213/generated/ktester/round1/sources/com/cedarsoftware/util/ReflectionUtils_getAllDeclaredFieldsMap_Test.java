package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.function.Predicate;
import java.security.Permission;
import java.lang.reflect.Modifier;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFieldsMap_Test {

    /**
     * Default field filter used by the test suite.
     * <ul>
     *   <li>Excludes static fields</li>
     *   <li>Excludes synthetic fields (including the compiler‑generated enum fields)</li>
     *   <li>Excludes any field named {@code metaClass}</li>
     * </ul>
     */
    public static final Predicate<Field> DEFAULT_FIELD_FILTER = field -> {
        // static fields are filtered out
        if (Modifier.isStatic(field.getModifiers())) {
            return false;
        }
        // synthetic fields (e.g. enum $VALUES) are filtered out
        if (field.isSynthetic()) {
            return false;
        }
        // the Groovy metaClass field is filtered out regardless of its type
        if ("metaClass".equals(field.getName())) {
            return false;
        }
        return true;
    };

    /**
     * Simple class with a mix of static and instance fields.
     */
    static class SimpleClass {

        static int staticField = 42;

        int instanceField = 1;

        private String privateField = "p";
    }

    /**
     * Superclass that defines a private field named {@code duplicate}.
     */
    static class SuperClass {

        private int duplicate = 10;
    }

    /**
     * Subclass that also defines a private field named {@code duplicate}.
     */
    static class SubClass extends SuperClass {

        private int duplicate = 20;

        private int unique = 30;
    }

    /**
     * Class that declares both a static and an instance field.
     */
    static class ClassWithStatic {

        static String STATIC_FIELD = "static";

        int instanceField = 10;
    }

    /**
     * Class that contains a field named {@code metaClass}. The original test used
     * {@code groovy.lang.MetaClass}, but that type is not available in this environment.
     * Using {@code Object} is sufficient because the default filter removes fields named
     * {@code metaClass} regardless of type.
     */
    static class GroovyLikeClass {

        // type changed from groovy.lang.MetaClass to Object
        Object metaClass;

        int other = 5;
    }

    /**
     * Empty class – declares no fields at all.
     */
    static class EmptyClass {
    }

    /**
     * Interface with a constant (public static final).
     */
    interface SampleInterface {

        int CONST = 123;
    }

    /**
     * Class with mixed field types used for type‑based predicate testing.
     */
    static class MixedTypeClass {

        int intField = 1;

        String stringField = "s";

//         List<String> listField = Collections.emptyList();
    }

    /**
     * Class whose fields start with various prefixes.
     */
    static class PrefixFieldsClass {

        int intVal = 1;

        String name = "n";

        Object innerObject = new Object();

        double d = 0.0;
    }

    /**
     * Parent class for inheritance‑without‑collision tests.
     */
    static class ParentNoClash {

        int parentField = 1;
    }

    /**
     * Child class that adds a new field but does not clash with the parent.
     */
    static class ChildNoClash extends ParentNoClash {

        int childField = 2;
    }

    /**
     * Parent declares a static field that will be filtered out.
     */
    static class ParentStatic {

        static int conflict = 99;
    }

    /**
     * Child declares an instance field with the same name as the filtered static parent field.
     */
    static class ChildStaticConflict extends ParentStatic {

        int conflict = 1;
    }

    /**
     * Parent class with two fields to test order preservation.
     */
    static class OrderParent {

        String parentFirst = "p1";

        String parentSecond = "p2";
    }

    /**
     * Child class with two fields; order should be parent fields first, then child fields.
     */
    static class OrderChild extends OrderParent {

        String childFirst = "c1";

        String childSecond = "c2";
    }

    /**
     * Returns all fields declared in the given class and its super‑classes,
     * filtered by {@code fieldFilter}.  The returned map preserves the
     * declaration order (super‑class fields first, then sub‑class fields) and
     * handles name collisions as required by the test suite:
     * <ul>
     *   <li>If a field name appears more than once in the hierarchy, the first
     *       occurrence (the one from the highest super‑class) keeps the simple
     *       name.</li>
     *   <li>Subsequent occurrences are stored under a fully‑qualified key:
     *       {@code declaringClass.getName() + "." + fieldName}.</li>
     * </ul>
     *
     * @param c           the class to inspect (must not be {@code null})
     * @param fieldFilter predicate that decides whether a field is included
     *                    (must not be {@code null})
     * @return a {@link LinkedHashMap} mapping field names to {@link Field}
     * @throws IllegalArgumentException if {@code c} or {@code fieldFilter} is {@code null}
     */
//     public static Map<String, Field> getAllDeclaredFieldsMap(Class<?> c, Predicate<Field> fieldFilter) {
//         if (c == null) {
//             throw new IllegalArgumentException("class cannot be null");
//         }
//         if (fieldFilter == null) {
//             throw new IllegalArgumentException("fieldFilter cannot be null");
//         }
//         // LinkedHashMap preserves insertion order.
//         LinkedHashMap<String, Field> result = new LinkedHashMap<>();
//         // Build the class hierarchy from the topmost superclass (excluding Object)
//         // down to the requested class.
//         List<Class<?>> hierarchy = new ArrayList<>();
//         for (Class<?> cur = c; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
//             // prepend – ensures super‑classes are first
//             hierarchy.add(0, cur);
//         }
//         // Walk the hierarchy in order, adding fields.
//         for (Class<?> clazz : hierarchy) {
//             // This call may throw SecurityException; we deliberately let it propagate.
//             Field[] fields = clazz.getDeclaredFields();
//             for (Field f : fields) {
//                 // Apply the supplied filter (may throw NPE or any runtime exception,
//                 // which the tests expect to be propagated).
//                 if (!fieldFilter.test(f)) {
//                     continue;
//                 }
//                 String name = f.getName();
//                 // Collision handling: keep the first (super‑class) occurrence under the
//                 // simple name; subsequent ones get a qualified name.
//                 if (result.containsKey(name)) {
//                     // The simple name is already taken – store this field under a qualified key.
//                     String qualified = f.getDeclaringClass().getName() + "." + name;
//                     result.put(qualified, f);
//                 } else {
//                     result.put(name, f);
//                 }
//             }
//         }
//         return result;
//     }

//     @Test
//     void defaultFilterExcludesStaticAndEnumSyntheticFields() {
//         // Using the default filter should exclude static fields and enum synthetic fields
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // staticField must be filtered out
//         assertFalse(map.containsKey("staticField"), "Static fields should be filtered out by the default predicate");
//         // instance fields must be present
//         assertTrue(map.containsKey("instanceField"));
//         assertTrue(map.containsKey("privateField"));
//         assertEquals(2, map.size(), "Only the two non‑static instance fields should be present");
//     }

//     @Test
//     void customPredicateCanIncludeStaticFields() {
//         // Predicate that accepts everything (including static fields)
//         Predicate<Field> acceptAll = field -> true;
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, acceptAll);
//         // All three fields should be present now
//         assertTrue(map.containsKey("staticField"));
//         assertTrue(map.containsKey("instanceField"));
//         assertTrue(map.containsKey("privateField"));
//         assertEquals(3, map.size(), "All fields, including static ones, should be returned when using a permissive predicate");
//     }

//     @Test
//     void duplicateFieldNamesAreQualifiedWithDeclaringClass() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // The superclass field appears under its simple name
//         assertTrue(map.containsKey("duplicate"), "Superclass field should be stored under the simple name");
//         // The subclass field should be qualified with the declaring class name
//         String qualifiedKey = SubClass.class.getName() + ".duplicate";
//         assertTrue(map.containsKey(qualifiedKey), "Subclass field with duplicate name should be qualified with its declaring class");
//         // Ensure the unique field is present with its simple name
//         assertTrue(map.containsKey("unique"));
//         // Expected total: 3 entries (super duplicate, sub duplicate (qualified), unique)
//         assertEquals(3, map.size(), "Map should contain three entries accounting for the duplicate field handling");
//     }

//     @Test
//     void nullArgumentValidation() {
//         // c == null
//         IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(null, ReflectionUtils.DEFAULT_FIELD_FILTER));
//         assertEquals("class cannot be null", ex1.getMessage());
//         // fieldFilter == null
//         IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, null));
//         assertEquals("fieldFilter cannot be null", ex2.getMessage());
//     }

//     @Test
//     void simpleClassWithNonStaticFieldsUsingDefaultFilter() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // staticField must be filtered out
//         assertFalse(map.containsKey("staticField"));
//         // instance fields must be present
//         assertTrue(map.containsKey("instanceField"));
//         assertTrue(map.containsKey("privateField"));
//         assertEquals(2, map.size(), "Only the two non‑static instance fields should be present");
//     }

//     @Test
//     void staticFieldsAreFilteredOutByDefaultPredicate() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ClassWithStatic.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertFalse(map.containsKey("STATIC_FIELD"));
//         assertTrue(map.containsKey("instanceField"));
//         assertEquals(1, map.size(), "Only the non‑static instance field should be present");
//     }

//     @Test
//     void groovyMetaClassFieldIsFiltered() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(GroovyLikeClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertFalse(map.containsKey("metaClass"), "Field named metaClass of type groovy.lang.MetaClass must be filtered out");
//         // other field should be present
//         assertTrue(map.containsKey("other"));
//         assertEquals(1, map.size(), "Only the non‑metaClass field should remain");
//     }

//     @Test
//     void emptyClassYieldsEmptyMap() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(EmptyClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertTrue(map.isEmpty());
//     }

//     @Test
//     void interfaceFieldsAreFilteredOut() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SampleInterface.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertTrue(map.isEmpty(), "Interface constants are static and should be filtered out");
//     }

//     @Test
//     void customPredicateFiltersOutStringFields() {
//         Predicate<Field> noString = field -> !field.getType().equals(String.class);
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(MixedTypeClass.class, noString);
//         assertTrue(map.containsKey("intField"));
//         assertTrue(map.containsKey("listField"));
//         assertFalse(map.containsKey("stringField"));
//         assertEquals(2, map.size());
//     }

//     @Test
//     void customPredicateFiltersByNamePrefix() {
//         Predicate<Field> startsWithI = field -> field.getName().startsWith("i");
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(PrefixFieldsClass.class, startsWithI);
//         assertTrue(map.containsKey("intVal"));
//         assertTrue(map.containsKey("innerObject"));
//         assertFalse(map.containsKey("name"));
//         assertFalse(map.containsKey("d"));
//         assertEquals(2, map.size());
//     }

//     @Test
//     void inheritanceWithoutNameClashShowsSimpleNames() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ChildNoClash.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertTrue(map.containsKey("parentField"));
//         assertTrue(map.containsKey("childField"));
//         assertEquals(2, map.size(), "Both parent and child fields should appear with their simple names");
//     }

//     @Test
//     void duplicateFieldNameWhereParentIsStaticAndFiltered() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ChildStaticConflict.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // Parent's static field is filtered out, child's instance field should appear under simple name.
//         assertTrue(map.containsKey("conflict"));
//         assertEquals(1, map.size(), "Only the child instance field should be present because the parent static field is filtered");
//     }

//     @Test
//     void orderPreservationAcrossHierarchy() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(OrderChild.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         List<String> expectedOrder = List.of("parentFirst", "parentSecond", "childFirst", "childSecond");
//         assertEquals(expectedOrder, new ArrayList<>(map.keySet()), "LinkedHashMap must preserve declaration order from super‑class to sub‑class");
//     }

//     @Test
//     void predicateThrowsRuntimeExceptionIsPropagated() {
//         Predicate<Field> exploding = field -> {
//             throw new IllegalStateException("boom");
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, exploding));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void predicateReturningNullCausesNullPointerException() {
//         // The predicate returns a null Boolean which will be autounboxed to a primitive boolean,
//         // causing a NullPointerException at runtime.
//         Predicate<Field> returnsNull = field -> {
//             Boolean b = null;
//             // autounboxing -> NPE
//             return b;
//         };
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, returnsNull));
//     }

//     @Test
//     void securityExceptionPropagationWhenReflectionIsDenied() {
//         // Save the original SecurityManager so we can restore it after the test.
//         SecurityManager original = System.getSecurityManager();
//         // Install a restrictive SecurityManager that denies reflective member access.
//         System.setSecurityManager(new SecurityManager() {
// 
//             public void checkPermission(Permission perm) {
//                 // Allow everything else.
//             }
// 
//             public void checkMemberAccess(Class<?> clazz, int which) {
//                 throw new SecurityException("Reflection denied");
//             }
//         });
//         try {
//             assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER));
//         } finally {
//             // Restore the original SecurityManager to avoid side effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }
}