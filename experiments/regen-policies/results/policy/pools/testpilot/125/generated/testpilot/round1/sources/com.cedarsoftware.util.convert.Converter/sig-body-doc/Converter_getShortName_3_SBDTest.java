package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.sql.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class Converter_getShortName_3_SBDTest {

    @Test
    public void testGetShortName() throws Exception {
        // 1. Normal class – should return simple name
        assertEquals("String", Converter.getShortName(String.class));

        // 2. java.sql.Date – special case returns fully‑qualified name
        assertEquals("java.sql.Date", Converter.getShortName(Date.class));

        // 3. Ordinary array – component simple name + "[]"
        assertEquals("String[]", Converter.getShortName(String[].class));

        // 4. Custom array name – manipulate the private CUSTOM_ARRAY_NAMES map
        // Obtain the private static field
        Field customMapField = Converter.class.getDeclaredField("CUSTOM_ARRAY_NAMES");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> customMap = (Map<Class<?>, String>) customMapField.get(null);

        // Remember any previous value for the test key so we can restore it later
        Class<?> testArrayClass = int[].class;
        String original = customMap.get(testArrayClass);
        try {
            // Insert a custom name
            customMap.put(testArrayClass, "intArray");

            // Verify that the custom name is returned
            assertEquals("intArray", Converter.getShortName(testArrayClass));
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (original != null) {
                customMap.put(testArrayClass, original);
            } else {
                customMap.remove(testArrayClass);
            }
        }
    }
}
