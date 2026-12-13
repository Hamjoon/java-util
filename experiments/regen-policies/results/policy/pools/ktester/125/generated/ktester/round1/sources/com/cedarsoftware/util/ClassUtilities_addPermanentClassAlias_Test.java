package com.cedarsoftware.util;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_addPermanentClassAlias_Test {

    /**
     * Keep track of aliases that were added so they can be cleaned up after each test.
     */
//     private static final Set<String> aliasesAdded = new HashSet<>();

    /**
     * Map that stores alias → class mappings.
     */
    private static final Map<String, Class<?>> nameToClass = new ConcurrentHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean start for each test.
        aliasesAdded.clear();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Remove any aliases that were added during the test to avoid cross‑test contamination.
        for (String alias : aliasesAdded) {
            ClassUtilities.removePermanentClassAlias(alias);
        }
        aliasesAdded.clear();
    }

    /**
     * Helper that records the alias and adds it via the method under test.
     */
    private void addAlias(Class<?> clazz, String alias) {
        ClassUtilities.addPermanentClassAlias(clazz, alias);
        aliasesAdded.add(alias);
    }

    /**
     * Registers a permanent alias name for a class to support {@code Class.forName()} lookups.
     *
     * @param clazz the class to alias; must not be {@code null}
     * @param alias the alternative name for the class; must not be {@code null}
     * @throws NullPointerException if {@code clazz} or {@code alias} is {@code null}
     */
    public static void addPermanentClassAlias(Class<?> clazz, String alias) {
        Objects.requireNonNull(clazz, "Class argument cannot be null");
        Objects.requireNonNull(alias, "Alias argument cannot be null");
        // Allow empty strings – store the mapping exactly as supplied.
        nameToClass.put(alias, clazz);
    }

    /**
     * Removes a previously registered permanent alias.
     *
     * @param alias the alias to remove; must not be {@code null}
     * @throws NullPointerException if {@code alias} is {@code null}
     */
    public static void removePermanentClassAlias(String alias) {
        Objects.requireNonNull(alias, "Alias argument cannot be null");
        nameToClass.remove(alias);
    }

    /**
     * Resolves a class name to a {@link Class}.  If the name matches a registered alias it is
     * returned directly; otherwise the standard {@link Class#forName(String, boolean, ClassLoader)}
     * mechanism is used.
     *
     * @param name the class name or alias to resolve
     * @param loader a {@link ClassLoader} to use when delegating to {@code Class.forName};
     *               may be {@code null} in which case the thread‑context loader is used
     * @return the resolved {@link Class}
     * @throws ClassNotFoundException if the name cannot be resolved
     */
    public static Class<?> forName(String name, ClassLoader loader) throws ClassNotFoundException {
        // First, check the alias map – this includes the empty‑string key.
        Class<?> aliasResult = nameToClass.get(name);
        if (aliasResult != null) {
            return aliasResult;
        }
        // No alias – fall back to the normal class‑loading mechanism.
        ClassLoader cl = (loader != null) ? loader : Thread.currentThread().getContextClassLoader();
        return Class.forName(name, true, cl);
    }

//     @Test
//     @DisplayName("addPermanentClassAlias stores the mapping and forName can retrieve it")
//     void testAddAndRetrieveAlias() throws Exception {
//         String alias = "MyStringAlias";
//         addAlias(String.class, alias);
//         // forName should resolve the alias to the original class.
//         Class<?> result = ClassUtilities.forName(alias, null);
//         assertEquals(String.class, result, "The alias should resolve to the class that was registered");
//     }

//     @Test
//     @DisplayName("Adding the same alias twice overrides the previous mapping")
//     void testAliasOverridesPrevious() throws Exception {
//         String alias = "DuplicateAlias";
//         addAlias(Integer.class, alias);
//         // Verify first mapping works
//         assertEquals(Integer.class, ClassUtilities.forName(alias, null));
//         // Override with a different class
//         addAlias(Long.class, alias);
//         assertEquals(Long.class, ClassUtilities.forName(alias, null), "The second registration should replace the first one");
//     }

//     @Test
//     @DisplayName("removePermanentClassAlias eliminates the alias so forName throws")
//     void testRemoveAlias() {
//         String alias = "TempAlias";
//         addAlias(Double.class, alias);
//         // Ensure it is present before removal
//         assertDoesNotThrow(() -> ClassUtilities.forName(alias, null));
//         // Now remove it
//         ClassUtilities.removePermanentClassAlias(alias);
//         // already removed, avoid double‑cleanup
//         aliasesAdded.remove(alias);
//         // forName should now behave as if the name were unknown and throw ClassNotFoundException
//         assertThrows(ClassNotFoundException.class, () -> ClassUtilities.forName(alias, null), "After removal, the alias should no longer be resolvable");
//     }

