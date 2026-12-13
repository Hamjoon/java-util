import java.lang.reflect.Field;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import java.util.Map;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFieldsMap_2_Test {

    class MockitoExtension implements org.junit.jupiter.api.extension.Extension {
    }

    /**
     * Simple class with various kinds of fields.
     */
    static class Simple {

        // instance field – should be present
        private int id;

        // instance field – should be present
        public String name;

        // static – should be filtered out
        static int staticCount;

        // instance final – should be present
        final double constant = 3.14;
    }

    /**
     * Base class with a protected field.
     */
    static class Base {

        protected long timestamp;
    }

    /**
     * Subclass inherits a field from Base and adds its own.
     */
    static class Sub extends Base {

        private String payload;
    }

    /**
     * Regular class with instance and static fields.
     */
    static class RegularClass {

        int instanceInt;

        String instanceString;

        static int STATIC_FIELD;
    }

    /**
     * Class that mimics a Groovy holder of a MetaClass field.
     */
    static class GroovyMetaClassHolder {

        // The filter removes this field because its type name matches groovy.lang.MetaClass
        // intentionally using the real type name
//         MetaClass metaClass;

        int regularField;
    }

    /**
     * Empty class – no declared fields.
     */
    static class EmptyClass {
    }

    /**
     * Class with a field named metaClass but of a different type (String).
     */
    static class MetaClassWrongType {

        // should NOT be filtered
        String metaClass;

        int other;
    }

    /**
     * Interface – fields are implicitly public static final.
     */
    interface TestInterface {

        int SOME_CONSTANT = 42;

        String TEXT = "hello";
    }

    /**
     * Class used to test visibility handling.
     */
    static class ModifierClass {

        private int privateField;

        protected int protectedField;

        // default (package‑private) visibility
        int packageField;

        public static int staticField;
    }

    /**
     * Superclass for inheritance tests.
     */
    static class SuperClass {

        protected long superProtected;

        public String superPublic;

        static int superStatic;
    }

    /**
     * Subclass that hides a field from its superclass.
     */
    static class SubClass extends SuperClass {

        // hides superProtected
        private long superProtected;

        private String subPrivate;
    }

    /**
     * Interface static fields test – nothing to instantiate.
     */
    static class InterfaceStaticFieldsHolder implements TestInterface {
    }

    /**
     * Class with duplicate field name in hierarchy.
     */
    static class DuplicateSuper {

        int duplicate = 1;

        int uniqueSuper = 2;
    }

    static class DuplicateSub extends DuplicateSuper {

        // hides the superclass field
        int duplicate = 3;

        int uniqueSub = 4;
    }

    /**
     * Outer/inner class pair to expose a synthetic outer‑class reference field.
     */
    static class Outer {

        int outerField;

        class Inner {

            int innerField;
        }
    }

    class Inner {

        int innerField;
    }

    /**
     * Class used for security‑manager restriction test.
     */
    static class RestrictedClass {

        int secret;
    }

    /**
     * Simple class with various kinds of fields.
     */
//     static class Simple {

        // instance field – should be present
        private int id;

        // instance field – should be present
        public String name;

        // static – should be filtered out
        static int staticCount;

        // instance final – should be present
        final double constant = 3.14;
    }

    /**
     * Base class with a protected field.
     */
//     static class Base {

        protected long timestamp;
    }

    /**
     * Subclass inherits a field from Base and adds its own.
     */
//     static class Sub extends Base {

        private String payload;
    }

    /**
     * Regular class with instance and static fields.
     */
//     static class RegularClass {

        int instanceInt;

        String instanceString;

        static int STATIC_FIELD;
    }

    /**
     * Class that mimics a Groovy holder of a MetaClass field.
     */
//     static class GroovyMetaClassHolder {

        // The filter removes this field because its type name matches groovy.lang.MetaClass
        // intentionally using the real type name
        MetaClass metaClass;

        int regularField;
    }

    /**
     * Empty class – no declared fields.
     */
//     static class EmptyClass {
    }

    /**
     * Class with a field named metaClass but of a different type (String).
     */
//     static class MetaClassWrongType {

        // should NOT be filtered
        String metaClass;

        int other;
    }

    /**
     * Interface – fields are implicitly public static final.
     */
//     interface TestInterface {

        int SOME_CONSTANT = 42;

        String TEXT = "hello";
    }

    /**
     * Class used to test visibility handling.
     */
//     static class ModifierClass {

        private int privateField;

        protected int protectedField;

        // default (package‑private) visibility
        int packageField;

        public static int staticField;
    }

    /**
     * Superclass for inheritance tests.
     */
//     static class SuperClass {

        protected long superProtected;

        public String superPublic;

        static int superStatic;
    }

    /**
     * Subclass that hides a field from its superclass.
     */
