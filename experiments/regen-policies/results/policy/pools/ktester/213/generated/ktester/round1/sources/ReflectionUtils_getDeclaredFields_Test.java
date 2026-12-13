package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InaccessibleObjectException;
import java.security.Permission;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.atomic.AtomicReference;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getDeclaredFields_Test {

    /**
     * Simple class with a mixture of static and instance fields.
     */
    static class MixedFields {

        static int STATIC_INT = 1;

        int instanceInt = 2;

        private String privateString = "secret";
    }

    /**
     * Regular class used for many generic tests.
     */
    static class StandardClass {

        static int staticField = 10;

        public String instanceField = "a";

        protected String protectedField = "b";

        String packageField = "c";

        private String privateField = "d";
    }

    /**
     * Class that mimics a Groovy class with a metaClass field.
     */
    static class GroovyLikeClass {

        public Object regularField = new Object();

        // type name matches groovy.lang.MetaClass in predicate
        public Object metaClass;
    }

    /**
     * Class without any declared fields.
     */
    static class EmptyClass {
    }

    /**
     * Class that declares only static fields.
     */
    static class StaticOnlyClass {

        static int a = 1;

        static String b = "b";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the internal cache to guarantee test isolation.
        // The cache type is AtomicReference<Map<FieldsCacheKey, Collection<Field>>>.
        try {
            Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
            cacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
            AtomicReference<Map<?, Collection<Field>>> ref = (AtomicReference<Map<?, Collection<Field>>>) cacheField.get(null);
            ref.set(new ConcurrentHashMap<>());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> nullArgumentProvider() {
        Predicate<Field> any = f -> true;
        return Stream.of(// class null, predicate non‑null
        Arguments.of(null, any, NullPointerException.class, "class cannot be null"), // class non‑null, predicate null (cast required to avoid overload ambiguity)
        Arguments.of(StandardClass.class, (Predicate<Field>) null, NullPointerException.class, "fieldFilter cannot be null"));
    }

    @Test
    void shouldThrowWhenClassIsNull() {
        Predicate<Field> any = f -> true;
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getDeclaredFields(null, any));
    }

    @Test
    void shouldThrowWhenPredicateIsNull() {
        // Cast null to Predicate<Field> to select the correct overload
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getDeclaredFields(MixedFields.class, (Predicate<Field>) null));
    }

    @Test
    void defaultFilterExcludesStaticAndSyntheticEnumFields() {
        // Using the library‑provided default filter
        List<Field> fields = ReflectionUtils.getDeclaredFields(MixedFields.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
        // Only the non‑static, non‑synthetic fields should remain
        assertEquals(2, fields.size(), "Expected instance fields (including private) only");
        boolean containsStatic = fields.stream().anyMatch(f -> f.getName().equals("STATIC_INT"));
        assertFalse(containsStatic, "Static fields must be filtered out");
        // Verify that a private field is present and made accessible
        Field privateField = fields.stream().filter(f -> f.getName().equals("privateString")).findFirst().orElseThrow(() -> new AssertionError("privateString not found"));
        assertTrue(privateField.canAccess(null) || privateField.isAccessible(), "Fields should be made accessible by ReflectionUtils");
    }

//     @Test
//     void defaultFilterRemovesEnumSyntheticFields() {
//         List<Field> enumFields = ReflectionUtils.getDeclaredFields(SampleEnum.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // Ensure synthetic enum array fields are filtered out
//         assertTrue(enumFields.stream().noneMatch(f -> f.getName().equals("$VALUES") || f.getName().equals("ENUM$VALUES")), "Synthetic enum array field must be filtered out");
//         // Ensure user‑defined private enum field is filtered out by the default predicate
//         assertTrue(enumFields.stream().noneMatch(f -> f.getName().equals("hidden")), "User‑defined private enum field must be filtered out by default predicate");
//     }

    @Test
    void customPredicateCanIncludeStaticFields() {
        // accept everything
        Predicate<Field> includeAll = f -> true;
        List<Field> allFields = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
        // Both static and instance fields should be present now
        assertEquals(3, allFields.size(), "All fields (static, instance, private) should be returned");
        assertTrue(allFields.stream().anyMatch(f -> f.getName().equals("STATIC_INT")), "Static field must be present when predicate accepts all fields");
    }

    @Test
    void subsequentCallsReturnSameCachedListInstance() {
        Predicate<Field> includeAll = f -> true;
        List<Field> firstCall = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
        List<Field> secondCall = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
        // The cache stores an unmodifiable list; the same instance should be returned
        assertSame(firstCall, secondCall, "Calls with identical arguments should be cached");
    }

    @ParameterizedTest
    @MethodSource("nullArgumentProvider")
    void shouldThrowWhenArgumentsAreNull(Class<?> clazz, Predicate<Field> filter, Class<? extends Throwable> expectedException, String expectedMessage) {
        Throwable ex = assertThrows(expectedException, () -> ReflectionUtils.getDeclaredFields(clazz, filter));
        assertTrue(ex.getMessage().contains(expectedMessage));
    }

    @Test
    void defaultFilterExcludesGroovyMetaClassField() throws Exception {
        // Simulate a Groovy metaClass field (type name matches groovy.lang.MetaClass)
        Field metaClassField = GroovyLikeClass.class.getDeclaredField("metaClass");
        // The predicate inside ReflectionUtils should filter this field out.
        List<Field> fields = ReflectionUtils.getDeclaredFields(GroovyLikeClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
        assertTrue(fields.stream().noneMatch(f -> f.getName().equals("metaClass")), "Field named metaClass of type groovy.lang.MetaClass must be filtered out");
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("regularField")), "Regular field must be present");
    }

    @Test
    void defaultFilterReturnsAllInstanceFieldsOfStandardClass() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(StandardClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
        // staticField must be filtered out; all others should be present
        Set<String> expected = Set.of("instanceField", "protectedField", "packageField", "privateField");
        Set<String> actual = new HashSet<>();
        for (Field f : fields) {
            actual.add(f.getName());
        }
        assertEquals(expected, actual);
    }

    @Test
    void customPredicateKeepsOnlyStringTypedFields() {
        Predicate<Field> stringOnly = f -> f.getType().equals(String.class);
        List<Field> result = ReflectionUtils.getDeclaredFields(StandardClass.class, stringOnly);
        // Only the fields of type String should be returned (instanceField, protectedField,
        // packageField, privateField). staticField is int and therefore excluded.
        Set<String> expected = Set.of("instanceField", "protectedField", "packageField", "privateField");
        Set<String> actual = new HashSet<>();
        for (Field f : result) {
            actual.add(f.getName());
        }
        assertEquals(expected, actual);
    }

    @Test
    void customPredicateRejectsAllFields() {
        Predicate<Field> rejectAll = f -> false;
        List<Field> result = ReflectionUtils.getDeclaredFields(StandardClass.class, rejectAll);
        assertTrue(result.isEmpty(), "Predicate that rejects everything should yield an empty list");
    }

    @Test
    void predicateExceptionIsPropagated() {
        Predicate<Field> exploding = f -> {
            throw new IllegalStateException("predicate failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReflectionUtils.getDeclaredFields(StandardClass.class, exploding));
        assertEquals("predicate failure", ex.getMessage());
    }

    @Test
    void emptyClassReturnsEmptyList() {
        List<Field> result = ReflectionUtils.getDeclaredFields(EmptyClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
        assertTrue(result.isEmpty(), "A class with no declared fields should return an empty list");
    }

    @Test
    void staticOnlyClassReturnsEmptyListWithDefaultFilter() {
        List<Field> result = ReflectionUtils.getDeclaredFields(StaticOnlyClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
        assertTrue(result.isEmpty(), "All‑static class should yield empty list when using default filter");
    }

    @Test
    void returnedListIsUnmodifiable() {
        List<Field> result = ReflectionUtils.getDeclaredFields(StandardClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
        assertThrows(UnsupportedOperationException.class, () -> result.add(null), "Attempting to modify the returned list must throw UnsupportedOperationException");
    }

    @Test
    void subsequentCallsWithSamePredicateReturnSameInstance() {
        Predicate<Field> includeAll = f -> true;
        List<Field> first = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
        List<Field> second = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
        assertSame(first, second, "Identical arguments should retrieve the cached list instance");
    }

    @Test
    void differentPredicatesProduceDistinctCacheEntries() {
        Predicate<Field> includeAll = f -> true;
        Predicate<Field> onlyStatic = f -> Modifier.isStatic(f.getModifiers());
        List<Field> allFields = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
        List<Field> staticFields = ReflectionUtils.getDeclaredFields(MixedFields.class, onlyStatic);
        assertNotSame(allFields, staticFields, "Different predicates must result in different cache entries");
        // Verify that the static‑only list indeed contains only the static field
        assertEquals(1, staticFields.size());
        assertEquals("STATIC_INT", staticFields.get(0).getName());
    }

    @Test
    @Disabled("InaccessibleObjectException depends on module system configuration; " + "enabling this test requires a non‑open module where reflection is prohibited.")
    void inaccessibleObjectExceptionIsPropagated() {
        // Attempt to access a private field of java.lang.System which is in a non‑open module.
        // On JDKs that enforce strong encapsulation this will throw InaccessibleObjectException.
        // The test is disabled by default because it may not fail on all JDK versions.
        assertThrows(InaccessibleObjectException.class, () -> ReflectionUtils.getDeclaredFields(System.class, ReflectionUtils.DEFAULT_FIELD_FILTER));
    }

    @Test
    @Disabled("SecurityManager is deprecated and often disabled; this test demonstrates " + "the intended behaviour but is not reliable on modern JDKs.")
    void securityManagerDeniesReflectiveAccess() {
        // Install a restrictive SecurityManager that denies reflective access.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except reflectively accessing declared members
                if (perm.getName().contains("reflectDeclaredMembers")) {
                    throw new SecurityException("Reflective access denied");
                }
            }
        });
        try {
            assertThrows(SecurityException.class, () -> ReflectionUtils.getDeclaredFields(MixedFields.class, ReflectionUtils.DEFAULT_FIELD_FILTER));
        } finally {
            System.setSecurityManager(original);
        }
    }
}