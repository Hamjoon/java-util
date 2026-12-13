package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toAtomicBoolean_6_STest {

    @Test
    public void testToAtomicBoolean() {
        // Direct Boolean values
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse(abFalse.get());

        // String values
        AtomicBoolean abStringTrue = BooleanConversions.toAtomicBoolean("true", null);
        assertTrue(abStringTrue.get());

        AtomicBoolean abStringFalse = BooleanConversions.toAtomicBoolean("false", null);
        assertFalse(abStringFalse.get());

        // Numeric values
        AtomicBoolean abZero = BooleanConversions.toAtomicBoolean(Integer.valueOf(0), null);
        assertFalse(abZero.get());

        AtomicBoolean abNonZero = BooleanConversions.toAtomicBoolean(Integer.valueOf(123), null);
        assertTrue(abNonZero.get());

        // Null handling
        AtomicBoolean abNull = BooleanConversions.toAtomicBoolean(null, null);
        assertFalse(abNull.get());

        // Custom conversion via a mocked Converter
        class CustomType {}
        CustomType custom = new CustomType();

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abCustom = BooleanConversions.toAtomicBoolean(custom, mockConverter);
        assertTrue(abCustom.get());

        // Verify that the mock converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, Boolean.class);
    }
}
