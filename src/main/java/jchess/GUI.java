/*
#    This program is free software: you can redistribute it and/or modify
#    it under the terms of the GNU General Public License as published by
#    the Free Software Foundation, either version 3 of the License, or
#    (at your option) any later version.
#
#    This program is distributed in the hope that it will be useful,
#    but WITHOUT ANY WARRANTY; without even the implied warranty of
#    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
#    GNU General Public License for more details.
#
#    You should have received a copy of the GNU General Public License
#    along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

/*
 * Authors:
 * Mateusz Sławomir Lach ( matlak, msl )
 * Damian Marciniak
 */
package jchess;

import java.awt.*;
import java.net.*;
import java.io.*;
import java.nio.file.Path;
import java.util.Properties;
import java.io.FileOutputStream;

/** Class representing the game interface which is seen by a player and
 * where are lockated available for player opptions, current games and where
 * can he start a new game (load it or save it)
 */
public class GUI
{
    public static final Path CONFIG_DIR = Path.of(System.getProperty("user.home"), ".config", "jchess");

    static final public Properties CONFIG_FILE = GUI.getConfigFile();

    public Game game;

    public GUI()
    {
        this.game = new Game();

        //this.drawGUI();
    }/*--endOf-GUI--*/

    /*Method load image by a given name with extension
     * @name     : string of image to load for ex. "chessboard.jpg"
     * @returns  : image or null if cannot load
     * */

    static Image loadImage(String name)
    {
        System.out.println("test");
        if (CONFIG_FILE == null)
        {
            return null;
        }
        Image img = null;
        Toolkit tk = Toolkit.getDefaultToolkit();
        try
        {
            String imageLink = "jchess/theme/" + CONFIG_FILE.getProperty("THEME", "default") + "/images/" + name;
            System.out.println(imageLink);
            System.out.println(CONFIG_FILE.getProperty("THEME"));

            URL classPath = Thread.currentThread().getContextClassLoader().getResource(imageLink);
            System.out.println(classPath);
            img = tk.getImage(classPath);
        }
        catch (Exception e)
        {
            System.out.println("some error loading image!");
            e.printStackTrace();
        }
        return img;
    }/*--endOf-loadImage--*/


    static boolean themeIsValid(String name)
    {
        return true;
    }

    static String getJarPath()
    {
        String path = GUI.class.getProtectionDomain().getCodeSource().getLocation().getFile();
        path = path.replaceAll("[a-zA-Z0-9%!@#$%^&*\\(\\)\\[\\]\\{\\}\\.\\,\\s]+\\.jar", "");
        int lastSlash = path.lastIndexOf(File.separator); 
        if(path.length()-1 == lastSlash)
        {
            path = path.substring(0, lastSlash);
        }
        path = path.replace("%20", " ");
        return path;
    }

    static Properties getConfigFile()
    {
        final Properties defaultConfig = new Properties();
        final Properties config = new Properties();
        final Path configPath = CONFIG_DIR.resolve("config.txt");

        System.out.println(configPath);

        try {
            if (CONFIG_DIR.toFile().mkdirs())
            {
                System.out.println("Created config directory");
            }
            defaultConfig.load(new FileInputStream(configPath.toFile()));
        } catch (IOException e)
        {
            System.out.println("Failed to load default config: " + e.getMessage());
        }

        if (!configPath.toFile().exists())
        {
            System.out.println("Config file does not exist");
            try (final FileOutputStream out = new FileOutputStream(configPath.toFile())) {
                defaultConfig.store(out, null);
            } catch (IOException e)
            {
                System.out.println("Failed to create config file: " + e.getMessage());
            }
        }
        try (final FileInputStream in = new FileInputStream(configPath.toFile()))
        {
            config.load(in);
        } catch (final IOException e)
        {
            System.out.println("Exception loading config, using default");

            return defaultConfig;
        }

        return config;
    }
}
