import com.wqms.util.PasswordHasher;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/** Standalone verification with a JDK only, independent of Spring or MySQL. */
public class VerifyPasswords {
    public static void main(String[] args) throws Exception {
        int assertions = 0;
        for (String name : new String[]{"schema.sql", "reset-demo-accounts.sql"}) {
            var sql = Files.readString(Path.of("database", name));
            var rows = Pattern.compile("'(user|admin)@wqms\\.example'[^\\n]*?'(pbkdf2-sha256\\$[^']+)'").matcher(sql);
            int count = 0;
            while (rows.find()) {
                String password = rows.group(1).equals("user") ? "Citizen@123" : "Admin@123";
                require(PasswordHasher.matches(password, rows.group(2)), "Valid demo password: " + name + " " + rows.group(1));
                require(!PasswordHasher.matches("Incorrect@123", rows.group(2)), "Reject incorrect password: " + name + " " + rows.group(1));
                assertions += 2; count++;
            }
            require(count == 2, "Exactly two demo rows: " + name); assertions++;
        }
        String first = PasswordHasher.hash("NewPassword@123"), second = PasswordHasher.hash("NewPassword@123");
        require(!first.equals(second), "Random salts"); assertions++;
        require(PasswordHasher.matches("NewPassword@123", first), "New password matches"); assertions++;
        require(!PasswordHasher.matches("WrongPassword@123", first), "Wrong password rejected"); assertions++;
        require(!PasswordHasher.matches("Citizen@123", "Citizen@123"), "Plain-text rejected"); assertions++;
        require(!PasswordHasher.matches("Citizen@123", "pbkdf2-sha256$600000$bad$bad"), "Malformed hash rejected"); assertions++;
        require(!PasswordHasher.matches("Citizen@123", null), "Null hash rejected"); assertions++;
        System.out.println("Password verification: " + assertions + " assertions passed.");
    }
    private static void require(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        System.out.println("PASS: " + label);
    }
}
