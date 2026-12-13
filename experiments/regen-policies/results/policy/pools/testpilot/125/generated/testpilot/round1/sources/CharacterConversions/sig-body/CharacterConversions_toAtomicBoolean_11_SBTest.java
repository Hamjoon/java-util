package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharacterConversions_toAtomicBoolean_11_SBTest {

    // Simple POJO used to force the conversion path that relies on the supplied Converter
    private static class MyObj { }

    @Test
    public void testToAtomicBoolean() {
        // 1️⃣  Verify normal conversion without a custom Converter (null is allowed)
        AtomicBoolean fromStringTrue = CharacterConversions.toAtomicBoolean("true", null);
        assertTrue("String \"true\" should produce true", fromStringTrue.get());

        AtomicBoolean fromStringFalse = CharacterConversions.toAtomicBoolean("false", null);
        assertFalse("String \"false\" should produce false", fromStringFalse.get());

        AtomicBoolean fromBoolean = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue("Boolean.TRUE should produce true", fromBoolean.get());

        AtomicBoolean fromNumberOne = CharacterConversions.toAtomicBoolean(1, null);
        assertTrue("Integer 1 should produce true", fromNumberOne.get());

        AtomicBoolean fromNumberZero = CharacterConversions.toAtomicBoolean(0, null);
        assertFalse("Integer 0 should produce false", fromNumberZero.get());

        // 2️⃣  Verify that a supplied Converter is consulted for an unknown type
        Converter mockConverter = mock(Converter.class);
        MyObj customObj = new MyObj();

        // Stub the mock: when asked to convert MyObj to Boolean, return Boolean.TRUE
        when(mockConverter.convert(eq(customObj), eq(Boolean.class))).thenReturn(Boolean.TRUE);

        AtomicBoolean fromCustom = CharacterConversions.toAtomicBoolean(customObj, mockConverter);
        assertTrue("Custom object conversion via mock should produce true", fromCustom.get());

        // Verify that the mock Converter was actually invoked
        verify(mockConverter, times(1)).convert(customObj, Boolean.class);
    }
}
