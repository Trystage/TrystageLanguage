package win.trystage.trystagelanguage.storage;

import java.util.List;

public class Language {
    private final String iso;
    private final List<String> aliases;
    private final String icon;
    private final String name;
    private final String lore;
    private final String click;

    /**
     *
     * @param iso Language ISO
     * @param aliases Language Aliases ISO
     * @param icon Base64 Head ICON
     */
    public Language(String iso,List<String> aliases, String icon, String name, String lore, String click){
        super();
        this.iso = iso;
        this.aliases = aliases;
        this.icon = icon;
        this.name = name;
        this.lore = lore;
        this.click = click;
    }

    public String getIcon() {
        return icon;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public String getIso() {
        return iso;
    }

    public String getLore() {
        return lore;
    }

    public String getName() {
        return name;
    }

    public String getClick() {
        return click;
    }
}
