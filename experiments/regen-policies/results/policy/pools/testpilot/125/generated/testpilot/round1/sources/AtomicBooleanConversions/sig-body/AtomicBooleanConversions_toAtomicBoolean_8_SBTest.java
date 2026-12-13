package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Test conversion of a true AtomicBoolean
        AtomicBoolean originalTrue = new AtomicBoolean(true);
        AtomicBoolean resultTrue = AtomicBooleanConversions.toAtomicBoolean(originalTrue, null);
        assertNotSame("Result should be a new instance", originalTrue, resultTrue);
        assertEquals("Converted value should be true", true, resultTrue.get());

        // Test conversion of a false AtomicBoolean using a mocked Converter (not used by the method)
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean originalFalse = new AtomicBoolean(false);
        AtomicBoolean resultFalse = AtomicBooleanConversions.toAtomicBoolean(originalFalse, mockConverter);
        assertNotSame("Result should be a new instance", originalFalse, resultFalse);
        assertEquals("Converted value should be false", false, resultFalse.get());

        // Verify that passing a non‑AtomicBoolean triggers a ClassCastException
        try {
            AtomicBooleanConversions.toAtomicBoolean("not an AtomicBoolean", null);
            fail("Expected ClassCastException when converting a non‑AtomicBoolean");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
