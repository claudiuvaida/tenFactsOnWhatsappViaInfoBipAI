package app.flow;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImageGenerator {

    // Define colors once for clean use
    private static final Color COLOR_BACKGROUND = new Color(245, 245, 245); // Light Gray/White
    private static final Color COLOR_TITLE = new Color(0, 102, 204);     // Medium Blue
    private static final Color COLOR_LABEL = new Color(51, 51, 51);      // Dark Gray
    private static final Color COLOR_FACT = new Color(0, 0, 0);          // Black

    // Constants for image layout
    private static final int PADDING_X = 40;
    private static final int PADDING_Y = 50;
    private static final int MAX_TEXT_WIDTH = 920; // 1000 - 40 - 40

    public static File generateJpg(String text, String fileName) throws IOException {
        // 1. New optimal resolution for phone screens (1080p width is standard)
        int width = 1000;
        // INCREASE HEIGHT to ensure all text fits comfortably (e.g., 3000 pixels)
        int height = 3000;  // Increased height to comfortably hold content

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // Setup background
        g2d.setColor(COLOR_BACKGROUND);
        g2d.fillRect(0, 0, width, height);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Define Fonts
        Font titleFont = new Font("Arial", Font.BOLD, 38);
        Font labelFont = new Font("Arial", Font.BOLD, 26);
        Font factFont = new Font("Arial", Font.PLAIN, 28);

        int currentY = PADDING_Y;

        // Process the text line by line
        for (String line : text.split("\n")) {
            if (line.isEmpty()) {
                currentY += 10; // Extra space between facts
                continue;
            }

            if (line.contains("CURIOZITATEA ZILEI")) {
                // 1. Title Styling (Blue, Bold)
                g2d.setColor(COLOR_TITLE);
                g2d.setFont(titleFont);
                textWrapAndDraw(g2d, line, PADDING_X, currentY, MAX_TEXT_WIDTH);

                currentY += g2d.getFontMetrics().getHeight() + 30; // Large space after title
            } else if (line.startsWith("Faptă/Lucru Adevărat")) {
                // 2. Label Styling (Dark Gray, Bold)
                g2d.setColor(COLOR_LABEL);
                g2d.setFont(labelFont);
                textWrapAndDraw(g2d, line, PADDING_X, currentY, MAX_TEXT_WIDTH);

                currentY += g2d.getFontMetrics().getHeight() + 5; // Small space after label
            } else {
                // 3. Fact Content Styling (Black, Plain)
                g2d.setColor(COLOR_FACT);
                g2d.setFont(factFont);

                // Draw the wrapped text and advance Y position
                currentY = textWrapAndDraw(g2d, line, PADDING_X, currentY, MAX_TEXT_WIDTH);
                currentY += 20; // Add desired space after the fact (between fact and next label)
            }
        }

        g2d.dispose();

        // Final resize the image to the actual required content height if it's smaller
        BufferedImage croppedImage = image.getSubimage(0, 0, width, currentY + PADDING_Y);

        File outputFile = new File(fileName);
        ImageIO.write(croppedImage, "jpg", outputFile);
        return outputFile;
    }

    /**
     * Utility method to wrap text and draw it onto the Graphics2D context.
     * @return The final Y position after drawing the text.
     */
    private static int textWrapAndDraw(Graphics2D g2d, String text, int x, int y, int maxWidth) {
        FontMetrics fm = g2d.getFontMetrics();
        int lineHeight = fm.getHeight();
        String currentLine = "";

        // Tokenize the text by space
        String[] words = text.split(" ");

        for (String word : words) {
            if (fm.stringWidth(currentLine + " " + word) < maxWidth) {
                // If adding the next word fits, append it
                currentLine += (currentLine.isEmpty() ? "" : " ") + word;
            } else {
                // If it doesn't fit, draw the current line and start a new one
                g2d.drawString(currentLine, x, y);
                y += lineHeight;
                currentLine = word; // Start the new line with the current word
            }
        }

        // Draw the last remaining line
        if (!currentLine.isEmpty()) {
            g2d.drawString(currentLine, x, y);
            y += lineHeight;
        }

        return y; // Return the position where the next content should start
    }
}
