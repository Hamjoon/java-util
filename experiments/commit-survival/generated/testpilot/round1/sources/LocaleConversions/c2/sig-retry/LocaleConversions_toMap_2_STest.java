package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Locale;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link LocaleConversions#toMap(Object, Converter)}.
 */
public class LocaleConversions_toMap_2_STest {

    @Test
    public void testToMap() {
        // Arrange: a known Locale and a real Converter (the method may use it internally)
        Locale locale = Locale.US; // language = "en", country = "US", variant = ""
        Converter converter = new Converter(); // use the actual implementation, not a mock

        // Act: convert the Locale to a Map
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);

        // Assert: the result is a non‑null map containing the expected entries
        assertNotNull("Resulting map should not be null", result);
        // The implementation uses a CompactLinkedMap, but we only require Map behavior
        assertThat(result, instanceOf(Map.class));

        // Verify expected keys and values
        assertEquals("en", result.get("language"));
        assertEquals("US", result.get("country"));
        assertEquals("", result.get("variant"));

        // Optional: ensure no unexpected keys are present
        assertThat(result.keySet(), containsInAnyOrder("language", "country", "variant"));
    }
}
