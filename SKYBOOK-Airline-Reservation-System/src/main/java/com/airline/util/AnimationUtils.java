package com.airline.util;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.TabPane;
import javafx.util.Duration;

/**
 * Lightweight JavaFX animation helpers for smooth, fluid UI transitions
 * across scenes, tabs, flight cards, and interactive controls.
 */
public final class AnimationUtils {

    private AnimationUtils() {
    }

    /**
     * Smoothly fades a node into view.
     */
    public static void fadeIn(Node node, double durationMs) {
        if (node == null) return;
        node.setOpacity(0.0);
        FadeTransition ft = new FadeTransition(Duration.millis(durationMs), node);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.setInterpolator(Interpolator.EASE_OUT);
        ft.play();
    }

    /**
     * Smoothly fades and slides a card upward with an optional stagger delay.
     */
    public static void fadeAndSlideUp(Node node, double durationMs, double delayMs) {
        if (node == null) return;
        node.setOpacity(0.0);
        node.setTranslateY(12.0);

        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), node);
        slide.setFromY(12.0);
        slide.setToY(0.0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition pt = new ParallelTransition(fade, slide);
        if (delayMs > 0) {
            pt.setDelay(Duration.millis(delayMs));
        }
        pt.play();
    }

    /**
     * Attaches a subtle, fluid hover-lift micro-interaction to interactive cards.
     */
    public static void attachHoverLift(Node node) {
        if (node == null) return;

        node.setOnMouseEntered(e -> {
            TranslateTransition lift = new TranslateTransition(Duration.millis(150), node);
            lift.setToY(-2.0);
            lift.setInterpolator(Interpolator.EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(150), node);
            scale.setToX(1.004);
            scale.setToY(1.004);
            scale.setInterpolator(Interpolator.EASE_OUT);

            new ParallelTransition(lift, scale).play();
        });

        node.setOnMouseExited(e -> {
            TranslateTransition drop = new TranslateTransition(Duration.millis(150), node);
            drop.setToY(0.0);
            drop.setInterpolator(Interpolator.EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(150), node);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.setInterpolator(Interpolator.EASE_OUT);

            new ParallelTransition(drop, scale).play();
        });
    }

    /**
     * Smoothly animates tab content whenever the user switches tabs in a TabPane.
     */
    public static void enableSmoothTabTransitions(TabPane tabPane) {
        if (tabPane == null) return;
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.getContent() != null) {
                fadeIn(newTab.getContent(), 200);
            }
        });
    }

    /**
     * Starts a gentle, continuous floating flight motion on an airplane icon.
     */
    public static void startGentleFlightFloat(Node planeNode) {
        if (planeNode == null) return;
        TranslateTransition tt = new TranslateTransition(Duration.millis(2200), planeNode);
        tt.setFromX(-2.0);
        tt.setToX(3.0);
        tt.setFromY(2.0);
        tt.setToY(-3.0);
        tt.setAutoReverse(true);
        tt.setCycleCount(Animation.INDEFINITE);
        tt.setInterpolator(Interpolator.EASE_BOTH);
        tt.play();
    }

    /**
     * Combines card hover-lift with a smooth airplane glide along the route timeline.
     */
    public static void attachFlightCardAnimations(Node card, Node planeIcon) {
        if (card == null) return;

        card.setOnMouseEntered(e -> {
            TranslateTransition lift = new TranslateTransition(Duration.millis(160), card);
            lift.setToY(-2.0);
            lift.setInterpolator(Interpolator.EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(160), card);
            scale.setToX(1.004);
            scale.setToY(1.004);
            scale.setInterpolator(Interpolator.EASE_OUT);

            ParallelTransition cardHover = new ParallelTransition(lift, scale);
            cardHover.play();

            if (planeIcon != null) {
                TranslateTransition fly = new TranslateTransition(Duration.millis(650), planeIcon);
                fly.setFromX(-38.0);
                fly.setToX(38.0);
                fly.setInterpolator(Interpolator.EASE_BOTH);
                fly.play();
            }
        });

        card.setOnMouseExited(e -> {
            TranslateTransition drop = new TranslateTransition(Duration.millis(160), card);
            drop.setToY(0.0);
            drop.setInterpolator(Interpolator.EASE_OUT);

            ScaleTransition scale = new ScaleTransition(Duration.millis(160), card);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.setInterpolator(Interpolator.EASE_OUT);

            new ParallelTransition(drop, scale).play();

            if (planeIcon != null) {
                TranslateTransition reset = new TranslateTransition(Duration.millis(250), planeIcon);
                reset.setToX(0.0);
                reset.setInterpolator(Interpolator.EASE_OUT);
                reset.play();
            }
        });
    }
}