//     static class SubClass extends SuperClass {

        // hides superProtected
        private long superProtected;

        private String subPrivate;
    }

    /**
     * Interface static fields test – nothing to instantiate.
     */
//     static class InterfaceStaticFieldsHolder implements TestInterface {
    }

    /**
     * Class with duplicate field name in hierarchy.
     */
//     static class DuplicateSuper {

        int duplicate = 1;

        int uniqueSuper = 2;
    }

//     static class DuplicateSub extends DuplicateSuper {

        // hides the superclass field
        int duplicate = 3;

        int uniqueSub = 4;
    }

    /**
     * Outer/inner class pair to expose a synthetic outer‑class reference field.
     */
//     static class Outer {

        int outerField;

        class Inner {

            int innerField;
        }
    }

//     class Inner {

        int innerField;
    }

//     class Inner {

        int innerField;
    }

    /**
     * Class used for security‑manager restriction test.
     */
//     static class RestrictedClass {

        int secret;
    }

//     @Test
//     void shouldReturnAllInstanceFieldsFromSimpleClass() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.Simple.class);
//         // Verify that only the non‑static fields are present.
//         assertEquals(3, map.size(), "Simple class should expose three instance fields");
//         assertTrue(map.containsKey("id"));
//         assertTrue(map.containsKey("name"));
//         assertTrue(map.containsKey("constant"));
//         assertFalse(map.containsKey("staticCount"), "Static fields must be filtered out");
//     }

//     @Test
//     void shouldIncludeInheritedFields() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.Sub.class);
//         // Subclass should expose its own field plus the protected field from Base.
//         assertEquals(2, map.size(), "Sub class should expose two fields (payload + timestamp)");
//         assertTrue(map.containsKey("payload"));
//         assertTrue(map.containsKey("timestamp"));
//     }

//     @Test
//     void enumFieldsShouldBeFilteredByDefaultPredicate() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SampleEnum.class);
//         // Only the user‑declared field "custom" should survive the default filter.
//         assertEquals(1, map.size(), "Enum should expose only the explicitly declared field");
//         assertTrue(map.containsKey("custom"));
//         // Verify that compiler‑generated fields are not present.
//         assertFalse(map.containsKey("$VALUES"));
//         assertFalse(map.containsKey("ordinal"));
//         assertFalse(map.containsKey("hash"));
//     }

//     @Test
//     void customPredicateCanExposeStaticFields() {
//         // Predicate that accepts every field (including static ones)
//         Predicate<Field> acceptAll = f -> true;
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.Simple.class, acceptAll);
//         // All declared fields, static included, should be present.
//         assertEquals(4, map.size(), "All fields, including static, should be returned");
//         assertTrue(map.containsKey("staticCount"));
//         assertTrue(map.containsKey("id"));
//         assertTrue(map.containsKey("name"));
//         assertTrue(map.containsKey("constant"));
//     }

//     @Test
//     void customPredicateCanExcludeSpecificField() {
//         // Exclude fields named "name"
//         Predicate<Field> excludeName = f -> !"name".equals(f.getName());
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.Simple.class, excludeName);
//         assertEquals(2, map.size(), "One field should be filtered out by custom predicate");
//         assertTrue(map.containsKey("id"));
//         assertTrue(map.containsKey("constant"));
//         assertFalse(map.containsKey("name"));
//     }

//     @Test
//     void defaultFilter_excludesStaticFields() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.RegularClass.class);
//         assertEquals(2, map.size(), "Only instance fields should be present");
//         assertTrue(map.containsKey("instanceInt"));
//         assertTrue(map.containsKey("instanceString"));
//         assertFalse(map.containsKey("STATIC_FIELD"));
//     }

//     @Test
//     void defaultFilter_filtersEnumSyntheticFields() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(EnumWithFields.class);
//         // Only the user‑declared field should survive
//         assertEquals(1, map.size(), "Enum should expose only its explicit field");
//         assertTrue(map.containsKey("userField"));
//         // Verify that known synthetic names are absent
//         assertFalse(map.containsKey("hash"));
//         assertFalse(map.containsKey("ordinal"));
//         assertFalse(map.containsKey("internal"));
//         assertFalse(map.containsKey("ENUM$VALUES"));
//     }

//     @Test
//     void defaultFilter_filtersGroovyMetaClassField() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.GroovyMetaClassHolder.class);
//         assertEquals(1, map.size(), "Groovy metaClass field must be filtered out");
//         assertTrue(map.containsKey("regularField"));
//         assertFalse(map.containsKey("metaClass"));
//     }

//     @Test
//     void defaultFilter_onEmptyClass_returnsEmptyMap() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.EmptyClass.class);
//         assertTrue(map.isEmpty(), "Empty class should yield an empty map");
//     }

