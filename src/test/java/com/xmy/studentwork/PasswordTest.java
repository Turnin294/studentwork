package com.xmy.studentwork;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {

    @Test
    public void generatePassword() {
        String password = "admin123";
        String encoded = new BCryptPasswordEncoder().encode(password);
        System.out.println("Password: " + password);
        System.out.println("Encoded: " + encoded);
    }
}
