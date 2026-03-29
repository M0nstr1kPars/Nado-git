
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.encorecraftmd.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;

import net.mcreator.encorecraftmd.EncorecraftmdMod;

public class EncorecraftmdModSounds {
	public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, EncorecraftmdMod.MODID);
	public static final RegistryObject<SoundEvent> RANKED_UP_NORMAL = REGISTRY.register("ranked_up_normal", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("encorecraftmd", "ranked_up_normal")));
}
