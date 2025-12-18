package win.trystage.trystagelanguage.menu;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import win.trystage.trystagelanguage.Config;

public class Menu {
    Inventory inv;
    public void initMenu(){
        inv = Bukkit.createInventory(null, Config.yml.getInt("menu.rows"), Config.yml.getString("menu.title"));

    }

    private ItemStack createLanguageItem(String lang){

    }
}
