package com.contactpro.contactpro.views;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * The window icon: a white "person" on a blue rounded square, drawn in code
 * with Java 2D so no image file is needed.
 *
 * It is drawn at several sizes because the operating system picks the best
 * one for each place (title bar, taskbar, Alt+Tab, ...).
 */
final class ContactIcon {

    private static final Color BACKGROUND = new Color(0x1565C0); // blue
    private static final Color PERSON = Color.WHITE;

    private ContactIcon() {
    }

    /** The icon in the usual sizes, for JFrame.setIconImages(...). */
    static List<Image> images() {
        return List.of(draw(16), draw(24), draw(32), draw(48), draw(64), draw(128), draw(256));
    }

    /** Draws the icon as a size x size image with a transparent background. */
    static BufferedImage draw(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Blue rounded square
            RoundRectangle2D card = new RoundRectangle2D.Double(0, 0, size, size, size * 0.3, size * 0.3);
            g.setColor(BACKGROUND);
            g.fill(card);

            // Everything after this is cut to the rounded square
            g.clip(card);
            g.setColor(PERSON);

            // Head: a circle
            double head = size * 0.36;
            g.fill(new Ellipse2D.Double((size - head) / 2, size * 0.16, head, head));

            // Shoulders: the top of a wide oval, cut off by the bottom edge
            double bodyWidth = size * 0.68;
            g.fill(new Ellipse2D.Double((size - bodyWidth) / 2, size * 0.58, bodyWidth, size * 0.62));
        } finally {
            g.dispose();
        }
        return image;
    }
}
