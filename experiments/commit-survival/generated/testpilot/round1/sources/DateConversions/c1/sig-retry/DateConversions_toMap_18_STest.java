package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Date;
import java.util.Map;

/**
 * Tests for {@link DateConversions#toMap(Object, Converter)}.
 */
public class DateConversions_toMap_18_STest {

    @Test
    public void testToMap() {
        // Arrange: a known Date instance (epoch) and a mock Converter that returns the first argument unchanged.
        Date epoch = new Date(0L);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(),
                                          Mockito.any(Class.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: convert the Date to a Map representation.
        Map<String, Object> result = DateConversions.toMap(epoch, mockConverter);

        // Assert: the result should be a CompactLinkedMap with the expected contents.
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Class name entry is incorrect", "java.util.Date", result.get("class"));
        assertEquals("Value entry (epoch ms) is incorrect", 0L, result.get("value"));
        assertEquals("Map should contain exactly two entries", 2, result.size());
    }
}
