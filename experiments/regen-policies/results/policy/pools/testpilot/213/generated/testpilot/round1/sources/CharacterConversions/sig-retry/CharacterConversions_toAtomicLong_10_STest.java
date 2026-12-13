package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharacterConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // ------------------------------------------------------------
        // 1. Direct conversion from a Number (Long) – no Converter needed
        // ------------------------------------------------------------
        Converter dummyConverter = mock(Converter.class); // not used for Number
        AtomicLong fromLong = CharacterConversions.toAtomicLong(42L, dummyConverter);
        assertNotNull("Conversion of Long should not be null", fromLong);
        assertEquals("AtomicLong value should match the Long input", 42L, fromLong.get());

        // ------------------------------------------------------------
        // 2. Direct conversion from a numeric String – no Converter needed
        // ------------------------------------------------------------
        AtomicLong fromString = CharacterConversions.toAtomicLong("12345", dummyConverter);
        assertNotNull("Conversion of numeric String should not be null", fromString);
        assertEquals("AtomicLong value should match the numeric String", 12345L, fromString.get());

        // ------------------------------------------------------------
        // 3. Conversion of a Character – should use its numeric value
        // ------------------------------------------------------------
        AtomicLong fromChar = CharacterConversions.toAtomicLong('7', dummyConverter);
        assertNotNull("Conversion of Character should not be null", fromChar);
        assertEquals("AtomicLong value should be the digit represented by the Character", 7L, fromChar.get());

        // ------------------------------------------------------------
        // 4. Null input – should return null (no conversion performed)
        // ------------------------------------------------------------
        AtomicLong fromNull = CharacterConversions.toAtomicLong(null, dummyConverter);
        assertNull("Conversion of null should return null", fromNull);

        // ------------------------------------------------------------
        // 5. Fallback to supplied Converter for an unsupported type
        // ------------------------------------------------------------
        Object customObj = new Object();
        AtomicLong expectedFromConverter = new AtomicLong(999L);

        // Configure the mock Converter to return the expected AtomicLong when asked.
        // The Converter API in this library uses a three‑argument overload:
        //   <T> T convertIfNecessary(Object source, Class<T> targetClass, Object defaultValue)
        when(dummyConverter.convertIfNecessary(eq(customObj), eq(AtomicLong.class), any()))
                .thenReturn(expectedFromConverter);

        AtomicLong fromCustom = CharacterConversions.toAtomicLong(customObj, dummyConverter);
        assertSame("When the type is unsupported, the supplied Converter should be used",
                expectedFromConverter, fromCustom);

        // Verify that the converter was indeed called exactly once with the correct arguments.
        verify(dummyConverter, times(1))
                .convertIfNecessary(eq(customObj), eq(AtomicLong.class), any());
    }
}
