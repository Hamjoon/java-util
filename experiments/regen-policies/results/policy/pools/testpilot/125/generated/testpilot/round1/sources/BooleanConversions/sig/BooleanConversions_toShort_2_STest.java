package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toShort(Object, Converter)}.
 */
public class BooleanConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // 1) Boolean values are converted directly without using a Converter.
        Short trueResult = BooleanConversions.toShort(Boolean.TRUE, null);
        assertEquals(Short.valueOf((short) 1), trueResult);

        Short falseResult = BooleanConversions.toShort(Boolean.FALSE, null);
        assertEquals(Short.valueOf((short) 0), falseResult);

        // 2) Non‑boolean values are delegated to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Short.class))
               .thenReturn(Short.valueOf((short) 123));

        Short stringResult = BooleanConversions.toShort("123", mockConverter);
        assertEquals(Short.valueOf((short) 123), stringResult);

        // Verify that the mock was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert("123", Short.class);
    }
}
