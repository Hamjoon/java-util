package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicBoolean(Object, Converter)}.
 */
public class StringConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // String representations (case‑insensitive)
        AtomicBoolean abTrueLower = StringConversions.toAtomicBoolean("true", null);
        assertNotNull(abTrueLower);
        assertTrue(abTrueLower.get());

        AtomicBoolean abTrueMixed = StringConversions.toAtomicBoolean("TrUe", null);
        assertNotNull(abTrueMixed);
        assertTrue(abTrueMixed.get());

        AtomicBoolean abFalseLower = StringConversions.toAtomicBoolean("false", null);
        assertNotNull(abFalseLower);
        assertFalse(abFalseLower.get());

        AtomicBoolean abFalseMixed = StringConversions.toAtomicBoolean("FaLsE", null);
        assertNotNull(abFalseMixed);
        assertFalse(abFalseMixed.get());

        // Null input should be interpreted as false (the default for AtomicBoolean)
        AtomicBoolean abNull = StringConversions.toAtomicBoolean(null, null);
        assertNotNull(abNull);
        assertFalse(abNull.get());

        // Custom Converter – ensure the converter is consulted for non‑String inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        // For any input, the mock converter will return Boolean.TRUE
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Boolean.class))).thenReturn(Boolean.TRUE);

        // Pass a non‑String object; the method should delegate to the converter
        AtomicBoolean abFromConverter = StringConversions.toAtomicBoolean(new Object(), mockConverter);
        assertNotNull(abFromConverter);
        assertTrue(abFromConverter.get());

        // Verify that the converter's convert method was indeed invoked
        Mockito.verify(mockConverter).convert(Mockito.any(), Mockito.eq(Boolean.class));
    }
}
