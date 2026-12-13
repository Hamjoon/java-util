package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class Converter_allSupportedConversions_7_SBTest {

    // a dummy class that is not part of the Converter's internal conversion tables
    private static class Dummy {}

    @Test
    public void testAllSupportedConversions() {
        // Arrange – the Converter now requires a ConverterOptions instance
        ConverterOptions options = new ConverterOptions();          // default options
        Converter converter = new Converter(options);

        // Act
        Map<Class<?>, Set<Class<?>>> firstCall = converter.allSupportedConversions();

        // Assert – map is non‑null
        assertNotNull("The map returned by allSupportedConversions() must not be null", firstCall);

        // Assert – keys are sorted case‑insensitively (TreeMap comparator)
        List<String> keyNames = new ArrayList<>();
        for (Class<?> key : firstCall.keySet()) {
            keyNames.add(key.getName());
        }
        List<String> expectedOrder = new ArrayList<>(keyNames);
        expectedOrder.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals("Keys should be sorted case‑insensitively", expectedOrder, keyNames);

        // Assert – each entry has a non‑null, non‑empty set of target classes
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : firstCall.entrySet()) {
            assertNotNull("Value set for key " + entry.getKey() + " must not be null", entry.getValue());
            assertFalse("Conversion set for key " + entry.getKey() + " must not be empty", entry.getValue().isEmpty());
        }

        // Mutate a *copy* of the returned map and verify that a subsequent call returns a fresh copy
        Map<Class<?>, Set<Class<?>>> mutatedCopy = new HashMap<>(firstCall);
        mutatedCopy.put(Dummy.class, Collections.emptySet());

        Map<Class<?>, Set<Class<?>>> secondCall = converter.allSupportedConversions();
        assertFalse("Modifying the map returned by allSupportedConversions() must not affect later calls",
                secondCall.containsKey(Dummy.class));
    }
}
