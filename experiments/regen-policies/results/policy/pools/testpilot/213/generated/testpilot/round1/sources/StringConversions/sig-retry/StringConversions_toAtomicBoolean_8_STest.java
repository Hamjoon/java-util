package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicBoolean(Object, Converter)}.
 */
public class StringConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // 1. Null source should yield an AtomicBoolean with value false (as per current implementation)
        AtomicBoolean fromNull = StringConversions.toAtomicBoolean(null, null);
        assertNotNull("Converting null should return a non‑null AtomicBoolean", fromNull);
        assertFalse("AtomicBoolean created from null should contain false", fromNull.get());

        // 2. Direct Boolean input should be wrapped in an AtomicBoolean with the same value
        AtomicBoolean fromBoolean = StringConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull("AtomicBoolean wrapper must not be null", fromBoolean);
        assertTrue("AtomicBoolean should contain true", fromBoolean.get());

        // 3. String input requires a Converter – mock one to return Boolean.TRUE for "true"
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("true", Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean fromString = StringConversions.toAtomicBoolean("true", mockConverter);
        assertNotNull("AtomicBoolean wrapper for string must not be null", fromString);
        assertTrue("AtomicBoolean should contain true after conversion from string", fromString.get());

        // Verify that the mock converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert("true", Boolean.class);
    }
}
