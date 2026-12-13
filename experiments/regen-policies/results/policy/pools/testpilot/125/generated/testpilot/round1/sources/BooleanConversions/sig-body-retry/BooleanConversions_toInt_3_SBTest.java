package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // true should map to 1
        Integer trueResult = BooleanConversions.toInt(Boolean.TRUE, null);
        assertEquals(Integer.valueOf(1), trueResult);

        // false should map to 0
        Integer falseResult = BooleanConversions.toInt(Boolean.FALSE, null);
        assertEquals(Integer.valueOf(0), falseResult);

        // The Converter argument is ignored – verify no interaction
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer trueResultWithMock = BooleanConversions.toInt(Boolean.TRUE, mockConverter);
        assertEquals(Integer.valueOf(1), trueResultWithMock);
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(mockConverter);

        // Passing a non‑Boolean should throw a ClassCastException
        try {
            BooleanConversions.toInt("not a boolean", null);
            fail("Expected ClassCastException when input is not a Boolean");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
