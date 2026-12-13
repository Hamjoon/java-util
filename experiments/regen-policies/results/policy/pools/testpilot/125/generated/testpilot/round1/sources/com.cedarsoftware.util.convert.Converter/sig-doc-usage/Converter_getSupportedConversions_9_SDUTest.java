package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_9_SDUTest {

    @Test
    public void testGetSupportedConversions() {
        // ---- String‑based map -------------------------------------------------
        Map<String, Set<String>> stringMap = Converter.getSupportedConversions();
        assertNotNull("The string‑based conversion map must not be null", stringMap);
        assertFalse("The string‑based conversion map must contain at least one entry", stringMap.isEmpty());

        // Every key must be a loadable class name and every target must be loadable as well.
        for (Map.Entry<String, Set<String>> entry : stringMap.entrySet()) {
            String sourceName = entry.getKey();
            Set<String> targets = entry.getValue();

            assertNotNull("Source class name must not be null", sourceName);
            assertThat("Source class name must be a non‑empty string", sourceName, not(isEmptyOrNullString()));
            // Verify that the source class can be loaded
            try {
                Class.forName(sourceName);
            } catch (ClassNotFoundException e) {
                fail("Source class name '" + sourceName + "' cannot be loaded: " + e.getMessage());
            }

            assertNotNull("Target set for source '" + sourceName + "' must not be null", targets);
            assertFalse("Target set for source '" + sourceName + "' must not be empty", targets.isEmpty());

            for (String targetName : targets) {
                assertNotNull("Target class name must not be null", targetName);
                assertThat("Target class name must be a non‑empty string", targetName, not(isEmptyOrNullString()));
                // Verify that the target class can be loaded
                try {
                    Class.forName(targetName);
                } catch (ClassNotFoundException e) {
                    fail("Target class name '" + targetName + "' (source '" + sourceName + "') cannot be loaded: " + e.getMessage());
                }
            }
        }

        // ---- Class‑based map --------------------------------------------------
        Map<Class<?>, Set<Class<?>>> classMap = Converter.getSupportedConversions();
        assertNotNull("The class‑based conversion map must not be null", classMap);
        assertFalse("The class‑based conversion map must contain at least one entry", classMap.isEmpty());

        // The class‑based map should be consistent with the string‑based map.
        // Compare sizes first.
        assertEquals("String‑based and class‑based maps must have the same number of keys",
                stringMap.size(), classMap.size());

        for (Map.Entry<Class<?>, Set<Class<?>>> entry : classMap.entrySet()) {
            Class<?> sourceClass = entry.getKey();
            Set<Class<?>> targetClasses = entry.getValue();

            assertNotNull("Source class must not be null", sourceClass);
            assertNotNull("Target set for source class '" + sourceClass.getName() + "' must not be null", targetClasses);
            assertFalse("Target set for source class '" + sourceClass.getName() + "' must not be empty", targetClasses.isEmpty());

            // Verify that the string map contains the same information.
            Set<String> expectedTargetNames = stringMap.get(sourceClass.getName());
            assertNotNull("String map must contain entry for source class '" + sourceClass.getName() + "'", expectedTargetNames);
            assertEquals("Number of target conversions must match for source class '" + sourceClass.getName() + "'",
                    expectedTargetNames.size(), targetClasses.size());

            for (Class<?> targetClass : targetClasses) {
                assertTrue("Target class '" + targetClass.getName() + "' must be listed in the string map for source '" + sourceClass.getName() + "'",
                        expectedTargetNames.contains(targetClass.getName()));
            }
        }
    }
}
