package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class BooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // 1. Direct Boolean conversion – true should become 1, false should become 0
        Integer trueResult = BooleanConversions.toInt(Boolean.TRUE, null);
        Integer falseResult = BooleanConversions.toInt(Boolean.FALSE, null);
        assertEquals(Integer.valueOf(1), trueResult);
        assertEquals(Integer.valueOf(0), falseResult);

        // 2. Non‑Boolean values should be delegated to the supplied Converter
        Converter mockConverter = mock(Converter.class);
        // Define behaviour for a String that is not a Boolean
        when(mockConverter.convert("yes", Integer.class)).thenReturn(42);
        when(mockConverter.convert(3.14, Integer.class)).thenReturn(3);

        Integer stringResult = BooleanConversions.toInt("yes", mockConverter);
        Integer doubleResult = BooleanConversions.toInt(3.14, mockConverter);

        assertEquals(Integer.valueOf(42), stringResult);
        assertEquals(Integer.valueOf(3), doubleResult);

        // Verify that the converter was called exactly once for each non‑Boolean input
        verify(mockConverter, times(1)).convert("yes", Integer.class);
        verify(mockConverter, times(1)).convert(3.14, Integer.class);
        // No further interactions should have occurred
        verifyNoMoreInteractions(mockConverter);
    }
}
