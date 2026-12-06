/* Arnav Jaiswal
 * 4-30-2026
 * Information.java
 * This class contains information about how much currency the user has
 * and what upgrades they have bought. It is shared with the all the
 * classes that have to do with the game.
 * DONE
 */

import java.io.PrintWriter;

public class Information
{
    public static final int NO_AMMO = 0; // these 3 are constants so
    // that
    public static final int COOLDOWN = 1; // ammo is handled without
    public static final int RELOAD = 2; // 'magic numbers'

    private int coins; // how many coins the player has
    private double health; // health of the player
    private int ammo; // how much ammo the user has outside the magazine
    private int magAmmo; // ammo the user has left in the magazine
    private int wave; // the wave the user is playing. the wave is equal
    // to the number of enemies that are spawned

    // these UpgradeTile field variables all represent upgrades the
    // user
    // can get
    private UpgradeTile bulletSize; // increases bullet damage
    private UpgradeTile attackCooldown; // decreases time between shots
    private UpgradeTile attackRange; // increases bullet range
    private UpgradeTile magazineSize; // increases bullets per magazine
    private UpgradeTile reloadSpeed; // decreases reload duration
    private UpgradeTile maxAmmo; // increases reserve ammo capacity

    private UpgradeTile maxHealthUpgrade; // increases maximum health
    private UpgradeTile regeneration; // increases passive healing

    private UpgradeTile moneyPrinter; // increases coins earned from
    // quizzes
    private UpgradeTile tungBounty; // increases coins earned per
    // enemy kill

    private UpgradeTile mapSize; // increases the playable map size
    private UpgradeTile speed; // increases player movement speed

    // statistics tracked during the game.
    private int totalDamageDone; // total damage dealt during the game
    private int totalCoinsEarned; // total coins earned during the game
    private int tungsKilled; // amount of Tungs defeated
    private double distanceTraveled; // total player movement distance
    private double damageReceived; // total damage taken by the player
    private double healthRegenerated; // total healing gained from regen
    private int bulletsShot; // total bullets fired
    private int bulletsMissed; // total bullets that missed enemies
    private double shotAccuracy; // calculated shooting accuracy stat

    private String name; // player's name used for the leaderboard

    private long nextShotMilli; // earliest time the player can shoot
    // again
    private long reloadFinishMilli; // when the current reload
    // finishes.
    // 0 if the player is not reloading
    private final boolean isPractice; // if the current game is a
    // practice game

    /* sets the player's name for the highscore file. */
    public void setName(String nameIn)
    {
        name = nameIn;
    }

    /* returns whether this is a practice game */
    public boolean getPractice()
    {
        return isPractice;
    }

    /* saves the player's stats from the run into a recap file and
     * appends their score to the highscores file.
     */
    public void saveRecap()
    {
        if (name == null || name.equals("asdf")) return; // because
        // that means it was a test run and shouldn't count(to avoid
        // clogging up highscores.txt)
        if (isPractice) return; // because the recap shouldn't be saved
        // in a practice match
        String recap = "";
        recap += "Total Damage Done: " + totalDamageDone;
        recap += "\nTotal Coins Earned: " + totalCoinsEarned;
        recap += "\nTung Tung Tung Sahurs Killed: " + tungsKilled;
        recap += "\nDistance Traveled: " + (int) (distanceTraveled / 1000) + " meters";
        recap += "\nDamage Received: " + damageReceived;
        recap += "\nHealth Regenerated: " + String.format("%.2f",
                healthRegenerated);
        recap += "\nBullets Shot: " + bulletsShot;
        if (bulletsShot == 0) shotAccuracy = 0.0;
        else shotAccuracy = (double) bulletsMissed / bulletsShot;
        recap += "\nBullet Accuracy: " + String.format("%.2f",
                shotAccuracy);
        // save all the run statistics into a recap text file
        PrintWriter recapFile = IOStuff.getPrintWriter("recap.txt");
        recapFile.write(recap);
        recapFile.close();

        // append the player's name and wave survived to highscores.txt
        PrintWriter highscoresFile = IOStuff.getAppendPrintWriter(
                "highscores.txt");
        highscoresFile.println();
        highscoresFile.println(name);
        highscoresFile.print(wave);
        highscoresFile.close();
    }

    /* called whenever the player shoots and misses. */
    public void missShot()
    {
        bulletsMissed++;
    }

    /* adds to the total distance traveled statistic. */
    public void addDistance(double distance)
    {
        distanceTraveled += distance;
    }

