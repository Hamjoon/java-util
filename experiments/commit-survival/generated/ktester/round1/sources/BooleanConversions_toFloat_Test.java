package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toFloat_Test {

    @Mock
    private Converter // Converter is not used by the method but required by the signature
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close Mockito resources
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void toFloat_whenBooleanTrue_returnsOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Float result = BooleanConversions.toFloat(source, mockConverter);
        // then
        assertEquals(Float.valueOf(1.0f), result, "Converting Boolean.TRUE should yield Float 1.0");
    }

    @Test
    void toFloat_whenBooleanFalse_returnsZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Float result = BooleanConversions.toFloat(source, mockConverter);
        // then
        assertEquals(Float.valueOf(0.0f), result, "Converting Boolean.FALSE should yield Float 0.0");
    }

    @Test
    void toFloat_whenNullInput_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toFloat(source, mockConverter), "Passing null should result in NullPointerException");
    }

    @Test
    void toFloat_whenInvalidTypeInput_throwsClassCastException() {
        // given: a String is not a Boolean, so the explicit cast should fail
        Object source = "true";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toFloat(source, mockConverter), "Supplying a non‑Boolean object should trigger ClassCastException");
    }

    @Test
    void toFloat_whenTrueAndConverterThatThrows_isIgnored() {
        // given: a mock Converter that would throw on any interaction,
        // but we do NOT stub any method because the implementation must ignore the converter.
        Converter throwingConverter = mock(Converter.class);
        // when
        Float result = BooleanConversions.toFloat(Boolean.TRUE, throwingConverter);
        // then
        assertEquals(Float.valueOf(1.0f), result, "Method must ignore the converter and still return 1.0");
        // Verify that no interaction with the converter occurred
        verifyNoInteractions(throwingConverter);
    }
}
