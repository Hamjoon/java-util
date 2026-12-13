package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange: a true AtomicBoolean and a mock Converter (which should not be used)
        AtomicBoolean original = new AtomicBoolean(true);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, mockConverter);

        // Assert: a new instance is returned with the same boolean value
        assertNotSame("The returned AtomicBoolean should be a new instance", original, result);
        assertEquals("The boolean value should be copied correctly", original.get(), result.get());

        // Verify that the Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional negative tests in the same method:

        // 1. Passing an object of the wrong type should cause a ClassCastException
        try {
            AtomicBooleanConversions.toAtomicBoolean("not an AtomicBoolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // expected path
        }

        // 2. Passing null should cause a NullPointerException (cast succeeds but dereference fails)
        try {
            AtomicBooleanConversions.toAtomicBoolean(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
