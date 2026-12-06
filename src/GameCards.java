/* Arnav Jaiswal
 * 4-22-2026
 * GameCards.java
 * This is the cardlayout that manages the game. It holds the quiz
 * panel, upgrades panel, and game panel.
 * DONE
 */

import javax.swing.JPanel;
import java.awt.CardLayout;

public class GameCards extends JPanel
{
    private CardLayout cl; // The card layout for this JPanel
    private BrainrotDefender mainPanel; // The JPanel that holds the
    // CardLayout that holds this JPanel
    private Information info; // The information class that holds
    // information about the state that the game is in

    public GameCards(BrainrotDefender mainPanelIn)
    {
        cl = new CardLayout();
        setLayout(cl);

        mainPanel = mainPanelIn;

        info = new Information(false);

        Game game = new Game(info, this, false);
        QuizPanel quiz = new QuizPanel(cl, this, info, game);
        Upgrades upgrades = new Upgrades(cl, this, game, info);
        Help help = new Help(cl, this);

        quiz.setUpgradesPanel(upgrades);
        quiz.loadQuestion();
        game.stopTimers();

        add(game, "Game");
        add(quiz, "Quiz");
        add(upgrades, "Upgrades");
        add(help, "Help");

        cl.show(this, "Quiz");
    }

    /* the Game class calls this method when the user defeats all the
     * enemies */
    public void showQuiz()
    {
        cl.show(this, "Quiz");
    }

    /* when the player dies, the Game class calls this method */
    public void exit()
    {
        mainPanel.returnHome();
    }

    /* the BrainrotDefender class calls this method to give info to the
     * Leaderboard panel
     */
    public Information getInfo()
    {
        return info;
    }

}
