package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class Converter_convert_2_SBUTest {

    // Simple enum used for the EnumSet error test
    private enum Day { MONDAY, TUESDAY, WEDNESDAY }

    // Simple custom type for the custom‑converter test
    private static class CustomType {
        private final String value;
        CustomType(String v) { this.value = v; }
        String getValue() { return value; }
    }

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // 1. Basic static‑like conversion (String → Long)
        // -----------------------------------------------------------------
        Converter converter = new Converter(new DefaultConverterOptions());
        Long longResult = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // -----------------------------------------------------------------
        // 2. Null → primitive conversion (null → int should yield 0)
        // -----------------------------------------------------------------
        int intResult = converter.convert(null, int.class);
        assertEquals(0, intResult);

        // -----------------------------------------------------------------
        // 3. Collection conversion (String[] → List)
        // -----------------------------------------------------------------
        String[] array = {"a", "b", "c"};
        List<String> listResult = converter.convert(array, List.class);
        assertEquals(Arrays.asList("a", "b", "c"), listResult);

        // -----------------------------------------------------------------
        // 4. User‑added conversion (String → CustomType)
        // -----------------------------------------------------------------
        converter.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));
        CustomType customResult = converter.convert("hello", CustomType.class);
        assertNotNull(customResult);
        assertEquals("hello", customResult.getValue());

        // -----------------------------------------------------------------
        // 5. Illegal EnumSet conversion (EnumSet.class without enum type)
        // -----------------------------------------------------------------
        try {
            converter.convert(new String[]{"MONDAY"}, EnumSet.class);
            fail("Expected IllegalArgumentException when converting to raw EnumSet");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("To convert to EnumSet, specify the Enum class"));
        }
    }
}
