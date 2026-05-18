package in.co.greenwave.utility;


import java.security.MessageDigest;

public class PasswordUtil {

    public static String encodePassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String s = Integer.toHexString(0xff & b);
                if (s.length() == 1) hex.append('0');
                hex.append(s);
            }
            return hex.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    // Example 1: Call from another static method
    public static void main(String[] args) {
        String encoded = encodePassword("admin1234");
        System.out.println("Encoded password: " + encoded);
    }
    
    // Example 2: Call from another static method
    public static boolean validatePassword(String plainPassword, String encodedPassword) {
        String encodedPlain = encodePassword(plainPassword);
        return encodedPlain.equals(encodedPassword);
    }
}