package in.co.greenwave.utility;


import in.co.greenwave.utility.PasswordUtil;

public class CreateUser {

    public static void main(String[] args) {

        String password = "admin123";

        String encoded = PasswordUtil.encodePassword(password);

        System.out.println("Encoded Password: " + encoded);
    }
}