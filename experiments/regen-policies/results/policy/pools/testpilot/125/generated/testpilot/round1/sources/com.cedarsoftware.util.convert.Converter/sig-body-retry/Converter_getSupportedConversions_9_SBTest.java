package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link Converter#getSupportedConversions()} method.
 * The test verifies that the returned map contains the union of the
 * conversion entries defined in the internal {@code CONVERSION_DB} and
 * {@code USER_DB} maps.
 */
public class Converter_getSupportedConversions_9_SBTest {

    @Test
    public void testGetSupportedConversions() throws Exception {
        // Obtain the two internal static maps via reflection.
        Field convDbField = Converter.class.getDeclaredField("CONVERSION_DB");
        convDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Set<String>> convDb = (Map<String, Set<String>>) convDbField.get(null);

        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Set<String>> userDb = (Map<String, Set<String>>) userDbField.get(null);

        // Create a Converter instance using the required ConverterOptions constructor.
        ConverterOptions options = new ConverterOptions(); // default options
        Converter converter = new Converter(options);
        Map<String, Set<String>> supported = converter.getSupportedConversions();

        // Basic sanity checks.
        assertNotNull("Supported conversions map must not be null", supported);
        assertFalse("Supported conversions map must contain entries", supported.isEmpty());

        // The result must contain every key from both internal databases.
        assertTrue("All keys from CONVERSION_DB must be present",
                supported.keySet().containsAll(convDb.keySet()));
        assertTrue("All keys from USER_DB must be present",
                supported.keySet().containsAll(userDb.keySet()));

        // For each key present in the internal maps, the value set in the result
        // must be a superset of the corresponding internal value set.
        for (Map.Entry<String, Set<String>> entry : convDb.entrySet()) {
            String key = entry.getKey();
            Set<String> internalValues = entry.getValue();
            Set<String> resultValues = supported.get(key);
            assertNotNull("Result must contain a value set for key: " + key, resultValues);
            assertTrue("Result values for key '" + key + "' must include all CONVERSION_DB values",
                    resultValues.containsAll(internalValues));
        }

        for (Map.Entry<String, Set<String>> entry : userDb.entrySet()) {
            String key = entry.getKey();
            Set<String> internalValues = entry.getValue();
            Set<String> resultValues = supported.get(key);
            assertNotNull("Result must contain a value set for key: " + key, resultValues);
            assertTrue("Result values for key '" + key + "' must include all USER_DB values",
                    resultValues.containsAll(internalValues));
        }
    }
}
