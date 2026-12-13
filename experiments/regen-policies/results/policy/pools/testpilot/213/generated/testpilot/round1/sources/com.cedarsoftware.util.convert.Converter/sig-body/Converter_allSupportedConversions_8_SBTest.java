package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;
import static org.junit.Assert.*;

public class Converter_allSupportedConversions_8_SBTest {

    @Test
    public void testAllSupportedConversions() {
        // Invoke the method under test
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The returned map must contain at least one entry", conversions.isEmpty());

        // Verify that the implementation is a SortedMap (TreeMap) ordered by class name
        assertTrue("The map should be a SortedMap", conversions instanceof SortedMap);
        @SuppressWarnings("unchecked")
        SortedMap<Class<?>, Set<Class<?>>> sortedMap = (SortedMap<Class<?>, Set<Class<?>>>) conversions;

        // Extract the class names in iteration order and verify they are alphabetically sorted
        List<String> iterationOrder = sortedMap.keySet()
                                               .stream()
                                               .map(Class::getName)
                                               .collect(Collectors.toList());

        List<String> expectedOrder = new ArrayList<>(iterationOrder);
        Collections.sort(expectedOrder);
        assertEquals("Map keys must be sorted alphabetically by class name", expectedOrder, iterationOrder);

        // Verify each entry has a non‑null, non‑empty set of target classes
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : conversions.entrySet()) {
            Class<?> source = entry.getKey();
            Set<Class<?>> targets = entry.getValue();

            assertNotNull("Target set for source " + source.getName() + " must not be null", targets);
            assertFalse("Target set for source " + source.getName() + " must not be empty", targets.isEmpty());

            // Every target class in the set must be non‑null
            for (Class<?> target : targets) {
                assertNotNull("Target class in set for source " + source.getName() + " must not be null", target);
            }
        }

        // Spot‑check a well‑known conversion (String → Integer) if it exists in the map.
        // The test should not fail if the conversion is not present; it merely asserts the relationship when present.
        Set<Class<?>> stringTargets = conversions.get(String.class);
        if (stringTargets != null) {
            // The library is expected to support conversion from String to many primitive wrapper types.
            // We assert that at least one of the common numeric targets is present.
            boolean hasNumericTarget = stringTargets.contains(Integer.class) ||
                                       stringTargets.contains(Long.class) ||
                                       stringTargets.contains(Double.class) ||
                                       stringTargets.contains(Float.class);
            assertTrue("String conversion should include at least one numeric target class", hasNumericTarget);
        }
    }
}
