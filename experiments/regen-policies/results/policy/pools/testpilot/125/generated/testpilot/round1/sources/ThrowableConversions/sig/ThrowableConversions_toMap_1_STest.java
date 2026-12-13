package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ThrowableConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

/**
 * Tests for {@link ThrowableConversions#toMap(Object, Converter)}.
 */
public class ThrowableConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – create a throwable with cause and suppressed exception
        IllegalArgumentException cause = new IllegalArgumentException("bad argument");
        RuntimeException top = new RuntimeException("top level", cause);
        NullPointerException suppressed = new NullPointerException("suppressed");
        top.addSuppressed(suppressed);

        // Mock a Converter that simply returns a marker string for any object it receives
        @SuppressWarnings("unchecked")
        Converter<Object, Object> mockConverter = (Converter<Object, Object>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(cause)).thenReturn("convertedCause");
        Mockito.when(mockConverter.convert(suppressed)).thenReturn("convertedSuppressed");

        // Act – invoke the method under test
        Map<String, Object> result = ThrowableConversions.toMap(top, mockConverter);

        // Assert – basic structure
        assertNotNull("Result map must not be null", result);
        assertThat(result.keySet(), Matchers.containsInAnyOrder(
                "type", "message", "stackTrace", "cause", "suppressed"));

        // Verify type and message
        assertEquals(RuntimeException.class.getName(), result.get("type"));
        assertEquals("top level", result.get("message"));

        // Verify stackTrace is a non‑empty List of Strings
        Object stackObj = result.get("stackTrace");
        assertTrue("stackTrace should be a List", stackObj instanceof List);
        @SuppressWarnings("unchecked")
        List<String> stack = (List<String>) stackObj;
        assertFalse("stackTrace list should not be empty", stack.isEmpty());
        // each element should look like a typical stack‑trace line
        assertThat(stack.get(0), Matchers.matchesPattern("^\\s*at .+\\(.+\\)$"));

        // Verify cause conversion
        assertEquals("convertedCause", result.get("cause"));
        Mockito.verify(mockConverter, Mockito.times(1)).convert(cause);

        // Verify suppressed conversion – should be a List containing the converted value
        Object suppressedObj = result.get("suppressed");
        assertTrue("suppressed should be a List", suppressedObj instanceof List);
        @SuppressWarnings("unchecked")
        List<Object> suppressedList = (List<Object>) suppressedObj;
        assertEquals(1, suppressedList.size());
        assertEquals("convertedSuppressed", suppressedList.get(0));
        Mockito.verify(mockConverter, Mockito.times(1)).convert(suppressed);
    }
}
