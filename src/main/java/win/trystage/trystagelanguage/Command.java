package win.trystage.trystagelanguage;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import win.trystage.trystagelanguage.storage.Language;
import static win.trystage.trystagelanguage.TrystageLanguage.*;
import static win.trystage.trystagelanguage.Config.*;

public class Command implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, org.bukkit.command.Command command, String s, String[] args) {
        if (!(commandSender instanceof Player)){
            commandSender.sendMessage(yml.getString("message.only-player"));
            return true;
        }
        if (args.length == 1){
            String iso = args[0];
            switch (iso){
                case "reload":
                    storage.reloadLangList();
                    break;
                default:
                    Language lang = storage.getLanguage(args[0]);
                    if (lang == null){
                        commandSender.sendMessage(Config.invalidLangMessage(args[0]));
                        return true;
                    }
                    ((Player) commandSender).performCommand(yml.getString("command").replace("{iso}",lang.getIso()).replace("{name}",lang.getName()));
                    commandSender.sendMessage(yml.getString("message.selected").replace("{iso}",lang.getIso()).replace("{name}",lang.getName()));
            }
        }else if(args.length == 0){

        }

    }
}
