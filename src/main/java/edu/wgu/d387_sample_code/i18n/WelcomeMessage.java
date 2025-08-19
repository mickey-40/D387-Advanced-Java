package edu.wgu.d387_sample_code.i18n;

import java.util.Locale;
import java.util.ResourceBundle;

public class WelcomeMessage {

    public static void main(String[] args) {
        Thread englishThread = new Thread(() -> {
            Locale english = Locale.ENGLISH;
            ResourceBundle messages = ResourceBundle.getBundle("messages", english);
            System.out.println("English Thread: " + messages.getString("welcome"));
        });

        Thread frenchThread = new Thread(() -> {
            Locale french = Locale.FRENCH;
            ResourceBundle messages = ResourceBundle.getBundle("messages", french);
            System.out.println("French Thread: " + messages.getString("welcome"));
        });

        englishThread.start();
        frenchThread.start();
    }
}
