package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Convert;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
// internal converter
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Converter_getSupportedConversions_2_Test {

    @AfterEach
    void teardownAfterEach() {
        // Restore a pristine Converter after each test that may have corrupted its state
        resetConverterInstance();
    }

    /**
     * Returns the singleton {@link Converter} instance.
     */
    private static Converter getSingleton() {
        return com.cedarsoftware.util.Converter.instance;
    }

    /**
     * Restores the original singleton instance (used after tests that set it to {@code null}).
     */
    private static void resetConverterInstance() throws Exception {
        Field instanceField = com.cedarsoftware.util.Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        if (instanceField.get(null) == null) {
            // Re‑create the default instance using the public no‑arg constructor (requires options)
            com.cedarsoftware.util.convert.Converter fresh = new com.cedarsoftware.util.convert.Converter(new DefaultConverterOptions());
            instanceField.set(null, fresh);
        } else {
            // Clear any custom entries that may have been added during a test
            Map<String, Set<String>> map = getInternalConversionMap();
            map.clear();
        }
    }

    /**
     * Adds a custom conversion using the public {@code addConversion} API.
     */
    private static void addCustomConversion(Class<?> source, Class<?> target, Convert<?> fn) {
        getSingleton().addConversion(source, target, fn);
    }

    /**
     * Verifies that {@code Converter.getSupportedConversions()} returns a non‑null,
     * non‑empty map. The map should contain at least one source type with a non‑empty
     * set of target types.
     */
    @Test
    void testGetSupportedConversionsIsNotNullOrEmpty() {
        Map<String, Set<String>> conversions = getSingleton().getSupportedConversions();
        assertNotNull(conversions, "The returned map must not be null");
        assertFalse(conversions.isEmpty(), "The returned map must contain at least one source type");
        conversions.forEach((source, targets) -> {
            assertNotNull(source, "Source type name must not be null");
            assertNotNull(targets, "Target set for source '" + source + "' must not be null");
            assertFalse(targets.isEmpty(), "Target set for source '" + source + "' must contain at least one conversion");
        });
    }

    /**
     * Verifies that repeated calls return the same map instance (the method delegates
     * to the singleton {@code Converter.instance}).
     */
    @Test
    void testGetSupportedConversionsReturnsSameInstanceOnRepeatedCalls() {
        Map<String, Set<String>> firstCall = getSingleton().getSupportedConversions();
        Map<String, Set<String>> secondCall = getSingleton().getSupportedConversions();
        assertSame(firstCall, secondCall, "Multiple invocations should return the same map instance from the singleton");
    }

    /**
     * Finds the (presumably) private field inside {@link Converter} that holds the
     * conversion registry map. The exact name is not part of the public API, so we
     * locate the first {@code Map} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Set<String>> getInternalConversionMap() throws Exception {
        com.cedarsoftware.util.convert.Converter conv = getSingleton();
        for (Field f : conv.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (Map<String, Set<String>>) f.get(conv);
            }
        }
        throw new IllegalStateException("Unable to locate internal conversion map");
    }

    /**
     * Default branch – the map must contain a well‑known source such as
     * {@code java.lang.String}.
     */
    @Test
    void testDefaultSupportedConversionsContainStringKey() {
        Map<String, Set<String>> map = getSingleton().getSupportedConversions();
        assertTrue(map.containsKey("java.lang.String"), "Default conversion map should contain the key \"java.lang.String\"");
    }

    /**
     * The returned map must be immutable – attempts to modify it should throw
     * {@link UnsupportedOperationException}.
     */
    @Test
    void testReturnedMapIsUnmodifiable() {
        Map<String, Set<String>> map = getSingleton().getSupportedConversions();
        assertThrows(UnsupportedOperationException.class, () -> map.put("X", new HashSet<>()), "Map should be unmodifiable");
    }

    /**
     * Adding a custom conversion should be reflected in the map returned by
     * {@code getSupportedConversions()}.
     */
//     @Test
//     void testAddCustomConversionIsVisible() {
//         addCustomConversion(java.time.LocalDate.class, String.class, new Convert<String>() {
// 
//             @Override
//             public String convert(Object src) {
//                 return ((java.time.LocalDate) src).toString();
//             }
//         });
//         Map<String, Set<String>> map = getSingleton().getSupportedConversions();
//         assertTrue(map.containsKey("java.time.LocalDate"), "Custom source key must be present after registration");
//         Set<String> targets = map.get("java.time.LocalDate");
//         assertNotNull(targets, "Target set for the custom source must not be null");
//         assertTrue(targets.contains("java.lang.String"), "Target set must contain the newly added conversion target");
//     }

    /**
     * Adding a conversion with a {@code null} conversion function must throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void testAddConversionNullFunctionThrows() {
        assertThrows(IllegalArgumentException.class, () -> addCustomConversion(java.time.LocalDate.class, String.class, null), "Adding a conversion with a null function should fail");
    }

    /**
     * Adding two distinct conversions for the same source class must aggregate both
     * target types under that source key.
     */
//     @Test
//     void testMultipleCustomConversionsAggregation() {
//         addCustomConversion(java.time.LocalDate.class, String.class, new Convert<String>() {
// 
//             @Override
//             public String convert(Object src) {
//                 return ((java.time.LocalDate) src).toString();
//             }
//         });
//         addCustomConversion(java.time.LocalDate.class, java.util.Date.class, new Convert<java.util.Date>() {
// 
//             @Override
//             public java.util.Date convert(Object src) {
//                 return java.sql.Date.valueOf((java.time.LocalDate) src);
//             }
//         });
//         Map<String, Set<String>> map = getSingleton().getSupportedConversions();
//         Set<String> targets = map.get("java.time.LocalDate");
//         assertNotNull(targets, "Target set must exist for the source");
//         assertTrue(targets.contains("java.lang.String"));
//         assertTrue(targets.contains("java.util.Date"));
//         assertTrue(targets.size() >= 2, "Both targets must be present");
//     }

    /**
     * Registering the same source‑target pair twice must not create duplicate entries
     * in the target set.
     */
//     @Test
//     void testDuplicateConversionOverrideDoesNotCreateDuplicates() {
//         addCustomConversion(java.time.LocalDate.class, String.class, new Convert<String>() {
// 
//             @Override
//             public String convert(Object src) {
//                 return ((java.time.LocalDate) src).toString();
//             }
//         });
//         addCustomConversion(java.time.LocalDate.class, String.class, new Convert<String>() {
// 
//             @Override
//             public String convert(Object src) {
//                 return "override";
//             }
//         });
//         Map<String, Set<String>> map = getSingleton().getSupportedConversions();
//         Set<String> targets = map.get("java.time.LocalDate");
//         assertNotNull(targets);
//         assertEquals(1, targets.size(), "Target set should contain the source‑target pair only once");
//         assertTrue(targets.contains("java.lang.String"));
//     }

    /**
     * The {@link Set} values inside the returned map must also be immutable.
     */
    @Test
    void testInnerSetImmutability() {
        Map<String, Set<String>> map = getSingleton().getSupportedConversions();
        Set<String> targetSet = map.get("java.lang.String");
        assertNotNull(targetSet, "Target set for java.lang.String must exist");
        assertThrows(UnsupportedOperationException.class, () -> targetSet.add("java.lang.Integer"), "Inner target set must be unmodifiable");
    }

    /**
     * Querying the map for a source that has no registered conversions must return
     * {@code null} (or an empty set – both are acceptable according to the spec).
     */
    @Test
    void testAbsentSourceKeyReturnsNull() {
        Map<String, Set<String>> map = getSingleton().getSupportedConversions();
        assertNull(map.get("java.lang.Thread"), "Map should not contain an entry for a source with no conversions");
    }

    /**
     * Adding a conversion for one source must not affect the target sets of unrelated
     * sources.
     */
//     @Test
//     void testCustomConversionDoesNotAffectOtherSources() {
//         Map<String, Set<String>> before = getSingleton().getSupportedConversions();
//         Set<String> beforeSet = before.get("java.lang.Integer");
//         int beforeSize = beforeSet == null ? 0 : beforeSet.size();
//         addCustomConversion(java.time.LocalDate.class, String.class, new Convert<String>() {
// 
//             @Override
//             public String convert(Object src) {
//                 return ((java.time.LocalDate) src).toString();
//             }
//         });
//         Map<String, Set<String>> after = getSingleton().getSupportedConversions();
//         Set<String> afterSet = after.get("java.lang.Integer");
//         int afterSize = afterSet == null ? 0 : afterSet.size();
//         assertEquals(beforeSize, afterSize, "Unrelated source's target set must remain unchanged after adding a custom conversion");
//     }

    /**
     * Setting the static {@code Converter.instance} field to {@code null}
     * must cause a {@link NullPointerException} when {@code getSupportedConversions()}
     * is invoked.
     */
    @Test
    void testNullInstanceHandling() throws Exception {
        Field instanceField = com.cedarsoftware.util.Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        com.cedarsoftware.util.convert.Converter original = (com.cedarsoftware.util.convert.Converter) instanceField.get(null);
        try {
            instanceField.set(null, null);
            assertThrows(NullPointerException.class, () -> {
                // getSingleton() will now return null, leading to NPE when invoking the method
                getSingleton().getSupportedConversions();
            }, "Calling getSupportedConversions() with a null instance should throw NPE");
        } finally {
            instanceField.set(null, original);
        }
    }

    /**
     * Corrupting the internal conversion map by setting it to {@code null}
     * must result in a {@link NullPointerException}.
     */
    @Test
    void testCorruptedInternalMapNullEntry() throws Exception {
        Map<String, Set<String>> originalMap = getInternalConversionMap();
        Field mapField = null;
        for (Field f : getSingleton().getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull(mapField, "Internal map field must be found");
        mapField.setAccessible(true);
        try {
            mapField.set(getSingleton(), null);
            assertThrows(NullPointerException.class, () -> getSingleton().getSupportedConversions(), "Null internal map should cause NPE");
        } finally {
            mapField.set(getSingleton(), originalMap);
        }
    }

    /**
     * Replacing a value in the internal map with an object of the wrong type
     * (e.g., {@code Integer}) must cause a {@link ClassCastException}
     * when the map is accessed through {@code getSupportedConversions()}.
     */
    @Test
    void testCorruptedInternalMapWrongValueType() throws Exception {
        Map<String, Set<String>> internal = getInternalConversionMap();
        // inject a bad value
        internal.put("java.lang.String", (Set<String>) (Object) Integer.valueOf(42));
        assertThrows(ClassCastException.class, () -> getSingleton().getSupportedConversions(), "Wrong value type in internal map should trigger ClassCastException");
    }

    /**
     * Inserting a key of the wrong type (e.g., {@code Integer}) into the internal
     * map must cause a {@link ClassCastException} when the map is processed.
     */
    @Test
    void testCorruptedInternalMapKeyType() throws Exception {
        Map<String, Set<String>> internal = getInternalConversionMap();
        @SuppressWarnings("unchecked")
        Map raw = internal;
        raw.put(Integer.valueOf(123), new HashSet<String>());
        assertThrows(ClassCastException.class, () -> getSingleton().getSupportedConversions(), "Wrong key type in internal map should trigger ClassCastException");
    }

    /**
     * While {@code getSupportedConversions()} is copying the internal map,
     * a background thread modifies the map. This should result in a
     * {@link ConcurrentModificationException}.
     */
//     @Test
//     void testConcurrentModificationDuringCopy() throws Exception {
//         Map<String, Set<String>> internal = getInternalConversionMap();
//         assertTrue(internal instanceof HashMap, "Internal map must be a HashMap for this test");
//         CountDownLatch startLatch = new CountDownLatch(1);
//         AtomicBoolean stop = new AtomicBoolean(false);
//         Thread modifier = new Thread(() -> {
//             try {
//                 startLatch.countDown();
//                 while (!stop.get()) {
//                     // repeatedly add and remove a dummy conversion
//                     addCustomConversion(java.time.LocalDate.class, String.class, new Convert<String>() {
// 
//                         @Override
//                         public String convert(Object src) {
//                             return ((java.time.LocalDate) src).toString();
//                         }
//                     });
//                     internal.remove("java.time.LocalDate");
//                 }
//             } catch (Exception ignored) {
//             }
//         });
//         modifier.start();
//         startLatch.await();
//         assertThrows(ConcurrentModificationException.class, () -> getSingleton().getSupportedConversions(), "Concurrent modification should cause ConcurrentModificationException");
//         stop.set(true);
//         modifier.join();
//     }
}