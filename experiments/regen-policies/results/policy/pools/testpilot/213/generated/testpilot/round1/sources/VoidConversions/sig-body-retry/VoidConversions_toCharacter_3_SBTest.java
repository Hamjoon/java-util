package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link VoidConversions#toCharacter(Object, Converter)}.
 * The current stub implementation always returns {@link Character#MIN_VALUE},
 * so the test verifies that behavior across a variety of input types and
 * ensures the provided {@link Converter} is not invoked.
 */
public class VoidConversions_toCharacter_3_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange: create a mock Converter – it should never be called.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: the method should always return Character.MIN_VALUE
        // regardless of the input value. Cast to int to avoid the ambiguous
        // assertEquals overload between primitive long and Object.
        assertEquals((int) Character.MIN_VALUE,
                     (int) VoidConversions.toCharacter(null, mockConverter));
        assertEquals((int) Character.MIN_VALUE,
                     (int) VoidConversions.toCharacter('A', mockConverter));
        assertEquals((int) Character.MIN_VALUE,
                     (int) VoidConversions.toCharacter("test", mockConverter));
        assertEquals((int) Character.MIN_VALUE,
                     (int) VoidConversions.toCharacter(123, mockConverter));
        assertEquals((int) Character.MIN_VALUE,
                     (int) VoidConversions.toCharacter(new Object(), mockConverter));

        // Verify that the mock Converter was never interacted with.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
