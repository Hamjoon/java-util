import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class StringConversions_asString_Test {

    /* ----------  Simple Person class used in some tests ---------- */
    class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return ("Person[name=" + name) + "]";
        }
    }

    /* ----------  Custom Object with Overridden toString  ---------- */
    static class CustomObject {

        private final String toStringResult;

        CustomObject(String result) {
            this.toStringResult = result;
        }

        @Override
        public String toString() {
            return toStringResult;
        }
    }

    /* ----------  Object with toString Returning Null  ---------- */
    static class CustomNullToString {

        @Override
        public String toString() {
            return null;
        }
    }

    /* ----------  Object with toString Throwing Exceptions  ---------- */
    static class CustomExceptionToString {

        private final RuntimeException exceptionToThrow;

        CustomExceptionToString(RuntimeException ex) {
            this.exceptionToThrow = ex;
        }

        @Override
        public String toString() {
            throw exceptionToThrow;
        }
    }

    /* ----------  Primitive Wrapper Types  ---------- */
    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(42, "42", "Integer wrapper's toString() returns its decimal representation."), Arguments.of(Boolean.TRUE, "true", "Boolean wrapper's toString() returns \"true\"."), Arguments.of(3.14, "3.14", "Double wrapper's toString() returns its string representation."));
    }

    /* ----------  String and CharSequence Types  ---------- */
    static Stream<Arguments> stringAndCharSeqProvider() {
        return Stream.of(Arguments.of("Hello, World!", "Hello, World!", "A String instance should be returned unchanged."), Arguments.of(new StringBuilder("StringBuilder:xyz"), "StringBuilder:xyz", "StringBuilder's toString() is invoked, returning its contents."), Arguments.of(new StringBuffer("StringBuffer:abc"), "StringBuffer:abc", "StringBuffer's toString() is invoked, returning its contents."));
    }

    /* ----------  Other Primitive Wrapper Types  ---------- */
    static Stream<Arguments> otherPrimitiveWrapperProvider() {
        return Stream.of(Arguments.of(1234567890123L, "1234567890123", "Long wrapper's toString() returns its decimal representation."), Arguments.of(7.5F, "7.5", "Float wrapper's toString() returns its decimal representation."), Arguments.of((short) 12, "12", "Short wrapper's toString() returns its decimal representation."), Arguments.of((byte) 5, "5", "Byte wrapper's toString() returns its decimal representation."), Arguments.of('c', "c", "Character wrapper's toString() returns the single character."));
    }

    static Stream<Arguments> exceptionThrowingProvider() {
        return Stream.of(Arguments.of(new IllegalStateException("illegal state"), IllegalStateException.class), Arguments.of(new NullPointerException("null ptr"), NullPointerException.class), Arguments.of(new IllegalArgumentException("bad arg"), IllegalArgumentException.class), Arguments.of(new RuntimeException("runtime"), RuntimeException.class), Arguments.of(new AssertionError("assertion"), AssertionError.class));
    }
}
