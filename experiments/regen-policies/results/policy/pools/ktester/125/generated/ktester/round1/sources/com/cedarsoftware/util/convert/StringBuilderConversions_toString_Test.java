import static org.junit.jupiter.api.Assertions.*;
import java.time.DayOfWeek;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringBuilderConversions_toString_Test {

    // not used by the method, but required by signature
    @Mock
//     private Converter mockConverter;

//     class SpyConverter implements Converter {

        private boolean called = false;

//         @Override
//         public Object convert(Object src, Class<?> dest) {
//             called = true;
//             return null;
//         }

        public boolean wasCalled() {
            return called;
        }
    }

//     class SpyConverter implements Converter {

        private boolean called = false;

        @Override
        public Object convert(Object src, Class<?> dest) {
            called = true;
            return null;
        }

        public boolean wasCalled() {
            return called;
        }
    }

    @BeforeEach
    void setUp() {
        // Provide a dummy implementation for the mock; the tests expect it never to be called.
//         mockConverter = new Converter() {

//             @Override
            public Object convert(Object src, Class<?> dest) {
                // this dummy does nothing; tests that rely on it expect it not to be called
                return null;
            }
        };
    }

    /**
     * Simple spy implementation of {@link Converter} used in a few tests.
     */
//     @Test
//     void toString_returnsStringBuilderToString() {
//         // GIVEN
//         StringBuilder sb = new StringBuilder("hello world");
//         // WHEN
//         String result = StringBuilderConversions.toString(sb, mockConverter);
//         // THEN
//         assertEquals("hello world", result);
//     }

//     @Test
//     void toString_returnsCustomObjectToString() {
//         // GIVEN
//         Object custom = new Object() {
// 
//             @Override
//             public String toString() {
//                 return "custom representation";
//             }
//         };
//         // WHEN
//         String result = StringBuilderConversions.toString(custom, mockConverter);
//         // THEN
//         assertEquals("custom representation", result);
//     }

//     @Test
//     void toString_nullArgument_throwsNullPointerException() {
//         // GIVEN
//         Object nullObj = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> StringBuilderConversions.toString(nullObj, mockConverter));
//     }

//     @Test
//     void toString_converterIsNotUsed_Integer() {
//         // GIVEN
//         Integer source = Integer.valueOf(7);
//         Converter hostileConverter = new Converter() {
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 // If this method is ever called the test must fail.
//                 throw new AssertionError("Converter should not be invoked");
//             }
//         };
//         // WHEN
//         String result = StringBuilderConversions.toString(source, hostileConverter);
//         // THEN
//         assertEquals("7", result, "Method must return source.toString() even if converter would fail");
//     }

//     @Test
//     void toString_nullSource_throwsNullPointerException() {
//         // GIVEN
//         Converter dummy = new Converter() {
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 return null;
//             }
//         };
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> StringBuilderConversions.toString(null, dummy));
//         // message may be null, we just ensure the exception type
//         assertNotNull(ex.getMessage());
//     }

//     @Test
//     void toString_stringSourceIgnoresNullConverter() {
//         // GIVEN
//         String source = "Hello World";
//         // WHEN
//         String result = StringBuilderConversions.toString(source, null);
//         // THEN
//         assertEquals("Hello World", result);
//     }

//     @Test
//     void toString_customObjectWithOverriddenToString() {
//         // GIVEN
//         Object custom = new Object() {
// 
//             @Override
//             public String toString() {
//                 return "custom";
//             }
//         };
//         Converter hostile = new Converter() {
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 throw new AssertionError("Converter must not be called");
//             }
//         };
//         // WHEN
//         String result = StringBuilderConversions.toString(custom, hostile);
//         // THEN
//         assertEquals("custom", result);
//     }

//     @Test
//     void toString_arraySourceUsesDefaultObjectToString() {
//         // GIVEN
//         int[] array = new int[] { 1, 2, 3 };
//         Converter dummy = new Converter() {
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 return null;
//             }
//         };
//         // WHEN
//         String result = StringBuilderConversions.toString(array, dummy);
//         // THEN
//         // The default representation for an int[] starts with "[I@"
//         assertTrue(result.startsWith("[I@"), "Array toString() should start with \"[I@\", but was: " + result);
//     }

//     @Test
//     void toString_enumSourceReturnsEnumName() {
//         // GIVEN
//         DayOfWeek source = DayOfWeek.MONDAY;
//         Converter dummy = new Converter() {
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 return null;
//             }
//         };
//         // WHEN
//         String result = StringBuilderConversions.toString(source, dummy);
//         // THEN
//         assertEquals("MONDAY", result);
//     }

//     @Test
//     void toString_objectToStringReturnsNull() {
//         // GIVEN
//         Object source = new Object() {
// 
//             @Override
//             public String toString() {
//                 return null;
//             }
//         };
//         Converter dummy = new Converter() {
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 return null;
//             }
//         };
//         // WHEN
//         String result = StringBuilderConversions.toString(source, dummy);
//         // THEN
//         assertNull(result, "Method should propagate null returned from source.toString()");
//     }

//     @Test
//     void toString_objectToStringThrowsIllegalStateException() {
//         // GIVEN
//         Object source = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new IllegalStateException("boom");
//             }
//         };
//         Converter dummy = new Converter() {
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 return null;
//             }
//         };
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringBuilderConversions.toString(source, dummy));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void toString_converterWithSideEffectIsNotInvoked() {
//         // GIVEN
//         String source = "side-effect";
//         class SpyConverter implements Converter {
// 
//             private boolean called = false;
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 called = true;
//                 return null;
//             }
// 
//             public boolean wasCalled() {
//                 return called;
//             }
//         }
//         SpyConverter spy = new SpyConverter();
//         // WHEN
//         String result = StringBuilderConversions.toString(source, spy);
//         // THEN
//         assertEquals("side-effect", result);
//         assertFalse(spy.wasCalled(), "Converter's convert() must not be called by toString()");
//     }

//     @Test
//     void toString_sourceToStringThrowsNullPointerException() {
//         // GIVEN
//         Object source = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new NullPointerException("np");
//             }
//         };
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> StringBuilderConversions.toString(source, null));
//         assertEquals("np", ex.getMessage());
//     }

//     @Test
//     void toString_sourceToStringThrowsIllegalArgumentException() {
//         // GIVEN
//         Object source = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new IllegalArgumentException("invalid");
//             }
//         };
//         Converter dummy = new Converter() {
// 
//             @Override
//             public Object convert(Object src, Class<?> dest) {
//                 return null;
//             }
//         };
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringBuilderConversions.toString(source, dummy));
//         assertEquals("invalid", ex.getMessage());
//     }

//     @Test
//     void toString_sourceToStringThrowsAssertionError() {
//         // GIVEN
//         Object source = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new AssertionError("assert fail");
//             }
//         };
//         // WHEN / THEN
//         AssertionError err = assertThrows(AssertionError.class, () -> StringBuilderConversions.toString(source, null));
//         assertEquals("assert fail", err.getMessage());
//     }
}