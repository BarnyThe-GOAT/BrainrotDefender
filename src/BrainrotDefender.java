/* Arnav Jaiswal
 * 4-22-2026
 * BrainrotDefender.java
 * This is the class that must be run to run the entire game.
 * DONE
 */

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BrainrotDefender
{
    private CardLayout cardL; // CardLayout of the Main JPanel
    private JPanel cardP; // The Main JPanel
    private JFrame frame; // The JFrame that holds the Main JPanel
    private LeaderBoard highscores; // This JPanel will show the
    // stats of the last game that was played, as well as all the
    // high scores. When shown, it needs to be refreshed.
    private Information info; // This is the class that stores all
    // the information about the state of the game, including the name,
    // stats, upgrades, etc.

    public static void main(String[] args)
    {
        BrainrotDefender bd = new BrainrotDefender();
        bd.run();
    }

    /* creates 4 instances of classes. GameCards is the actual game.
     * StartPanel is the home page the user first sees. InstructionPanel
     * is the page that shows the use how to play. and LeaderBoard is
     * the page where the user can see high scores. All 4 panels are
     * added to a card layout JPanel which is then added to a JFrame
     * P.S. Practice Game goes to a copy of the game with some
     * modifications */
    public void run()
    {
        frame = new JFrame("Brainrot Defender");
        cardL = new CardLayout();
        cardP = new JPanel(cardL);

        GameCards gameCards = new GameCards(this);
        cardP.add(gameCards, "Game Panel");
        info = gameCards.getInfo();

        Game practiceGame = new Game(info, gameCards, true);
        cardP.add(practiceGame, "Practice");

        StartPanel start = new StartPanel(cardL, cardP, practiceGame);
        cardP.add(start, "Start Panel");

        InstructionPanel howTo = new InstructionPanel(cardL, cardP);
        cardP.add(howTo, "Instruction Panel");

        highscores = new LeaderBoard(cardL, cardP);
        cardP.add(highscores, "Leaderboard Panel");

        GetNamePanel gnp = new GetNamePanel();
        cardP.add(gnp, "Name Panel");

        cardL.show(cardP, "Start Panel");

        frame.getContentPane().add(cardP);

        frame.setSize(1200, 800);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /* When the user dies, the page they are redirected to is the
     * Leaderboard Panel. However, before showing them the Leaderboard
     * panel we first dispose our current JFrame and 're-run' te program
     * so that when the user starts a new game, they get a fresh start.
     */
    public void returnHome()
    {
        frame.dispose();
        run();
        cardL.show(cardP, "Leaderboard Panel");
        highscores.refreshTextAreas();
    }

    /* this is the JPanel that requests for the user's name before
     * they start the game
     */
    class GetNamePanel extends JPanel
    {
        private JTextField nameField;

        /* the constructor creates the layout and adds an ActionListener
         * to the submit JButton and the JTextField.
         */
        public GetNamePanel()
        {
            setLayout(new GridBagLayout());
            setBackground(new Color(30, 30, 30));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 15, 15, 15);
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JLabel title = new JLabel("Enter Your Name", JLabel.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 32));
            title.setForeground(Color.WHITE);

            nameField = new JTextField();
            nameField.setFont(new Font("Arial", Font.PLAIN, 22));
            nameField.setColumns(18);
            nameField.setHorizontalAlignment(JTextField.CENTER);
            nameField.setBorder(BorderFactory.createEmptyBorder(10,
                    10, 10, 10));

            JButton continueButton = new JButton("Start Game");
            continueButton.setFont(new Font("Arial", Font.BOLD, 20));
            continueButton.setFocusPainted(false);

            ContinueButtonHandler cbh = new ContinueButtonHandler();
            continueButton.addActionListener(cbh);
            nameField.addActionListener(cbh);

            gbc.gridy = 0;
            add(title, gbc);

            gbc.gridy = 1;
            add(nameField, gbc);

            gbc.gridy = 2;
            add(continueButton, gbc);
        }

        /* helper class to get the name of the user and continue to
         * the game
         */
        class ContinueButtonHandler implements ActionListener
        {
            /* if the user has entered a name, set their name in the
             * Information class. otherwise, prompt them to enter
             * their name to continue
             */
            public void actionPerformed(ActionEvent evt)
            {
                if (!nameField.getText().trim().equals(""))
                {
                    info.setName(nameField.getText());
                    cardL.show(cardP, "Game Panel");
                }
                else
                {
                    JButton continueButton = (JButton) evt.getSource();
                    continueButton.setText("Enter your name to " +
                            "continue");
                }
            }
        }
    }
}