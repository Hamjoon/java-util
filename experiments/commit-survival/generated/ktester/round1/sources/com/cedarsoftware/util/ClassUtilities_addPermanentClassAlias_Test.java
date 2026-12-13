package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_addPermanentClassAlias_Test {

    private static final String TEST_ALIAS = "testAlias";

    /* --------------------------------------------------------------------- */
    static class InnerTestClass {
        // No implementation needed – used only for its Class object.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
        // Also clear any leftover entries that might have been added by previous tests
        getNameToClassMap().clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any alias that might have been added during the test
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
        getNameToClassMap().clear();
    }

    /**
     * Resolve a class from the textual representation used in the JSON test data.
     */
    private static Class<?> resolveClass(String name) {
        try {
            // Primitive array shortcut
            if ("int[]".equals(name)) {
                return int[].class;
            }
            // Normal fully‑qualified class name
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unable to resolve class: " + name, e);
        }
    }

    private static Stream<Arguments> normalCaseProvider() {
        return Stream.of(Arguments.of("String class with custom alias", "java.lang.String", "MyStringAlias"), Arguments.of("Date class with custom alias", "java.util.Date", "DateAlias"));
    }

    private static Stream<Arguments> nullParameterProvider() {
        return Stream.of(Arguments.of("Null class with non‑null alias", null, "NullClassAlias"), Arguments.of("Non‑null class with null alias", Boolean.class, null), Arguments.of("Both class and alias null", null, null));
    }

    private static Stream<Arguments> emptyOrBlankAliasProvider() {
        return Stream.of(Arguments.of("Empty string alias", "java.lang.Long", ""), Arguments.of("Whitespace‑only alias", "java.lang.Short", "   "));
    }

    private static Stream<Arguments> duplicateClassDifferentAliasProvider() {
        return Stream.of(Arguments.of("First distinct alias for String", "StringAlias1"), Arguments.of("Second distinct alias for String", "StringAlias2"));
    }

    private static Stream<Arguments> complexClassProvider() {
        return Stream.of(Arguments.of("Array class", "int[]", "IntArrayAlias"), Arguments.of("Interface type", "java.util.List", "ListInterfaceAlias"), Arguments.of("Functional interface", "java.lang.Runnable", "RunnableAlias"), Arguments.of("Abstract class", "java.util.AbstractList", "AbstractListAlias"), Arguments.of("Static inner test class", InnerTestClass.class.getName(), "InnerClassAlias"), Arguments.of("Enum type", "java.time.DayOfWeek", "EnumAlias"));
    }

    @Test
    void addPermanentClassAlias_isRetrievableViaForName() {
        // given
        Class<?> expected = String.class;
        // when
        ClassUtilities.addPermanentClassAlias(expected, TEST_ALIAS);
        Class<?> actual = ClassUtilities.forName(TEST_ALIAS, ClassUtilities.class.getClassLoader());
        // then
        assertEquals(expected, actual, "Alias should resolve to the class that was added.");
    }

    @Test
    void addPermanentClassAlias_overwritesExistingAlias() {
        // given
        Class<?> first = Integer.class;
        Class<?> second = Long.class;
        // when
        ClassUtilities.addPermanentClassAlias(first, TEST_ALIAS);
        ClassUtilities.addPermanentClassAlias(second, TEST_ALIAS);
        Class<?> result = ClassUtilities.forName(TEST_ALIAS, ClassUtilities.class.getClassLoader());
        // then
        assertEquals(second, result, "Adding the same alias again should replace the previous mapping.");
    }

    @Test
    void removePermanentClassAlias_preventsFurtherResolution() {
        // given
        ClassUtilities.addPermanentClassAlias(Double.class, TEST_ALIAS);
        // when
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
        Class<?> result = ClassUtilities.forName(TEST_ALIAS, ClassUtilities.class.getClassLoader());
        // then
        assertNull(result, "Removed alias should no longer be resolvable.");
    }

    @Test
    void addPermanentClassAlias_nullClass_throwsNPE() {
        // when / then
        assertThrows(NullPointerException.class, () -> ClassUtilities.addPermanentClassAlias(null, TEST_ALIAS), "Passing a null class should result in a NullPointerException.");
    }

    @Test
    void addPermanentClassAlias_nullAlias_throwsNPE() {
        // when / then
        assertThrows(NullPointerException.class, () -> ClassUtilities.addPermanentClassAlias(String.class, null), "Passing a null alias should result in a NullPointerException.");
    }

    /**
     * Helper to obtain the private static {@code nameToClass} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getNameToClassMap() {
        try {
            Field f = ClassUtilities.class.getDeclaredField("nameToClass");
            f.setAccessible(true);
            return (Map<String, Class<?>>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalCaseProvider")
    void addPermanentClassAlias_normalCases(String description, String className, String alias) {
        Class<?> clazz = resolveClass(className);
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        // Verify via the internal map
        Map<String, Class<?>> map = getNameToClassMap();
        assertTrue(map.containsKey(alias), "Map should contain the alias key.");
        assertEquals(clazz, map.get(alias), description);
        // Verify that forName resolves the same class
        Class<?> resolved = ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader());
        assertEquals(clazz, resolved, "forName should resolve to the class that was added.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentClassAlias_overwriteExistingAlias() {
        Class<?> first = Integer.class;
        Class<?> second = Double.class;
        String alias = "OverwriteAlias";
        // first insertion
        ClassUtilities.addPermanentClassAlias(first, alias);
        assertEquals(first, getNameToClassMap().get(alias));
        // overwrite with a different class
        ClassUtilities.addPermanentClassAlias(second, alias);
        assertEquals(second, getNameToClassMap().get(alias), "Adding the same alias again should replace the previous mapping.");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullParameterProvider")
    void addPermanentClassAlias_nullParameters(String description, Class<?> clazz, String alias) {
        // The method under test does NOT throw NPE; it stores nulls in the map.
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        Map<String, Class<?>> map = getNameToClassMap();
        assertTrue(map.containsKey(alias), "Map should contain the (possibly null) alias key.");
        assertEquals(clazz, map.get(alias), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyOrBlankAliasProvider")
    void addPermanentClassAlias_emptyOrBlankAlias(String description, String className, String alias) {
        Class<?> clazz = resolveClass(className);
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        Map<String, Class<?>> map = getNameToClassMap();
        assertEquals(clazz, map.get(alias), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentClassAlias_specialCharacterAlias() {
        Class<?> clazz = java.math.BigDecimal.class;
        String alias = "Alias-!@#$%^&*()";
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        assertEquals(clazz, getNameToClassMap().get(alias), "Alias containing special characters should be stored correctly.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentClassAlias_aliasSameAsClassName() {
        Class<?> clazz = java.util.ArrayList.class;
        String alias = "java.util.ArrayList";
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        assertEquals(clazz, getNameToClassMap().get(alias), "Using the class's fully‑qualified name as alias should store the mapping.");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("duplicateClassDifferentAliasProvider")
    void addPermanentClassAlias_duplicateClassDifferentAlias(String description, String alias) {
        Class<?> clazz = String.class;
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        assertEquals(clazz, getNameToClassMap().get(alias), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentClassAlias_sameAliasReaddedWithSameClass_idempotent() {
        Class<?> clazz = java.util.HashMap.class;
        String alias = "MapAlias";
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        int sizeAfterFirst = getNameToClassMap().size();
        // Re‑add the exact same pair
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        int sizeAfterSecond = getNameToClassMap().size();
        assertEquals(clazz, getNameToClassMap().get(alias), "Map should still contain the original class for the alias.");
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Adding the same alias‑class pair again must not increase map size.");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("complexClassProvider")
    void addPermanentClassAlias_complexClassTypes(String description, String className, String alias) {
        Class<?> clazz = resolveClass(className);
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        assertEquals(clazz, getNameToClassMap().get(alias), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPermanentClassAlias_largeAliasString() {
        Class<?> clazz = Double.class;
        String alias = "AveryLongAliasString_0123456789_ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz_!@#$%^&*()_End";
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        assertEquals(clazz, getNameToClassMap().get(alias), "Very long alias strings should be stored without truncation.");
    }
}