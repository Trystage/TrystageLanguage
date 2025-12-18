package win.trystage.trystagelanguage;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import win.trystage.trystagelanguage.storage.Mysql;
import win.trystage.trystagelanguage.storage.Storage;

import java.io.File;
import java.util.logging.Logger;

public final class TrystageLanguage extends JavaPlugin {

    public static TrystageLanguage instance;
    public static Logger logger;
    public static Storage storage;
    @Override
    public void onEnable() {
        // Plugin startup logic
        saveDefaultConfig();
        Config.yml = YamlConfiguration.loadConfiguration(new File(this.getDataFolder().getPath() + "config.yml"));
        instance = this;
        logger = this.getLogger();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        Mysql.close();
    }
}
