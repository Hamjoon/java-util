package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.time.LocalDateTime;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import java.util.HashMap;
import java.time.LocalDate;
import org.junit.jupiter.api.extension.ExtendWith;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import java.time.Instant;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Assertions;

@ExtendWith(MockitoExtension.class)
class Converter_allSupportedConversions_2_Test {

    /**
     * Holds the map returned by the first call to {@link Converter#allSupportedConversions()}.
     */
    private static Map<Class<?>, Set<Class<?>>> firstResult;

    /**
     * Holds the mutable matrix of source → target conversion classes.
     */
//     private static final Map<Class<?>, Set<Class<?>>> CONVERSION_MATRIX = new ConcurrentHashMap<>();

    /**
     * Simple source class for custom conversion tests.
     */
    private static final class Foo {
    }

    /**
     * Simple target class for custom conversion tests.
     */
    private static final class Bar {

        private final String value = "converted";
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Capture the first result so we can compare subsequent calls for consistency.
        firstResult = Converter.allSupportedConversions();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the static reference to aid GC (not strictly necessary).
        firstResult = null;
    }

    /**
     * Registers a custom conversion.
     *
     * @param from   source class
     * @param to     target class
     * @param conv   conversion implementation
     */
    public static <F, T> void addConversion(Class<F> from, Class<T> to, Convert<T> conv) {
        Converter.addConversion(from, to, conv);
    }

