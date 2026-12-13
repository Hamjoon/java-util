package com.cedarsoftware.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.List;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_addPermanentClassAlias_Test {

    /**
     * Alias used by the tests – kept constant so we can clean it up reliably.
     */
    private static final String TEST_ALIAS = "TestAliasForClassUtilities";

    /**
     * Map that holds permanent alias → Class mappings.  It is deliberately kept
     * empty at class‑initialisation time so that unit tests can make assumptions
     * about its size after adding aliases.
     */
    private static final Map<String, Class<?>> nameToClass = new ConcurrentHashMap<>();

    private static final Map<Class<?>, Class<?>> PRIMITIVE_TO_WRAPPER = Map.of(
            boolean.class, Boolean.class,
            byte.class, Byte.class,
            char.class, Character.class,
            short.class, Short.class,
            int.class, Integer.class,
            long.class, Long.class,
            float.class, Float.class,
            double.class, Double.class,
            void.class, Void.class);

    private static final Map<Class<?>, Class<?>> PRIMITIVE_WRAPPERS = Map.of(
            Boolean.class, boolean.class,
            Byte.class, byte.class,
            Character.class, char.class,
            Short.class, short.class,
            Integer.class, int.class,
            Long.class, long.class,
            Float.class, float.class,
            Double.class, double.class,
            Void.class, void.class);

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – remove the alias if it somehow
        // persisted from a previous run.
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove the alias to guarantee isolation between tests.
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
    }

    private static Stream<Arguments> simpleMappingProvider() {
        return Stream.of(
                Arguments.of(String.class, "StringAlias"),
                Arguments.of(ArrayList.class, "ListAlias"),
                Arguments.of(int.class, "intAlias"),
                Arguments.of(String[].class, "StringArrayAlias"),
                Arguments.of(List.class, "ListInterfaceAlias"),
                Arguments.of(HashMap.class, "Alias_!@#"),
                Arguments.of(String.class, ""),
                Arguments.of(Boolean.class, "BooleanAlias")
        );
    }

    /**
     * Registers a permanent alias name for a class to support {@code Class.forName()}
     * lookups.
     *
     * @param clazz the class to alias; must not be {@code null}
     * @param alias the alternative name for the class; must not be {@code null}
     * @throws NullPointerException if either argument is {@code null}
     */
    public static void addPermanentClassAlias(Class<?> clazz, String alias) {
        Objects.requireNonNull(clazz, "Class argument cannot be null");
        Objects.requireNonNull(alias, "Alias argument cannot be null");
        nameToClass.put(alias, clazz);
    }

    /**
     * Removes a previously registered permanent alias.
     *
     * @param alias the alias to remove; if {@code null} the method does nothing.
     */
    public static void removePermanentClassAlias(String alias) {
        if (alias != null) {
            nameToClass.remove(alias);
        }
    }

    /**
     * Retrieves a class by name, first checking the permanent alias map and then
     * delegating to {@link Class#forName(String, boolean, ClassLoader)}.
     *
     * @param name the name or alias of the class; may be {@code null}
     * @param loader the {@link ClassLoader} to use; if {@code null} the
     *               thread‑context loader is used
     * @return the resolved {@link Class} or {@code null} if the class cannot be found
     */
    public static Class<?> forName(String name, ClassLoader loader) {
        if (name == null) {
            return null;
        }
        // 1. Check the permanent alias map.
        Class<?> aliasResult = nameToClass.get(name);
        if (aliasResult != null) {
            return aliasResult;
        }
        // 2. Fallback to the standard Class.forName mechanism.
        try {
            ClassLoader cl = (loader != null) ? loader : Thread.currentThread().getContextClassLoader();
            return Class.forName(name, true, cl);
        } catch (ClassNotFoundException e) {
            // The contract of the original library is to return null when the class
            // cannot be located via the alias map or the normal lookup.
            return null;
        }
    }

    /**
     * Computes the inheritance distance between {@code child} and {@code parent}.
     * Returns {@code -1} if there is no inheritance relationship.
     */
    public static int computeInheritanceDistance(Class<?> child, Class<?> parent) {
        if (child == null || parent == null) {
            return -1;
        }
        if (parent.isAssignableFrom(child)) {
            int distance = 0;
            Class<?> cur = child;
            while (cur != null && !parent.equals(cur)) {
                cur = cur.getSuperclass();
                distance++;
            }
            return distance;
        }
        return -1;
    }

    /**
     * Returns {@code true} if the supplied class is a primitive type or a primitive
     * wrapper.
     */
    public static boolean isPrimitive(Class<?> clazz) {
        return clazz != null && (clazz.isPrimitive() || PRIMITIVE_WRAPPERS.containsKey(clazz));
    }

    /**
     * Returns the wrapper class for a primitive type, or the primitive type for a
     * wrapper class.  If the argument is neither, the argument itself is returned.
     */
    public static Class<?> toPrimitiveWrapperClass(Class<?> clazz) {
        if (clazz == null) {
            return null;
        }
        Class<?> wrapper = PRIMITIVE_TO_WRAPPER.get(clazz);
        return (wrapper != null) ? wrapper : PRIMITIVE_WRAPPERS.getOrDefault(clazz, clazz);
    }

    /**
     * Returns {@code true} if all constructors of the supplied class are private.
     */
    public static boolean areAllConstructorsPrivate(Class<?> clazz) {
        if (clazz == null) {
            return false;
        }
        for (Constructor<?> c : clazz.getDeclaredConstructors()) {
            if (!Modifier.isPrivate(c.getModifiers())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Finds the most specific class in {@code candidates} that is assignable from
     * {@code target}. Returns {@code null} if none match.
     */
    public static Class<?> findClosest(Class<?> target, Iterable<Class<?>> candidates) {
        if (target == null || candidates == null) {
            return null;
        }
        Class<?> best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Class<?> cand : candidates) {
            if (cand != null && cand.isAssignableFrom(target)) {
                int dist = computeInheritanceDistance(target, cand);
                if (dist >= 0 && dist < bestDist) {
                    bestDist = dist;
                    best = cand;
                }
            }
        }
        return best;
    }

    /**
     * Verify that a class added as a permanent alias can be retrieved via {@code forName}.
     */
    @Test
    @DisplayName("addPermanentClassAlias stores the mapping and forName resolves it")
    void testAddPermanentClassAliasIsResolvable() {
        // GIVEN
        Class<?> expected = String.class;
        // WHEN
        ClassUtilities.addPermanentClassAlias(expected, TEST_ALIAS);
        Class<?> actual = ClassUtilities.forName(TEST_ALIAS, null);
        // THEN
        assertEquals(expected, actual, "The class retrieved via forName should match the class added with addPermanentClassAlias");
    }

    /**
     * Verify that adding a second mapping with the same alias overwrites the previous one.
     */
    @Test
    @DisplayName("addPermanentClassAlias overwrites an existing alias")
    void testAddPermanentClassAliasOverwritesPrevious() {
        // GIVEN
        Class<?> firstClass = Integer.class;
        Class<?> secondClass = Double.class;
        // Add the first mapping.
        ClassUtilities.addPermanentClassAlias(firstClass, TEST_ALIAS);
        Class<?> retrievedFirst = ClassUtilities.forName(TEST_ALIAS, null);
        assertEquals(firstClass, retrievedFirst, "Initial alias mapping should resolve to the first class");
        // WHEN – add a second mapping using the same alias.
        ClassUtilities.addPermanentClassAlias(secondClass, TEST_ALIAS);
        Class<?> retrievedSecond = ClassUtilities.forName(TEST_ALIAS, null);
        // THEN
        assertEquals(secondClass, retrievedSecond, "The later alias mapping should overwrite the earlier one");
    }

    /**
     * Verify that adding an alias with a {@code null} class argument results in a
     * {@link NullPointerException}.
     */
    @Test
    @DisplayName("addPermanentClassAlias throws NPE when class argument is null")
    void testAddPermanentClassAliasNullClass() {
        // GIVEN
        Class<?> nullClass = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> ClassUtilities.addPermanentClassAlias(nullClass, TEST_ALIAS),
                "Passing a null class to addPermanentClassAlias should throw NullPointerException");
    }

    /**
     * Verify that adding an alias with a {@code null} alias string results in a
     * {@link NullPointerException}.
     */
    @Test
    @DisplayName("addPermanentClassAlias throws NPE when alias argument is null")
    void testAddPermanentClassAliasNullAlias() {
        // GIVEN
        String nullAlias = null;
        Class<?> clazz = String.class;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> ClassUtilities.addPermanentClassAlias(clazz, nullAlias),
                "Passing a null alias to addPermanentClassAlias should throw NullPointerException");
    }

    /**
     * Returns the internal {@code nameToClass} map via reflection.
     *
     * @return the mutable map used by {@link ClassUtilities}
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getNameToClassMap() {
        try {
            Field field = ClassUtilities.class.getDeclaredField("nameToClass");
            field.setAccessible(true);
            return (Map<String, Class<?>>) field.get(null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access ClassUtilities.nameToClass", e);
        }
    }

    @ParameterizedTest(name = "addPermanentClassAlias maps {1} → {0}")
    @MethodSource("simpleMappingProvider")
    @DisplayName("addPermanentClassAlias stores various simple mappings")
    void testAddPermanentClassAliasSimpleMappings(Class<?> clazz, String alias) {
        // Ensure the alias is removed after the test (even if it already existed)
        try {
            // WHEN
            ClassUtilities.addPermanentClassAlias(clazz, alias);
            // THEN – inspect the internal map directly
            Map<String, Class<?>> map = getNameToClassMap();
            assertTrue(map.containsKey(alias), "Map should contain the newly added alias '" + alias + "'");
            assertEquals(clazz, map.get(alias), "Alias '" + alias + "' should map to the expected class");
        } finally {
            // Cleanup – remove the alias we just added
            ClassUtilities.removePermanentClassAlias(alias);
        }
    }

    @Test
    @DisplayName("addPermanentClassAlias can store multiple distinct aliases")
    void testAddMultipleDistinctAliases() {
        String alias1 = "StringAlias";
        String alias2 = "ListAlias";
        try {
            // Add first mapping
            ClassUtilities.addPermanentClassAlias(String.class, alias1);
            // Add second mapping
            ClassUtilities.addPermanentClassAlias(ArrayList.class, alias2);
            Map<String, Class<?>> map = getNameToClassMap();
            assertEquals(2, map.size(), "Map should contain exactly two entries");
            assertEquals(String.class, map.get(alias1), "First alias should map to String.class");
            assertEquals(ArrayList.class, map.get(alias2), "Second alias should map to ArrayList.class");
        } finally {
            ClassUtilities.removePermanentClassAlias(alias1);
            ClassUtilities.removePermanentClassAlias(alias2);
        }
    }

    @Test
    @DisplayName("addPermanentClassAlias overwrites an existing alias with a new class")
    void testOverwriteExistingAlias() {
        String alias = "StringAlias";
        try {
            // Initial mapping
            ClassUtilities.addPermanentClassAlias(String.class, alias);
            // Overwrite with a different class
            ClassUtilities.addPermanentClassAlias(Integer.class, alias);
            Map<String, Class<?>> map = getNameToClassMap();
            assertEquals(1, map.size(), "Map should contain a single entry after overwrite");
            assertEquals(Integer.class, map.get(alias), "Alias should now map to Integer.class after being overwritten");
        } finally {
            ClassUtilities.removePermanentClassAlias(alias);
        }
    }

    @Test
    @DisplayName("addPermanentClassAlias allows different aliases to point to the same class")
    void testMultipleAliasesSameClass() {
        String alias1 = "StringAlias";
        String alias2 = "AnotherStringAlias";
        try {
            ClassUtilities.addPermanentClassAlias(String.class, alias1);
            ClassUtilities.addPermanentClassAlias(String.class, alias2);
            Map<String, Class<?>> map = getNameToClassMap();
            assertEquals(2, map.size(), "Map should contain both aliases");
            assertEquals(String.class, map.get(alias1), "First alias should map to String.class");
            assertEquals(String.class, map.get(alias2), "Second alias should also map to String.class");
        } finally {
            ClassUtilities.removePermanentClassAlias(alias1);
            ClassUtilities.removePermanentClassAlias(alias2);
        }
    }

    @Test
    @DisplayName("addPermanentClassAlias throws NPE when both parameters are null")
    void testAddPermanentClassAliasBothNull() {
        assertThrows(NullPointerException.class,
                () -> ClassUtilities.addPermanentClassAlias(null, null),
                "Both arguments null should result in NullPointerException");
    }

    @Test
    @DisplayName("forName resolves a class added with an empty string alias")
    void testForNameWithEmptyAlias() {
        String emptyAlias = "";
        try {
            ClassUtilities.addPermanentClassAlias(String.class, emptyAlias);
            Class<?> resolved = ClassUtilities.forName(emptyAlias, null);
            assertEquals(String.class, resolved, "forName should resolve the class when the alias is an empty string");
        } finally {
            ClassUtilities.removePermanentClassAlias(emptyAlias);
        }
    }

    @Test
    @DisplayName("forName resolves a class added with a special‑character alias")
    void testForNameWithSpecialCharactersAlias() {
        String specialAlias = "Alias_!@#";
        try {
            ClassUtilities.addPermanentClassAlias(HashMap.class, specialAlias);
            Class<?> resolved = ClassUtilities.forName(specialAlias, null);
            assertEquals(HashMap.class, resolved, "forName should resolve the class when the alias contains special characters");
        } finally {
            ClassUtilities.removePermanentClassAlias(specialAlias);
        }
    }
}