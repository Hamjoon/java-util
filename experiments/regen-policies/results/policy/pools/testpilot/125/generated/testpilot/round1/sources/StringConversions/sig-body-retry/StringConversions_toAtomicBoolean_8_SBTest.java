package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicValue() {
        // Simple true values
        AtomicBoolean fromBooleanTrue = StringConversions.toAtomicBoolean(Boolean.TRUE.toString(), null);
        assertNotNull("Conversion should never return null", fromBooleanTrue);
        assertTrue("Boolean.TRUE (as String) should convert to true", fromBooleanTrue.get());

        AtomicBoolean fromStringTrue = StringConversions.toAtomicBoolean("true", null);
        assertNotNull("Conversion should never return null", fromStringTrue);
        assertTrue("String \"true\" should convert to true", fromStringTrue.get());

        // Simple false values
        AtomicBoolean fromBooleanFalse = StringConversions.toAtomicBoolean(Boolean.FALSE.toString(), null);
        assertNotNull("Conversion should never return null", fromBooleanFalse);
        assertFalse("Boolean.FALSE (as String) should convert to false", fromBooleanFalse.get());

        AtomicBoolean fromStringFalse = StringConversions.toAtomicBoolean("false", null);
        assertNotNull("Conversion should never return null", fromStringFalse);
        assertFalse("String \"false\" should convert to false", fromStringFalse.get());

        // Null input should be treated as false (implementation returns an AtomicBoolean with false)
        AtomicBoolean fromNull = StringConversions.toAtomicBoolean(null, null);
        assertNotNull("Conversion of null should return a non‑null AtomicBoolean", fromNull);
        assertFalse("null should convert to false", fromNull.get());

        // Using a mock Converter (not used by the implementation but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean fromMock = StringConversions.toAtomicBoolean("true", mockConverter);
        assertNotNull("Conversion should never return null", fromMock);
        assertTrue("With a mock Converter, \"true\" should still convert to true", fromMock.get());
    }
}
