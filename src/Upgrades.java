/* Arnav Jaiswal
 * 5-7-2026
 * Upgrades.java
 * This class is a JPanel that holds and displays upgrades the user
 * can buy
 * DONE
 */

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Upgrades extends JPanel
{
    private CardLayout cardL; // the cardLayout used to move to the
    // Game Panel
    private JPanel cardP; // The JPanel used to go to the Game Panel
    private Game gamePanel; // the Game Panel, a reference is needed
    // so that
    // we can tell the Game to start its timers.
    private Information info; // the Information class stores all the
    // information of all the upgrades, obviously this information is
    // needed
    private JLabel coinsLabel; // this JLabel tells the user how many
    // coins
    // they have left to spend.
    private String upgradeAmount; // stores how many upgrades are
    // bought at once
    private JMenu upgradeMenu;

    public Upgrades(CardLayout clIn, JPanel cpIn, Game gameIn,
                    Information infoIn)
    {
        upgradeAmount = "1x";

        cardL = clIn;
        cardP = cpIn;
        gamePanel = gameIn;
        info = infoIn;

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(230, 230, 230));

        mainPanel.add(createSection("Weaponry", new Color(170, 60,
                60), new UpgradeTile[]{info.getBulletSize(),
                info.getAttackCooldown(), info.getAttackRange(),
                info.getMagazineSize(), info.getReloadSpeed(),
                info.getMaxAmmo()}, 2));

        mainPanel.add(createSection("Health", new Color(60, 140, 60),
                new UpgradeTile[]{info.getMaxHealthUpgrade(),
                        info.getRegeneration()}, 2));

        mainPanel.add(createSection("Money", new Color(190, 150, 40),
                new UpgradeTile[]{info.getMoneyPrinter(),
                        info.getTungBounty()}, 2));

        mainPanel.add(createSection("Other", new Color(120, 120, 120)
                , new UpgradeTile[]{info.getMapSize(),
                        info.getSpeed()}, 2));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(40, 40, 40));

        JLabel title = new JLabel("Upgrades", JLabel.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 36));
        coinsLabel = new JLabel();
        coinsLabel.setForeground(new Color(255, 200, 40));
        coinsLabel.setFont(new Font("Arial", Font.BOLD, 28));
        refreshCoinsLabel();

        JMenuBar menuBar = new JMenuBar();

        upgradeMenu = new JMenu("Upgrade Amount: 1x");
        JMenuItem oneX = new JMenuItem("1x");
        JMenuItem tenX = new JMenuItem("10x");
        JMenuItem maxX = new JMenuItem("MAX");

        UpgradeAmountHandler x1 = new UpgradeAmountHandler("1x");
        oneX.addActionListener(x1);
        UpgradeAmountHandler x10 = new UpgradeAmountHandler("10x");
        tenX.addActionListener(x10);
        UpgradeAmountHandler xMax = new UpgradeAmountHandler("MAX");
        maxX.addActionListener(xMax);

        upgradeMenu.add(oneX);
        upgradeMenu.add(tenX);
        upgradeMenu.add(maxX);

        menuBar.add(upgradeMenu);

        JButton continueButton = new JButton("Continue To Game");
        continueButton.setFont(new Font("Arial", Font.BOLD, 18));

        ContinueButtonHandler cbh = new ContinueButtonHandler();
        continueButton.addActionListener(cbh);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(0, 0, 0, 0));
        leftPanel.setOpaque(false);

        leftPanel.add(coinsLabel, BorderLayout.WEST);
        add(menuBar, BorderLayout.SOUTH);

        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);
        topBar.add(continueButton, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(mainPanel);

        add(scrollPane, BorderLayout.CENTER);
    }

    /* Creates one of the 4 sections. Each section contains its own
     * category of upgrades.
     */
    private JPanel createSection(String title, Color color,
                                 UpgradeTile[] upgrades, int columns)
    {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(color);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;

        JLabel header = new JLabel(title);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 28));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = columns;

        panel.add(header, gbc);

        gbc.gridwidth = 1;

        for (int i = 0; i < upgrades.length; i++)
        {
            gbc.gridx = i % columns;
            gbc.gridy = i / columns + 1;

            panel.add(new UpgradePanel(upgrades[i], color), gbc);
        }

        return panel;
    }

    /* This class is a 'tile' with its own single upgrade. It manages
     * buying and displaying that upgrade.
     */
    private class UpgradePanel extends JPanel
    {
        private UpgradeTile upgrade; // The information
        // about the upgrade
        private JLabel valueLabel; // the JLabel for the information
        // about what stat the upgrade is at and what the next one will
        // be
        private JButton upgradeButton; // the button to buy the upgrade

        public UpgradePanel(UpgradeTile upgradeIn, Color sectionColor)
        {
            upgrade = upgradeIn;

            setLayout(new BorderLayout(10, 10));
            setBackground(Color.WHITE);

            JPanel textPanel = new JPanel();
            textPanel.setOpaque(false);
            textPanel.setLayout(new BoxLayout(textPanel,
                    BoxLayout.Y_AXIS));

            JLabel title = new JLabel(upgrade.getLabel());
            title.setFont(new Font("Arial", Font.BOLD, 20));

            valueLabel = new JLabel();
            valueLabel.setFont(new Font("Arial", Font.PLAIN, 18));

            JLabel unitLabel = new JLabel(upgrade.getUnit());
            unitLabel.setFont(new Font("Arial", Font.ITALIC, 16));

            textPanel.add(title);
            textPanel.add(valueLabel);
            textPanel.add(unitLabel);

            upgradeButton = new JButton();
            upgradeButton.setFont(new Font("Arial", Font.BOLD, 18));

            upgradeButton.addActionListener(new UpgradeHandler());

            add(textPanel, BorderLayout.CENTER);
            add(upgradeButton, BorderLayout.SOUTH);

            refresh();
        }

        /* updates the JLabels and also the JButton of the tile */
        private void refresh()
        {
            valueLabel.setText(upgrade.getFormattedValue(upgrade.getValue()) + " > " + upgrade.getFormattedValue(upgrade.getNextValue()));

            if (upgrade.canUpgrade())
            {
                upgradeButton.setEnabled(true);
                upgradeButton.setText("Upgrade - " + upgrade.getCost());
            }
            else
            {
                upgradeButton.setEnabled(false);
                upgradeButton.setText("MAXED");
            }
        }

        /* Handler class to handle upgrading the stat */
        private class UpgradeHandler implements ActionListener
        {
            public void actionPerformed(ActionEvent evt)
            {
                int upgradeTimes;

                if (upgradeAmount.equals("1x"))
                {
                    upgradeTimes = 1;
                }
                else if (upgradeAmount.equals("10x"))
                {
                    upgradeTimes = 10;
                }
                else
                {
                    upgradeTimes = Integer.MAX_VALUE;
                }

                int timesUpgraded = 0;
                while (timesUpgraded < upgradeTimes && info.getCoins() >= upgrade.getCost() && upgrade.canUpgrade())
                {
                    info.removeCoins(upgrade.getCost());
                    upgrade.upgrade();
                    timesUpgraded++;
                }


                refreshCoinsLabel();
                refresh();
            }
        }
    }

    /* this handler class handles the JMenu, and it changes how many
     * upgrades the user buys at a time.
     */
    private class UpgradeAmountHandler implements ActionListener
    {
        private String amount;

        public UpgradeAmountHandler(String amountIn)
        {
            amount = amountIn;
        }

        public void actionPerformed(ActionEvent evt)
        {
            upgradeAmount = amount;
            upgradeMenu.setText("Upgrade Amount: " + amount);
        }
    }

    /* updates the coin label that shows how much currency the user
     * has
     */
    public void refreshCoinsLabel()
    {
        coinsLabel.setText("Coins: " + info.getCoins());
    }

    /* This button moves from the Upgrades panel ( this panel ) to the
     * 3d Game portion.
     */
    private class ContinueButtonHandler implements ActionListener
    {
        public void actionPerformed(ActionEvent evt)
        {
            gamePanel.refreshValues();
            cardL.show(cardP, "Game");
            info.resetAmmo();
            gamePanel.startTimers();
        }
    }
}
