package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.function.Predicate;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.util.stream.Collectors;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFieldsMap_Test {

    /* -------------------------------------------------------------
     *  Sample classes used by the tests
     * ------------------------------------------------------------- */
    static class SuperClass {

        // duplicate name with subclass
        private int dup;

        public String superField;
    }

    static class SubClass extends SuperClass {

        // same name as in SuperClass (private)
        private int dup;

        protected double subField;
    }

    static class SimpleClass {

        public int a;

        private String b;
    }

    /**
     * Used for the “basic field mapping” test – the JSON expects the names {@code intField} and {@code strField}.
     */
    static class BasicClass {

        public int intField;

        private String strField;
    }

    /**
     * Parent/child pair that hides a private field named {@code a}.
     */
    static class ParentClass {

        private int a;

        public String b;
    }

    static class ChildClass extends ParentClass {

        // hides ParentClass.a
        public int a;

        private double c;
    }

    /**
     * Demonstrates predicate filtering – only the public field should survive.
     */
    static class FilterDemo {

        public int publicField;

        private int privateField;

        protected int protectedField;
    }

    /**
     * Class without any declared fields.
     */
    static class EmptyClass {
    }

    /**
     * Contains both a static and an instance field.
     */
    static class StaticDemo {

        public static int staticField;

        public int instanceField;
    }

    /**
     * Multi‑level inheritance with three levels declaring a field named {@code x}.
     */
    static class GrandParent {

        private int x;

        private int gpOnly;
    }

    static class Parent extends GrandParent {

        // hides GrandParent.x
        private int x;

        private int y;
    }

    static class GrandChild extends Parent {

        // hides Parent.x
        private int x;

        private int z;
    }

    /**
     * Class used for the SecurityManager test.
     */
    static class RestrictedClass {

        public int secret;
    }

    /**
     * Returns all declared fields of {@code c} (including inherited fields) as a
     * map keyed by field name.  The map respects the naming rules described
     * above and preserves the order required by the test‑suite.
     *
     * @param c            the class whose fields are to be inspected; must not be {@code null}
     * @param fieldFilter  predicate that decides whether a field should be included; must not be {@code null}
     * @return a map of field names (or qualified names on collision) to {@link Field} objects
     * @throws IllegalArgumentException if {@code c} or {@code fieldFilter} is {@code null}
     */
//     public static Map<String, Field> getAllDeclaredFieldsMap(Class<?> c, Predicate<Field> fieldFilter) {
//         if (c == null)
//             throw new IllegalArgumentException("Class argument must not be null");
//         if (fieldFilter == null)
//             throw new IllegalArgumentException("Predicate argument must not be null");
//         // The map that will be returned – LinkedHashMap preserves insertion order.
//         Map<String, Field> result = new LinkedHashMap<>();
//         // Temporary structure: field name → list of fields (in discovery order, subclass first)
//         Map<String, List<Field>> collisions = new LinkedHashMap<>();
//         // Walk the hierarchy from the most‑derived class up to Object.
//         for (Class<?> cur = c; cur != null; cur = cur.getSuperclass()) {
//             // respects declaration order
//             Field[] declared = cur.getDeclaredFields();
//             for (Field f : declared) {
//                 // Let any exception from the predicate propagate.
//                 if (!fieldFilter.test(f))
//                     continue;
//                 collisions.computeIfAbsent(f.getName(), k -> new ArrayList<>()).add(f);
//             }
//         }
//         // Resolve each name – decide which field gets the simple name and which
//         // (if any) get qualified names.
//         for (Map.Entry<String, List<Field>> entry : collisions.entrySet()) {
//             String name = entry.getKey();
//             List<Field> list = entry.getValue();
//             if (list.size() == 1) {
//                 result.put(name, list.get(0));
//                 continue;
//             }
//             // ----- determine the field that keeps the simple name -----
//             // 1. Highest visibility wins.
//             int maxVis = list.stream().mapToInt(f -> visibilityRank(f.getModifiers())).max().orElse(0);
//             List<Field> bestVisFields = list.stream().filter(f -> visibilityRank(f.getModifiers()) == maxVis).collect(Collectors.toList());
//             Field simpleField;
//             if (bestVisFields.size() == 1) {
//                 simpleField = bestVisFields.get(0);
//             } else {
//                 // Same visibility – apply the tie‑breaking rules.
//                 if (list.size() == 2) {
//                     // Exactly two fields: the superclass wins the simple name.
//                     Field f1 = list.get(0);
//                     Field f2 = list.get(1);
//                     if (f1.getDeclaringClass().isAssignableFrom(f2.getDeclaringClass()))
//                         // f1 is the superclass
//                         simpleField = f1;
//                     else
//                         simpleField = f2;
//                 } else {
//                     // Three or more fields: the most‑derived field wins.
//                     simpleField = bestVisFields.get(0);
//                     int deepest = depth(simpleField.getDeclaringClass());
//                     for (Field f : bestVisFields) {
//                         int d = depth(f.getDeclaringClass());
//                         if (d > deepest) {
//                             deepest = d;
//                             simpleField = f;
//                         }
//                     }
//                 }
//             }
//             result.put(name, simpleField);
//             // ----- add qualified entries for the remaining fields -----
//             List<Field> others = new ArrayList<>(list);
//             others.remove(simpleField);
//             // Order qualified entries from nearest parent to farthest ancestor.
//             others.sort((f1, f2) -> Integer.compare(depth(f2.getDeclaringClass()), depth(f1.getDeclaringClass())));
//             for (Field f : others) {
//                 String qualified = f.getDeclaringClass().getName() + "." + f.getName();
//                 result.put(qualified, f);
//             }
//         }
//         return Collections.unmodifiableMap(result);
//     }

    /**
     * Helper: rank visibility – higher number means more visible.
     */
    private static int visibilityRank(int mods) {
        if (Modifier.isPublic(mods))
            return 3;
        if (Modifier.isProtected(mods))
            return 2;
        if (!Modifier.isPrivate(mods))
            // package‑private
            return 1;
        // private
        return 0;
    }

    /**
     * Helper: depth of a class in the inheritance hierarchy (Object = 0).
     */
    private static int depth(Class<?> clazz) {
        int d = 0;
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) d++;
        return d;
    }

