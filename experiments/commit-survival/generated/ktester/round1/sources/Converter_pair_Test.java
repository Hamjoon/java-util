package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.AbstractMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.LocalTime;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class Converter_pair_Test {

    /**
     * Supplies a matrix of source/target class pairs together with the
     * expected key/value assertions.
     */
    private static Stream<Arguments> sourceTargetProvider() {
        return Stream.of(// typical non‑null different classes
        Arguments.of(String.class, Integer.class, "java.lang.String", "java.lang.Integer"), // same class for source and target
        Arguments.of(Date.class, Date.class, "java.util.Date", "java.util.Date"), // null source, non‑null target
        Arguments.of(null, LocalDate.class, null, "java.time.LocalDate"), // non‑null source, null target
        Arguments.of(LocalTime.class, null, "java.time.LocalTime", null), // both null
        Arguments.of(null, null, null, null));
    }

    @Test
    void pairCreatesEntryWithCorrectKeyAndValue() {
        // GIVEN
        Class<?> source = String.class;
        Class<?> target = Integer.class;
        // WHEN
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(source, target);
        // THEN
        assertNotNull(entry, "pair should never return null");
        assertEquals(source, entry.getKey(), "Key should be the source class");
        assertEquals(target, entry.getValue(), "Value should be the target class");
    }

    @Test
    void pairEntriesWithSameClassesAreEqual() {
        // GIVEN
        Class<?> source = java.util.Date.class;
        Class<?> target = java.time.LocalDateTime.class;
        // WHEN
        Map.Entry<Class<?>, Class<?>> entry1 = Converter.pair(source, target);
        Map.Entry<Class<?>, Class<?>> entry2 = Converter.pair(source, target);
        // THEN
        assertEquals(entry1, entry2, "Two entries built from the same classes must be equal");
        assertEquals(entry1.hashCode(), entry2.hashCode(), "Equal entries must have identical hash codes");
    }

    @Test
    void pairHandlesNullArguments() {
        // GIVEN
        Class<?> source = null;
        Class<?> target = null;
        // WHEN
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(source, target);
        // THEN
        assertNull(entry.getKey(), "Key should be null when source is null");
        assertNull(entry.getValue(), "Value should be null when target is null");
    }

    @Test
    void entryReturnedIsImmutable() {
        // GIVEN
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(String.class, Integer.class);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> ((AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>) entry).setValue(Double.class), "SimpleImmutableEntry#setValue should throw UnsupportedOperationException");
    }

    @ParameterizedTest(name = "[{index}] source={0}, target={1}")
    @MethodSource("sourceTargetProvider")
    void pairCreatesEntryAccordingToProvidedArguments(Class<?> source, Class<?> target, String expectedKeyName, String expectedValueName) {
        // WHEN
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(source, target);
        // THEN
        if (expectedKeyName == null) {
            assertNull(entry.getKey(), "Expected key to be null");
        } else {
            assertEquals(source, entry.getKey(), "Key should match the supplied source class");
        }
        if (expectedValueName == null) {
            assertNull(entry.getValue(), "Expected value to be null");
        } else {
            assertEquals(target, entry.getValue(), "Value should match the supplied target class");
        }
    }

    @Test
    void entryEqualityDetectsDifferencesInKeyOrValue() {
        // GIVEN
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(String.class, Integer.class);
        Map.Entry<Class<?>, Class<?>> differentKey = Converter.pair(Long.class, Integer.class);
        Map.Entry<Class<?>, Class<?>> differentValue = Converter.pair(String.class, Double.class);
        // THEN
        assertNotEquals(entry, differentKey, "Entries with different keys should not be equal");
        assertNotEquals(entry, differentValue, "Entries with different values should not be equal");
    }

    @Test
    void pairEntriesWithIdenticalSourceAndTargetAreEqual() {
        // GIVEN
        Class<?> clazz = Boolean.class;
        // WHEN
        Map.Entry<Class<?>, Class<?>> entry1 = Converter.pair(clazz, clazz);
        Map.Entry<Class<?>, Class<?>> entry2 = Converter.pair(clazz, clazz);
        // THEN
        assertEquals(entry1, entry2, "Entries built from identical source and target classes must be equal");
        assertEquals(entry1.hashCode(), entry2.hashCode(), "Hash codes must match for equal entries");
    }
}