    /* updates the amount of Tungs the player has killed. */
    public void tungKilled()
    {
        tungsKilled++;
    }

    /* updates the total damage dealt statistic. */
    public void addTotalDamageDone(int damage)
    {
        totalDamageDone += damage;
    }

    /* initializes all the player stats and upgrades to their default
     * values.
     */
    public Information(boolean isPracticeIn)
    {
        totalDamageDone = 0;
        totalCoinsEarned = 0;
        tungsKilled = 0;
        distanceTraveled = 0;
        damageReceived = 0;
        healthRegenerated = 0;
        bulletsShot = 0;
        bulletsMissed = 0;
        shotAccuracy = 0;
        wave = 0;
        coins = 0;
        health = 10;
        ammo = magAmmo = 0;
        nextShotMilli = 0;
        reloadFinishMilli = 0;
        isPractice = isPracticeIn;

        // initializing the upgrades with custom values. for the game
        if (!isPractice)
        {
            bulletSize = new UpgradeTile("Bullet Size", 3, 1, 50,
                    1.35, 7, "damage", false);

            attackCooldown = new UpgradeTile("Attack Cooldown", 3.0,
                    0, 60, 1.3, 30, "seconds", true);

            attackRange = new UpgradeTile("Attack Range", 500, 100,
                    70, 1.4, 30, "centimeters", false);

            magazineSize = new UpgradeTile("Magazine Size", 6, 1, 75,
                    1.45, 10, "bullets", false);

            reloadSpeed = new UpgradeTile("Reload Speed", 8.0, 0, 80,
                    1.45, 12, "seconds", true);

            maxAmmo = new UpgradeTile("Max Ammo", 20, 5, 90, 1.5, 100
                    , "ammo", false);

            maxHealthUpgrade = new UpgradeTile("Max Health", 10, 2,
                    70, 1.35, 50, "health", false);

            regeneration = new UpgradeTile("Regeneration", 0.0, 0.1,
                    100, 1.5, 30, "per second", false);

            moneyPrinter = new UpgradeTile("Money Printer", 50, 10,
                    70, 1.25, 1000, "per question", false);

            tungBounty = new UpgradeTile("Tung Bounty", 15, 5, 80,
                    1.3, 1000, "per" + " " + "tung", false);

            mapSize = new UpgradeTile("Map Side Length", 3000, 500,
                    120, 1.6, 100, "meters", false);

            speed = new UpgradeTile("Speed", 1, 0.2, 1200, 1.45, 20,
                    "", false);
        }
        // initializing the upgrades with values that make it easier
        // to play in the practice round
        else
        {
            bulletSize = new UpgradeTile(3);

            attackCooldown = new UpgradeTile(0.6);

            attackRange = new UpgradeTile(10000);

            magazineSize = new UpgradeTile(12);

            reloadSpeed = new UpgradeTile(3);

            maxAmmo = new UpgradeTile(999999);

            maxHealthUpgrade = new UpgradeTile(10);

            regeneration = new UpgradeTile(0.1);

            moneyPrinter = new UpgradeTile(0);

            tungBounty = new UpgradeTile(0);

            mapSize = new UpgradeTile(7000);

            speed = new UpgradeTile(1.3);
        }
    }

    /* getTungs returns the number of tungs left. calculated by finding
     * the number of tungs that should have in theory been spawned and
     * subtracts how many the player killed
     */
    public int getTungs()
    {
        int totalTungs = wave * (wave + 1) / 2;
        totalTungs -= tungsKilled;
        return totalTungs;
    }

    /* gets the wave that the player is currently playing */
    public int getWave()
    {
        return wave;
    }

    /* advances the game to the next wave. */
    public void nextWave()
    {
        wave++;
    }

    /* handles the player shooting.
     */
    public int shoot()
    {
        long currentTime = System.currentTimeMillis();

        if (isReloading()) return NO_AMMO;
        if (currentTime < nextShotMilli) return NO_AMMO;
        if (magAmmo == 0) return NO_AMMO;

        magAmmo--;
        bulletsShot++;

        nextShotMilli =
                currentTime + (long) (attackCooldown.getValue() * 1000);

        if (magAmmo == 0 && ammo > 0)
        {
            reloadFinishMilli =
                    currentTime + (long) (reloadSpeed.getValue() * 1000);
            return RELOAD;
        }

        return COOLDOWN;
    }

    /* returns whether the player's gun is reloading */
    public boolean isReloading()
    {
        return reloadFinishMilli != 0;
    }

