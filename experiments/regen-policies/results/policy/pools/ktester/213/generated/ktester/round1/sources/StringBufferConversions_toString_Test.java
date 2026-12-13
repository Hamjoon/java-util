package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringBufferConversions_toString_Test {

    @Mock
    private Converter // the Converter is not used by the method
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks for each test.
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Supplies the null {@code from} argument for the parameterized test.
     */
    private static Stream<Object> nullFromProvider() {
        return Stream.of((Object) null);
    }

    @Test
    void toString_returnsStringRepresentation_ofStringInput() {
        // GIVEN
        String input = "hello world";
        // WHEN
        String result = StringBufferConversions.toString(input, mockConverter);
        // THEN
        assertEquals("hello world", result, "The method should return the original string unchanged.");
        // The converter must not be used.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_returnsCustomToString_ofUserDefinedObject() {
        // GIVEN
        Object custom = new Object() {

            @Override
            public String toString() {
                return "custom-toString";
            }
        };
        // WHEN
        String result = StringBufferConversions.toString(custom, mockConverter);
        // THEN
        assertEquals("custom-toString", result, "The method should return the value provided by the object's overridden toString().");
        // The converter must not be used.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_throwsNullPointerException_whenFromIsNull() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringBufferConversions.toString(null, mockConverter), "Calling toString with a null 'from' argument should throw NullPointerException.");
        // The converter must not be used.
        verifyNoInteractions(mockConverter);
    }
}
