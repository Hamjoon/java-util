package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toBoolean_8_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        // Define converter behavior for non‑Boolean inputs
        when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert(1, Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert("no", Boolean.class)).thenReturn(Boolean.FALSE);
        when(mockConverter.convert(0, Boolean.class)).thenReturn(Boolean.FALSE);

        // Act & Assert

        // 1. Direct Boolean value should be returned unchanged and converter must not be invoked.
        Boolean directTrue = MapConversions.toBoolean(Boolean.TRUE, mockConverter);
        assertSame("Direct Boolean TRUE should be returned unchanged", Boolean.TRUE, directTrue);
        Boolean directFalse = MapConversions.toBoolean(Boolean.FALSE, mockConverter);
        assertSame("Direct Boolean FALSE should be returned unchanged", Boolean.FALSE, directFalse);
        verify(mockConverter, never()).convert(any(), eq(Boolean.class));

        // 2. Null input should yield null without invoking the converter.
        assertNull("Null input should return null", MapConversions.toBoolean(null, mockConverter));
        verify(mockConverter, never()).convert(isNull(), eq(Boolean.class));

        // 3. String inputs that are not Boolean should be delegated to the converter.
        Boolean fromYes = MapConversions.toBoolean("yes", mockConverter);
        assertTrue("String \"yes\" should be converted to Boolean TRUE", fromYes);
        verify(mockConverter, times(1)).convert("yes", Boolean.class);

        Boolean fromNo = MapConversions.toBoolean("no", mockConverter);
        assertFalse("String \"no\" should be converted to Boolean FALSE", fromNo);
        verify(mockConverter, times(1)).convert("no", Boolean.class);

        // 4. Numeric inputs should also be delegated to the converter.
        Boolean fromOne = MapConversions.toBoolean(1, mockConverter);
        assertTrue("Integer 1 should be converted to Boolean TRUE", fromOne);
        verify(mockConverter, times(1)).convert(1, Boolean.class);

        Boolean fromZero = MapConversions.toBoolean(0, mockConverter);
        assertFalse("Integer 0 should be converted to Boolean FALSE", fromZero);
        verify(mockConverter, times(1)).convert(0, Boolean.class);

        // Verify no unexpected interactions with the mock.
        verifyNoMoreInteractions(mockConverter);
    }
}
