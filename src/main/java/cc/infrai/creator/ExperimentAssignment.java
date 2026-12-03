package cc.infrai.creator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class ExperimentAssignment {
    private ExperimentAssignment() { }

    public static String bucket(String experimentKey, String userId) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((experimentKey + ":" + userId).getBytes(StandardCharsets.UTF_8));
            int number = ((digest[0] & 0xff) << 8) | (digest[1] & 0xff);
            return number % 2 == 0 ? "course-a" : "course-b";
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
