package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.CompactMap;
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
        // Arrange – a deterministic Date instance
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00.000Z

        // Mock a Converter that simply returns a pre‑built map when asked to convert the date to a Map
        Converter mockConverter = Mockito.mock(Converter.class);
        CompactMap<String, Object> expectedMap = new CompactMap<>();
        expectedMap.put("epoch", 0L);
        expectedMap.put("iso", "1970-01-01T00:00:00.000Z");

        // The DateConversions implementation also calls converter.getOptions().
        // Provide a non‑null options object to avoid NPE.
        ConverterOptions options = new ConverterOptions();   // default options are fine for this test
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Stub the convert method – the real DateConversions implementation delegates to this call
        Mockito.when(mockConverter.convert(Mockito.eq(epochDate), Mockito.eq(Map.class)))
               .thenReturn(expectedMap);

        // Act – invoke the method under test
        Map<String, Object> actual = DateConversions.toMap(epochDate, mockConverter);

        // Assert – the returned map should be exactly the one supplied by the mock
        assertSame("The map returned by DateConversions.toMap should be the one provided by the Converter",
                   expectedMap, actual);

        // Verify that the converter was used as expected
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(epochDate), Mockito.eq(Map.class));
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
    }
}
