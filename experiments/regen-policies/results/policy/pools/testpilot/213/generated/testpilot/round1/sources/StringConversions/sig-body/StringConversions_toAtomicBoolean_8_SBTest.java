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
        // Simple Boolean values
        AtomicBoolean abTrue = StringConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = StringConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String representations (case‑insensitive)
        assertTrue(StringConversions.toAtomicBoolean("true", null).get());
        assertTrue(StringConversions.toAtomicBoolean("TrUe", null).get());
        assertFalse(StringConversions.toAtomicBoolean("false", null).get());
        assertFalse(StringConversions.toAtomicBoolean("FaLsE", null).get());

        // Null input should be interpreted as false (the default for AtomicBoolean)
        assertFalse(StringConversions.toAtomicBoolean(null, null).get());

        // Custom Converter – ensure the converter is consulted
        Converter mockConverter = Mockito.mock(Converter.class);
        // For any input, the mock converter will return Boolean.TRUE
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Boolean.class))).thenReturn(Boolean.TRUE);

        AtomicBoolean abFromConverter = StringConversions.toAtomicBoolean(new Object(), mockConverter);
        assertNotNull(abFromConverter);
        assertTrue(abFromConverter.get());

        // Verify that the converter's convert method was indeed invoked
        Mockito.verify(mockConverter).convert(Mockito.any(), Mockito.eq(Boolean.class));
    }
}
