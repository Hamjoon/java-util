package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // Arrange – create a throwable with a cause
        IllegalArgumentException cause = new IllegalArgumentException("bad arg");
        RuntimeException top = new RuntimeException("top level", cause);

        // Mock a Converter that will be used for converting the cause
        @SuppressWarnings("unchecked")
        Converter<Map<String, Object>> mockConverter = (Converter<Map<String, Object>>) (Object) Mockito.mock(Converter.class);

        // The mock should return a simple map when asked to convert the cause
        CompactLinkedMap<String, Object> mockedCauseMap = new CompactLinkedMap<String, Object>()
                .with("mocked", "value")
                .with("type", cause.getClass().getName())
                .with("message", cause.getMessage());

        Mockito.when(mockConverter.convert(Mockito.eq(cause), Mockito.eq(Map.class)))
               .thenReturn(mockedCauseMap);

        // Act – invoke the method under test
        Map<String, Object> result = ThrowableConversions.toMap(top, mockConverter);

        // Assert – basic structure
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify expected keys and values
        assertEquals("RuntimeException class name expected for 'type'",
                RuntimeException.class.getName(), result.get("type"));
        assertEquals("Message should be preserved", "top level", result.get("message"));

        // The cause should be the map returned by the mock converter
        Object causeValue = result.get("cause");
        assertNotNull("Cause entry must be present", causeValue);
        assertTrue("Cause entry should be a Map", causeValue instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> causeMap = (Map<String, Object>) causeValue;
        assertEquals("Mocked map must be used for cause", mockedCauseMap, causeMap);

        // Stack trace should be present and contain at least one element
        Object stackObj = result.get("stackTrace");
        assertNotNull("Stack trace entry must be present", stackObj);
        assertTrue("Stack trace should be a List", stackObj instanceof List);
        @SuppressWarnings("unchecked")
        List<String> stack = (List<String>) stackObj;
        assertThat("Stack trace should contain at least one line", stack, Matchers.hasSize(Matchers.greaterThan(0)));

        // Verify that the mock converter was invoked exactly once for the cause
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(cause), Mockito.eq(Map.class));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
