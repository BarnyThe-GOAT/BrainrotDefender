/* Arnav Jaiswal
 * 5-8-2026
 * Bullet.java
 * This class represents a bullet shot by the player. A bullet can
 * either be targeted towards a specific Tung Tung Tung Sahur, or the
 * player had bad aim and missed their shot, causing their bullet to go
 * in the direction they were facing.
 * DONE
 */

import java.awt.Color;

public class Bullet
{
    private int x; // The x position of the bullet
    private int y; // The y position of the bullet
    private int z; // The z position of the bullet
    private boolean hit; // If the bullet is close enough to its
    // target, it has 'hit' its target
    private boolean invalid; // If the bullet has traveled farther than 
    // the player's attack distance, it is invalid and will be marked 
    // for deletion
    private int distTraveled; // How far the bullet has traveled. Once 
    // it has traveled too far, it will be marked for deletion using
    // the invalid field variable
    private double xVel; // if the player missed their shot, these ...
    private double yVel; // are the variables that decide how the ...
    private double zVel; // bullet moves
    private final int bulletSpeed; // How fast a bullet travels

    /* constructor called when the player hits their shot */
    public Bullet(int xIn, int yIn, int zIn)
    {
        x = xIn;
        y = yIn;
        z = zIn;
        hit = false;
        bulletSpeed = 90;
        invalid = false;
    }

    /* constructor called when the player misses their shot */
    public Bullet(int xIn, int yIn, int zIn, double pitchIn,
                  double yawIn)
    {
        x = xIn;
        y = yIn;
        z = zIn;
        hit = false;
        bulletSpeed = 90;
        invalid = false;
        zVel = bulletSpeed * Math.sin(yawIn);
        xVel = bulletSpeed * Math.cos(yawIn);
        yVel = bulletSpeed * Math.sin(pitchIn);
    }

    /* update function used to move the bullet towards its target if the
     * player hit their shot. This game uses 'hitscan' for bullets. If
     * the user was looking at an enemy while they shoot, the bullet
     * will follow that enemy. However, if the player wasn't looking at
     * an enemy, the bullet will miss(even if an enemy crosses its path
     * after it was shot).
     */
    public void update(int tx, int ty, int tz, int attackRange)
    {
        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;

        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (distance > bulletSpeed)
        {
            x += (int) (bulletSpeed * dx / distance);
            y += (int) (bulletSpeed * dy / distance);
            z += (int) (bulletSpeed * dz / distance);
            distTraveled += bulletSpeed;
        }
        else if (distance <= bulletSpeed)
        {
            hit = true;
        }
        if (distTraveled > attackRange) invalid = true;
    }

    /* update function used to move the bullet in the direction the
     * player was facing if the player missed their shot.
     */
    public void update(int attackRange, int floorSize)
    {
        x += xVel;
        y += yVel;
        z += zVel;

        yVel -= 0.5;
        if (y < 0)
        {
            yVel = 10;
            y = 0;
        }

        if (Math.abs(x) > floorSize / 2) xVel *= -1;
        if (Math.abs(z) > floorSize / 2) zVel *= -1;

        distTraveled += bulletSpeed;

        if (distTraveled > attackRange) invalid = true;
    }

    /* when bullets are updated, the enemy needs to know if the bullet
     * hit so that they can take damage. This method tells the enemy if
     * that is true.
     */
    public boolean hasHit()
    {
        return hit && (!invalid);
    }

    /* if the bullet goes farther than the player's attack range,
     * invalid is true. This method tells the update function whether to
     * delete this bullet.
     */
    public boolean isInvalid()
    {
        return invalid;
    }

    /* returns the 3d model of the bullet. It's just a yellow cube. */
    public Face[] getFaces()
    {
        return makeCube(Color.YELLOW, x, y, z, 30);
    }

    /* this method creates a cube at a given position for the 3d model.
     */
    public Face[] makeCube(Color color, double cx, double cy,
                           double cz, double h)
    {
        Point3d p000 = new Point3d(cx - h, cy - h, cz - h);
        Point3d p001 = new Point3d(cx - h, cy - h, cz + h);
        Point3d p010 = new Point3d(cx - h, cy + h, cz - h);
        Point3d p011 = new Point3d(cx - h, cy + h, cz + h);
        Point3d p100 = new Point3d(cx + h, cy - h, cz - h);
        Point3d p101 = new Point3d(cx + h, cy - h, cz + h);
        Point3d p110 = new Point3d(cx + h, cy + h, cz - h);
        Point3d p111 = new Point3d(cx + h, cy + h, cz + h);

        Face[] faces = new Face[12];
        int i = 0;

        // Front (+Z)
        faces[i++] = new Face(p001, p101, p111, color);
        faces[i++] = new Face(p001, p111, p011, color);

        // Back (-Z)
        faces[i++] = new Face(p000, p110, p100, color);
        faces[i++] = new Face(p000, p010, p110, color);

        // Left (-X)
        faces[i++] = new Face(p000, p001, p011, color);
        faces[i++] = new Face(p000, p011, p010, color);

        // Right (+X)
        faces[i++] = new Face(p100, p110, p111, color);
        faces[i++] = new Face(p100, p111, p101, color);

        // Top (+Y)
        faces[i++] = new Face(p010, p011, p111, color);
        faces[i++] = new Face(p010, p111, p110, color);

        // Bottom (-Y)
        faces[i++] = new Face(p000, p100, p101, color);
        faces[i++] = new Face(p000, p101, p001, color);

        return faces;
    }
}
