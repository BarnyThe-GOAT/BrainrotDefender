/* Arnav Jaiswal
 * 4-22-2026
 * StartPanel.java
 * This is the first JPanel the user sees, it has options/buttons
 * to go to other panels.
 * DONE
 */

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StartPanel extends JPanel
{
    private CardLayout cardL; // The cardLayout that manages the main 4 
    // panels: StartPanel, Game, InstructionPanel, LeaderBoard
    private JPanel cardP; // This is the cardPanel for the same thing

    private JButton startButton, instructionButton, highscoreButton,
            practiceButton, exitButton;
    // these buttons are field variables so that they can be resized and
    // replaced using my custom layout manager.

    private JLabel title1, title2; // these labels are also field 
    // variables for the same reason above.

    private Game practiceGame; // field variable because when going
    // to the practice game, the timers need to be started

    public StartPanel(CardLayout cardLIn, JPanel cardPIn,
                      Game practiceGameIn)
    {
        setBackground(Color.GREEN);
        setLayout(null);

        cardL = cardLIn;
        cardP = cardPIn;
        practiceGame = practiceGameIn;

        exitButton = new JButton();
        exitButton.setActionCommand("exit");
        exitButton.setBorderPainted(false);
        exitButton.setOpaque(false);
        exitButton.setFocusPainted(false);
        exitButton.setContentAreaFilled(false);

        startButton = new JButton("Start");
        startButton.setActionCommand("Name Panel");

        instructionButton = new JButton("How To Play");
        instructionButton.setActionCommand("Instruction Panel");

        highscoreButton = new JButton("Leaderboard");
        highscoreButton.setActionCommand("Leaderboard Panel");

        practiceButton = new JButton("Practice Round");
        practiceButton.setActionCommand("Practice");

        title1 = new JLabel("BRAINROT             ");
        title2 = new JLabel("            DEFENDER");

        HomePageButtonHandler hpbh = new HomePageButtonHandler();
        exitButton.addActionListener(hpbh);
        startButton.addActionListener(hpbh);
        instructionButton.addActionListener(hpbh);
        highscoreButton.addActionListener(hpbh);
        practiceButton.addActionListener(hpbh);
    }

    /* removes Components from the start Panel so that they can be
     * readded with a different size and position */
    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        removeAll();
        drawBackground(g);
        drawAndAddButtons();
        addTitle();
    }

    /* This method draws a properly resized background image to the
     * screen */
    public void drawBackground(Graphics g)
    {
        Image bg = IOStuff.getImage("background67.jpg");
        g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
    }

    /* After the title JLabel is removed from the panel, it must be
     * resized and readded */
    public void addTitle()
    {
        int width = getWidth();
        int height = getHeight();
        int halfWidth = width / 2;

        double heightPercent = .1;
        double topPercent = 0.1;
        int topHeight = (int) (height * topPercent);

        Font titleFont;
        // IOStuff.IS_MAC is a final variable in another class. That
        // way
        // I only have to edit one boolean to change things like fonts.
        if (IOStuff.IS_MAC) // For home computer
            titleFont = new Font("Papyrus", Font.PLAIN,
                    (int) (height * heightPercent));
        else // For school computer
            titleFont = new Font("Viner Hand ITC", Font.PLAIN,
                    (int) (height * heightPercent));

        title1.setFont(titleFont);
        title2.setFont(titleFont);
        title1.setForeground(Color.WHITE);
        title2.setForeground(Color.WHITE);

        Dimension dims;
        dims = title1.getPreferredSize();
        title1.setBounds((int) (halfWidth - dims.getWidth() / 2),
                topHeight, (int) dims.getWidth() * 2,
                (int) dims.getHeight());
        dims = title2.getPreferredSize();
        title2.setBounds((int) (halfWidth - dims.getWidth() / 2),
                (int) (topHeight + dims.getHeight()),
                (int) dims.getWidth() * 2, (int) dims.getHeight());

        add(title1);
        add(title2);
    }

    /* After the JButtons are removed from the panel, they must be
     * resized and readded */
    public void drawAndAddButtons()
    {
        int width = getWidth();
        int height = getHeight();
        int halfWidth = width / 2;

        double widthPercent = .10;
        double heightPercent = .05;

        Font buttonFont = new Font("Times New Roman", Font.BOLD,
                (int) (height * heightPercent));

        startButton.setFont(buttonFont);
        instructionButton.setFont(buttonFont);
        highscoreButton.setFont(buttonFont);
        practiceButton.setFont(buttonFont);

        int buttonLeftX, buttonTopY, buttonYGap, buttonWidth,
                buttonHeight;

        buttonWidth = (int) (width * (widthPercent + 0.02));
        buttonHeight = (int) (height * (widthPercent + 0.02));

        Dimension dims;
        dims = startButton.getPreferredSize();
        buttonWidth = Math.max(buttonWidth, (int) (dims.width * 1.05));

        dims = instructionButton.getPreferredSize();
        buttonWidth = Math.max(buttonWidth, (int) (dims.width * 1.05));

        dims = highscoreButton.getPreferredSize();
        buttonWidth = Math.max(buttonWidth, (int) (dims.width * 1.05));

        dims = practiceButton.getPreferredSize();
        buttonWidth = Math.max(buttonWidth, (int) (dims.width * 1.05));

        buttonTopY = (int) (height * 0.4);
        buttonLeftX = halfWidth - (buttonWidth / 2);
        buttonYGap = (int) (height * 0.02);

        startButton.setBounds(buttonLeftX, buttonTopY, buttonWidth,
                buttonHeight);

        instructionButton.setBounds(buttonLeftX,
                buttonTopY + buttonHeight + buttonYGap, buttonWidth,
                buttonHeight);

        highscoreButton.setBounds(buttonLeftX,
                buttonTopY + 2 * (buttonHeight + buttonYGap),
                buttonWidth, buttonHeight);

        practiceButton.setBounds(buttonLeftX,
                buttonTopY + 3 * (buttonHeight + buttonYGap),
                buttonWidth, buttonHeight);


        int size = (int) (height * 0.1);

        Image exitImg = IOStuff.getImage("exit.png");
        Image scaledImage = exitImg.getScaledInstance(size, size,
                Image.SCALE_SMOOTH);
        exitButton.setIcon(new ImageIcon(scaledImage));
        exitButton.setBounds(20, 20, size, size);

        add(exitButton);
        add(startButton);
        add(instructionButton);
        add(highscoreButton);
        add(practiceButton);
    }

    /* this Listener class listens for the buttons that change the card,
     * and also the quit button */
    class HomePageButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            String buttonName = evt.getActionCommand();
            if (buttonName.equals("exit")) System.exit(0);
            if (buttonName.equals("Practice"))
                practiceGame.startTimers();
            cardL.show(cardP, buttonName);
        }
    }
}
