package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toShort(Object, Converter)}.
 */
public class BooleanConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // --------------------------------------------------------------------
        // 1) Non‑boolean input should be delegated to the supplied Converter.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String nonBoolean = "123";
        Short expectedFromConverter = 123; // short value that the mock will return

        // Configure the mock to return the expected Short when asked to convert the String.
        Mockito.when(mockConverter.convert(nonBoolean, Short.class)).thenReturn(expectedFromConverter);

        // Invoke the method under test.
        Short actualFromConverter = BooleanConversions.toShort(nonBoolean, mockConverter);

        // Verify the result matches the mock's return value.
        assertEquals("Conversion of non‑boolean should be delegated to the Converter",
                expectedFromConverter, actualFromConverter);

        // Verify the mock was called exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(nonBoolean, Short.class);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2) Boolean true should be converted to (short)1 without using the Converter.
        // --------------------------------------------------------------------
        Converter boolMock = Mockito.mock(Converter.class);
        Short trueResult = BooleanConversions.toShort(Boolean.TRUE, boolMock);
        assertEquals("Boolean true should convert to short value 1", Short.valueOf((short) 1), trueResult);
        // Ensure the converter was never invoked for a Boolean input.
        Mockito.verifyZeroInteractions(boolMock);

        // --------------------------------------------------------------------
        // 3) Boolean false should be converted to (short)0 without using the Converter.
        // --------------------------------------------------------------------
        Short falseResult = BooleanConversions.toShort(Boolean.FALSE, boolMock);
        assertEquals("Boolean false should convert to short value 0", Short.valueOf((short) 0), falseResult);
        // Still no interactions with the converter.
        Mockito.verifyZeroInteractions(boolMock);
    }
}
