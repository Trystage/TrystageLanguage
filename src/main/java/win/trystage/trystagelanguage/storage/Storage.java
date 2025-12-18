package win.trystage.trystagelanguage.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public abstract class Storage {
    public List<Language> languages = new ArrayList<>();
    public abstract void reloadLangList();
    public List<Language> getLanguages(){
        return this.languages;
    }
    /**
     * getLang by iso
     * @param iso en_US, zh_CN
     * @return Language(nullable)
     */
    public Language getLanguageByIso(String iso) {
        if (iso == null || iso.trim().isEmpty()) {
            return null;
        }

        String searchIso = iso.trim().toLowerCase();
        for (Language language : languages) {
            if (language.getIso() != null && language.getIso().toLowerCase().equals(searchIso)) {
                return language;
            }
        }
        return null;
    }

    /**
     * getLang by iso/Alias
     * @param alias Alias(en_US,en,English
     * @return Language(nullable)
     */
    public Language getLanguage(String alias) {
        if (alias == null || alias.trim().isEmpty()) {
            return null;
        }

        String searchAlias = alias.trim().toLowerCase();
        for (Language language : languages) {
            List<String> aliases = language.getAliases();
            if (aliases != null) {
                for (String a : aliases) {
                    if (a != null && a.toLowerCase().equals(searchAlias)) {
                        return language;
                    }
                }
            }
            if (language.getIso() != null && language.getIso().toLowerCase().equals(searchAlias)) {
                return language;
            }
        }
        return null;
    }

    /**
     * return a string with all languages
     */
    public String extractIsoString(String delimiter) {
        if (languages == null || languages.isEmpty()) {
            return "";
        }

        String sep = (delimiter != null) ? delimiter : ",";

        return languages.stream()
                .map(Language::getIso)
                .filter(iso -> iso != null && !iso.trim().isEmpty())
                .collect(Collectors.joining(sep));
    }
}
