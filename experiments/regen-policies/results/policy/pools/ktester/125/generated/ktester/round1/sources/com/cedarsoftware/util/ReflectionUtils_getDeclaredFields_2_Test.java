package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.ReflectPermission;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getDeclaredFields_2_Test {

    static class SubClass extends BaseClass {

        int subField;
    }

    static class SimpleClass {

        int instanceField;

        static String staticField;
    }

    static class BaseClass {

        int baseField;
    }

    static class DerivedClass extends BaseClass {

        long derivedField;
    }

    // 1. Static field filtering
    static class StaticFieldClass {

        int instanceField;

        static int STATIC_FIELD;
    }

    // Groovy meta‑class holder – the field type will be replaced at runtime if Groovy is present.
    static class GroovyMetaClassHolder {

        Object metaClass;
    }

    // 4. Normal fields – should all be returned
    static class NormalFields {

        int id;

        String name;
    }

    // 5. All fields filtered (static + synthetic enum + metaClass)
    static class AllFiltered {

        static int STATIC;

        // synthetic enum‑style field (named "internal" in the original test description)
        int internal;

        // Groovy metaClass – declared as Object, will be replaced at runtime if Groovy is present
        Object metaClass;
    }

    // 9. Class with no declared fields
    static class EmptyClass {
        // deliberately empty
    }

    // 10. Mixed access modifiers
    static class MixedAccessFields {

        public int publicField;

        protected int protectedField;

        // package‑private
        int packageField;

        private int privateField;
    }

    // 11. Security restricted class – used to provoke a SecurityException
    static class SecurityRestrictedClass {

        int allowed;
    }

    private static boolean isGroovyMetaClassAvailable() {
        try {
            Class.forName("groovy.lang.MetaClass");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * Provides arguments for {@link #testDefaultFilterBehaviour(Class, List)}.
     * Only the classes defined in this test file (plus the small enums above)
     * are used.
     */
//     private static Stream<Arguments> classAndExpectedFieldNames() {
//         return Stream.of(// static fields are filtered out
//         Arguments.of(StaticFieldClass.class, List.of("instanceField")), // normal fields are included
//         Arguments.of(NormalFields.class, List.of("id", "name")), // all fields filtered (static + synthetic + metaClass)
//         Arguments.of(AllFiltered.class, List.of()), // class with no declared fields
//         Arguments.of(EmptyClass.class, List.of()), // mixed access modifiers – all should be returned
//         Arguments.of(MixedAccessFields.class, List.of("publicField", "protectedField", "packageField", "privateField")), // enum with a user‑defined field
//         Arguments.of(MyEnum.class, List.of("enumField")), // enum with a custom user field
//         Arguments.of(CustomEnum.class, List.of("custom")), // enum with no user fields
//         Arguments.of(SimpleEnum.class, List.of()), // Groovy metaClass holder – expected list empty (metaClass is filtered)
//         Arguments.of(GroovyMetaClassHolder.class, List.of()));
//     }

    @Test
    void testStaticFieldIsFilteredOut() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SimpleClass.class);
        Assertions.assertNotNull(fields, "Result should never be null");
        Assertions.assertEquals(1, fields.size(), "Only one non‑static field should be returned");
        Assertions.assertEquals("instanceField", fields.get(0).getName(), "The remaining field should be the instance field");
    }

    @Test
    void testInheritedFieldsAreNotReturned() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(DerivedClass.class);
        Assertions.assertNotNull(fields);
        Assertions.assertEquals(1, fields.size(), "Only fields declared directly in DerivedClass should be returned");
        Assertions.assertEquals("derivedField", fields.get(0).getName(), "Returned field should be the one declared in DerivedClass");
    }

    @ParameterizedTest(name = "{index} ⇒ class={0}, expected={1}")
    @MethodSource("classAndExpectedFieldNames")
    void testDefaultFilterBehaviour(Class<?> clazz, List<String> expectedFieldNames) {
        // Special handling for the GroovyMetaClassHolder test – it depends on the presence of Groovy.
        if (clazz == GroovyMetaClassHolder.class) {
            Assumptions.assumeTrue(isGroovyMetaClassAvailable(), "Groovy library not present – skipping Groovy metaClass filter test");
        }
        List<Field> fields = ReflectionUtils.getDeclaredFields(clazz);
        Assertions.assertNotNull(fields, "Result must never be null");
        // Convert the list of Field objects to a sorted list of field names for easy comparison
        List<String> actualNames = new ArrayList<>();
        for (Field f : fields) {
            actualNames.add(f.getName());
        }
        Collections.sort(actualNames);
        List<String> sortedExpected = new ArrayList<>(expectedFieldNames);
        Collections.sort(sortedExpected);
        Assertions.assertEquals(sortedExpected, actualNames, () -> "Unexpected fields for class " + clazz.getSimpleName());
    }

    @Test
    void testNullClassArgumentThrowsException() {
        // The API contract specifies IllegalArgumentException for a null class argument.
        Assertions.assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getDeclaredFields(null), "Passing null should result in IllegalArgumentException");
    }

    @Test
    void testSecurityManagerBlocksReflectiveFieldAccess() {
        // Install a SecurityManager that denies reflective access to fields of SecurityRestrictedClass
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Disallow any ReflectPermission which is used by reflection to suppress access checks
                if (perm instanceof ReflectPermission) {
                    // Throw a SecurityException only when the target class is SecurityRestrictedClass
                    // The permission name for reflective access is "suppressAccessChecks"
                    // The check does not give us the class directly, so we block all such permissions.
                    throw new SecurityException("Reflective access is prohibited by test SecurityManager");
                }
                // otherwise allow
            }
        });
        try {
            Assertions.assertThrows(SecurityException.class, () -> ReflectionUtils.getDeclaredFields(SecurityRestrictedClass.class), "Expected SecurityException when SecurityManager blocks access");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects for other tests
            System.setSecurityManager(original);
        }
    }
}