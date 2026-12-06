/* Arnav Jaiswal
 * 4-28-2026
 * Help.java
 * This is the JPanel that holds the information to help the user
 * answer the questions in the quiz.
 * DON E
 */

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.Border;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Help extends JPanel
{
    private CardLayout cardL; // The cardLayout of GameCards. used to
    // return back to the quiz panel after the player finished
    // reading about thesis statements
    private GameCards gameCards; // the JPanel of GameCards. used for
    // same reason above.

    public Help(CardLayout clIn, GameCards gcIn)
    {
        cardL = clIn;
        gameCards = gcIn;

        setLayout(new BorderLayout());

        Font titleFont = new Font("Arial", Font.BOLD, 30);
        Font textFont = new Font("Arial", Font.PLAIN, 20);
        Font buttonFont = new Font("Serif", Font.BOLD, 24);

        JPanel topPanel = new JPanel(new BorderLayout());

        JButton backButton = new JButton("Back");
        backButton.setFont(buttonFont);

        BackButtonHandler bbh = new BackButtonHandler();
        backButton.addActionListener(bbh);

        JLabel title = new JLabel("How Thesis Statements Work",
                JLabel.CENTER);
        title.setFont(titleFont);
        title.setForeground(new Color(30, 55, 0));

        Border padding = BorderFactory.createEmptyBorder(15, 15, 15,
                15);
        title.setBorder(padding);
        backButton.setBorder(padding);

        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);

        String helpInfo = """
                1. What Is a Thesis?
                A thesis is the central argument or claim of an academic essay or research paper. It is the answer to the question your paper is exploring, and everything else in your writing exists to support, develop, and prove it. Think of a thesis as the backbone of your paper — without it, your writing has no direction, no purpose, and no coherence. A thesis is not simply a topic ("I will write about climate change"); it is a specific, arguable position ("Human industrial activity is the primary driver of accelerating climate change, and governments must implement carbon taxes to slow its effects"). A strong thesis makes a claim that a reasonable person could disagree with, which is what makes it worth arguing in the first place.
                
                2. What Is a Thesis Statement?
                A thesis statement is the one or two sentences in your introduction that explicitly state your thesis. It is the most important sentence in your entire paper because it tells the reader exactly what you are arguing and, often, how you plan to argue it. A good thesis statement is specific (not vague or too broad), arguable (not a statement of obvious fact), and focused (not trying to cover too much). It typically appears at the very end of your introductory paragraph, acting as a bridge between your opening hook and the body of your essay. For example, a weak thesis statement might say "Social media has effects on teenagers," while a strong one says "Excessive social media use contributes to rising rates of anxiety and depression among teenagers by fostering unrealistic social comparisons and disrupting healthy sleep patterns."
                
                3. The Introduction Paragraph
                The introduction is the opening paragraph of your essay, and its job is to ease the reader into your topic and lead them naturally to your thesis statement. It typically begins with a hook — an attention-grabbing sentence that might be a surprising fact, a provocative question, a relevant quote, or a compelling anecdote. After the hook, the introduction provides background context, narrowing from the broad topic down toward the specific argument you will be making. The final sentence of the introduction is almost always the thesis statement. A well-written introduction sets the tone for the entire paper, establishes your credibility, and makes the reader want to continue reading.
                
                4. What Are Topic Sentences?
                A topic sentence is the opening sentence of a body paragraph, and it functions as a mini-thesis for that paragraph alone. Just as your thesis statement tells the reader what the whole paper is about, the topic sentence tells the reader what that specific paragraph is about and how it connects to the overall thesis. A good topic sentence introduces one clear idea, signals its relevance to the thesis, and sets up the evidence and analysis that will follow. For example, if your thesis is about social media and teen mental health, one of your topic sentences might be: "One of the most damaging aspects of social media is its tendency to promote unrealistic beauty and lifestyle standards that leave teenagers feeling inadequate." Every sentence in that paragraph should then relate back to that point.
                
                5. Body Paragraphs
                Body paragraphs are the meat of your essay — they are where you actually build your argument. Each body paragraph should focus on one single idea (introduced by the topic sentence), provide evidence to support that idea, and then analyze or explain how that evidence connects back to the thesis. A useful formula for body paragraphs is PIE: Point (topic sentence), Illustration (evidence such as a quote, statistic, or example), and Explanation (your analysis of how the evidence proves the point). Body paragraphs should never just present evidence and leave the reader to figure out its significance — your job as the writer is to make the connection between evidence and argument crystal clear. Typically, an essay has three or more body paragraphs, each addressing a distinct aspect of the thesis.
                
                6. Evidence and Analysis
                Evidence is the raw material of your argument — facts, statistics, quotations, expert opinions, examples, or data that support your claims. But evidence alone is never enough. Every piece of evidence must be followed by analysis, which is your interpretation and explanation of what the evidence means and why it matters to your argument. A common mistake among student writers is to "quote dump" — pile in a lot of evidence without explaining it — which leaves the reader doing the writer's job. Strong analysis goes beyond simply restating the evidence; it unpacks it, connects it to the topic sentence, and ties it back to the thesis. The ratio of your own analytical voice to quoted or cited material should always favor your voice.
                
                7. Transitions
                Transitions are the words, phrases, and sentences that connect your ideas and guide the reader smoothly from one point to the next. They exist at multiple levels: within a paragraph (linking one sentence to the next), between paragraphs (connecting one body paragraph to the one that follows), and between major sections of a longer paper. Without transitions, writing feels choppy and disjointed, as if the paragraphs are isolated islands with no bridges between them. Common transitional phrases include "Furthermore," "In contrast," "As a result," "Building on this idea," and "However." A particularly effective technique is to end a body paragraph by gesturing toward the next idea, so the reader always feels pulled forward through your argument.
                
                8. Counterargument and Rebuttal
                A sophisticated essay doesn't pretend that opposing viewpoints don't exist — it acknowledges them and then argues against them. This is known as the counterargument and rebuttal. The counterargument is a fair representation of the strongest objection someone could raise against your thesis, and the rebuttal is your response, explaining why your position still holds despite that objection. Including a counterargument actually strengthens your essay because it shows intellectual honesty, demonstrates that you have thought critically about your topic, and makes your overall argument more persuasive. The counterargument paragraph is often placed just before the conclusion, though it can appear anywhere in the body where it fits logically.
                
                9. The Conclusion Paragraph
                The conclusion is the final paragraph of your essay, and its purpose is to bring your argument to a satisfying close — not simply to repeat what you have already said. A strong conclusion begins by restating the thesis in fresh language (not word-for-word), then briefly synthesizes the main points of your body paragraphs (showing how they work together to prove your thesis), and finally ends with a broader statement that explains the significance of your argument — the "so what?" A good conclusion answers the question: why does this argument matter beyond the page? It might point toward future implications, call the reader to action, or place the argument in a wider context. What a conclusion should never do is introduce brand-new evidence or arguments that weren't addressed in the body of the paper.
                
                10. How It All Fits Together
                When you zoom out and look at an essay as a whole, you can see how each of these components works as part of an interconnected system. The introduction sets up the problem and delivers the thesis. Each body paragraph advances one piece of the argument, anchored by a topic sentence that ties directly back to the thesis. Evidence and analysis do the heavy lifting within each paragraph, while transitions keep everything flowing smoothly. The counterargument shows intellectual rigor, and the conclusion ties it all together and sends the reader away with a sense of completeness. Every sentence in a well-written essay is pulling in the same direction — toward proving the thesis. Understanding these building blocks not only makes you a better writer, but also a sharper thinker, because the process of constructing a clear argument on paper forces you to clarify your own ideas.
                """;

        JTextArea helpText = new JTextArea();
        helpText.setText(helpInfo);
        helpText.setFont(textFont);
        helpText.setLineWrap(true);
        helpText.setWrapStyleWord(true);
        helpText.setEditable(false);
        helpText.setMargin(new java.awt.Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(helpText);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    /* Handler class for the JButton that returns to the quiz panel
     * after the player is done reading.
     */
    private class BackButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            cardL.show(gameCards, "Quiz");
        }
    }
}
