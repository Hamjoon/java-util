package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Converter_convertToAtomicBoolean_42_SBDTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null should return null
        assertNull("Null input must return null", Converter.convertToAtomicBoolean(null));

        // Boolean true/false
        AtomicBoolean abTrue = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull("Boolean.TRUE should be converted to a non‑null AtomicBoolean", abTrue);
        assertTrue("AtomicBoolean value should be true for Boolean.TRUE", abTrue.get());

        AtomicBoolean abFalse = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull("Boolean.FALSE should be converted to a non‑null AtomicBoolean", abFalse);
        assertFalse("AtomicBoolean value should be false for Boolean.FALSE", abFalse.get());

        // String "true"/"false" (case‑insensitive)
        AtomicBoolean abStrTrue = Converter.convertToAtomicBoolean("true");
        assertNotNull("String \"true\" should be converted to a non‑null AtomicBoolean", abStrTrue);
        assertTrue("AtomicBoolean value should be true for string \"true\"", abStrTrue.get());

        AtomicBoolean abStrFalse = Converter.convertToAtomicBoolean("false");
        assertNotNull("String \"false\" should be converted to a non‑null AtomicBoolean", abStrFalse);
        assertFalse("AtomicBoolean value should be false for string \"false\"", abStrFalse.get());

        // Already an AtomicBoolean – should preserve the logical value
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean converted = Converter.convertToAtomicBoolean(original);
        assertNotNull("Passing an AtomicBoolean should return a non‑null result", converted);
        assertThat("Converted AtomicBoolean should have the same logical value as the original",
                converted.get(), is(original.get()));
    }
}
