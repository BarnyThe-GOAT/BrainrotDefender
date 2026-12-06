/* Arnav Jaiswal
 * 4-24-2026
 * Renderer.java
 * this class extends the original 3d renderer. the purpose is that iI
 * can add ui elements on top of what is rendered, for example a
 * crosshair to assist with the user's aim. It is easier because I don't
 * have to deal with the huge chunk of code that is already in the class
 * of the 3d renderer.
 * DONE
 */

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

public class Renderer extends ThreeDPanel
{
    Information info; // used to get the health and ammo of the user
    // and to tell if the user is playing a practice round.

    public Renderer(Information infoIn)
    {
        super();
        info = infoIn;
    }

    /* because Renderer extends ThreeDPanel, this paintComponent
     * first calls ThreeDPanels paintComponent to repaint the screen
     * with what was rendered. then it draws the crosshair, health
     * bar, the ammo, and text at the top of the screen.
     */
    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        // draw crosshair at screen center
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;

        g.setColor(Color.WHITE);

        int size = 10;
        int gap = 4;

        // horizontal lines of crosshair
        g.drawLine(cx - size, cy, cx - gap, cy);
        g.drawLine(cx + gap, cy, cx + size, cy);

        // vertical lines of crosshair
        g.drawLine(cx, cy - size, cx, cy - gap);
        g.drawLine(cx, cy + gap, cx, cy + size);

        // drawing the health bar at the top right
        double maxHealth = info.getMaxHealth();
        double health = info.getHealth();
        int width = getWidth();
        int height = getHeight();

        g.setColor(new Color(19, 19, 19));
        g.fillRect(width - 220, 20, 200, 20);
        g.setColor(new Color(151, 0, 0));
        g.fillRect(width - 217, 23, 194, 14);
        g.setColor(new Color(0, 161, 34));
        g.fillRect(width - 217, 23, (int) (194 * health / maxHealth),
                14);

        // writing the ammo on the bottom right
        Font magFont = new Font("Arial", Font.BOLD, height / 10);
        g.setFont(magFont);
        g.setColor(Color.WHITE);
        String magString = "" + info.getMagAmmo();

        g.drawString(magString, (int) (width * 0.9),
                (int) (height * 0.95));

        Font ammoFont = new Font("Arial", Font.BOLD, height / 20);
        g.setFont(ammoFont);
        String ammoString = "" + info.getAmmo();

        g.drawString(ammoString, (int) (width * 0.85),
                (int) (height * 0.99));

        // drawing the circle for how long until the next shot
        double percent = info.getPercentTillNextShot();
        if (percent > 0) g.setColor(new Color(152, 152, 152, 192));
        else g.setColor(new Color(255, 44, 44, 189));
        g.fillArc(cx - 2 * size, cy - 2 * size, 4 * size, 4 * size,
                90, (int) (360 * percent));

        if (info.getPractice())
        {

            String text1 = "Use W A S D to move around";
            String text2 =
                    "Look around with your mouse, click to " + "shoot";
            String text3 = "Press 'Q' to exit";

            Font titleFont = new Font("Arial", Font.BOLD, height / 30);
            g.setFont(titleFont);

            g.setColor(Color.WHITE);
            int textWidth = g.getFontMetrics().stringWidth(text1);
            g.drawString(text1, (width - textWidth) / 2,
                    (int) (height * 0.04));
            textWidth = g.getFontMetrics().stringWidth(text2);
            g.drawString(text2, (width - textWidth) / 2,
                    (int) (height * 0.07));
            textWidth = g.getFontMetrics().stringWidth(text3);
            g.drawString(text3, (width - textWidth) / 2,
                    (int) (height * 0.10));

        }
        else
        {
            String tungs = "Tungs left: " + info.getTungs();
            String wave = "Wave: " + info.getWave();

            Font titleFont = new Font("Arial", Font.BOLD, height / 20);
            g.setFont(titleFont);
            g.setColor(Color.WHITE);
            int textWidth = g.getFontMetrics().stringWidth(tungs);
            g.drawString(tungs, (width - textWidth) / 2,
                    (int) (height * 0.07));
            textWidth = g.getFontMetrics().stringWidth(wave);
            g.drawString(wave, (width - textWidth) / 2,
                    (int) (height * 0.15));
        }
    }
}
