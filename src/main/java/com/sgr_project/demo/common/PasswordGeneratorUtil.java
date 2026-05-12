package com.sgr_project.demo.common;

import java.security.SecureRandom;

public class PasswordGeneratorUtil {

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String NUMBERS = "0123456789";
    private static final String ALL_CHARS = LOWERCASE + UPPERCASE + NUMBERS;
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generarPassword(int length) {
        if (length < 8) {
            length = 8;
        }
        
        StringBuilder sb = new StringBuilder(length);
        
        // Garantizar al menos un carácter de cada tipo
        sb.append(LOWERCASE.charAt(RANDOM.nextInt(LOWERCASE.length())));
        sb.append(UPPERCASE.charAt(RANDOM.nextInt(UPPERCASE.length())));
        sb.append(NUMBERS.charAt(RANDOM.nextInt(NUMBERS.length())));
        
        // Rellenar el resto
        for (int i = 3; i < length; i++) {
            sb.append(ALL_CHARS.charAt(RANDOM.nextInt(ALL_CHARS.length())));
        }
        
        // Mezclar aleatoriamente para que los primeros 3 no sean predecibles
        char[] passwordArray = sb.toString().toCharArray();
        for (int i = 0; i < passwordArray.length; i++) {
            int randomPosition = RANDOM.nextInt(passwordArray.length);
            char temp = passwordArray[i];
            passwordArray[i] = passwordArray[randomPosition];
            passwordArray[randomPosition] = temp;
        }
        
        return new String(passwordArray);
    }
}
