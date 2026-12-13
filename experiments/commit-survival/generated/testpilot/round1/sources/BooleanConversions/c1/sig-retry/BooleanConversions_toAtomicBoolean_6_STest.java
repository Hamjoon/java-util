package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class BooleanConversions_toAtomicBoolean_6_STest {

    // Simple placeholder class to force the use of the Converter fallback path
    private static class MyObj {}

    @Test
    public void testToAtomicBoolean() {
        // Arrange – create a mock Converter
        Converter mockConverter = mock(Converter.class);

        // When the converter is asked to convert a MyObj to Boolean, return Boolean.FALSE
        when(mockConverter.convert(any(MyObj.class), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        // When the converter is asked to convert the String "false" to Boolean, return Boolean.FALSE
        when(mockConverter.convert(eq("false"), eq(Boolean.class))).thenReturn(Boolean.FALSE);

        // Act & Assert – direct Boolean input should be wrapped correctly (no converter usage)
        AtomicBoolean fromBoolean = BooleanConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        assertNotNull("Result should not be null", fromBoolean);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE input", fromBoolean.get());

        // Act & Assert – String "false" should be interpreted as false via the mock Converter
        AtomicBoolean fromString = BooleanConversions.toAtomicBoolean("false", mockConverter);
        assertNotNull("Result should not be null", fromString);
        assertFalse("AtomicBoolean should be false for string \"false\"", fromString.get());

        // Act – custom object should trigger the fallback conversion via the mock Converter
        MyObj custom = new MyObj();
        AtomicBoolean fromCustom = BooleanConversions.toAtomicBoolean(custom, mockConverter);
        assertNotNull("Result should not be null", fromCustom);
        assertFalse("AtomicBoolean should be false as supplied by mock Converter", fromCustom.get());

        // Verify that the mock Converter was invoked exactly once for each non‑Boolean input
        verify(mockConverter, times(1)).convert(eq("false"), eq(Boolean.class));
        verify(mockConverter, times(1)).convert(eq(custom), eq(Boolean.class));

        // Verify that no other interactions occurred with the mock (Boolean path should not use the converter)
        verifyNoMoreInteractions(mockConverter);
    }
}
