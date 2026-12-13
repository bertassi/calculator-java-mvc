package br.com.bertassi.mvccalculator.gui;

import java.net.URL;
import javax.swing.ImageIcon;

/**
 * Single place where the screens load their images from the classpath.
 */
final class Images
{
    private static final String BASE = "/br/com/bertassi/mvccalculator/gui/resources/";

    private Images ()
    {
    }

    static ImageIcon load (String relativePath)
    {
        URL url = Images.class.getResource(BASE + relativePath);
        if (url == null)
        {
            throw new IllegalStateException("Image not found: " + BASE + relativePath);
        }
        return new ImageIcon(url);
    }
}