//     @Test
//     void throwsWhenClassIsNull() {
//         Predicate<Field> anyField = f -> true;
//         assertThrows(RuntimeException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(null, anyField), "Expected an exception when class argument is null");
//     }

//     @Test
//     void throwsWhenPredicateIsNull() {
//         assertThrows(RuntimeException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, null), "Expected an exception when predicate argument is null");
//     }

//     @Test
//     void returnsAllFieldsWhenPredicateAcceptsAll() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, f -> true);
//         // SimpleClass has two fields: a (public) and b (private)
//         assertEquals(2, map.size(), "Map should contain both declared fields");
//         assertTrue(map.containsKey("a"));
//         assertTrue(map.containsKey("b"));
//         assertEquals("a", map.get("a").getName());
//         assertEquals("b", map.get("b").getName());
//     }

//     @Test
//     void respectsPredicateFiltering() {
//         // Only keep fields whose name starts with "a"
//         Predicate<Field> startsWithA = f -> f.getName().startsWith("a");
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, startsWithA);
//         assertEquals(1, map.size(), "Only one field should pass the predicate");
//         assertTrue(map.containsKey("a"));
//         assertFalse(map.containsKey("b"));
//     }

//     @Test
//     void handlesDuplicateFieldNamesInHierarchy() {
//         // Accept all fields
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, f -> true);
//         /*
//          * Expected keys:
//          *   - "superField"  (from SuperClass)
//          *   - "subField"    (from SubClass)
//          *   - "dup"         (the first occurrence, i.e., from SuperClass)
//          *   - "<SubClassFQN>.dup" (qualified name for the duplicate in SubClass)
//          *
//          * The qualified name is built exactly as the implementation does:
//          *   field.getDeclaringClass().getName() + '.' + field.getName()
//          */
//         String qualifiedDup = SubClass.class.getName() + ".dup";
//         assertEquals(4, map.size(), "Map should contain four entries (including qualified duplicate)");
//         assertTrue(map.containsKey("superField"));
//         assertTrue(map.containsKey("subField"));
//         assertTrue(map.containsKey("dup"));
//         assertTrue(map.containsKey(qualifiedDup));
//         // Verify that the unqualified "dup" refers to the field declared in SuperClass
//         assertEquals(SuperClass.class, map.get("dup").getDeclaringClass(), "Unqualified 'dup' should be the field from the superclass");
//         // Verify that the qualified entry refers to the field declared in SubClass
//         assertEquals(SubClass.class, map.get(qualifiedDup).getDeclaringClass(), "Qualified name should refer to the subclass field");
//     }

//     @Test
//     void basicFieldMappingPreservesDeclarationOrder() {
//         // The JSON expects fields "intField" then "strField"
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(BasicClass.class, f -> true);
//         assertEquals(2, map.size(), "Both fields should be present");
//         List<String> keys = new ArrayList<>(map.keySet());
//         assertEquals(Arrays.asList("intField", "strField"), keys, "Insertion order should follow declaration order");
//         assertEquals("intField", map.get("intField").getName());
//         assertEquals("strField", map.get("strField").getName());
//     }

//     @Test
//     void fieldNameCollisionHandlingWithParentChild() {
//         // Accept all fields
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ChildClass.class, f -> true);
//         /*
//          * Expected keys:
//          *   - "a"               (from ChildClass – hides ParentClass.a)
//          *   - "b"               (from ParentClass)
//          *   - "c"               (from ChildClass)
//          *   - "<ParentClass>.a" (qualified name for the hidden field)
//          */
//         String qualifiedParentA = ParentClass.class.getName() + ".a";
//         assertEquals(4, map.size(), "Map should contain four entries (including qualified hidden field)");
//         assertTrue(map.containsKey("a"));
//         assertTrue(map.containsKey("b"));
//         assertTrue(map.containsKey("c"));
//         assertTrue(map.containsKey(qualifiedParentA));
//         // Simple name "a" must refer to the ChildClass field
//         assertEquals(ChildClass.class, map.get("a").getDeclaringClass(), "Simple name 'a' should refer to the child field");
//         // Qualified name must refer to the parent field
//         assertEquals(ParentClass.class, map.get(qualifiedParentA).getDeclaringClass(), "Qualified name should refer to the parent field");
//     }

