/* Arnav Jaiswal
 * 5-21-25
 * UpgradeTile.java
 * This class was originally in Information.java, it is now in its
 * own file.
 * an UpgradeTile represents a kind of upgrade the user can get in
 * the upgrades panel. It contains the value, cost scaling, level,
 * and if the upgrade increases or decreases.
 * DONE
 */

public class UpgradeTile
{
    private String label; // The name/kind of upgrade
    private double value; // the value of the upgrade
    private double increment; // how much the value changes after
    // an upgrade
    private int level; // level of the upgrade
    private int maxLevel; // max level of the upgrade
    private int cost; // cost to buy the next upgrade
    private double costScale; // multiplier of the cost each time
    // the upgrade is upgraded
    private String unit; // unit of the value
    private boolean decreases; // true if upgrading lowers the
    // value. if the upgrading lowers the value, the value multiplies by
    // 0.85 per upgrade instead of using the increment value.

    /* initializes all the values for a single upgrade tile. */
    public UpgradeTile(String labelIn, double valueIn,
                       double incrementIn, int costIn,
                       double costScaleIn, int maxLevelIn,
                       String unitIn, boolean decreasesIn)
    {
        label = labelIn;
        value = valueIn;
        increment = incrementIn;
        level = 0;
        maxLevel = maxLevelIn;
        cost = costIn;
        costScale = costScaleIn;
        unit = unitIn;
        decreases = decreasesIn;
    }

    /* initialize all the values if the upgrade is not meant to be
     * upgraded but instead just be used to get values about the
     * users stats. this is used in the practice round where the user
     * can't upgrade things.
     */
    public UpgradeTile(double valueIn)
    {
        label = new String();
        value = valueIn;
        increment = 0;
        level = 0;
        maxLevel = 0;
        cost = 0;
        costScale = 0;
        unit = new String();
        decreases = false;
    }

    /* gets the name of the upgrade
     */
    public String getLabel()
    {
        return label;
    }

    /* returns the value the upgrade is at */
    public double getValue()
    {
        return value;
    }

    /* gets the next value for the upgrade if the player upgraded to
     * the next level. This does NOT upgrade to the next level.
     */
    public double getNextValue()
    {
        if (decreases)
        {
            return value * 0.9;
        }
        return value + increment;
    }

    /* gets how much it costs to but this upgrade */
    public int getCost()
    {
        return cost;
    }

    /* gets the units ( like centimeters or seconds ) that are used
     * for this upgrade */
    public String getUnit()
    {
        return unit;
    }

    /* checks if the upgrade reached its max level */
    public boolean canUpgrade()
    {
        return level < maxLevel;
    }

    /* upgrades the stat if possible. it also takes the money from
     * the player based on the cost.
     */
    public void upgrade()
    {
        if (!canUpgrade()) return;

        if (decreases)
        {
            value *= 0.9;
        }
        else
        {
            value += increment;
        }

        level++;
        cost = (int) (cost * costScale);
    }

    /* formats a decimal value to 2 decimal places so it looks
     * better on the labels
     */
    public String getFormattedValue(double val)
    {
        return String.format("%.2f", val);
    }
}