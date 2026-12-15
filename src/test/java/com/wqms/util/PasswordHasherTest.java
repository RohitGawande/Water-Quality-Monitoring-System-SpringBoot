package com.wqms.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    @Test void hashesAreSaltedAndWrongPasswordRejected() {
        String first = PasswordHasher.hash("Citizen@123");
        String second = PasswordHasher.hash("Citizen@123");
        assertNotEquals(first, second);
        assertTrue(PasswordHasher.matches("Citizen@123", first));
        assertFalse(PasswordHasher.matches("Incorrect@123", first));
        assertFalse(PasswordHasher.matches("Citizen@123", "Citizen@123"));
    }
    @Test void bothSqlScriptsContainWorkingDemoHashes() throws Exception {
        for (String script : new String[]{"schema.sql", "reset-demo-accounts.sql"}) {
            String sql = Files.readString(Path.of("database", script));
            var matcher = Pattern.compile("'(user|admin)@wqms\\.example'[^\\n]*?'(pbkdf2-sha256\\$[^']+)'").matcher(sql);
            int count = 0;
            while (matcher.find()) {
                assertTrue(PasswordHasher.matches(matcher.group(1).equals("user") ? "Citizen@123" : "Admin@123", matcher.group(2)));
                count++;
            }
            assertEquals(2, count, script);
        }
    }
    @Test void malformedHashesAndInvalidPasswordsAreRejected() {
        assertFalse(PasswordHasher.matches("Citizen@123", null));
        assertFalse(PasswordHasher.matches("Citizen@123", "pbkdf2-sha256$600000$bad$bad"));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("short"));
    }
}
