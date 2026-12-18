package com.airline.controller;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class FXMLViewTest {

    @BeforeAll
    public static void initJFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            // Already started
            latch.countDown();
        }
        assertTrue(latch.await(5, TimeUnit.SECONDS));
    }

    @Test
    public void testLoadBookingDialogView() throws Exception {
        assertViewLoads("/com/airline/views/BookingDialogView.fxml");
    }

    @Test
    public void testLoadLoginView() throws Exception {
        assertViewLoads("/com/airline/views/LoginView.fxml");
    }

    @Test
    public void testLoadCustomerDashboardView() throws Exception {
        assertViewLoads("/com/airline/views/CustomerDashboardView.fxml");
    }

    @Test
    public void testLoadAdminDashboardView() throws Exception {
        assertViewLoads("/com/airline/views/AdminDashboardView.fxml");
    }

    private void assertViewLoads(String fxmlPath) throws Exception {
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                URL resource = getClass().getResource(fxmlPath);
                assertNotNull(resource, fxmlPath + " must be found on classpath");
                FXMLLoader loader = new FXMLLoader(resource);
                Object root = loader.load();
                assertNotNull(root, "Root node must not be null for " + fxmlPath);
                Object controller = loader.getController();
                assertNotNull(controller, "Controller must not be null for " + fxmlPath);
            } catch (Throwable t) {
                t.printStackTrace();
                error.set(t);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        if (error.get() != null) {
            fail("Failed to load " + fxmlPath + ": " + error.get().getMessage(), error.get());
        }
    }
}

