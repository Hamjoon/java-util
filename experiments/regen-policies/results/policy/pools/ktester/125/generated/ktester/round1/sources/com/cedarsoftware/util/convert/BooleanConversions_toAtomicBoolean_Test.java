package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toAtomicBoolean_Test {

    @Mock
    private Converter // not used by the method but required for signature
    mockConverter;

    @Test
    void toAtomicBoolean_trueValue_returnsAtomicBooleanTrue() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_falseValue_returnsAtomicBooleanFalse() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }

    @Test
    void toAtomicBoolean_nullSource_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicBoolean(source, mockConverter), "Converting a null Boolean should throw NullPointerException");
    }

    @Test
    void toAtomicBoolean_nonBooleanSource_throwsClassCastException() {
        // GIVEN
        Object source = "not a Boolean";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicBoolean(source, mockConverter), "Converting a non‑Boolean should throw ClassCastException");
    }

//     @Test
//     void toAtomicBoolean_true_withNonNullConverter_returnsTrueAndNoInteraction() {
//         // GIVEN
//         Boolean source = Boolean.TRUE;
//         // regular mock, no stubbing
//         Converter nonNullConverter = mock(Converter.class);
//         // WHEN
//         AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, nonNullConverter);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertTrue(result.get(), "AtomicBoolean should contain true");
//         // Verify that the converter was never used
//         verifyNoInteractions(nonNullConverter);
//     }

//     @Test
//     void toAtomicBoolean_true_withThrowingConverter_returnsTrue() {
//         // GIVEN
//         Boolean source = Boolean.TRUE;
//         // Create a mock that throws on any method invocation.
//         Converter throwingConverter = mock(Converter.class, invocation -> {
//             throw new RuntimeException("Converter should not be called");
//         });
//         // WHEN
//         AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, throwingConverter);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertTrue(result.get(), "AtomicBoolean should contain true");
//         // No exception means the converter was indeed ignored.
//     }

//     @Test
//     void toAtomicBoolean_false_withRecordingConverter_returnsFalseAndNoInteraction() {
//         // GIVEN
//         Boolean source = Boolean.FALSE;
//         // records any interaction
//         Converter recordingConverter = mock(Converter.class);
//         // WHEN
//         AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, recordingConverter);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertFalse(result.get(), "AtomicBoolean should contain false");
//         // Ensure the converter was never called.
//         verifyNoInteractions(recordingConverter);
//     }

    @Test
    void toAtomicBoolean_newBooleanTrue_returnsAtomicBooleanTrue() {
        // GIVEN
        Boolean source = Boolean.valueOf(true);
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_newBooleanFalse_returnsAtomicBooleanFalse() {
        // GIVEN
        Boolean source = Boolean.valueOf(false);
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }
}