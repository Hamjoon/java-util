package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloatZero(Object, Converter)}.
 */
public class NumberConversions_toFloatZero_10_STest {

    @Test
    public void testToFloatZero() {
        // -----------------------------------------------------------------
        // 1. Null input should return Float zero and never invoke the converter.
        // -----------------------------------------------------------------
        Converter nullConverter = Mockito.mock(Converter.class);
        Float nullResult = NumberConversions.toFloatZero(null, nullConverter);
        assertEquals(Float.valueOf(0.0f), nullResult);
        // In newer Mockito versions the method is verifyNoInteractions
        Mockito.verifyNoInteractions(nullConverter);

        // -----------------------------------------------------------------
        // 2. Direct Float input should be returned unchanged; converter not used.
        // -----------------------------------------------------------------
        Converter directConverter = Mockito.mock(Converter.class);
        Float inputFloat = 5.5f;
        Float directResult = NumberConversions.toFloatZero(inputFloat, directConverter);
        assertEquals(inputFloat, directResult);
        Mockito.verifyNoInteractions(directConverter);

        // -----------------------------------------------------------------
        // 3. Non‑convertible object should be delegated to the Converter.
        //    The mock is programmed to return a specific Float value.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();
        Mockito.when(mockConverter.convert(customObj, Float.class)).thenReturn(9.99f);

        Float customResult = NumberConversions.toFloatZero(customObj, mockConverter);
        assertEquals(Float.valueOf(9.99f), customResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(customObj, Float.class);
    }
}
