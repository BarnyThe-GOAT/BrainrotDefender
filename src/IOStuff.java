/* Arnav Jaiswal
 * 4-24-2026
 * IOStuff.java
 * this class has static method for getting all the files. it also has a
 * boolean to tell the game whether the computer is a Mac or not. if
 * it is a
 * Mac then file names begin with src/ and fonts change since
 * different fonts are available on different devices.
 * DONE
 */

import javax.imageio.ImageIO;
import java.awt.Image;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class IOStuff
{
    public static final boolean IS_MAC = true; // public so other files
    // can use it

    /* get an Image */
    public static Image getImage(String name)
    {
        Image outputPict;

        name = "images/" + name;
        if (IS_MAC) name = "src/" + name;

        File imagefile = new File(name);
        try
        {
            outputPict = ImageIO.read(imagefile);
        }
        catch (IOException e)
        {
            System.err.println("\n\n\n" + name + " image failed to " + "load" + "\n\n\n");
            e.printStackTrace();
            return null;
        }

        return outputPict;
    }

    /* get a Scanner Object */
    public static Scanner getScanner(String name)
    {
        Scanner input;

        name = "textFiles/" + name;
        if (IS_MAC) name = "src/" + name;

        File inFile = new File(name);
        try
        {
            input = new Scanner(inFile);
        }
        catch (FileNotFoundException e)
        {
            System.err.printf("\n\n\nERROR: Cannot find/open file %s" + ".\n\n\n", name);
            return null;
        }
        return input;
    }

    /* get a PrintWriter object that overwrites files */
    public static PrintWriter getPrintWriter(String name)
    {
        PrintWriter output;

        name = "textFiles/" + name;
        if (IS_MAC) name = "src/" + name;

        File outFile = new File(name);
        try
        {
            output = new PrintWriter(outFile);
        }
        catch (FileNotFoundException e)
        {
            System.err.printf("\n\n\nERROR: Cannot create/open file " + "%s" + ".\n\n\n", name);
            return null;
        }

        return output;
    }

    /* get a PrintWriter object that appends to the end of a file) */
    public static PrintWriter getAppendPrintWriter(String name)
    {
        PrintWriter output;

        name = "textFiles/" + name;
        if (IS_MAC) name = "src/" + name;

        File outFile = new File(name);
        try
        {
            output = new PrintWriter(new FileWriter(outFile, true));
        }
        catch (IOException e)
        {
            System.err.printf("\n\n\nERROR: Cannot append/open file " +
                    "%s" + ".\n\n\n", name);
            return null;
        }

        return output;
    }
}
