package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link CharacterConversions#toAtomicBoolean(Object, Converter)}.
 */
public class CharacterConversions_toAtomicBoolean_11_STest {

    @Test
    public void testToAtomicBoolean() {
        // 1. Passing an AtomicBoolean should return the same instance (no conversion needed)
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(original, null);
        assertSame("AtomicBoolean instance should be returned unchanged", original, result);

        // 2. Converting a Boolean true/false should produce a new AtomicBoolean with the same value
        AtomicBoolean trueFromBoolean = CharacterConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(trueFromBoolean);
        assertTrue("AtomicBoolean should be true when source Boolean is true", trueFromBoolean.get());

        AtomicBoolean falseFromBoolean = CharacterConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(falseFromBoolean);
        assertFalse("AtomicBoolean should be false when source Boolean is false", falseFromBoolean.get());

        // 3. Converting String values (case‑insensitive) should work
        AtomicBoolean trueFromString = CharacterConversions.toAtomicBoolean("TrUe", null);
        assertNotNull(trueFromString);
        assertTrue("String \"TrUe\" should convert to true", trueFromString.get());

        AtomicBoolean falseFromString = CharacterConversions.toAtomicBoolean("false", null);
        assertNotNull(falseFromString);
        assertFalse("String \"false\" should convert to false", falseFromString.get());

        // 4. Numeric conversion: non‑zero numbers become true, zero becomes false
        AtomicBoolean trueFromNumber = CharacterConversions.toAtomicBoolean(42, null);
        assertNotNull(trueFromNumber);
        assertTrue("Non‑zero number should convert to true", trueFromNumber.get());

        AtomicBoolean falseFromNumber = CharacterConversions.toAtomicBoolean(0, null);
        assertNotNull(falseFromNumber);
        assertFalse("Zero should convert to false", falseFromNumber.get());

        // 5. When a Converter is supplied, it should be used for conversion.
        //    We'll mock a Converter that treats the string "maybe" as true.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("maybe"), Mockito.eq(Boolean.class)))
               .thenReturn(Boolean.TRUE);
        AtomicBoolean trueFromCustom = CharacterConversions.toAtomicBoolean("maybe", mockConverter);
        assertNotNull(trueFromCustom);
        assertTrue("Custom converter should turn \"maybe\" into true", trueFromCustom.get());

        // Verify that the mock was actually invoked.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("maybe"), Mockito.eq(Boolean.class));
    }
}
