package com.westclient;

import com.westclient.setup.EscapeMenuHandler;
import com.westclient.setup.GuiHandler;
import com.westclient.setup.SetupCommand;
import com.westclient.setup.UpdateHandler;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod(
        modid = WestClientMod.MOD_ID,
        name = WestClientMod.NAME,
        version = WestClientMod.VERSION
)
public class WestClientMod {
    public static final String MOD_ID = "westclient";
    public static final String NAME = "WestClient-0.0.2-mc1.8.9";
    public static final String VERSION = "0.0.2-mc1.8.9";

    @EventHandler
    public void init(FMLInitializationEvent event) {
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            GuiHandler.register();
            ClientCommandHandler.instance.registerCommand(new SetupCommand());
            MinecraftForge.EVENT_BUS.register(new EscapeMenuHandler());
            MinecraftForge.EVENT_BUS.register(new UpdateHandler());
        }
    }
}

