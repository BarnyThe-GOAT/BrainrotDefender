/* Arnav Jaiswal
 * 4-23-2026
 * Point3d.java
 * this class represents a point in 3d space. a point in 3d space has an
 * x, y, and z coordinate.
 * DONE
 */

public class Point3d
{
    public double x; // x position of the point
    public double y; // y position of the point
    public double z; // z position of the point

    public Point3d(double xIn, double yIn, double zIn)
    {
        x = xIn;
        y = yIn;
        z = zIn;
    }

    /* returns the x value of this point */
    public double getX()
    {
        return x;
    }

    /* returns the y value of this point */
    public double getY()
    {
        return y;
    }

    /* returns the z value of this point */
    public double getZ()
    {
        return z;
    }

    /* changes the x value of this point a new value */
    public void setX(double xIn)
    {
        x = xIn;
    }

    /* changes the z value of this point a new value */
    public void setZ(double zIn)
    {
        z = zIn;
    }

    /* given the position of the camera, fov, and screen dimensions this
     * method finds the 2d point on the screen that the 3d point will be
     * viewed at. This is possible because if you draw a line from
     * this point to where the camera
     */
    public Point2d renderPoint(double FOV, int cameraX, int cameraY,
                               int cameraZ, int screenWidth,
                               int screenHeight)
    {
        double camX = x - cameraX;
        double camY = y - cameraY;
        double camZ = z - cameraZ;

        if (camZ <= 0) return null;

        double fovRad = Math.toRadians(FOV);
        double scaleY = 1.0 / Math.tan(fovRad / 2.0);
        double aspect = (double) screenWidth / screenHeight;
        double scaleX = scaleY / aspect;

        double projX = (camX / camZ) * scaleX;
        double projY = (camY / camZ) * scaleY;

        int screenX = (int) ((projX + 1) * screenWidth / 2.0);
        int screenY = (int) ((1 - projY) * screenHeight / 2.0);

        return new Point2d(screenX, screenY);
    }
}
