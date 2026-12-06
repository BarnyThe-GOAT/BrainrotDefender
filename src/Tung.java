/* Arnav Jaiswal
 * 5-7-2026
 * Tung.java
 * This is an object that represents a single enemy that attacks the
 * user.
 * DONE
 */

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;

public class Tung
{
    private double x; // x position of this Tung
    private double z; // z position of this Tung
    private double xvel; // x velocity of this Tung
    private double zvel; // z velocity of this Tung
    private int health; // The health of this Tung
    private double attackRadians; // The angle that this Tung has
    // their
    // arm at
    private int attackStage; // The attack stage represents where
    // they are while attacking:
    // 0-25 - attack portion
    // 26-50 - bringing arm back up portion
    // 51-75 - cooldown
    private double yawRadians; // the direction this Tung is facing
    private ArrayList<Face> tungModel; // A reference to the model
    private ArrayList<Face> tungArmModel; // reference to the model
    // of the arm
    private boolean isAttacking; // if they can damage to the player
    private boolean attacked; // if they have already attacked the
    // player during their current attackStage cycle
    private double animationStage; // animation stage of this Tung
    private boolean bounce; // tells the Tung to bounce away from
    // the user after attacking.
    private boolean dead; // should this Tung be marked for deletion
    private int hit; // how many frames left they have to be red.
    // they are red whenever they are hit by a bullet.
    private ArrayList<Bullet> bullets; // the bullets that are
    // following this particular Tung
    private int xOffset, zOffset; // used to make the Tungs go
    // towards areas near the player, so that it looks more natural

    public Tung(int floorSize, ArrayList<Face> tungModelIn,
                ArrayList<Face> tungArmModelIn)
    {
        floorSize /= 2;
        x = (int) (Math.random() * 2 * floorSize - floorSize);
        z = (int) (Math.random() * 2 * floorSize - floorSize);
        animationStage = 0;
        tungModel = tungModelIn;
        tungArmModel = tungArmModelIn;
        attackStage = 0;
        attackRadians = -Math.PI / 2;
        yawRadians = 0;
        health = 10;
        isAttacking = attacked = bounce = false;
        dead = false;
        bullets = new ArrayList<>();
        hit = 0;
        xOffset = (int) (Math.random() * 200 - 100);
        zOffset = (int) (Math.random() * 200 - 100);
    }

    /* used to tell if the player should be able to shoot this tung
     * or if the tung is already dead.
     */
    public boolean isNotPlayingDeathAnimation()
    {
        return animationStage == 0;
    }

    /* makes the Tung go towards the player, and makes sure it
     * doesn't leave the map. This also updates the attack stage and
     * model of the Tung based off of its position and the players
     * position */
    public void update(int px, int pz, int floorSize, int floorHalf,
                       boolean isPractice)
    {
        if (animationStage == 0)
        {
            px += xOffset;
            pz += zOffset;
            double speed = Math.random() + 1.4;
            if (isPractice) speed -= 0.7;
            yawRadians = Math.atan2(pz - z, px - x);
            xvel += (Math.cos(yawRadians) * speed);
            zvel += (Math.sin(yawRadians) * speed);
            xvel *= 0.94;
            zvel *= 0.94;
            x += xvel;
            z += zvel;

            x = Math.min(x, floorSize / 2 - floorHalf);
            x = Math.max(x, -floorSize / 2 + floorHalf);
            z = Math.min(z, floorSize / 2 - floorHalf);
            z = Math.max(z, -floorSize / 2 + floorHalf);

            double distance = (px - x) * (px - x) + (pz - z) * (pz - z);
            distance = Math.sqrt(distance);

            if (attackStage == 0)
            {
                if (distance < 350) attackStage++;
            }
            else
            {
                if (attackStage <= 25)
                {
                    attackRadians += (Math.PI / 50);

                    if (attackStage >= 15)
                    {
                        if (distance < 350) isAttacking = true;
                        else isAttacking = false;
                    }
                }
                else if (attackStage <= 50)
                {
                    attackRadians -= (Math.PI / 50);
                    isAttacking = false;
                    attacked = false;
                }

                if (attackStage == 20 && bounce)
                {
                    bounce = false;
                    yawRadians += Math.random() * 2 - 1;

                    double bounceSpeed = Math.random() * 10 + 80;
                    xvel = -(Math.cos(yawRadians) * bounceSpeed);
                    zvel = -(Math.sin(yawRadians) * bounceSpeed);
                }

                attackStage++;
                if (attackStage >= 75)
                {
                    attackStage = 0;
                    attackRadians = -Math.PI / 2;
                }
            }
            hit--;
            hit = Math.max(0, hit);
        }
        else
        {
            animationStage += (animationStage / 6) - 1;
            if (animationStage < -1200) dead = true;
        }
    }

    /* tells the game that the tung is attacking the user */
    public boolean canAttack()
    {
        if (isAttacking && !attacked)
        {
            attacked = true;
            bounce = true;
            return true;
        }
        return false;
    }

