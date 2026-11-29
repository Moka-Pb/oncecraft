package io.github.zero_pb.oncecraft;

import com.mojang.logging.LogUtils;
import io.github.zero_pb.oncecraft.config.OnceCraftConfig;
import io.github.zero_pb.oncecraft.data.ICraftedItems;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * OnceCraft: each configured machine can be crafted only once per player.
 *
 * <p>Which items count as "machines" is decided by config (see
 * {@link OnceCraftConfig}): by default all block items from Mekanism and
 * Applied Energistics 2, except cables / transmitters and a few storage
 * blocks that are normally used in stacks. The first successful craft is
 * recorded per player; later crafts of the same item show a blocked marker
 * in the crafting result slot instead of the item.
 *
 * <p>Autocrafting is covered as well (v0.2.0, config
 * {@code blockAutoCraft}): a world-wide record tracks everything ever
 * crafted, AE2 pattern providers refuse to produce a recorded item again,
 * recipe-based crafters produce nothing for it, and an item first made by
 * autocrafting also blocks later hand crafting.
 */
@Mod(OnceCraft.MOD_ID)
public class OnceCraft {
    public static final String MOD_ID = "oncecraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OnceCraft() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OnceCraftConfig.SPEC);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ICraftedItems.class);
    }
}