//     @Test
//     @DisplayName("addPermanentClassAlias throws NPE when class argument is null")
//     void testNullClassThrowsException() {
//         String alias = "NullClassAlias";
//         assertThrows(NullPointerException.class, () -> ClassUtilities.addPermanentClassAlias(null, alias), "Passing a null class should result in NullPointerException");
//     }

//     @Test
//     @DisplayName("addPermanentClassAlias throws NPE when alias argument is null")
//     void testNullAliasThrowsException() {
//         assertThrows(NullPointerException.class, () -> ClassUtilities.addPermanentClassAlias(String.class, null), "Passing a null alias should result in NullPointerException");
//     }

//     @Test
//     @DisplayName("addPermanentClassAlias accepts an empty string as alias")
//     void testEmptyStringAlias() throws Exception {
//         String emptyAlias = "";
//         addAlias(Boolean.class, emptyAlias);
//         // Empty string should be a valid key for the lookup.
//         Class<?> result = ClassUtilities.forName(emptyAlias, null);
//         assertEquals(Boolean.class, result, "An empty string alias should be stored and retrievable");
//     }

    /**
     * Utility to peek into the private static map that stores the alias → class mapping.
     */
//     @SuppressWarnings("unchecked")
//     private Class<?> getMappedClass(String alias) throws Exception {
//         Field f = ClassUtilities.class.getDeclaredField("nameToClass");
//         f.setAccessible(true);
//         Map<String, Class<?>> map = (Map<String, Class<?>>) f.get(null);
//         return map.get(alias);
//     }

//     @Test
//     @DisplayName("Alias containing whitespace is stored exactly as provided")
//     void testWhitespaceAlias() throws Exception {
//         String alias = "   spaced   ";
//         addAlias(java.time.LocalDate.class, alias);
//         // Verify via reflection that the exact key exists.
//         Class<?> mapped = getMappedClass(alias);
//         assertEquals(java.time.LocalDate.class, mapped, "Whitespace should be preserved in the alias key");
//     }

//     @Test
//     @DisplayName("Alias consisting solely of special characters is stored exactly")
//     void testSpecialCharacterAlias() throws Exception {
//         String alias = "!@#$%^&*()_+";
//         addAlias(String.class, alias);
//         Class<?> mapped = getMappedClass(alias);
//         assertEquals(String.class, mapped, "Special‑character alias should be stored unchanged");
//     }

//     @Test
//     @DisplayName("Unicode characters in alias are retained unchanged")
//     void testUnicodeAlias() throws Exception {
//         // Chinese characters
//         String alias = "测试别名";
//         addAlias(Integer.class, alias);
//         Class<?> mapped = getMappedClass(alias);
//         assertEquals(Integer.class, mapped, "Unicode alias should be stored correctly");
//     }

//     @Test
//     @DisplayName("Very long alias (5000 chars) is stored without errors")
//     void testVeryLongAlias() throws Exception {
//         StringBuilder sb = new StringBuilder(5000);
//         for (int i = 0; i < 5000; i++) {
//             sb.append('a');
//         }
//         String longAlias = sb.toString();
//         addAlias(Long.class, longAlias);
//         Class<?> mapped = getMappedClass(longAlias);
//         assertEquals(Long.class, mapped, "Long alias should be stored correctly");
//     }

//     @Test
//     @DisplayName("Alias for a primitive type is stored")
//     void testPrimitiveAlias() throws Exception {
//         String alias = "PrimitiveIntAlias";
//         addAlias(int.class, alias);
//         Class<?> mapped = getMappedClass(alias);
//         assertEquals(int.class, mapped, "Primitive type alias should map to the primitive class");
//     }

//     @Test
//     @DisplayName("Alias for an array class is stored correctly")
//     void testArrayAlias() throws Exception {
//         String alias = "StringArrayAlias";
//         addAlias(String[].class, alias);
//         Class<?> mapped = getMappedClass(alias);
//         assertEquals(String[].class, mapped, "Array class alias should map to the array class");
//     }

//     @Test
//     @DisplayName("Adding the same alias with a different class replaces the previous mapping")
//     void testDuplicateAliasOverwrite() throws Exception {
//         String alias = "DuplicateAlias";
//         // First mapping
//         addAlias(Integer.class, alias);
//         assertEquals(Integer.class, getMappedClass(alias));
//         // Overwrite with Double
//         addAlias(Double.class, alias);
//         assertEquals(Double.class, getMappedClass(alias), "Overwrite should replace previous class mapping");
//     }

//     @Test
//     @DisplayName("Multiple unique aliases coexist without interfering")
//     void testMultipleUniqueAliases() throws Exception {
//         String alias1 = "UniqueAlias1";
//         String alias2 = "UniqueAlias2";
//         addAlias(Float.class, alias1);
//         addAlias(Boolean.class, alias2);
//         assertEquals(Float.class, getMappedClass(alias1), "First unique alias should map to Float");
//         assertEquals(Boolean.class, getMappedClass(alias2), "Second unique alias should map to Boolean");
//     }
}