    /* returns the translated and rotated(and colored) model of the
     * enemy so that it can be rendered
     */
    public ArrayList<Face> getModel()
    {
        ArrayList<Face> tung = new ArrayList<>();
        for (Face face : tungModel)
        {
            Face newFace = rotateFace(face, 0,
                    yawRadians - (Math.PI / 2), (animationStage / 400));
            if (hit > 0) newFace.setColor(redColor(newFace.getColor()));
            Point3d[] points = {newFace.getP1(), newFace.getP2(),
                    newFace.getP3()};
            for (Point3d point : points)
            {
                double pointX = point.getX();
                double pointZ = point.getZ();
                pointX += x;
                pointZ += z;
                point.setX(pointX);
                point.setZ(pointZ);
            }
            newFace = new Face(points[0], points[1], points[2],
                    newFace.getColor());
            newFace.setTung(this);
            tung.add(newFace);
        }
        int legHeight = 200;
        int halfHeight = 60;
        int armSpacing = 20;
        for (Face face : tungArmModel)
        {
            Face newFace = rotateFace(face,
                    legHeight + 2 * halfHeight - armSpacing, 0,
                    attackRadians);
            if (hit > 0) newFace.setColor(redColor(newFace.getColor()));
            newFace = rotateFace(newFace, 0,
                    yawRadians - (Math.PI / 2), (animationStage / 400));
            Point3d[] points = {newFace.getP1(), newFace.getP2(),
                    newFace.getP3()};
            for (Point3d point : points)
            {
                double pointX = point.getX();
                double pointZ = point.getZ();
                pointX += x;
                pointZ += z;
                point.setX(pointX);
                point.setZ(pointZ);
            }
            newFace = new Face(points[0], points[1], points[2],
                    newFace.getColor());
            newFace.setTung(this);
            tung.add(newFace);
        }

        int healthDistanceFromFloor = 550;
        int healthHeight = 50;

        int currentHealthWidth = health * 20;

        if (currentHealthWidth > 0)
        {
            Point3d p1 = new Point3d(-currentHealthWidth,
                    healthDistanceFromFloor, -10);
            Point3d p2 = new Point3d(currentHealthWidth,
                    healthDistanceFromFloor + healthHeight, 10);

            Face[] healthBar = makeRectPrsm(new Color(0, 255, 0), p1,
                    p2);

            ArrayList<Point3d> points = new ArrayList<>();

            for (Face face : healthBar)
            {
                Point3d[] facePoints = {face.getP1(), face.getP2(),
                        face.getP3()};
                for (Point3d point : facePoints)
                {
                    if (points.indexOf(point) == -1) points.add(point);
                }
            }

            for (Point3d point : points)
            {
                rotatePoint(point, 0, 0, 0,
                        yawRadians - (Math.PI / 2),
                        (animationStage / 400));

                point.setX(point.getX() + x);
                point.setZ(point.getZ() + z);
            }

            for (Face face : healthBar)
            {
                tung.add(face);
            }
        }


        return tung;
    }

    /* makes any color redder. used when this Tung needs to appea red
     * because they got attacked or they are dead */
    public Color redColor(Color prevColor)
    {
        int g = prevColor.getGreen();
        int b = prevColor.getBlue();
        Color newColor = new Color(255, (int) (g / 1.5),
                (int) (b / 1.5));
        return newColor;
    }

    /* updates all the bullets that are chasing the Tung */
    public int updateBullets(Information info, double px, double pz,
                             boolean isPractice)
    {
        boolean[] markedForDelete = new boolean[bullets.size()];
        for (int i = 0; i < bullets.size(); i++)
        {
            bullets.get(i).update((int) x, 100, (int) z,
                    (int) info.getAttackRange().getValue());
            if (bullets.get(i).isInvalid()) markedForDelete[i] = true;
            else
            {
                markedForDelete[i] = false;
                if (bullets.get(i).hasHit())
                {
                    markedForDelete[i] = true;
                    if (health > 0)
                        info.addTotalDamageDone((int) info.getBulletSize().getValue());
                    health -= (int) info.getBulletSize().getValue();
                    hit = 20;
                    double xDiff = (x - px);
                    double zDiff = (z - pz);
                    xDiff /= Math.abs(xDiff) + 1;
                    zDiff /= Math.abs(zDiff) + 1;
                    xDiff *= 45;
                    zDiff *= 45;
                    xvel = xDiff;
                    zvel = zDiff;
                    if (health <= 0 && !dead)
                    {
                        if (!isPractice)
                        {
                            info.addCoins((int) info.getTungBounty().getValue());
                            info.tungKilled();
                        }
                        animationStage--;
                    }
                }
            }
        }

        for (int i = bullets.size() - 1; i >= 0; i--)
        {
            if (markedForDelete[i]) bullets.remove(i);
        }

        return bullets.size();
    }

