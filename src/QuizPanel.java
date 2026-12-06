/* Arnav Jaiswal
 * 4-28-2026
 * QuizPanel.java
 * This is the JPanel that holds the quiz.
 * DONE
 */

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Scanner;

public class QuizPanel extends JPanel
{
    private CardLayout cardL; // CardLayout of the game portion
    private JPanel cardP; // JPanel of the game portion
    private JLabel questionNumber; // The JLabel that tell the user
    // how many questions they have completed
    private JTextArea question; // The question that the user will
    // answer
    private JLabel score; // The JLabel that shows how many coins
    // the user has.
    private ButtonGroup buttonGroup; // The ButtonGroup holding the 4
    // answer choices
    private JToggleButton ans1, ans2, ans3, ans4; // buttons for the
    // 4 answer choices
    private int correctAnswer; // the 1-indexed answer that is correct
    private Information info; // information about the player's
    // current state in the game.
    private Upgrades upgradesPanel; // we need a reference to the
    // Upgrades panel because we will need to tell it to refresh its
    // labels when we switch to its card.
    private boolean cheats; // if true, then the correct answer will be
    // highlighted. that way I don't have to read the questions and
    // answers when testing. when false(in a normal game) then you have 
    // to read the question and answers to find the correct answer.
    private boolean[] askedQuestions; // the questions that have
    // already been asked. used to avoid repetitions
    private Game game;

    public QuizPanel(CardLayout clIn, JPanel cpIn, Information infoIn
            , Game gameIn)
    {
        cheats = true;
        cardL = clIn;
        cardP = cpIn;
        info = infoIn;
        game = gameIn;

        int numQuestions = 0;
        Scanner questionsFile = IOStuff.getScanner("questions.txt");
        numQuestions = questionsFile.nextInt();
        askedQuestions = new boolean[numQuestions];
        for (int i = 0; i < numQuestions; i++)
        {
            askedQuestions[i] = false;
        }

        correctAnswer = 0;

        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());

        Font numAndScoreFont = new Font("Arial", Font.BOLD, 30);
        Font questionFont = new Font("Arial", Font.BOLD, 20);
        questionNumber = new JLabel("1/5", JLabel.CENTER);
        Border labelBorder = BorderFactory.createEmptyBorder(15, 15,
                15, 15);
        question = new JTextArea("Question Load Error");
        question.setMargin(new Insets(15, 15, 15, 15));
        score = new JLabel("0", JLabel.CENTER);
        questionNumber.setFont(numAndScoreFont);
        score.setFont(numAndScoreFont);
        question.setFont(questionFont);
        question.setLineWrap(true);
        question.setWrapStyleWord(true);
        score.setForeground(new Color(255, 163, 59));
        questionNumber.setForeground(new Color(30, 55, 0));
        questionNumber.setBorder(labelBorder);
        question.setBorder(labelBorder);
        question.setEditable(false);
        score.setBorder(labelBorder);

        JPanel questionPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        ans1 = new JToggleButton("Answer Load Error");
        ans2 = new JToggleButton("Answer Load Error");
        ans3 = new JToggleButton("Answer Load Error");
        ans4 = new JToggleButton("Answer Load Error");

        JToggleButton[] buttons = {ans1, ans2, ans3, ans4};
        Color[] defaultColors = {Color.ORANGE, Color.YELLOW,
                Color.CYAN, Color.MAGENTA};

        Font buttonFont = new Font("Serif", Font.PLAIN, 20);

        buttonGroup = new ButtonGroup();
        for (int i = 0; i < buttons.length; i++)
        {
            buttons[i].setBackground(defaultColors[i]);
            buttons[i].setForeground(Color.BLACK);
            buttons[i].setOpaque(true);
            buttons[i].setContentAreaFilled(true);
            buttons[i].setBorderPainted(false);
            buttons[i].setFocusPainted(false);
            buttons[i].setFont(buttonFont);
            buttonGroup.add(buttons[i]);
            questionPanel.add(buttons[i]);
        }

