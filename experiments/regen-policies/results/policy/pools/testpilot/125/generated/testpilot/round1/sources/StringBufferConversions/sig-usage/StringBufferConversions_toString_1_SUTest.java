package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringBufferConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // -------------------------------------------------
        // 1. When the source object is a CharSequence (e.g., StringBuilder)
        //    the method should return its toString() value and must NOT
        //    delegate to the supplied Converter.
        // -------------------------------------------------
        StringBuilder sb = new StringBuilder("charSeqValue");
        Converter converterForCharSeq = Mockito.mock(Converter.class);

        String charSeqResult = StringBufferConversions.toString(sb, converterForCharSeq);
        assertEquals("charSeqValue", charSeqResult);
        // No interaction with the converter is expected for CharSequence inputs.
        Mockito.verifyZeroInteractions(converterForCharSeq);

        // -------------------------------------------------
        // 2. When the source object is NOT a CharSequence (e.g., Integer)
        //    the method should delegate to the supplied Converter.
        // -------------------------------------------------
        Integer number = 42;
        Converter converterForObject = Mockito.mock(Converter.class);
        Mockito.when(converterForObject.convert(String.class, number))
               .thenReturn("converted-42");

        String objectResult = StringBufferConversions.toString(number, converterForObject);
        assertEquals("converted-42", objectResult);
        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(converterForObject).convert(String.class, number);
        Mockito.verifyNoMoreInteractions(converterForObject);
    }
}