    /* sets when the reload should be finished */
    public void startReload()
    {
        if (isReloading()) return;
        if (ammo == 0) return;
        if (magAmmo >= magazineSize.getValue()) return;

        reloadFinishMilli =
                System.currentTimeMillis() + (long) (reloadSpeed.getValue() * 1000);
    }

    /* updates when the player can finish their reload */
    public void updateReload()
    {
        if (reloadFinishMilli == 0) return;

        if (System.currentTimeMillis() >= reloadFinishMilli)
        {
            reload();
            reloadFinishMilli = 0;
        }
    }

    /* the percent of the reload/cooldown that has happened. the output
     * is used to render an arc to visibly show how long the player has
     * until they can shoot.
     */
    public double getPercentTillNextShot()
    {
        long currentTime = System.currentTimeMillis();

        if (isReloading())
        {
            double remaining = reloadFinishMilli - currentTime;
            double total = reloadSpeed.getValue() * 1000;
            if (remaining <= 0) return 0;
            return -(remaining / total);
        }
        else
        {
            double remaining = nextShotMilli - currentTime;
            double total = attackCooldown.getValue() * 1000;

            if (remaining <= 0) return 0;

            return remaining / total;
        }
    }

    /* reloads bullets from the reserve ammo into the magazine. */
    public void reload()
    {
        if (magAmmo > 0)
        {
            if (ammo >= magazineSize.getValue() - magAmmo)
            {
                ammo -= (int) (magazineSize.getValue() - magAmmo);
                magAmmo = (int) magazineSize.getValue();
            }
            else
            {
                magAmmo += ammo;
                ammo = 0;
            }
        }
        else
        {
            if (ammo < magazineSize.getValue())
            {
                magAmmo = ammo;
                ammo = 0;
            }
            else
            {
                magAmmo = (int) magazineSize.getValue();
                ammo -= magAmmo;
            }
        }
    }

    /* returns the amount of ammo the player has in their ammo
     * reserve */
    public int getAmmo()
    {
        return ammo;
    }

    /* returns the amount of ammo the player has left in their
     * current magazine
     */
    public int getMagAmmo()
    {
        return magAmmo;
    }

    /* resets the ammo values at the start of a wave. */
    public void resetAmmo()
    {
        magAmmo = (int) magazineSize.getValue();
        ammo = (int) maxAmmo.getValue() - magAmmo;
    }

    public int getCoins()
    {
        return coins;
    }

    /* gives the player coins and updates the total coins earned stat.
     */
    public void addCoins(int coins)
    {
        this.coins += coins;
        totalCoinsEarned += coins;
    }

    /* removes coins when the player buys an upgrade. */
    public void removeCoins(int coins)
    {
        this.coins -= coins;
    }

    public double getHealth()
    {
        return health;
    }

    /* damages the player and updates the damage received stat. */
    public void doDamage(double damage)
    {
        health -= damage;
        damageReceived += damage;
    }

    /* heals the player while making sure health does not exceed max
     * health.
     */
    public void addHealth(double healing)
    {
        health += healing;
        health = Math.min(health, maxHealthUpgrade.getValue());
        if (healing != maxHealthUpgrade.getValue())
            healthRegenerated += healing;
    }

    public double getMaxHealth()
    {
        return maxHealthUpgrade.getValue();
    }

    /* getters for all the upgrades so other classes can access them.
     * it's useful to ge the upgrades in situations like when the
     * Game class needs to know how fast the player can move, or
     * their maximum health.
     */
    public UpgradeTile getBulletSize()
    {
        return bulletSize;
    }

    public UpgradeTile getAttackCooldown()
    {
        return attackCooldown;
    }

    public UpgradeTile getAttackRange()
    {
        return attackRange;
    }

    public UpgradeTile getMagazineSize()
    {
        return magazineSize;
    }

    public UpgradeTile getReloadSpeed()
    {
        return reloadSpeed;
    }

    public UpgradeTile getMaxAmmo()
    {
        return maxAmmo;
    }

    public UpgradeTile getMaxHealthUpgrade()
    {
        return maxHealthUpgrade;
    }

    public UpgradeTile getRegeneration()
    {
        return regeneration;
    }

    public UpgradeTile getMoneyPrinter()
    {
        return moneyPrinter;
    }

    public UpgradeTile getTungBounty()
    {
        return tungBounty;
    }

    public UpgradeTile getMapSize()
    {
        return mapSize;
    }

    public UpgradeTile getSpeed()
    {
        return speed;
    }
}
