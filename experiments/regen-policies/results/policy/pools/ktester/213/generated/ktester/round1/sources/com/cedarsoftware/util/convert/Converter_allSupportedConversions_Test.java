package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.Converter.ConversionPair;
import org.junit.jupiter.api.function.Executable;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Instant;

@ExtendWith(MockitoExtension.class)
class Converter_allSupportedConversions_Test {

    /**
     * Holds the private static {@code CONVERSION_DB} field.
     */
    private static Field CONVERSION_DB_FIELD;

    /**
     * Holds the private static {@code USER_DB} field.
     */
    private static Field USER_DB_FIELD;

    /**
     * Runs once before all tests – initialise reflective access to the private static maps.
     */
    @BeforeAll
    static void initReflection() throws Exception {
        CONVERSION_DB_FIELD = Converter.class.getDeclaredField("CONVERSION_DB");
        CONVERSION_DB_FIELD.setAccessible(true);
        USER_DB_FIELD = Converter.class.getDeclaredField("USER_DB");
        USER_DB_FIELD.setAccessible(true);
    }

    /**
     * Runs before each test – clears both built‑in and user conversion databases.
     */
    @BeforeEach
    void clearConversionDatabases() throws Exception {
        // injected TestInfo
        // Always clear user‑defined conversions.
        @SuppressWarnings("unchecked")
        Map<?, ?> userDb = (Map<?, ?>) USER_DB_FIELD.get(null);
        userDb.clear();
        // Only clear the built‑in DB for the specific test that expects an empty map.
//         boolean clearBuiltIn = testInfo.getTestMethod().map(m -> "emptyConversionDatabases".equals(m.getName())).orElse(false);
        if (clearBuiltIn) {
            @SuppressWarnings("unchecked")
            Map<?, ?> convDb = (Map<?, ?>) CONVERSION_DB_FIELD.get(null);
            convDb.clear();
        }
    }

    /**
     * Registers a dummy conversion directly into the built‑in {@code CONVERSION_DB}.
     *
     * @param source source class
     * @param target target class
     */
    private static void addBuiltInConversion(Class<?> source, Class<?> target) throws Exception {
        @SuppressWarnings("unchecked")
        Map<ConversionPair, Convert<?>> db = (Map<ConversionPair, Convert<?>>) CONVERSION_DB_FIELD.get(null);
        db.put(Converter.pair(source, target), (from, conv) -> from);
    }

    /**
     * Registers a dummy conversion via the public {@code addConversion} API
     * (which stores the conversion in {@code USER_DB}).
     *
     * @param source source class
     * @param target target class
     */
    private static void addUserConversion(Class<?> source, Class<?> target) {
        Converter.addConversion(source, target, (from, conv) -> from);
    }

    /**
     * Asserts that executing {@code executable} throws one of the supplied exception types.
     */
    private static void assertThrowsAnyOf(Class<? extends Throwable> expected1, Class<? extends Throwable> expected2, Executable executable) {
        try {
            executable.execute();
            fail("Expected one of " + expected1.getSimpleName() + " or " + expected2.getSimpleName() + " to be thrown");
        } catch (Throwable actual) {
            if (!expected1.isInstance(actual) && !expected2.isInstance(actual)) {
                fail("Unexpected exception type thrown: " + actual);
            }
        }
    }

