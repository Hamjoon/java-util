package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicBoolean(Object, Converter)}.
 */
public class YearConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // direct Boolean values
        AtomicBoolean abTrue = YearConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = YearConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String values (case‑insensitive)
        assertTrue(YearConversions.toAtomicBoolean("true", null).get());
        assertTrue(YearConversions.toAtomicBoolean("TRUE", null).get());
        assertFalse(YearConversions.toAtomicBoolean("false", null).get());
        assertFalse(YearConversions.toAtomicBoolean("FALSE", null).get());

        // Numeric values – non‑zero is true, zero is false
        assertTrue(YearConversions.toAtomicBoolean(1, null).get());
        assertTrue(YearConversions.toAtomicBoolean(42L, null).get());
        assertFalse(YearConversions.toAtomicBoolean(0, null).get());
        assertFalse(YearConversions.toAtomicBoolean(0L, null).get());

        // Null input should return null
        assertNull(YearConversions.toAtomicBoolean(null, null));

        // When the source object is not directly convertible, the supplied Converter must be used.
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter turning the custom object into Boolean.TRUE
        Mockito.when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean fromCustom = YearConversions.toAtomicBoolean(custom, mockConverter);
        assertNotNull(fromCustom);
        assertTrue(fromCustom.get());

        // Verify that the mock converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, Boolean.class);
    }
}
