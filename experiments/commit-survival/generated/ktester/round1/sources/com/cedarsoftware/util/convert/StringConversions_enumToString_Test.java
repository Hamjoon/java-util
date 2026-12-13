package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_enumToString_Test {

    /**
     * Mocked Converter – the method does not use it, but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

//     @Test
//     void enumToString_returnsEnumName() {
//         // given
//         TestEnum value = TestEnum.FIRST;
//         // when
//         String result = StringConversions.enumToString(value, mockConverter);
//         // then
//         assertEquals("FIRST", result);
//     }

//     @Test
//     void enumToString_returnsNameForDifferentEnumConstant() {
//         // given
//         TestEnum value = TestEnum.SECOND;
//         // when
//         String result = StringConversions.enumToString(value, mockConverter);
//         // then
//         assertEquals("SECOND", result);
//     }

    @Test
    void enumToString_nullArgument_throwsNullPointerException() {
        // given
        Object nullValue = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.enumToString(nullValue, mockConverter));
    }

    @Test
    void enumToString_nonEnumArgument_throwsClassCastException() {
        // given
        Object notAnEnum = "I am not an enum";
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.enumToString(notAnEnum, mockConverter));
    }

//     @Test
//     void enumToString_validSampleEnum_returnsName() {
//         // given
//         SampleEnum value = SampleEnum.ONE;
//         // when
//         String result = StringConversions.enumToString(value, mockConverter);
//         // then
//         assertEquals("ONE", result);
//     }

//     @Test
//     void enumToString_validSampleEnumWithNonNullConverter_returnsName() {
//         // given
//         SampleEnum value = SampleEnum.TWO;
//         // a non‑null converter (real mock, not the injected field)
//         Converter nonNullConverter = mock(Converter.class);
//         // when
//         String result = StringConversions.enumToString(value, nonNullConverter);
//         // then
//         assertEquals("TWO", result);
//     }

//     @Test
//     void enumToString_differentEnumType_returnsName() {
//         // given
//         AnotherEnum value = AnotherEnum.ALPHA;
//         // when
//         String result = StringConversions.enumToString(value, mockConverter);
//         // then
//         assertEquals("ALPHA", result);
//     }

//     @Test
//     void enumToString_converterThrows_stillReturnsEnumName() {
//         // given
//         SampleEnum value = SampleEnum.ONE;
//         // a converter that throws on *any* method invocation.
//         // The enumToString method never calls the converter, so the exception
//         // should never be observed.
//         Converter throwingConverter = mock(Converter.class, invocation -> {
//             throw new RuntimeException("Converter method should not be called");
//         });
//         // when
//         String result = StringConversions.enumToString(value, throwingConverter);
//         // then
//         assertEquals("ONE", result);
//     }
}