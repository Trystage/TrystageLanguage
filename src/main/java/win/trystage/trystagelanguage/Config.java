package win.trystage.trystagelanguage;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import win.trystage.trystagelanguage.storage.Mysql;

import java.util.List;
import java.util.logging.Level;

public class Config {
    public static YamlConfiguration yml;
    public static List<String> iso;
    public static StorageType storageType;

    public void init(){
        String type = yml.getString("storage");
        try{
            storageType = StorageType.valueOf(type);
        }
        catch (Exception e){
            TrystageLanguage.instance.getLogger().log(Level.SEVERE, "Storage required be MYSQL or YML ");
            Bukkit.getPluginManager().disablePlugin(TrystageLanguage.instance);
            e.printStackTrace();
        }
        switch (storageType){
            case YML:

            case MYSQL:
                Mysql.initDB();
        }
    }

    public static String invalidLangMessage(String target){
        return yml.getString("message.invalid-lang").replace("{target}",target).replace("{languages}",TrystageLanguage.storage.extractIsoString(null));
    }

}
