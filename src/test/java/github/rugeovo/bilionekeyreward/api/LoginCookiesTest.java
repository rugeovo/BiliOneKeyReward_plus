package github.rugeovo.bilionekeyreward.api;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginCookiesTest {
    @Test void attributesAreExcludedAndValuesRemainIntact() {
        var credentials = LoginCookies.INSTANCE.parse(List.of(
                "SESSDATA=test==; HttpOnly; Secure", "DedeUserID=42; Path=/"));
        assertEquals("42", credentials.getUserId());
        assertEquals("SESSDATA=test==; DedeUserID=42", credentials.getCookie());
        assertFalse(credentials.toString().contains("test=="));
    }

    @Test void invalidResponsesCannotEstablishSessions() {
        assertThrows(IllegalArgumentException.class,
                () -> LoginCookies.INSTANCE.parse(List.of("DedeUserID=42")));
        assertThrows(IllegalArgumentException.class,
                () -> LoginCookies.INSTANCE.parse(List.of("SESSDATA=test", "DedeUserID=0")));
    }
}
