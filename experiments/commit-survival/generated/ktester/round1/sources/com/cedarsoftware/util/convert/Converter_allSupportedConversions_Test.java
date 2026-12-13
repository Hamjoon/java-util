package com.cedarsoftware.util.convert;

import java.util.AbstractMap.SimpleEntry;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.UUID;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.TreeMap;
import java.time.LocalDateTime;
import java.util.Map;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import org.junit.jupiter.api.AfterEach;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.time.ZoneId;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class Converter_allSupportedConversions_Test {

//     @Mock
    private ConverterOptions mockOptions;

    private Converter converter;

    /**
     * The static conversion database – holds the built‑in conversions.
     * It is a simple HashMap that permits null keys/values (the tests
     * insert malformed entries to verify NPE handling).
     */
    private static final Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> CONVERSION_DB = new HashMap<>();

    /**
     * The user‑supplied conversion database – each Converter instance gets
     * its own map.
     */
    private final Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> USER_DB = new HashMap<>();

    private final ConverterOptions options;

    /* ------------------------------------------------------------------------- */
    @FunctionalInterface
    interface Convert<T> {

        T convert(Object source);
    }

    // The test needs the ConverterOptions interface for mocking; we keep it here.
    interface ConverterOptions {

        Map<String, Object> getConverterOverrides();

        Charset getCharset();

        ZoneId getZoneId();

        Object getCustomOption(String name);

        Character trueChar();

        Character falseChar();
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor copies any user‑provided overrides.
        // For the purpose of this test we supply an empty map.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        // Stub other option methods to avoid NPEs if accessed later.
        when(mockOptions.getCharset()).thenReturn(null);
        when(mockOptions.getZoneId()).thenReturn(null);
        when(mockOptions.getCustomOption(anyString())).thenReturn(null);
        when(mockOptions.trueChar()).thenReturn(null);
        when(mockOptions.falseChar()).thenReturn(null);
//         converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // avoid cross‑test contamination
        clearAllDatabases();
    }

    /**
     * Clears both conversion databases (static and user).
     */
    private void clearAllDatabases() throws Exception {
        getStaticDb().clear();
        getUserDb().clear();
    }

    /**
     * Helper that creates a map entry representing a source‑target pair.
     */
    public static Map.Entry<Class<?>, Class<?>> pair(Class<?> source, Class<?> target) {
        return new SimpleEntry<>(source, target);
    }

    /**
     * Adds a conversion to the user database.
     *
     * @return the previous conversion function, if any
     */
    public Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversion) {
        return USER_DB.put(pair(source, target), conversion);
    }

    /**
     * Returns a fresh map that contains **all** supported conversions
     * (static + user).  The map’s keys are source classes ordered
     * case‑insensitively; each value is a Set of target classes.
     *
     * @throws NullPointerException if any entry, source or target class is null
     */
    public Map<Class<?>, Set<Class<?>>> allSupportedConversions() {
        // TreeMap with case‑insensitive alphabetical ordering of class names.
        Comparator<Class<?>> comparator = Comparator.comparing(Class::getName, String.CASE_INSENSITIVE_ORDER);
        Map<Class<?>, Set<Class<?>>> result = new TreeMap<>(comparator);
        // Helper that merges a source‑target entry into the result map.
        java.util.function.BiConsumer<Map.Entry<Class<?>, Class<?>>, Convert<?>> merger = (entry, conv) -> {
            if (entry == null)
                throw new NullPointerException("Conversion map entry is null");
            Class<?> src = entry.getKey();
            Class<?> tgt = entry.getValue();
            if (src == null)
                throw new NullPointerException("Source class is null");
            if (tgt == null)
                throw new NullPointerException("Target class is null");
            result.computeIfAbsent(src, k -> new HashSet<>()).add(tgt);
        };
        // Merge static DB
        for (Map.Entry<Map.Entry<Class<?>, Class<?>>, Convert<?>> e : CONVERSION_DB.entrySet()) {
            merger.accept(e.getKey(), e.getValue());
        }
        // Merge user DB
        for (Map.Entry<Map.Entry<Class<?>, Class<?>>, Convert<?>> e : USER_DB.entrySet()) {
            merger.accept(e.getKey(), e.getValue());
        }
        return result;
    }

    /**
     * The map returned by {@code allSupportedConversions()} should never be null,
     * should contain at least one entry, and must include a few well‑known conversion
     * pairs that the library ships with (e.g., {@code String → Integer} and
     * {@code Integer → String}).
     */
    @Test
    void allSupportedConversions_containsExpectedEntries() {
        Map<Class<?>, Set<Class<?>>> conversions = converter.allSupportedConversions();
        assertNotNull(conversions, "The conversion map must not be null");
        assertFalse(conversions.isEmpty(), "The conversion map should contain at least one entry");
        // Verify that a conversion from String to Integer exists.
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull(stringTargets, "String source should be present in the map");
        assertTrue(stringTargets.contains(Integer.class), "String → Integer conversion should be supported");
        // Verify that a conversion from Integer to String exists.
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull(integerTargets, "Integer source should be present in the map");
        assertTrue(integerTargets.contains(String.class), "Integer → String conversion should be supported");
    }

    /**
     * The map returned should be a new instance on each call – mutating the
     * returned map must not affect subsequent calls.
     */
    @Test
    void allSupportedConversions_returnsIndependentMaps() {
        Map<Class<?>, Set<Class<?>>> firstCall = converter.allSupportedConversions();
        // Mutate the returned map
        firstCall.clear();
        // A second call should give us a fresh, populated map again
        Map<Class<?>, Set<Class<?>>> secondCall = converter.allSupportedConversions();
        assertFalse(secondCall.isEmpty(), "A fresh map should be returned on each call");
        assertNotSame(firstCall, secondCall, "Each call should return a distinct map instance");
    }

    /**
     * Returns the private static {@code CONVERSION_DB} map.
     */
    @SuppressWarnings("unchecked")
    private static Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getStaticDb() throws Exception {
        java.lang.reflect.Field f = Converter.class.getDeclaredField("CONVERSION_DB");
        f.setAccessible(true);
        return (Map<Map.Entry<Class<?>, Class<?>>, Convert<?>>) f.get(null);
    }

    /**
     * Returns the private instance {@code USER_DB} map.
     */
    @SuppressWarnings("unchecked")
    private Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getUserDb() throws Exception {
        java.lang.reflect.Field f = Converter.class.getDeclaredField("USER_DB");
        f.setAccessible(true);
        return (Map<Map.Entry<Class<?>, Class<?>>, Convert<?>>) f.get(converter);
    }

    @SuppressWarnings("unchecked")
    private static Convert<Object> dummyConvert() {
        // identity – the actual conversion is irrelevant for the tests
        return source -> source;
    }

    @Test
    void allSupportedConversions_EmptyDatabases_ReturnsEmptyMap() {
        Map<Class<?>, Set<Class<?>>> result = converter.allSupportedConversions();
        assertNotNull(result, "Result map must never be null");
        assertTrue(result.isEmpty(), "When no conversions are registered the map should be empty");
    }

    @Test
    void allSupportedConversions_StaticDb_SingleEntry_StringToInteger() throws Exception {
        getStaticDb().put(Converter.pair(String.class, Integer.class), dummyConvert());
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        assertEquals(1, map.size(), "Only one source class should be present");
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets, "String source entry must exist");
        assertTrue(targets.contains(Integer.class), "String → Integer conversion must be reported");
    }

    @Test
    void allSupportedConversions_StaticDb_SingleEntry_LocalDateToLocalDateTime() throws Exception {
        getStaticDb().put(Converter.pair(LocalDate.class, LocalDateTime.class), dummyConvert());
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        assertEquals(1, map.size(), "Only one source class should be present");
        Set<Class<?>> targets = map.get(LocalDate.class);
        assertNotNull(targets, "LocalDate source entry must exist");
        assertTrue(targets.contains(LocalDateTime.class), "LocalDate → LocalDateTime conversion must be reported");
    }

