/* Arnav Jaiswal
 * 4-23-2026
 * Point2d.java
 * This class represents a point on a 2d plane. used to mainly represent
 * 2-dimensional points. this point consists of an x and a y coordinate
 * DONE
 */

public class Point2d
{
    public int x; // x position of the point
    public int y; // y position of the point

    public Point2d(int xIn, int yIn)
    {
        x = xIn;
        y = yIn;
    }

    /* returns the x coordinate of this point */
    public int getX()
    {
        return x;
    }

    /* returns the y coordinate of this point */
    public int getY()
    {
        return y;
    }
}
