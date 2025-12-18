package win.trystage.trystagelanguage.storage;

import org.bukkit.configuration.file.YamlConfiguration;
import win.trystage.trystagelanguage.TrystageLanguage;

import java.io.File;
import java.io.IOException;
import java.util.Set;
import java.util.logging.Level;

public class YML extends Storage{
    private YamlConfiguration yml;
    public YML(){
        super();
        File config = new File(TrystageLanguage.instance.getDataFolder().getPath() + "languages.yml");
        if (!config.exists()) {
            TrystageLanguage.instance.getLogger().log(Level.INFO, "Creating " + config.getPath());
            try {
                TrystageLanguage.instance.saveResource("language.yml", false);
            } catch (Exception e) {
                TrystageLanguage.instance.getLogger().log(Level.SEVERE, "Could not create " + config.getPath());
                e.printStackTrace();
            }
        }

        yml = YamlConfiguration.loadConfiguration(config);
        yml.options().copyDefaults(true);
        reloadLangList();
    }
    @Override
    public void reloadLangList() {
        Set<String> keys = yml.getKeys(false);
        for (String key : keys){
            Language language = new Language(
                    yml.getString(key + ".name"),
                    yml.getStringList(key + ".aliases"),
                    yml.getString(key + ".icon"),
                    yml.getString(key + ".name"),
                    yml.getString(key + ".lore"),
                    yml.getString(key + ".click"));
            languages.add(language);
        }
    }
}
