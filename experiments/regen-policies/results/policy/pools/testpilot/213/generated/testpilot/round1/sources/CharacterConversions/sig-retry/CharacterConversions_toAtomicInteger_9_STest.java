package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CharacterConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // a mock Converter – used only for the fallback branch
        Converter mockConverter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1. null input should throw NullPointerException (current behavior)
        // -----------------------------------------------------------------
        try {
            CharacterConversions.toAtomicInteger(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException ignored) {
            // expected – the method does not handle null inputs
        }

        // -----------------------------------------------------------------
        // 2. Passing an AtomicInteger should return the same instance
        // -----------------------------------------------------------------
        AtomicInteger original = new AtomicInteger(42);
        assertSame("Should return the same AtomicInteger instance",
                original,
                CharacterConversions.toAtomicInteger(original, mockConverter));

        // -----------------------------------------------------------------
        // 3. Numbers are converted via intValue()
        // -----------------------------------------------------------------
        assertEquals("Integer value should be converted",
                7,
                CharacterConversions.toAtomicInteger(Integer.valueOf(7), mockConverter).get());

        assertEquals("Long value should be converted",
                15,
                CharacterConversions.toAtomicInteger(Long.valueOf(15L), mockConverter).get());

        // -----------------------------------------------------------------
        // 4. Strings that represent an integer are parsed
        // -----------------------------------------------------------------
        assertEquals("String \"123\" should be parsed",
                123,
                CharacterConversions.toAtomicInteger("123", mockConverter).get());

        // -----------------------------------------------------------------
        // 5. Character digits are converted to their numeric value
        // -----------------------------------------------------------------
        assertEquals("Character '5' should become 5",
                5,
                CharacterConversions.toAtomicInteger('5', mockConverter).get());

        // -----------------------------------------------------------------
        // 6. Anything else is delegated to the supplied Converter
        // -----------------------------------------------------------------
        Object custom = new Object();
        AtomicInteger delegatedResult = new AtomicInteger(999);
        Mockito.when(mockConverter.convert(custom, AtomicInteger.class)).thenReturn(delegatedResult);

        AtomicInteger result = CharacterConversions.toAtomicInteger(custom, mockConverter);
        assertSame("Result should be the one returned by the mock Converter",
                delegatedResult,
                result);
        Mockito.verify(mockConverter).convert(custom, AtomicInteger.class);
    }
}
