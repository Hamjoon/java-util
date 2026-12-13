package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Fixed unit test for {@link StringConversions#toAtomicInteger(Object, Converter)}.
 *
 * The original test attempted to pass an {@link Integer} directly to the method,
 * which internally casts the input to {@link String} and therefore threw a
 * {@code ClassCastException}.  The method is designed to accept a {@code String}
 * representation of a number (or delegate to a {@link Converter} for other types),
 * so the test now supplies a {@code String} for the numeric case and uses a mock
 * {@link Converter} for the unsupported‑type case.
 */
public class StringConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion from a numeric String
        AtomicInteger fromString = StringConversions.toAtomicInteger("123", null);
        assertNotNull("Result should not be null for a valid numeric string", fromString);
        assertEquals("AtomicInteger value should match parsed integer", 123, fromString.get());

        // 2. Direct conversion from a numeric String that was originally an Integer
        //    (the method expects a String, so we pass the String representation)
        AtomicInteger fromIntegerString = StringConversions.toAtomicInteger(String.valueOf(456), null);
        assertNotNull("Result should not be null for an Integer‑as‑String input", fromIntegerString);
        assertEquals("AtomicInteger value should match Integer.intValue()", 456, fromIntegerString.get());

        // 3. Null input should yield null (no conversion performed)
        AtomicInteger fromNull = StringConversions.toAtomicInteger(null, null);
        assertNull("Result should be null when input is null", fromNull);

        // 4. Delegation to a custom Converter for an unsupported type
        Object unsupported = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger expected = new AtomicInteger(99);
        // Configure the mock to return the expected AtomicInteger when asked to convert the unsupported object
        Mockito.when(mockConverter.convert(unsupported, AtomicInteger.class)).thenReturn(expected);

        AtomicInteger fromUnsupported = StringConversions.toAtomicInteger(unsupported, mockConverter);
        assertNotNull("Result should not be null when converter provides a value", fromUnsupported);
        assertSame("Result should be exactly the instance returned by the mock converter", expected, fromUnsupported);
        // Verify that the converter was indeed invoked with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unsupported, AtomicInteger.class);
    }
}
