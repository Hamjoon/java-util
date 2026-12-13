package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converter_isConversionSupportedFor_7_STest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Positive cases – conversions that the Cedar Converter knows how to perform
        assertThat("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class), is(true));

        assertThat("Integer → String should be supported",
                converter.isConversionSupportedFor(Integer.class, String.class), is(true));

        assertThat("int (primitive) → Integer should be supported",
                converter.isConversionSupportedFor(int.class, Integer.class), is(true));

        assertThat("Integer → int (primitive) should be supported",
                converter.isConversionSupportedFor(Integer.class, int.class), is(true));

        assertThat("String → java.util.Date should be supported (via built‑in date parser)",
                converter.isConversionSupportedFor(String.class, java.util.Date.class), is(true));

        // Negative cases – conversions that are not defined in the default conversion map
        assertThat("Object → java.util.Date should NOT be supported",
                converter.isConversionSupportedFor(Object.class, java.util.Date.class), is(false));

        assertThat("java.util.List → java.util.Set should NOT be supported by default",
                converter.isConversionSupportedFor(java.util.List.class, java.util.Set.class), is(false));

        // Edge case – same source and target class should be considered supported
        assertThat("String → String should be supported (no conversion needed)",
                converter.isConversionSupportedFor(String.class, String.class), is(true));

        // Null arguments – the method is expected to return false rather than throwing
        assertThat("null source class should NOT be supported",
                converter.isConversionSupportedFor(null, Integer.class), is(false));

        assertThat("null target class should NOT be supported",
                converter.isConversionSupportedFor(String.class, null), is(false));

        assertThat("both source and target null should NOT be supported",
                converter.isConversionSupportedFor(null, null), is(false));
    }
}
