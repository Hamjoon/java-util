package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link EnumConversions#toMap(Object, Converter)}.
 */
public class EnumConversions_toMap_1_SBTest {

    // Sample enum used for testing
    private enum SampleEnum {
        FIRST, SECOND, THIRD
    }

    @Test
    public void testToMap() {
        // Arrange: create an enum instance and a mock Converter (which should not be used)
        SampleEnum enumInstance = SampleEnum.SECOND;
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = EnumConversions.toMap(enumInstance, mockConverter);

        // Assert: result is a CompactLinkedMap containing exactly one entry "name" -> enum name
        assertThat("Result map should be a CompactLinkedMap",
                result, Matchers.instanceOf(CompactLinkedMap.class));
        assertEquals("Result map should contain exactly one entry", 1, result.size());
        assertEquals("The 'name' entry should match the enum constant name",
                enumInstance.name(), result.get("name"));

        // Verify that the mock Converter was never interacted with
        // Using Mockito's newer API method verifyNoInteractions (replaces verifyZeroInteractions)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
