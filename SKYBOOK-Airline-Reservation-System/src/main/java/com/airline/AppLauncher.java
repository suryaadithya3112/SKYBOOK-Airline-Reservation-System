package com.airline;

/**
 * Main method wrapper that does not extend Application.
 * This ensures smooth launching from Uber JARs and direct class execution without JavaFX module errors.
 */
public class AppLauncher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
