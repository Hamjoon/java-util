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
public class StringConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – create a mock Converter that will be consulted by StringConversions
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the conversion for a "yes" value → true
        Mockito.when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);
        // Stub the conversion for a "no" value → false
        Mockito.when(mockConverter.convert("no", Boolean.class)).thenReturn(Boolean.FALSE);

        // Act – invoke the method under test for a true‑like value
        AtomicBoolean trueResult = StringConversions.toAtomicBoolean("yes", mockConverter);
        // Assert – the AtomicBoolean should contain true
        assertTrue("Expected true for input \"yes\"", trueResult.get());

        // Verify that the mock was used as expected
        Mockito.verify(mockConverter).convert("yes", Boolean.class);

        // Act – invoke the method under test for a false‑like value
        AtomicBoolean falseResult = StringConversions.toAtomicBoolean("no", mockConverter);
        // Assert – the AtomicBoolean should contain false
        assertFalse("Expected false for input \"no\"", falseResult.get());

        // Verify that the mock was called for the second conversion as well
        Mockito.verify(mockConverter).convert("no", Boolean.class);
    }
}
