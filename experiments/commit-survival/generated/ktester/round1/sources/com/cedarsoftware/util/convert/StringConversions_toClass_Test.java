import com.cedarsoftware.util.ClassUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockitoAnnotations;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toClass_Test {

    @Mock
//     private Converter mockConverter;

    @Mock
//     private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    class MyCustomClass {
    }

    /**
     * Dummy class used by some tests.
     */
//     class MyCustomClass {
    }

//     class MyCustomClass {
    }

    /**
     * A dummy class used by some tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations and stub the class‑loader chain used by StringConversions.toClass
        mocks = MockitoAnnotations.openMocks(this);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the open mocks to avoid memory leaks
        mocks.close();
    }

//     @Test
//     void toClass_validClassName_returnsClass() {
//         // given
//         String className = "java.lang.String";
//         // when
//         Class<?> result = StringConversions.toClass(className, mockConverter);
//         // then
//         assertEquals(String.class, result);
//     }

//     @Test
//     void toClass_nameWithWhitespace_isTrimmedAndReturned() {
//         // given
//         String className = "  java.lang.Integer  ";
//         // when
//         Class<?> result = StringConversions.toClass(className, mockConverter);
//         // then
//         assertEquals(Integer.class, result);
//     }

//     @Test
//     void toClass_unknownClass_throwsIllegalArgumentException() {
//         // given
//         String className = "com.example.DoesNotExist";
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toClass(className, mockConverter));
//         assertTrue(ex.getMessage().contains("Cannot convert String"));
//         assertTrue(ex.getMessage().contains(className.trim()));
//     }

//     @Test
//     void toClass_innerClassName_successfulConversion() {
//         String className = "java.util.Map$Entry";
//         Class<?> result = StringConversions.toClass(className, mockConverter);
//         assertEquals(Map.Entry.class, result);
//     }

//     @Test
//     void toClass_primitiveTypeName_successfulConversion() {
//         String className = "int";
//         Class<?> result = StringConversions.toClass(className, mockConverter);
//         assertEquals(int.class, result);
//     }

//     @Test
//     void toClass_unicodeWhitespaceTrimming_successfulConversion() {
//         // EM SPACE before/after
//         String className = " java.time.LocalDate ";
//         Class<?> result = StringConversions.toClass(className, mockConverter);
//         assertEquals(LocalDate.class, result);
//     }

//     @Test
//     void toClass_newlineAndTabTrimming_successfulConversion() {
//         String className = "\n\tjava.time.ZonedDateTime\t\n";
//         Class<?> result = StringConversions.toClass(className, mockConverter);
//         assertEquals(ZonedDateTime.class, result);
//     }

//     @Test
//     void toClass_converterWithNullClassLoader_successfulConversionUsingFallback() {
//         // Arrange: mock the options to return a null ClassLoader.
//         when(mockOptions.getClassLoader()).thenReturn(null);
//         String className = "java.lang.Integer";
//         // Act
//         Class<?> result = StringConversions.toClass(className, mockConverter);
//         // Assert
//         assertEquals(Integer.class, result);
//     }

//     @Test
//     void toClass_nullInputString_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> StringConversions.toClass(null, mockConverter));
//     }

//     @Test
//     void toClass_invalidFromType_throwsClassCastException() {
//         Integer notAString = Integer.valueOf(123);
//         assertThrows(ClassCastException.class, () -> StringConversions.toClass(notAString, mockConverter));
//     }

//     @Test
//     void toClass_emptyString_throwsIllegalArgumentException() {
//         String className = "";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toClass(className, mockConverter));
//         assertTrue(ex.getMessage().contains("Cannot convert String ''"));
//     }

//     @Test
//     void toClass_whitespaceOnlyString_throwsIllegalArgumentException() {
//         String className = "   \t   ";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toClass(className, mockConverter));
//         assertTrue(ex.getMessage().contains("Cannot convert String ''"));
//     }

//     @Test
//     void toClass_nullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> StringConversions.toClass("java.lang.String", null));
//     }

//     @Test
//     void toClass_converterWithNullOptions_throwsNullPointerException() {
//         when(mockConverter.getOptions()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> StringConversions.toClass("java.util.HashMap", mockConverter));
//     }

//     @Test
//     void toClass_converterWithCustomClassLoader_successfulConversion() {
//         // Define a dummy class that will be "found" by a mocked ClassUtilities.forName.
//         class MyCustomClass {
//         }
//         ClassLoader customLoader = new ClassLoader() {
//         };
//         when(mockOptions.getClassLoader()).thenReturn(customLoader);
//         // Mock the static ClassUtilities.forName to return MyCustomClass.class when called with the expected args.
//         try (MockedStatic<ClassUtilities> mocked = mockStatic(ClassUtilities.class)) {
//             mocked.when(() -> ClassUtilities.forName("my.custom.Class", customLoader)).thenReturn(MyCustomClass.class);
//             Class<?> result = StringConversions.toClass("my.custom.Class", mockConverter);
//             assertEquals(MyCustomClass.class, result);
//         }
//     }

//     @Test
//     void toClass_ClassUtilitiesForNameThrowsSecurityException_propagates() {
//         // Arrange: mock static method to throw SecurityException.
//         try (MockedStatic<ClassUtilities> mocked = mockStatic(ClassUtilities.class)) {
//             mocked.when(() -> ClassUtilities.forName("com.secure.HiddenClass", Thread.currentThread().getContextClassLoader())).thenThrow(new SecurityException("Access denied"));
//             SecurityException ex = assertThrows(SecurityException.class, () -> StringConversions.toClass("com.secure.HiddenClass", mockConverter));
//             assertEquals("Access denied", ex.getMessage());
//         }
//     }
}