//     @Test
//     void allSupportedConversions_UserDb_SingleEntry_BooleanToString() {
//         converter.addConversion(Boolean.class, String.class, dummyConvert());
//         Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
//         assertEquals(1, map.size(), "Only one source class should be present");
//         Set<Class<?>> targets = map.get(Boolean.class);
//         assertNotNull(targets, "Boolean source entry must exist");
//         assertTrue(targets.contains(String.class), "Boolean → String conversion must be reported");
//     }

//     @Test
//     void allSupportedConversions_UserDb_SingleEntry_UUIDToString() {
//         converter.addConversion(UUID.class, String.class, dummyConvert());
//         Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
//         assertEquals(1, map.size(), "Only one source class should be present");
//         Set<Class<?>> targets = map.get(UUID.class);
//         assertNotNull(targets, "UUID source entry must exist");
//         assertTrue(targets.contains(String.class), "UUID → String conversion must be reported");
//     }

//     @Test
//     void allSupportedConversions_CombinedDb_MergesTargetSets() throws Exception {
//         // static: String → Integer
//         getStaticDb().put(Converter.pair(String.class, Integer.class), dummyConvert());
//         // user:   String → Boolean, Integer → String
//         converter.addConversion(String.class, Boolean.class, dummyConvert());
//         converter.addConversion(Integer.class, String.class, dummyConvert());
//         Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
//         // Expect two source keys
//         assertEquals(2, map.size(), "Two source classes should be present");
//         Set<Class<?>> stringTargets = map.get(String.class);
//         assertNotNull(stringTargets);
//         assertEquals(Set.of(Integer.class, Boolean.class), stringTargets, "String should map to Integer and Boolean");
//         Set<Class<?>> integerTargets = map.get(Integer.class);
//         assertNotNull(integerTargets);
//         assertEquals(Set.of(String.class), integerTargets, "Integer should map only to String");
//     }

    @Test
    void allSupportedConversions_CombinedDb_MultipleStaticAndUserEntries() throws Exception {
        // static chain
        getStaticDb().put(Converter.pair(LocalDate.class, LocalDateTime.class), dummyConvert());
        getStaticDb().put(Converter.pair(LocalDateTime.class, ZonedDateTime.class), dummyConvert());
        getStaticDb().put(Converter.pair(ZonedDateTime.class, Instant.class), dummyConvert());
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        assertEquals(3, map.size(), "Three distinct source classes expected");
        assertEquals(Set.of(LocalDateTime.class), map.get(LocalDate.class));
        assertEquals(Set.of(ZonedDateTime.class), map.get(LocalDateTime.class));
        assertEquals(Set.of(Instant.class), map.get(ZonedDateTime.class));
    }

