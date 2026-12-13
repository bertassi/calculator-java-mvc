package br.com.bertassi.mvccalculator.gui;

import java.net.URL;
import javax.swing.ImageIcon;

/**
 * The one place where the screens load their images.
 *
 * <p>The images live inside the jar, under {@code src/main/resources}, and
 * are read from there. If an image is missing, the error says which one,
 * instead of a button silently showing up blank.</p>
 */
final class Images
{
    private static final String BASE = "/br/com/bertassi/mvccalculator/gui/resources/";

    /** Only static methods here; no instances needed. */
    private Images ()
    {
    }

    /**
     * Loads an image by its path inside the resources folder.
     * @param relativePath for example "normal/seven.png".
     */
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