        JButton submitButton = new JButton("Submit Answer");
        Font submitFont = new Font("Serif", Font.BOLD, 30);
        JPanel submitHolder = new JPanel();

        submitButton.setFont(submitFont);

        submitHolder.add(submitButton);

        SubmitButtonHandler sbh = new SubmitButtonHandler();
        submitButton.addActionListener(sbh);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        JButton helpButton = new JButton("Help");
        helpButton.setFont(submitFont);
        HelpButtonHandler hbh = new HelpButtonHandler();
        helpButton.addActionListener(hbh);

        JButton quitButton = new JButton("Quit");
        quitButton.setFont(submitFont);
        EndGameHandler egh = new EndGameHandler();
        quitButton.addActionListener(egh);

        bottomPanel.add(helpButton, BorderLayout.WEST);
        bottomPanel.add(quitButton, BorderLayout.EAST);
        headerPanel.add(questionNumber, BorderLayout.WEST);
        headerPanel.add(question, BorderLayout.CENTER);
        headerPanel.add(score, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);
        add(questionPanel, BorderLayout.CENTER);
        bottomPanel.add(submitHolder, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /* gives this class the Upgrades panel */
    public void setUpgradesPanel(Upgrades upgradesPanelIn)
    {
        upgradesPanel = upgradesPanelIn;
    }

    /* gets the question, correct answer, and 4 answer choices from
     * the file. it uses Math.random() to choose a random question.
     */
    public void loadQuestion()
    {
        score.setText(Integer.toString(info.getCoins()));
        Scanner file = IOStuff.getScanner("questions.txt");
        if (file == null)
        {
            System.err.println("Question Load Error");
            return;
        }

        int numQs = file.nextInt();
        file.nextLine();

        {
            int i = 0;
            while (i < numQs && askedQuestions[i])
            {
                i++;
            }
            if (i == numQs)
            {
                for (int index = 0; index < askedQuestions.length; index++)
                {
                    askedQuestions[index] = false;
                }
            }
        }

        int randQuestion = (int) (Math.random() * numQs);

        while (askedQuestions[randQuestion])
        {
            randQuestion = (int) (Math.random() * numQs);
        }


        for (int out = 0; out < randQuestion; out++)
        {
            for (int i = 0; i < 7; i++)
            {
                String line = new String("");
                while (line.indexOf(".=") != 0)
                {
                    line = file.nextLine();
                }
            }
        }

        askedQuestions[randQuestion] = true;

        int[] questionOrder = {0, 0, 0, 0};
        {
            for (int currentNum = 1; currentNum <= 4; currentNum++)
            {
                int spot = (int) (Math.random() * 4);
                while (questionOrder[spot] != 0)
                {
                    spot++;
                    spot %= 4;
                }
                questionOrder[spot] = currentNum - 1;
            }
        }

        String fileQuestion = new String("");
        int correct = 0;
        String[] answerText = new String[4];
        answerText[0] = new String("");
        answerText[1] = new String("");
        answerText[2] = new String("");
        answerText[3] = new String("");

        String line = file.nextLine();

        fileQuestion = line.substring(2);
        while ((line = file.nextLine()).indexOf(".=") != 0)
        {
            fileQuestion += "\n" + line;
        }
        correct = Integer.parseInt(line.substring(2));
        line = file.nextLine();

        answerText[questionOrder[0]] =
                "<html><center>" + line.substring(2);
        while ((line = file.nextLine()).indexOf(".=") != 0)
        {
            answerText[questionOrder[0]] += line + "<br>";
        }
        answerText[questionOrder[0]] += "</center></html>";
        answerText[questionOrder[1]] =
                "<html><center>" + line.substring(2);
        while ((line = file.nextLine()).indexOf(".=") != 0)
        {
            answerText[questionOrder[1]] += line + "<br>";
        }
        answerText[questionOrder[1]] += "</center></html>";
        answerText[questionOrder[2]] =
                "<html><center>" + line.substring(2);
        while ((line = file.nextLine()).indexOf(".=") != 0)
        {
            answerText[questionOrder[2]] += line + "<br>";
        }
        answerText[questionOrder[2]] += "</center></html>";
        answerText[questionOrder[3]] =
                "<html><center>" + line.substring(2);
        while ((line = file.nextLine()).indexOf(".=") != 0)
        {
            answerText[questionOrder[3]] += line + "<br>";
        }
        answerText[questionOrder[3]] += "</center></html>";

        question.setText(fileQuestion);
        ans1.setText(answerText[0]);
        ans2.setText(answerText[1]);
        ans3.setText(answerText[2]);
        ans4.setText(answerText[3]);
        correctAnswer = questionOrder[correct - 1] + 1;

        if (cheats)
        {
            JToggleButton[] buttons = new JToggleButton[4];
            buttons[0] = ans1;
            buttons[1] = ans2;
            buttons[2] = ans3;
            buttons[3] = ans4;

            buttons[correctAnswer - 1].setSelected(true);
        }

        file.close();

    }

    /* the handler to the quit button that tells the game to act as
     * if the user has lost all their health.
     */
    private class EndGameHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            game.endGame();
        }
    }

    /* this class manages the submit button and decides what to do
     * with the questions afterward. The coloring of the buttons if
     * the user gets the question right or wrong is similar to
     * GameModuleFiles.
     */
    private class SubmitButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            JButton submitButton = (JButton) evt.getSource();

            JToggleButton[] buttons = new JToggleButton[4];
            buttons[0] = ans1;
            buttons[1] = ans2;
            buttons[2] = ans3;
            buttons[3] = ans4;

            if (submitButton.getText().equals("Continue"))
            {
                loadQuestion();
                Color[] colors = {Color.ORANGE, Color.YELLOW,
                        Color.CYAN, Color.MAGENTA};
                for (int i = 0; i < buttons.length; i++)
                {
                    buttons[i].setSelected(false);
                    buttons[i].setBackground(colors[i]);
                    buttons[i].setEnabled(true);
                    buttons[i].setForeground(Color.BLACK);
                }

                int qNum =
                        Integer.parseInt(questionNumber.getText().substring(0, 1));
                qNum++;
                if (qNum > 5)
                {
                    cardL.show(cardP, "Upgrades");
                    upgradesPanel.refreshCoinsLabel();
                    questionNumber.setText("0/5");
                }
                else
                {
                    questionNumber.setText(qNum + "/5");
                }

                submitButton.setText("Submit Answer");
            }
            else
            {
                if (buttonGroup.getSelection() == null) return;

                for (int i = 0; i < buttons.length; i++)
                {
                    buttons[i].setForeground(Color.BLACK);
                    buttons[i].setBackground(Color.WHITE);
                }

                JToggleButton selectedButton = null;
                for (int i = 0; i < buttons.length; i++)
                {
                    if (buttons[i].isSelected())
                    {
                        selectedButton = buttons[i];
                    }
                }

                buttons[correctAnswer - 1].setBackground(Color.GREEN);

                if (buttons[correctAnswer - 1].isSelected())
                {
                    info.addCoins((int) info.getMoneyPrinter().getValue());
                    score.setText(Integer.toString(info.getCoins()));
                }
                else if (selectedButton != null)
                {
                    selectedButton.setBackground(Color.RED);
                }

                buttonGroup.clearSelection();
                for (int i = 0; i < buttons.length; i++)
                {
                    buttons[i].setEnabled(false);
                }
                submitButton.setText("Continue");
            }
        }
    }

    /* the class that handles when the user wants help in answering
     * their question. its switfches to a panel that contains
     * information.
     */
    private class HelpButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            cardL.show(cardP, "Help");
        }
    }
}