//     @Test
//     void defaultFilter_nullArgument_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(null), "Passing null should result in IllegalArgumentException");
//     }

//     @Test
//     void inheritance_includesSuperclassFieldsAndHandlesHiding() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.SubClass.class);
//         // Expected fields: superPublic (inherited), superProtected (declared in SubClass, hides super)
//         // plus subPrivate
//         assertEquals(3, map.size(), "Map should contain three distinct instance fields");
//         assertTrue(map.containsKey("superPublic"));
//         assertTrue(map.containsKey("superProtected"));
//         assertTrue(map.containsKey("subPrivate"));
//         // Verify that the field object for "superProtected" comes from SubClass, not SuperClass
//         Field f = map.get("superProtected");
//         assertEquals(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.SubClass.class, f.getDeclaringClass(), "Hidden field should refer to the subclass declaration");
//     }

//     @Test
//     void interfaceFields_areFilteredOutByDefaultPredicate() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.TestInterface.class);
//         assertTrue(map.isEmpty(), "Interface static final fields must be filtered out");
//     }

//     @Test
//     void primitiveClass_returnsEmptyMap() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(int.class);
//         assertTrue(map.isEmpty(), "Primitive types have no declared fields");
//     }

//     @Test
//     void arrayClass_returnsEmptyMap() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(String[].class);
//         assertTrue(map.isEmpty(), "Array types have no declared fields");
//     }

//     @Test
//     void metaClassWithWrongType_isNotFiltered() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.MetaClassWrongType.class);
//         assertEquals(2, map.size(), "Both fields should be present");
//         assertTrue(map.containsKey("metaClass"));
//         assertTrue(map.containsKey("other"));
//     }

//     @Test
//     void syntheticOuterClassReference_isIncluded() {
//         Class<?> innerClass = ReflectionUtils_getAllDeclaredFieldsMap_2_Test.Outer.Inner.class;
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(innerClass);
//         // The compiler adds a synthetic field named "this$0" that points to the outer instance.
//         assertTrue(map.containsKey("this$0"), "Synthetic outer‑class reference should be present");
//         assertTrue(map.containsKey("innerField"));
//         // No static fields in this inner class, so total should be 2
//         assertEquals(2, map.size());
//     }

//     @Test
//     void visibilityDoesNotAffectInclusion() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.ModifierClass.class);
//         assertEquals(3, map.size(), "All instance fields regardless of visibility should be present");
//         assertTrue(map.containsKey("privateField"));
//         assertTrue(map.containsKey("protectedField"));
//         assertTrue(map.containsKey("packageField"));
//         assertFalse(map.containsKey("staticField"));
//     }

//     @Test
//     void duplicateFieldName_isOverriddenBySubclass() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.DuplicateSub.class);
//         // Expected entries: duplicate (from Sub), uniqueSuper, uniqueSub
//         assertEquals(3, map.size(), "Map should contain three distinct entries");
//         assertTrue(map.containsKey("duplicate"));
//         assertTrue(map.containsKey("uniqueSuper"));
//         assertTrue(map.containsKey("uniqueSub"));
//         Field dup = map.get("duplicate");
//         assertEquals(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.DuplicateSub.class, dup.getDeclaringClass(), "Duplicate field should refer to the subclass declaration");
//     }

    @Test
    void customPredicate_canExposeStaticFields() {
        Predicate<Field> acceptAll = f -> true;
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.RegularClass.class, acceptAll);
        assertEquals(3, map.size(), "All fields including static should be returned");
        assertTrue(map.containsKey("STATIC_FIELD"));
    }

    @Test
    void customPredicate_canExcludeSpecificField() {
        Predicate<Field> excludeName = f -> !"instanceString".equals(f.getName());
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ReflectionUtils_getAllDeclaredFieldsMap_2_Test.RegularClass.class, excludeName);
        assertEquals(1, map.size(), "One field should be filtered out");
        assertTrue(map.containsKey("instanceInt"));
        assertFalse(map.containsKey("instanceString"));
    }

    @Test
    void securityManager_deniesReflectiveAccess_throwsSecurityException() {
        // Preserve the original SecurityManager so we can restore it after the test.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything except reflective access checks.
                    if (perm instanceof ReflectPermission) {
                        throw new SecurityException("Reflective access denied");
                    }
                }

                @Override
                public void checkPermission(Permission perm, Object context) {
                    checkPermission(perm);
                }
            });
            // The call should now propagate a SecurityException.
            assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(RestrictedClass.class), "Expected SecurityException due to SecurityManager restrictions");
        } finally {
            // Restore the original manager to avoid side effects on other tests.
            System.setSecurityManager(original);
        }
    }
}