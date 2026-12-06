/* Arnav Jaiswal
 * 4-23-2026
 * Face.java
 * A face is simply 3 points on a 3d plane, along with a color. this
 * class represents 1 face.
 * In this game, a face can also contain a reference to the enemy it is
 * part of, if it is part of an enemy.
 * DONE
 */

import java.awt.Color;

public class Face
{
    private Point3d p1; // the 3 points. of the triangular face.
    private Point3d p2;
    private Point3d p3;
    private Color color; // the SOLID, OPAQUE color of the face.
    private boolean isTung; // To know when a face is a part of an
    // enemy, because when shooting we need to know what face is in the 
    // center and if it is the enemy or not.
    private Tung tung; // This is the specific enemy that this face
    // belongs to, if it is an enemy. Otherwise, this variable is null.

    /* creates the face given the 3 points and its color */
    public Face(Point3d p1In, Point3d p2In, Point3d p3In, Color colorIn)
    {
        p1 = p1In;
        p2 = p2In;
        p3 = p3In;
        color = colorIn;
        isTung = false;
        tung = null;
    }

    /* creates the face given the 3 points, its color, if it is an
     * enemy, and the enemy it belongs to.
     */
    public Face(Point3d p1In, Point3d p2In, Point3d p3In,
                Color colorIn, boolean isTungIn, Tung tungIn)
    {
        p1 = p1In;
        p2 = p2In;
        p3 = p3In;
        color = colorIn;
        isTung = isTungIn;
        tung = tungIn;
    }

    // returns the first point of this face
    public Point3d getP1()
    {
        return p1;
    }

    // returns the second point of this face
    public Point3d getP2()
    {
        return p2;
    }

    // returns the third point of this face
    public Point3d getP3()
    {
        return p3;
    }

    // returns the color of this face
    public Color getColor()
    {
        return color;
    }

    // sets the color of this face
    public void setColor(Color colorIn)
    {
        color = colorIn;
    }

    /* returns a copy of the face. Used in copying 3d models since when
     * translating a face, we don't want to translate the original
     * model's instance of the face so we have to create a brand-new
     * instance with its own brand-new points.
     */
    public Face clone()
    {
        Point3d point1 = new Point3d(p1.x, p1.y, p1.z);
        Point3d point2 = new Point3d(p2.x, p2.y, p2.z);
        Point3d point3 = new Point3d(p3.x, p3.y, p3.z);
        Color newColor = new Color(color.getRed(), color.getGreen(),
                color.getBlue());
        return new Face(point1, point2, point3, newColor, isTung, tung);
    }

    /* to check whether this face is part of an enemy */
    public boolean isTung()
    {
        return isTung;
    }

    /* if it is part of the enemy, which enemy so that we can access it.
     * and then tell it that the user has shot a bullet at it, therefore
     * spawning a bullet that is going towards that enemy
     */
    public Tung getTung()
    {
        return tung;
    }

    /* set the enemy this face belongs to */
    public void setTung(Tung tungIn)
    {
        isTung = true;
        tung = tungIn;
    }
}
