package org.maboroshi.junction.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.command.CommandSender;
import org.maboroshi.junction.Junction;
import org.maboroshi.junction.config.ConfigManager;
import org.maboroshi.junction.util.Log;
import org.maboroshi.junction.util.MessageUtils;

public class JunctionCommand {
    private final Junction plugin;

    public JunctionCommand(Junction plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> buildNode() {
        return Commands.literal("junction")
                .executes(ctx -> {
                    onInfo(ctx.getSource());
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("reload")
                        .requires(src -> src.getSender().hasPermission("junction.reload"))
                        .executes(ctx -> {
                            onReload(ctx.getSource());
                            return Command.SINGLE_SUCCESS;
                        }))
                .build();
    }

    private void onInfo(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        ConfigManager config = plugin.getConfiguration();
        MessageUtils messageUtils = plugin.getMessageUtils();

        messageUtils.send(
                sender,
                "<prefix> Plugin version: <green><version></green>",
                messageUtils.tag("version", plugin.getPluginMeta().getVersion()));

        messageUtils.send(sender, config.getMessageConfig().messages.helpInfo);
    }

    private void onReload(CommandSourceStack source) {
        CommandSender sender = source.getSender();
        ConfigManager config = plugin.getConfiguration();

        if (plugin.reload()) {
            Log.info("Configuration reloaded by " + sender.getName());
            plugin.getMessageUtils().send(sender, config.getMessageConfig().messages.reloadSuccess);
        } else {
            Log.warn("Failed to reload configuration by " + sender.getName());
            plugin.getMessageUtils().send(sender, config.getMessageConfig().messages.reloadFail);
        }
    }
}
