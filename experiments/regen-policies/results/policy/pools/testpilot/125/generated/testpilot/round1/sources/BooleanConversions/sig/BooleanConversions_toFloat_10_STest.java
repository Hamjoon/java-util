package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toFloat(Object, Converter)}.
 */
public class BooleanConversions_toFloat_10_STest {

    @Test
    public void testToFloat() {
        // -------------------------------------------------
        // 1. Boolean true should be converted to 1.0f without delegating to the Converter
        // -------------------------------------------------
        Converter booleanTrueConverter = Mockito.mock(Converter.class);
        Float trueResult = BooleanConversions.toFloat(Boolean.TRUE, booleanTrueConverter);
        assertEquals(Float.valueOf(1.0f), trueResult);
        // No interaction with the mock Converter is expected
        Mockito.verifyZeroInteractions(booleanTrueConverter);

        // -------------------------------------------------
        // 2. Boolean false should be converted to 0.0f without delegating to the Converter
        // -------------------------------------------------
        Converter booleanFalseConverter = Mockito.mock(Converter.class);
        Float falseResult = BooleanConversions.toFloat(Boolean.FALSE, booleanFalseConverter);
        assertEquals(Float.valueOf(0.0f), falseResult);
        Mockito.verifyZeroInteractions(booleanFalseConverter);

        // -------------------------------------------------
        // 3. Non‑boolean input should be delegated to the supplied Converter
        // -------------------------------------------------
        Converter intConverter = Mockito.mock(Converter.class);
        // Stub the Converter to return a known Float for the Integer input
        Mockito.when(intConverter.convert(Mockito.eq(42), Mockito.eq(Float.class))).thenReturn(3.14f);
        Float intResult = BooleanConversions.toFloat(Integer.valueOf(42), intConverter);
        assertEquals(Float.valueOf(3.14f), intResult);
        // Verify that the Converter was called exactly once with the expected arguments
        Mockito.verify(intConverter, Mockito.times(1)).convert(Mockito.eq(42), Mockito.eq(Float.class));

        // -------------------------------------------------
        // 4. Null input should result in null and must not invoke the Converter
        // -------------------------------------------------
        Converter nullConverter = Mockito.mock(Converter.class);
        Float nullResult = BooleanConversions.toFloat(null, nullConverter);
        assertNull(nullResult);
        Mockito.verifyZeroInteractions(nullConverter);
    }
}