    /**
     * Basic sanity check – the map is non‑null and contains entries.
     */
    @Test
    void shouldReturnNonEmptyMap() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map, "The returned map must not be null");
        assertFalse(map.isEmpty(), "The returned map must contain at least one conversion pair");
    }

    /**
     * Verify that the map is sorted by the source class name.
     */
    @Test
    void shouldReturnMapSortedBySourceClassName() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertTrue(map instanceof TreeMap, "The implementation should be a TreeMap");
        if (map.size() >= 2) {
            Class<?> first = map.keySet().iterator().next();
            Class<?> second = map.keySet().stream().skip(1).findFirst().orElseThrow();
            int compare = first.getName().compareTo(second.getName());
            assertTrue(compare < 0, () -> "Expected first key '" + first.getName() + "' to sort before second key '" + second.getName() + "'");
        }
    }

    /**
     * Verify that a few well‑known conversion pairs are present.
     */
    @Test
    void shouldContainKnownConversionPairs() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        // String → Integer
        assertTrue(map.containsKey(String.class), "Map should contain a key for String.class");
        assertTrue(map.get(String.class).contains(Integer.class), "String should be convertible to Integer");
        // Integer → String
        assertTrue(map.containsKey(Integer.class), "Map should contain a key for Integer.class");
        assertTrue(map.get(Integer.class).contains(String.class), "Integer should be convertible to String");
        // Date → Long (epoch milliseconds)
        assertTrue(map.containsKey(java.util.Date.class), "Map should contain a key for Date.class");
        assertTrue(map.get(java.util.Date.class).contains(Long.class), "Date should be convertible to Long");
        // UUID → String
        assertTrue(map.containsKey(java.util.UUID.class), "Map should contain a key for UUID.class");
        assertTrue(map.get(java.util.UUID.class).contains(String.class), "UUID should be convertible to String");
    }

    /**
     * Adding a custom conversion should be reflected in the result of allSupportedConversions().
     */
    @Test
    void customConversionShouldBeVisibleInAllSupportedConversions() {
        ConverterOptions options = new ConverterOptions() {

            @Override
            public java.util.Map<ConversionPair, Convert<?>> getConverterOverrides() {
                java.util.Map<ConversionPair, Convert<?>> map = new java.util.HashMap<>();
                map.put(Converter.pair(Boolean.class, String.class), (from, conv) -> ((Boolean) from) ? "true" : "false");
                return map;
            }

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }
        };
        new Converter(options);
        Map<Class<?>, Set<Class<?>>> all = Converter.allSupportedConversions();
        assertTrue(all.containsKey(Boolean.class), "Custom source type Boolean must be present");
        assertTrue(all.get(Boolean.class).contains(String.class), "Custom conversion Boolean → String must be reported");
    }

    /**
     * Empty conversion databases – expect an empty map.
     */
    @Test
    void emptyConversionDatabases() {
        Map<Class<?>, Set<Class<?>>> result = Converter.allSupportedConversions();
        assertNotNull(result);
        assertTrue(result.isEmpty(), "When both DBs are empty the map must be empty");
    }

    /**
     * Single built‑in conversion – only String → Integer should be present.
     */
    @Test
    void singleBuiltInConversion() throws Exception {
        addBuiltInConversion(String.class, Integer.class);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertEquals(1, map.size(), "Map must contain exactly one source class");
        assertTrue(map.containsKey(String.class), "Source key must be String.class");
        assertEquals(Set.of(Integer.class), map.get(String.class), "Target set must contain only Integer.class");
    }

    /**
     * User‑defined conversion does not replace built‑in; both appear.
     */
    @Test
    void userDefinedConversionOverridesBuiltIn() throws Exception {
        addBuiltInConversion(String.class, Integer.class);
        addUserConversion(String.class, LocalDate.class);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertEquals(1, map.size(), "Only one source class (String) expected");
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertEquals(Set.of(Integer.class, LocalDate.class), targets, "Both built‑in and user targets must be present");
    }

    /**
     * Multiple sources and targets across both DBs.
     */
    @Test
    void multipleSourcesAndTargets() throws Exception {
        addBuiltInConversion(Integer.class, Long.class);
        addBuiltInConversion(Integer.class, BigDecimal.class);
        addBuiltInConversion(LocalDate.class, LocalDateTime.class);
        addUserConversion(String.class, Boolean.class);
        addUserConversion(String.class, UUID.class);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertEquals(3, map.size(), "Three distinct source classes expected");
        assertEquals(Set.of(Long.class, BigDecimal.class), map.get(Integer.class));
        assertEquals(Set.of(LocalDateTime.class), map.get(LocalDate.class));
        assertEquals(Set.of(Boolean.class, UUID.class), map.get(String.class));
    }

    /**
     * Verify that the returned map respects alphabetical ordering of fully‑qualified class names.
     */
    @Test
    void resultMapIsSortedBySourceClassName() throws Exception {
        addBuiltInConversion(Integer.class, Long.class);
        addBuiltInConversion(String.class, Boolean.class);
        addBuiltInConversion(LocalDate.class, LocalDateTime.class);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertTrue(map instanceof TreeMap, "Implementation must be a TreeMap");
        List<String> orderedNames = new ArrayList<>();
        for (Class<?> key : map.keySet()) {
            orderedNames.add(key.getName());
        }
        List<String> expected = List.of(Integer.class.getName(), LocalDate.class.getName(), String.class.getName());
        assertEquals(expected, orderedNames, "Keys must be sorted alphabetically by fully‑qualified name");
    }

    /**
     * The map returned is a snapshot – later DB modifications must not affect the captured map.
     */
    @Test
    void returnedMapIndependentFromInternalDbAfterCall() throws Exception {
        addBuiltInConversion(String.class, Integer.class);
        Map<Class<?>, Set<Class<?>>> first = Converter.allSupportedConversions();
        addUserConversion(String.class, Boolean.class);
        assertEquals(Set.of(Integer.class), first.get(String.class));
        Map<Class<?>, Set<Class<?>>> second = Converter.allSupportedConversions();
        assertEquals(Set.of(Integer.class, Boolean.class), second.get(String.class));
    }

    /**
     * Duplicate registration in the same DB must not create duplicate set entries.
     */
    @Test
    void duplicateConversionInSameDb() throws Exception {
        addBuiltInConversion(String.class, Integer.class);
        addBuiltInConversion(String.class, Integer.class);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertEquals(1, map.size());
        assertEquals(Set.of(Integer.class), map.get(String.class));
    }

    /**
     * Duplicate conversion across DBs must still result in a single set entry.
     */
    @Test
    void duplicateConversionAcrossDbs() throws Exception {
        addBuiltInConversion(String.class, Integer.class);
        addUserConversion(String.class, Integer.class);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertEquals(1, map.size());
        assertEquals(Set.of(Integer.class), map.get(String.class));
    }

    /**
     * Deep independence – mutating the returned map must not affect subsequent calls.
     */
    @Test
    void returnedMapDeepIndependenceAfterModification() throws Exception {
        addBuiltInConversion(String.class, Integer.class);
        Map<Class<?>, Set<Class<?>>> first = Converter.allSupportedConversions();
        first.get(String.class).remove(Integer.class);
        Map<Class<?>, Set<Class<?>>> second = Converter.allSupportedConversions();
        assertEquals(Set.of(Integer.class), second.get(String.class));
    }

    /**
     * Colliding simple names – ensure ordering by fully‑qualified name and correct targets.
     */
    @Test
    void sortingWithCollidingSimpleNames() throws Exception {
        addBuiltInConversion(java.sql.Date.class, Long.class);
        addBuiltInConversion(java.util.Date.class, Long.class);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertTrue(map instanceof TreeMap);
        Iterator<Class<?>> it = map.keySet().iterator();
        Class<?> first = it.next();
        Class<?> second = it.next();
        assertEquals(java.sql.Date.class, first);
        assertEquals(java.util.Date.class, second);
        assertEquals(Set.of(Long.class), map.get(java.sql.Date.class));
        assertEquals(Set.of(Long.class), map.get(java.util.Date.class));
    }

    /**
     * Single source with many distinct targets – all must be present.
     */
    @Test
    void singleSourceManyTargets() throws Exception {
        addBuiltInConversion(Integer.class, Long.class);
        addBuiltInConversion(Integer.class, BigDecimal.class);
        addBuiltInConversion(Integer.class, Double.class);
        addBuiltInConversion(Integer.class, String.class);
        addBuiltInConversion(Integer.class, Instant.class);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertEquals(1, map.size());
        assertEquals(Set.of(Long.class, BigDecimal.class, Double.class, String.class, Instant.class), map.get(Integer.class));
    }

    /**
     * Null source class registration must throw NullPointerException and leave DB unchanged.
     */
    @Test
    void nullSourceClassRegistration() {
        assertThrows(NullPointerException.class, () -> Converter.addConversion(null, Integer.class, (obj, conv) -> obj));
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertTrue(map.isEmpty(), "Map must stay empty after failed registration");
    }

    /**
     * Null target class registration must throw NullPointerException and leave DB unchanged.
     */
    @Test
    void nullTargetClassRegistration() {
        assertThrows(NullPointerException.class, () -> Converter.addConversion(String.class, null, (obj, conv) -> obj));
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertTrue(map.isEmpty(), "Map must stay empty after failed registration");
    }

    /**
     * Null conversion method registration must throw IllegalArgumentException (or NPE) and DB unchanged.
     */
    @Test
    void nullConversionMethodRegistration() {
        assertThrowsAnyOf(IllegalArgumentException.class, NullPointerException.class, () -> Converter.addConversion(String.class, Integer.class, null));
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertTrue(map.isEmpty(), "Map must stay empty after failed registration");
    }
}