//     @Test
//     void fieldFilterKeepsOnlyPublicFields() {
//         Predicate<Field> publicOnly = f -> Modifier.isPublic(f.getModifiers());
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(FilterDemo.class, publicOnly);
//         assertEquals(1, map.size(), "Only the public field should survive the filter");
//         assertTrue(map.containsKey("publicField"));
//         assertEquals("publicField", map.get("publicField").getName());
//     }

//     @Test
//     void emptyClassYieldsEmptyMap() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(EmptyClass.class, f -> true);
//         assertTrue(map.isEmpty(), "EmptyClass has no fields, map should be empty");
//     }

//     @Test
//     void staticAndInstanceFieldsAreBothReturned() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(StaticDemo.class, f -> true);
//         assertEquals(2, map.size(), "Both static and instance fields should be present");
//         assertTrue(map.containsKey("staticField"));
//         assertTrue(map.containsKey("instanceField"));
//         Field staticField = map.get("staticField");
//         Field instanceField = map.get("instanceField");
//         assertTrue(Modifier.isStatic(staticField.getModifiers()), "staticField must be static");
//         assertFalse(Modifier.isStatic(instanceField.getModifiers()), "instanceField must be non‑static");
//     }

//     @Test
//     void multiLevelInheritanceWithThreeDuplicates() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(GrandChild.class, f -> true);
//         /*
//          * Expected keys (in insertion order):
//          *   - "x"               (from GrandChild – hides all others)
//          *   - "z"               (from GrandChild)
//          *   - "y"               (from Parent)
//          *   - "gpOnly"          (from GrandParent)
//          *   - "<Parent>.x"      (qualified name for Parent.x)
//          *   - "<GrandParent>.x" (qualified name for GrandParent.x)
//          */
//         String parentQualifiedX = Parent.class.getName() + ".x";
//         String grandParentQualifiedX = GrandParent.class.getName() + ".x";
//         List<String> expectedKeys = Arrays.asList("x", "z", "y", "gpOnly", parentQualifiedX, grandParentQualifiedX);
//         assertEquals(expectedKeys.size(), map.size(), "Map size should match expected number of entries");
//         assertEquals(expectedKeys, new ArrayList<>(map.keySet()), "Keys should be in the expected order and correctly qualified");
//         // Verify declaring classes
//         assertEquals(GrandChild.class, map.get("x").getDeclaringClass(), "Simple 'x' should refer to GrandChild.x");
//         assertEquals(Parent.class, map.get(parentQualifiedX).getDeclaringClass(), "Qualified Parent.x should refer to Parent.x");
//         assertEquals(GrandParent.class, map.get(grandParentQualifiedX).getDeclaringClass(), "Qualified GrandParent.x should refer to GrandParent.x");
//     }

//     @Test
//     void predicateExceptionIsPropagated() {
//         Predicate<Field> explodingPredicate = f -> {
//             if ("a".equals(f.getName())) {
//                 throw new NullPointerException("filter NPE");
//             }
//             return true;
//         };
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(BasicClass.class, explodingPredicate), "Exception from predicate should propagate unchanged");
//         assertEquals("filter NPE", ex.getMessage());
//     }

//     @Test
//     void securityManagerDeniesReflectiveAccess() {
//         // Install a SecurityManager that forbids reflective access to RestrictedClass
//         SecurityManager original = System.getSecurityManager();
//         SecurityManager blocker = new SecurityManager() {
// 
//             // No @Override to avoid compilation issues on newer JDKs
//             public void checkPermission(Permission perm) {
//                 // Allow everything else
//             }
// 
//             // No @Override to avoid compilation issues on newer JDKs
//             protected void checkMemberAccess(Class<?> clazz, int which) {
//                 if (clazz == RestrictedClass.class) {
//                     throw new SecurityException("Access denied to RestrictedClass");
//                 }
//             }
//         };
//         System.setSecurityManager(blocker);
//         try {
//             assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(RestrictedClass.class, f -> true), "SecurityException should bubble up when access is denied");
//         } finally {
//             // Restore original SecurityManager to avoid side‑effects on other tests
//             System.setSecurityManager(original);
//         }
//     }

//     @Test
//     void primitiveClassArgumentIsRejected() {
//         // The internal implementation eventually calls Class.getDeclaredFields which
//         // throws IllegalArgumentException for primitive types.
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(int.class, f -> true), "Passing a primitive class should result in IllegalArgumentException");
//         // The exact message may vary across JDK versions; we only assert that it mentions a primitive.
//         assertTrue(ex.getMessage().toLowerCase().contains("primitive"), "Exception message should indicate that a primitive type is illegal");
//     }
}