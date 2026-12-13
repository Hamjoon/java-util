package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toLong(Object, Converter)}.
 */
public class BooleanConversions_toLong_7_STest {

    @Test
    public void testToLong() {
        // Direct Boolean values – no Converter needed
        assertEquals(Long.valueOf(1L), BooleanConversions.toLong(Boolean.TRUE, null));
        assertEquals(Long.valueOf(0L), BooleanConversions.toLong(Boolean.FALSE, null));

        // Null source should yield null (no conversion performed)
        assertNull(BooleanConversions.toLong(null, null));

        // Non‑Boolean source – conversion should be delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate a conversion of the String "yes" to Boolean.TRUE
        Mockito.when(mockConverter.convert(Boolean.class, "yes")).thenReturn(Boolean.TRUE);
        // The utility should then return 1L for the true value
        assertEquals(Long.valueOf(1L), BooleanConversions.toLong("yes", mockConverter));
        // Verify that the converter was invoked exactly as expected
        Mockito.verify(mockConverter, Mockito.times(1)).convert(Boolean.class, "yes");
    }
}
