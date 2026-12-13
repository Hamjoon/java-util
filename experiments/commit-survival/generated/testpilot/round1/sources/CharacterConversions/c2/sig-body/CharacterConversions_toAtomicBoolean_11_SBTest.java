package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 */
public class CharacterConversions_toAtomicBoolean_11_SBTest {

    // Simple custom type used to verify that a supplied Converter is consulted.
    private static class MyCustom {
        private final boolean value;
        MyCustom(boolean value) { this.value = value; }
        boolean getValue() { return value; }
    }

    @Test
    public void testToAtomicBoolean() {
        // 1. Direct Boolean values
        AtomicBoolean abTrue = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", abTrue.get());

        AtomicBoolean abFalse = CharacterConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse("AtomicBoolean should be false for Boolean.FALSE", abFalse.get());

        // 2. String representations (case‑insensitive)
        AtomicBoolean abStrTrue = CharacterConversions.toAtomicBoolean("true", null);
        assertTrue("AtomicBoolean should be true for string \"true\"", abStrTrue.get());

        AtomicBoolean abStrFalse = CharacterConversions.toAtomicBoolean("false", null);
        assertFalse("AtomicBoolean should be false for string \"false\"", abStrFalse.get());

        // 3. Numeric values (non‑zero => true, zero => false)
        AtomicBoolean abOne = CharacterConversions.toAtomicBoolean(1, null);
        assertTrue("AtomicBoolean should be true for numeric 1", abOne.get());

        AtomicBoolean abZero = CharacterConversions.toAtomicBoolean(0, null);
        assertFalse("AtomicBoolean should be false for numeric 0", abZero.get());

        // 4. Null input – expected to be false (the default for Boolean conversion)
        AtomicBoolean abNull = CharacterConversions.toAtomicBoolean(null, null);
        assertFalse("AtomicBoolean should be false for null input", abNull.get());

        // 5. Verify that each call returns a distinct AtomicBoolean instance
        assertNotSame("Each conversion should produce a new AtomicBoolean instance", abTrue, abFalse);
        assertNotSame(abTrue, abStrTrue);
        assertNotSame(abTrue, abOne);

        // 6. Conversion using a supplied Converter (mocked)
        MyCustom custom = new MyCustom(true);
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter turning MyCustom into Boolean.TRUE
        Mockito.when(mockConverter.convert(custom, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean abCustom = CharacterConversions.toAtomicBoolean(custom, mockConverter);
        assertTrue("AtomicBoolean should reflect the value supplied by the mock Converter", abCustom.get());

        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter).convert(custom, Boolean.class);
    }
}
