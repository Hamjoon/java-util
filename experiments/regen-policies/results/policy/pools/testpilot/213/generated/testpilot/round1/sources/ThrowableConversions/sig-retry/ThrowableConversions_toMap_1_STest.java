package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ThrowableConversions#toMap(Object, Converter)}.
 */
public class ThrowableConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – create a throwable with a cause
        IllegalArgumentException cause = new IllegalArgumentException("cause message");
        RuntimeException root = new RuntimeException("root message", cause);

        // Mock a Converter – when asked to convert the cause to a Map, return a sentinel map.
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);

        // Sentinel map that will be returned for the cause conversion
        Map<String, Object> convertedCause = new HashMap<>();
        convertedCause.put("sentinel", "value");

        // Stub the conversion of the cause to a Map to return the sentinel map.
        Mockito.when(converter.convert(Mockito.eq(cause), Mockito.eq(Map.class)))
               .thenReturn(convertedCause);

        // For any other conversion request, just return the original object (identity conversion).
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = ThrowableConversions.toMap(root, converter);

        // Assert – basic map structure
        assertNotNull("Result map must not be null", result);
        assertThat(result.keySet(), Matchers.containsInAnyOrder(
                "type", "message", "stackTrace", "cause"));

        // Verify type and message are correctly populated
        assertEquals(RuntimeException.class.getName(), result.get("type"));
        assertEquals("root message", result.get("message"));

        // Verify stackTrace is a List<String> with at least one element containing this test class name
        Object stackObj = result.get("stackTrace");
        assertTrue("stackTrace should be a List", stackObj instanceof List);
        @SuppressWarnings("unchecked")
        List<String> stack = (List<String>) stackObj;
        assertFalse("stackTrace list should not be empty", stack.isEmpty());
        // The first element should contain the test class name (this file)
        assertThat(stack.get(0), Matchers.containsString(this.getClass().getSimpleName()));

        // Verify that the cause entry is the sentinel map returned by the mocked converter
        assertEquals(convertedCause, result.get("cause"));
    }
}