    /* returns all the Faces of all the bullets that need to be
     * rendered */
    public ArrayList<Face> getBulletFaces()
    {
        ArrayList<Face> bulletFaces = new ArrayList<>();
        for (Bullet bullet : bullets)
        {
            bulletFaces.addAll(Arrays.asList(bullet.getFaces()));
        }
        return bulletFaces;
    }

    /* tells the game if this Tung needs to be marked for
     * deletion because it is dead and completed its death animation */
    public boolean isDead()
    {
        return dead;
    }

    /* tells this Tung that another bullet needs to be chasing it */
    public void addBullet(int x, int y, int z)
    {
        Bullet bullet = new Bullet(x, y, z);
        bullets.add(bullet);
    }

    /* rotates a face about a point */
    private Face rotateFace(Face f, double cy, double ryaw,
                            double rpitch)
    {
        Face newFace = f.clone();
        rotatePoint(newFace.getP1(), 0, cy, 0, ryaw, rpitch);
        rotatePoint(newFace.getP2(), 0, cy, 0, ryaw, rpitch);
        rotatePoint(newFace.getP3(), 0, cy, 0, ryaw, rpitch);
        return newFace;
    }

    /* rotates a point about another point */
    private void rotatePoint(Point3d p, double cx, double cy,
                             double cz, double ryaw, double rpitch)
    {
        double x = p.x - cx;
        double y = p.y - cy;
        double z = p.z - cz;

        // Yaw (Y-axis rotation)
        double cosy = Math.cos(ryaw);
        double siny = Math.sin(ryaw);
        double x1 = x * cosy - z * siny;
        double z1 = x * siny + z * cosy;

        // Pitch (X-axis rotation)
        double cosp = Math.cos(rpitch);
        double sinp = Math.sin(rpitch);
        double y1 = y * cosp - z1 * sinp;
        double z2 = y * sinp + z1 * cosp;

        p.x = x1 + cx;
        p.y = y1 + cy;
        p.z = z2 + cz;
    }

    /* used to make a rectangle between 2 points, given their raw
     * coordinate values and the color
     */
    public Face[] makeRect(Color color, int x1, int y1, int z1,
                           int x2, int y2, int z2)
    {
        Point3d p00 = makePoint3d(x1, y1, z1);
        Point3d p01 = makePoint3d(x2, y1, z1);
        Point3d p10 = makePoint3d(x1, y2, z2);
        Point3d p11 = makePoint3d(x2, y2, z2);

        return new Face[]{new Face(p01, p11, p00, color),
                new Face(p00, p11, p10, color)};
    }

    /* used to make a rectangle between 2 Point3d objects and the color
     */
    public Face[] makeRect(Color color, Point3d p1, Point3d p2)
    {
        int x1 = (int) p1.getX();
        int y1 = (int) p1.getY();
        int z1 = (int) p1.getZ();
        int x2 = (int) p2.getX();
        int y2 = (int) p2.getY();
        int z2 = (int) p2.getZ();

        return makeRect(color, x1, y1, z1, x2, y2, z2);
    }

    /* makes a 3d point. nothing else. it doesn't mine bitcoin or
     * anything */
    public static Point3d makePoint3d(int x, int y, int z)
    {
        return new Point3d(x, y, z);
    }

    /* makes a rectangular prism given 2 Point3d objects and the
     * color */
    public Face[] makeRectPrsm(Color colr, Point3d p1, Point3d p2)
    {
        double x1 = p1.getX(), y1 = p1.getY(), z1 = p1.getZ();
        double x2 = p2.getX(), y2 = p2.getY(), z2 = p2.getZ();

        Point3d p000 = new Point3d(x1, y1, z1);
        Point3d p001 = new Point3d(x1, y1, z2);
        Point3d p010 = new Point3d(x1, y2, z1);
        Point3d p011 = new Point3d(x1, y2, z2);
        Point3d p100 = new Point3d(x2, y1, z1);
        Point3d p101 = new Point3d(x2, y1, z2);
        Point3d p110 = new Point3d(x2, y2, z1);
        Point3d p111 = new Point3d(x2, y2, z2);

        Face[] faces = new Face[12];
        int i = 0;

        // Front (+Z)
        faces[i++] = new Face(p001, p101, p111, colr);
        faces[i++] = new Face(p001, p111, p011, colr);

        // Back (-Z)
        faces[i++] = new Face(p000, p110, p100, colr);
        faces[i++] = new Face(p000, p010, p110, colr);

        // Left (-X)
        faces[i++] = new Face(p000, p001, p011, colr);
        faces[i++] = new Face(p000, p011, p010, colr);

        // Right (+X)
        faces[i++] = new Face(p100, p110, p111, colr);
        faces[i++] = new Face(p100, p111, p101, colr);

        // Top (+Y)
        faces[i++] = new Face(p010, p011, p111, colr);
        faces[i++] = new Face(p010, p111, p110, colr);

        // Bottom (-Y)
        faces[i++] = new Face(p000, p100, p101, colr);
        faces[i++] = new Face(p000, p101, p001, colr);

        return faces;
    }
}
