package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class VoidConversions_toBoolean_2_STest {

    @Test
    public void testToBoolean() {
        // 1. Direct Boolean handling – should return the same instance
        Boolean trueBool = Boolean.TRUE;
        Boolean falseBool = Boolean.FALSE;
        assertSame(trueBool, VoidConversions.toBoolean(trueBool, null));
        assertSame(falseBool, VoidConversions.toBoolean(falseBool, null));

        // 2. String handling – common true/false representations
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean("true", null));
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean("TRUE", null));
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean("yes", null));
        assertEquals(Boolean.TRUE, VoidConversions.toBoolean("1", null));

        assertEquals(Boolean.FALSE, VoidConversions.toBoolean("false", null));
        assertEquals(Boolean.FALSE, VoidConversions.toBoolean("FALSE", null));
        assertEquals(Boolean.FALSE, VoidConversions.toBoolean("no", null));
        assertEquals(Boolean.FALSE, VoidConversions.toBoolean("0", null));

        // 3. Null input – should return null (no conversion performed)
        assertNull(VoidConversions.toBoolean(null, null));

        // 4. Delegation to a Converter for non‑String/Boolean types
        Object customObj = new Object();
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = (Converter<Object>) Mockito.mock(Converter.class);
        // Expect the converter to be asked to convert to Boolean and return Boolean.TRUE
        when(mockConverter.convert(Boolean.class, customObj)).thenReturn(Boolean.TRUE);

        Boolean result = VoidConversions.toBoolean(customObj, mockConverter);
        assertEquals(Boolean.TRUE, result);
        // Verify that the converter was indeed invoked
        verify(mockConverter, times(1)).convert(Boolean.class, customObj);
    }
}
