package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicValue() {
        // Simple true values
        AtomicBoolean fromBooleanTrue = StringConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertTrue("Boolean.TRUE should convert to true", fromBooleanTrue.get());

        AtomicBoolean fromStringTrue = StringConversions.toAtomicBoolean("true", null);
        assertTrue("String \"true\" should convert to true", fromStringTrue.get());

        // Simple false values
        AtomicBoolean fromBooleanFalse = StringConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertFalse("Boolean.FALSE should convert to false", fromBooleanFalse.get());

        AtomicBoolean fromStringFalse = StringConversions.toAtomicBoolean("false", null);
        assertFalse("String \"false\" should convert to false", fromStringFalse.get());

        // Null input should be treated as false
        AtomicBoolean fromNull = StringConversions.toAtomicBoolean(null, null);
        assertFalse("null should convert to false", fromNull.get());

        // Using a mock Converter (not used by the implementation but required by signature)
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        AtomicBoolean fromMock = StringConversions.toAtomicBoolean("true", mockConverter);
        assertTrue("With a mock Converter, \"true\" should still convert to true", fromMock.get());
    }
}
