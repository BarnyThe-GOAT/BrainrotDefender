/* Arnav Jaiswal
 * 4-22-2026
 * InstructionPanel.java
 * This panel has the instructions for the user to play the game
 * DONE
 */

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InstructionPanel extends JPanel
{
    private CardLayout cardL; // The cardLayout that manages the main 4 
    // panels: StartPanel, Game, InstructionPanel, LeaderBoard
    private JPanel cardP; // This is the cardPanel for the same thing
    private JButton prevButton, nextButton; // JButtons to change the 
    // image displayed
    private final int NUM_INSTRUCTIONS; // the number of instruction 
    // images
    private int currentInstruction; // the instruction image(1 indexed) 
    // that the player is looking at

    public InstructionPanel(CardLayout cardLIn, JPanel cardPIn)
    {
        cardL = cardLIn;
        cardP = cardPIn;

        NUM_INSTRUCTIONS = 8;
        currentInstruction = 1;

        setLayout(new BorderLayout());

        int topSize = 30;
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("How to Play", JLabel.CENTER);
        Font titleFont = new Font("Arial", Font.BOLD, topSize);
        title.setFont(titleFont);
        topPanel.add(title, BorderLayout.CENTER);

        HomeButtonHandler hbh = new HomeButtonHandler();
        JButton homeButton = new JButton();
        Image home = IOStuff.getImage("home.png");
        if (home == null)
        {
            homeButton.setText("Home");
        }
        else
        {
            Image scaledHome = home.getScaledInstance(topSize,
                    topSize, Image.SCALE_SMOOTH);
            homeButton.setIcon(new ImageIcon(scaledHome));
        }
        homeButton.setFont(titleFont);
        homeButton.addActionListener(hbh);
        homeButton.setBorderPainted(false);
        homeButton.setContentAreaFilled(false);
        homeButton.setFocusPainted(false);
        topPanel.add(homeButton, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);

        int size = 80;
        Image prevImg = IOStuff.getImage("prev.png");
        Image scaledPrev = prevImg.getScaledInstance(size, size,
                Image.SCALE_SMOOTH);
        prevButton = new JButton();
        prevButton.setIcon(new ImageIcon(scaledPrev));

        Image nextImg = IOStuff.getImage("next.png");
        Image scaledNext = nextImg.getScaledInstance(size, size,
                Image.SCALE_SMOOTH);
        nextButton = new JButton();
        nextButton.setIcon(new ImageIcon(scaledNext));


        prevButton.setBorderPainted(false);
        nextButton.setBorderPainted(false);
        prevButton.setContentAreaFilled(false);
        nextButton.setContentAreaFilled(false);
        prevButton.setFocusPainted(false);
        nextButton.setFocusPainted(false);

        prevButton.setActionCommand("prev");
        nextButton.setActionCommand("next");
        InstructionButtonHandler ibh = new InstructionButtonHandler();
        prevButton.addActionListener(ibh);
        nextButton.addActionListener(ibh);
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel prevButtonPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel nextButtonPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel prevLabel = new JLabel("Previous");
        JLabel nextLabel = new JLabel("Next");
        Font labelFont = new Font("Arial", Font.BOLD, 30);
        prevLabel.setFont(labelFont);
        nextLabel.setFont(labelFont);
        prevButtonPanel.add(prevButton);
        prevButtonPanel.add(prevLabel);
        nextButtonPanel.add(nextLabel);
        nextButtonPanel.add(nextButton);
        bottomPanel.add(prevButtonPanel, BorderLayout.WEST);
        bottomPanel.add(nextButtonPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /* paintComponent displays an image with instructions.
     */
    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        // currentInstruction is a 1-indexed integer that tells which
        // image to display.
        String fileName = "instruct" + currentInstruction + ".png";
        Image img = IOStuff.getImage(fileName);
        g.drawImage(img, 15, 30, getWidth() - 30, getHeight() - 100,
                this);
    }

    /* this Listener class is for the buttons that will change which
     * instruction image should be displayed(next instruction or
     * previous instruction) */
    class InstructionButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            String command = evt.getActionCommand();
            if (command.equals("prev")) currentInstruction--;
            else if (command.equals("next")) currentInstruction++;

            currentInstruction = Math.min(currentInstruction,
                    NUM_INSTRUCTIONS);
            currentInstruction = Math.max(currentInstruction, 1);

            repaint();
        }
    }

    /* This Listener listens for the home button to be pressed and
    goes to the
     * start page */
    class HomeButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            cardL.show(cardP, "Start Panel");
        }
    }
}
