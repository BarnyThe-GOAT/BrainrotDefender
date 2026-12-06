/* Arnav Jaiswal
 * 4-22-2026
 * LeaderBoard.java
 * This panel will show the user all the high scores.
 * DONE
 */

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Scanner;

public class LeaderBoard extends JPanel
{
    private CardLayout cardL; // The cardLayout that manages the main 4 
    // panels: StartPanel, Game, InstructionPanel, LeaderBoard
    private JPanel cardP; // This is the cardPanel for the same thing
    private JTextArea highScores; // Field variable so that it can be 
    // refreshed in the method that refreshes the high scores
    private JTextArea matchRecap; // Field variable for the same
    // reason as above

    public LeaderBoard(CardLayout cardLIn, JPanel cardPIn)
    {
        cardL = cardLIn;
        cardP = cardPIn;

        setLayout(new BorderLayout());

        int topSize = 30;
        JPanel topPanel = new JPanel(new BorderLayout());

        HomeButtonHandler hbh = new HomeButtonHandler();
        JButton homeButton = new JButton();
        Image homeImg = IOStuff.getImage("home.png");
        Image scaledHome = homeImg.getScaledInstance(topSize, topSize
                , Image.SCALE_SMOOTH);
        homeButton.setIcon(new ImageIcon(scaledHome));
        homeButton.addActionListener(hbh);
        homeButton.setBorderPainted(false);
        homeButton.setContentAreaFilled(false);
        homeButton.setFocusPainted(false);

        JLabel titleLabel = new JLabel("Leaderboard");
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        Font titleFont = new Font("Arial", Font.BOLD, 30);
        titleLabel.setFont(titleFont);

        topPanel.add(homeButton, BorderLayout.WEST);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2));

        matchRecap = new JTextArea();
        highScores = new JTextArea();
        matchRecap.setEditable(false);
        matchRecap.setLineWrap(true);
        matchRecap.setWrapStyleWord(true);
        matchRecap.setMargin(new Insets(15, 15, 15, 15));
        highScores.setEditable(false);
        highScores.setLineWrap(true);
        highScores.setWrapStyleWord(true);
        highScores.setMargin(new Insets(15, 15, 15, 15));

        Font textAreaFont = new Font("Arial", Font.BOLD, 20);
        matchRecap.setFont(textAreaFont);
        highScores.setFont(textAreaFont);

        refreshTextAreas();

        centerPanel.add(matchRecap);
        centerPanel.add(highScores);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    /* updates the text in the text areas by taking them from files */
    public void refreshTextAreas()
    {
        String matchRecapText = "-- LAST GAME STATS --\n";
        matchRecapText += getRecap();

        matchRecap.setText(matchRecapText);

        String highScoresText = getHighScores();
        highScores.setText(highScoresText);
    }

    /* gets the stats from the last game from recap.txt */
    public String getRecap()
    {
        Scanner recap = IOStuff.getScanner("recap.txt");
        String output = "";
        while (recap.hasNextLine())
        {
            output += recap.nextLine() + "\n";
        }

        recap.close();

        return output;
    }

    /* gets the leaderboard from highscores.txt */
    public String getHighScores()
    {
        Scanner highscores = IOStuff.getScanner("highscores.txt");
        String output = "High Scores:\n";
        ArrayList<String> highscoresList = new ArrayList<>();
        ArrayList<Integer> highscoresWaves = new ArrayList<>();
        while (highscores.hasNextLine())
        {
            String name = highscores.nextLine();
            int wave = Integer.parseInt(highscores.nextLine());
            highscoresList.add(name);
            highscoresWaves.add(wave);
        }

        for (int i = 0; i < highscoresWaves.size() - 1; i++)
        {
            for (int compareIndex = i + 1; compareIndex < highscoresWaves.size(); compareIndex++)
            {
                if (highscoresWaves.get(compareIndex) > highscoresWaves.get(i))
                {
                    int tempWave = highscoresWaves.get(i);
                    highscoresWaves.set(i,
                            highscoresWaves.get(compareIndex));
                    highscoresWaves.set(compareIndex, tempWave);

                    String tempName = highscoresList.get(i);
                    highscoresList.set(i,
                            highscoresList.get(compareIndex));
                    highscoresList.set(compareIndex, tempName);
                }
            }
        }

        for (int i = 0; i < Math.min(highscoresList.size(), 10); i++)
        {
            output += (i + 1) + ". " + highscoresList.get(i) + " " +
                    "reached wave" + " " + highscoresWaves.get(i) +
                    "\n";
        }

        highscores.close();

        return output;
    }

    /* This Listener listens for the home button to be pressed and goes
     * to the start page */
    class HomeButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            cardL.show(cardP, "Start Panel");
        }
    }
}
