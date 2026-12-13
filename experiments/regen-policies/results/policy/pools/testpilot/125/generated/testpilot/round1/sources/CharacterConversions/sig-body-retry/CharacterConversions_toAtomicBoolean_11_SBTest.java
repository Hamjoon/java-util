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

        // Character based conversions – the original test used Strings which caused a
        // ClassCastException because CharacterConversions expects a Character, Boolean,
        // or Number. Using the appropriate Character literals fixes the issue.
        AtomicBoolean fromCharTrue = CharacterConversions.toAtomicBoolean('t', null);
        assertTrue("Character 't' should produce true", fromCharTrue.get());

        AtomicBoolean fromCharFalse = CharacterConversions.toAtomicBoolean('f', null);
        assertFalse("Character 'f' should produce false", fromCharFalse.get());

        // Boolean conversion
        AtomicBoolean fromBoolean = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue("Boolean.TRUE should produce true", fromBoolean.get());

        // Number conversion – any non‑zero number is true, zero is false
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
