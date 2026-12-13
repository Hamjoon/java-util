package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a LocalTime instance with known values
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        // A mock Converter – the conversion logic for LocalTime should not delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Map<String, Object> result = LocalTimeConversions.toMap(time, mockConverter);

        // Assert – the result should be a CompactMap containing the expected fields
        assertThat(result, instanceOf(CompactMap.class));
        assertThat(result, aMapWithSize(4));
        assertEquals(13, result.get("hour"));
        assertEquals(45, result.get("minute"));
        assertEquals(30, result.get("second"));
        assertEquals(123_456_789, result.get("nano"));

        // Verify that the supplied Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