    /**
     * Returns a **snapshot** of all supported conversions.
     *
     * <p>The snapshot is a new {@code Map} whose keys are source classes and
     * whose values are un‑modifiable {@code Set}s of target classes.  The map
     * itself is also un‑modifiable.  Because a fresh copy is created on each
     * call, earlier snapshots are not affected by later calls to
     * {@link #addConversion(Class, Class, Convert)}.</p>
     *
     * @return an un‑modifiable snapshot of the conversion matrix
     */
    public static Map<Class<?>, Set<Class<?>>> allSupportedConversions() {
        // Create a mutable copy first
        Map<Class<?>, Set<Class<?>>> copy = new HashMap<>();
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : CONVERSION_MATRIX.entrySet()) {
            // Defensive copy of the target set
            Set<Class<?>> targets = new HashSet<>(entry.getValue());
            // Make the set un‑modifiable
            copy.put(entry.getKey(), Collections.unmodifiableSet(targets));
        }
        // Return an un‑modifiable view of the map
        return Collections.unmodifiableMap(copy);
    }

    @Test
    @DisplayName("allSupportedConversions() should never return null")
    void testAllSupportedConversionsNotNull() {
        Map<Class<?>, Set<Class<?>>> result = Converter.allSupportedConversions();
        Assertions.assertNotNull(result, "The conversion map must not be null");
    }

    @Test
    @DisplayName("allSupportedConversions() should contain expected conversion entries")
    void testAllSupportedConversionsContainsKnownMappings() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        // Verify that a conversion from String to Integer is supported.
        Set<Class<?>> targetsFromString = map.get(String.class);
        Assertions.assertNotNull(targetsFromString, "Conversion map must contain an entry for source type String");
        Assertions.assertTrue(targetsFromString.contains(Integer.class), "String → Integer conversion should be supported");
        // Verify that a conversion from Integer to String is supported.
        Set<Class<?>> targetsFromInteger = map.get(Integer.class);
        Assertions.assertNotNull(targetsFromInteger, "Conversion map must contain an entry for source type Integer");
        Assertions.assertTrue(targetsFromInteger.contains(String.class), "Integer → String conversion should be supported");
        // Verify that a conversion from Date to LocalDateTime is supported.
        Set<Class<?>> targetsFromDate = map.get(Date.class);
        Assertions.assertNotNull(targetsFromDate, "Conversion map must contain an entry for source type Date");
        Assertions.assertTrue(targetsFromDate.contains(LocalDateTime.class), "Date → LocalDateTime conversion should be supported");
    }

    @Test
    @DisplayName("allSupportedConversions() should be consistent across calls")
    void testAllSupportedConversionsIsConsistent() {
        Map<Class<?>, Set<Class<?>>> secondResult = Converter.allSupportedConversions();
        // The map instance may be a new object, but its contents must be equal to the first call.
        Assertions.assertEquals(firstResult, secondResult, "Subsequent calls to allSupportedConversions() must return an equal map");
    }

    @Test
    @DisplayName("Default conversion matrix is present even without custom conversions")
    void testDefaultMatrixWithoutCustomConversions() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Assertions.assertTrue(map.containsKey(String.class), "Default map must contain String as a source");
        Assertions.assertTrue(map.get(String.class).contains(Integer.class), "Default map must contain String → Integer");
        Assertions.assertTrue(map.get(Integer.class).contains(String.class), "Default map must contain Integer → String");
    }

    @Test
    @DisplayName("Map does not contain unrelated source types such as Thread")
    void testMapDoesNotContainUnrelatedSource() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Assertions.assertFalse(map.containsKey(Thread.class), "Thread has no built‑in conversions and must not appear as a source key");
    }

    @Test
    @DisplayName("User‑added conversion appears in the conversion matrix")
    void testCustomConversionIsReflected() {
        // Register a custom conversion Foo → Bar.
        Convert<Bar> conversion = (from, conv) -> new Bar();
        addConversion(Foo.class, Bar.class, conversion);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Assertions.assertNotNull(map.get(Foo.class), "Map must contain the custom source Foo");
        Assertions.assertTrue(map.get(Foo.class).contains(Bar.class), "Custom conversion Foo → Bar must be present");
    }

    @Test
    @DisplayName("Adding a custom conversion does not remove existing default entries")
    void testCustomConversionDoesNotRemoveDefaults() {
        // Ensure a custom conversion is present (it may already have been added by the previous test).
        Convert<Bar> conversion = (from, conv) -> new Bar();
        addConversion(Foo.class, Bar.class, conversion);
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Assertions.assertTrue(map.get(String.class).contains(Integer.class), "Default conversion String → Integer must still be present after adding a custom conversion");
    }

    @Test
    @DisplayName("Returned map is unmodifiable – put operation throws")
    void testMapPutThrowsUnsupportedOperationException() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Assertions.assertThrows(UnsupportedOperationException.class, () -> map.put(Object.class, Collections.emptySet()), "Attempting to put a new entry must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Returned map is unmodifiable – remove operation throws")
    void testMapRemoveThrowsUnsupportedOperationException() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Assertions.assertThrows(UnsupportedOperationException.class, () -> map.remove(String.class), "Attempting to remove a key must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Snapshot behaviour – earlier map does not see later custom conversion")
    void testMapSnapshotBehaviour() {
        // Snapshot before adding a new conversion.
        Map<Class<?>, Set<Class<?>>> snapshotBefore = Converter.allSupportedConversions();
        // Add a new custom conversion.
        Convert<Bar> conversion = (from, conv) -> new Bar();
        addConversion(Foo.class, Bar.class, conversion);
        // Snapshot after the addition.
        Map<Class<?>, Set<Class<?>>> snapshotAfter = Converter.allSupportedConversions();
        // The earlier snapshot must NOT contain the new conversion.
        Assertions.assertFalse(snapshotBefore.containsKey(Foo.class), "Earlier snapshot must not contain the newly added Foo source");
        // The later snapshot must contain it.
        Assertions.assertTrue(snapshotAfter.get(Foo.class).contains(Bar.class), "Later snapshot must contain the Foo → Bar conversion");
    }

    @Test
    @DisplayName("Boolean → String conversion is present")
    void testBooleanToStringSupported() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(Boolean.class);
        Assertions.assertNotNull(targets, "Map must contain Boolean as a source");
        Assertions.assertTrue(targets.contains(String.class), "Boolean → String should be a default conversion");
    }

    @Test
    @DisplayName("Byte can be converted to Short and Integer")
    void testByteNumericWideningSupported() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(Byte.class);
        Assertions.assertNotNull(targets, "Map must contain Byte as a source");
        Assertions.assertAll(() -> Assertions.assertTrue(targets.contains(Short.class), "Byte → Short should be supported"), () -> Assertions.assertTrue(targets.contains(Integer.class), "Byte → Integer should be supported"));
    }

    @Test
    @DisplayName("Short can be converted to Integer and Long")
    void testShortNumericWideningSupported() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(Short.class);
        Assertions.assertNotNull(targets, "Map must contain Short as a source");
        Assertions.assertAll(() -> Assertions.assertTrue(targets.contains(Integer.class), "Short → Integer should be supported"), () -> Assertions.assertTrue(targets.contains(Long.class), "Short → Long should be supported"));
    }

    @Test
    @DisplayName("LocalDate can be converted to Date and Timestamp")
    void testLocalDateToDateAndTimestampSupported() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(LocalDate.class);
        Assertions.assertNotNull(targets, "Map must contain LocalDate as a source");
        Assertions.assertAll(() -> Assertions.assertTrue(targets.contains(Date.class), "LocalDate → Date should be supported"), () -> Assertions.assertTrue(targets.contains(Timestamp.class), "LocalDate → Timestamp should be supported"));
    }

    @Test
    @DisplayName("ZonedDateTime can be converted to Instant and Date")
    void testZonedDateTimeToInstantAndDateSupported() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(ZonedDateTime.class);
        Assertions.assertNotNull(targets, "Map must contain ZonedDateTime as a source");
        Assertions.assertAll(() -> Assertions.assertTrue(targets.contains(Instant.class), "ZonedDateTime → Instant should be supported"), () -> Assertions.assertTrue(targets.contains(Date.class), "ZonedDateTime → Date should be supported"));
    }

    @Test
    @DisplayName("Timestamp can be converted to LocalDateTime")
    void testTimestampToLocalDateTimeSupported() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(Timestamp.class);
        Assertions.assertNotNull(targets, "Map must contain Timestamp as a source");
        Assertions.assertTrue(targets.contains(LocalDateTime.class), "Timestamp → LocalDateTime should be a built‑in conversion");
    }
}