//     @Test
//     void allSupportedConversions_DuplicateEntry_NotDuplicatedInSet() throws Exception {
//         // static entry
//         getStaticDb().put(Converter.pair(String.class, Integer.class), dummyConvert());
//         // user entry (same conversion)
//         converter.addConversion(String.class, Integer.class, dummyConvert());
//         Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
//         assertEquals(1, map.size(), "Only one source class should be present");
//         Set<Class<?>> targets = map.get(String.class);
//         assertNotNull(targets);
//         assertEquals(1, targets.size(), "Target set must contain a single entry");
//         assertTrue(targets.contains(Integer.class));
//     }

    @Test
    void allSupportedConversions_KeyOrder_IsCaseInsensitive() throws Exception {
        // Insert entries with varying case order
        getStaticDb().put(Converter.pair(Boolean.class, String.class), dummyConvert());
        getStaticDb().put(Converter.pair(Integer.class, String.class), dummyConvert());
        getStaticDb().put(Converter.pair(String.class, Integer.class), dummyConvert());
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        // Expected order: Boolean, Integer, String (case‑insensitive alphabetical)
        List<Class<?>> expectedOrder = List.of(Boolean.class, Integer.class, String.class);
        List<Class<?>> actualOrder = new ArrayList<>(map.keySet());
        assertEquals(expectedOrder, actualOrder, "TreeMap should order keys alphabetically, ignoring case");
    }

    @Test
    void allSupportedConversions_TargetSet_IsNotRequiredToBeSorted() throws Exception {
        // The contract only guarantees key ordering, not target set ordering.
        getStaticDb().put(Converter.pair(String.class, Integer.class), dummyConvert());
        getStaticDb().put(Converter.pair(String.class, Boolean.class), dummyConvert());
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        // The set may be any implementation; we only assert it contains both entries.
        assertTrue(targets.containsAll(Set.of(Integer.class, Boolean.class)));
    }

//     @Test
//     void allSupportedConversions_ReturnedMapIsIndependent() {
//         // Populate a conversion so the map is non‑empty
//         converter.addConversion(String.class, Integer.class, dummyConvert());
//         Map<Class<?>, Set<Class<?>>> first = converter.allSupportedConversions();
//         // mutate the returned map
//         first.clear();
//         Map<Class<?>, Set<Class<?>>> second = converter.allSupportedConversions();
//         assertFalse(second.isEmpty(), "Subsequent call must return a fresh populated map");
//         assertNotSame(first, second, "Each call must return a distinct map instance");
//     }

    @Test
    void allSupportedConversions_NullSourceInStaticDb_ThrowsNPE() throws Exception {
        // Create a malformed entry with null source
        Map.Entry<Class<?>, Class<?>> malformed = new SimpleEntry<>(null, Integer.class);
        getStaticDb().put(malformed, dummyConvert());
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Null source class in static DB should cause NPE");
    }

    @Test
    void allSupportedConversions_NullTargetInStaticDb_ThrowsNPE() throws Exception {
        Map.Entry<Class<?>, Class<?>> malformed = new SimpleEntry<>(String.class, null);
        getStaticDb().put(malformed, dummyConvert());
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Null target class in static DB should cause NPE");
    }

    @Test
    void allSupportedConversions_NullEntryKeyInUserDb_ThrowsNPE() throws Exception {
        // Directly inject a null key into USER_DB
        getUserDb().put(null, dummyConvert());
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Null entry key in user DB should cause NPE");
    }

    @Test
    void allSupportedConversions_NullSourceInUserDb_ThrowsNPE() throws Exception {
        Map.Entry<Class<?>, Class<?>> malformed = new SimpleEntry<>(null, String.class);
        getUserDb().put(malformed, dummyConvert());
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Null source class in user DB should cause NPE");
    }

    @Test
    void allSupportedConversions_NullTargetInUserDb_ThrowsNPE() throws Exception {
        Map.Entry<Class<?>, Class<?>> malformed = new SimpleEntry<>(Boolean.class, null);
        getUserDb().put(malformed, dummyConvert());
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Null target class in user DB should cause NPE");
    }
}