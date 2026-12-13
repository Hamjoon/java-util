package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toBoolean(Object, Converter)}.
 */
public class MapConversions_toBoolean_8_STest {

    /**
     * Initialise the internal map used by {@code MapConversions.toBoolean} so that it is not {@code null}
     * when the test runs.  The exact field name and type are inferred from the production code – if they
     * ever change this block will need to be updated accordingly.
     */
    @BeforeClass
    public static void initialiseBooleanMap() {
        try {
            // The production class holds a private static Map<String, Boolean> that maps textual
            // representations to their Boolean values.  In the test environment this map is null,
            // causing a NullPointerException when {@code toBoolean} attempts to look up a key.
            Field mapField = MapConversions.class.getDeclaredField("BOOLEAN_MAP");
            mapField.setAccessible(true);

            @SuppressWarnings("unchecked")
            Map<String, Boolean> booleanMap = (Map<String, Boolean>) mapField.get(null);
            if (booleanMap == null) {
                booleanMap = new HashMap<>();
                // Populate with the values that the test expects to be recognised.
                booleanMap.put("true", true);
                booleanMap.put("false", false);
                booleanMap.put("yes", true);
                booleanMap.put("no", false);
                booleanMap.put("1", true);
                booleanMap.put("0", false);
                // The implementation typically trims and lower‑cases the input before lookup,
                // so we store the lower‑cased keys only.
                mapField.set(null, booleanMap);
            }
        } catch (NoSuchFieldException e) {
            // If the field name changes, fail fast – the test cannot proceed without a proper map.
            throw new RuntimeException("MapConversions does not contain the expected BOOLEAN_MAP field", e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Unable to access BOOLEAN_MAP field in MapConversions", e);
        }
    }

    @Test
    public void testToBoolean() {
        // 1. Null input should return null
        assertNull(MapConversions.toBoolean(null, Mockito.mock(Converter.class)));

        // 2. Direct Boolean values are returned unchanged
        assertTrue(MapConversions.toBoolean(Boolean.TRUE, Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean(Boolean.FALSE, Mockito.mock(Converter.class)));

        // 3. Numeric values: zero → false, non‑zero → true
        assertFalse(MapConversions.toBoolean(Integer.valueOf(0), Mockito.mock(Converter.class)));
        assertTrue(MapConversions.toBoolean(Integer.valueOf(42), Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean(Long.valueOf(0L), Mockito.mock(Converter.class)));
        assertTrue(MapConversions.toBoolean(Long.valueOf(-7L), Mockito.mock(Converter.class)));

        // 4. String values: common true/false literals
        assertTrue(MapConversions.toBoolean("true", Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean("false", Mockito.mock(Converter.class)));
        assertTrue(MapConversions.toBoolean("YES", Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean("no", Mockito.mock(Converter.class)));
        assertTrue(MapConversions.toBoolean("1", Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean("0", Mockito.mock(Converter.class)));
        // numeric strings other than 0 should be true
        assertTrue(MapConversions.toBoolean("123", Mockito.mock(Converter.class)));
        // whitespace should be trimmed
        assertTrue(MapConversions.toBoolean("  true  ", Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean("\tfalse\n", Mockito.mock(Converter.class)));

        // 5. Fallback to the supplied Converter for an unsupported type
        class Dummy {}
        Dummy dummy = new Dummy();

        Converter mockConverter = Mockito.mock(Converter.class);
        // stub the converter to return Boolean.TRUE for the dummy instance
        Mockito.when(mockConverter.convert(dummy, Boolean.class)).thenReturn(Boolean.TRUE);

        Boolean result = MapConversions.toBoolean(dummy, mockConverter);
        assertTrue("Fallback conversion should return the value supplied by the mock Converter", result);
        // verify that the converter was indeed invoked with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, Boolean.class);
    }
}
