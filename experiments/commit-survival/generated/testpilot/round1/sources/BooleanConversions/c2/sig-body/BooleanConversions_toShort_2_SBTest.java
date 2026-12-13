package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BooleanConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Arrange: create a mock Converter (the implementation does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to Short 1
        Short trueResult = BooleanConversions.toShort(Boolean.TRUE, mockConverter);
        assertEquals(Short.valueOf((short) 1), trueResult);
        // Also verify the returned type is exactly Short
        assertThat(trueResult, Matchers.instanceOf(Short.class));

        // Act & Assert: false should map to Short 0
        Short falseResult = BooleanConversions.toShort(Boolean.FALSE, mockConverter);
        assertEquals(Short.valueOf((short) 0), falseResult);
        assertThat(falseResult, Matchers.instanceOf(Short.class));
    }
}
