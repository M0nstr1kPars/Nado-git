package net.mcreator.encorecraftmd.network;

import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.client.Minecraft;

import net.mcreator.encorecraftmd.EncorecraftmdMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class EncorecraftmdModVariables {
	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		EncorecraftmdMod.addNetworkMessage(SavedDataSyncMessage.class, SavedDataSyncMessage::buffer, SavedDataSyncMessage::new, SavedDataSyncMessage::handler);
		EncorecraftmdMod.addNetworkMessage(PlayerVariablesSyncMessage.class, PlayerVariablesSyncMessage::buffer, PlayerVariablesSyncMessage::new, PlayerVariablesSyncMessage::handler);
	}

	@SubscribeEvent
	public static void init(RegisterCapabilitiesEvent event) {
		event.register(PlayerVariables.class);
	}

	@Mod.EventBusSubscriber
	public static class EventBusVariableHandlers {
		@SubscribeEvent
		public static void onPlayerLoggedInSyncPlayerVariables(PlayerEvent.PlayerLoggedInEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void onPlayerRespawnedSyncPlayerVariables(PlayerEvent.PlayerRespawnEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void onPlayerChangedDimensionSyncPlayerVariables(PlayerEvent.PlayerChangedDimensionEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void clonePlayer(PlayerEvent.Clone event) {
			event.getOriginal().revive();
			PlayerVariables original = ((PlayerVariables) event.getOriginal().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
			PlayerVariables clone = ((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
			clone.CooperCoin = original.CooperCoin;
			clone.CooperCoin_str = original.CooperCoin_str;
			clone.death_num = original.death_num;
			clone.death_num_str = original.death_num_str;
			clone.errors = original.errors;
			clone.GoldCoin = original.GoldCoin;
			clone.GoldCoin_str = original.GoldCoin_str;
			clone.IronCoin = original.IronCoin;
			clone.IronCoin_str = original.IronCoin_str;
			clone.LVL = original.LVL;
			clone.LvLstr = original.LvLstr;
			clone.max_hearts = original.max_hearts;
			clone.max_hearts_str = original.max_hearts_str;
			clone.name_check_player = original.name_check_player;
			clone.NetheriteCoin = original.NetheriteCoin;
			clone.NetheriteCoin_str = original.NetheriteCoin_str;
			clone.Point = original.Point;
			clone.Point_str = original.Point_str;
			clone.randomize = original.randomize;
			clone.temp_hearts = original.temp_hearts;
			clone.upgrade_lvl = original.upgrade_lvl;
			clone.upgrade_lvl_d = original.upgrade_lvl_d;
			clone.upgrade_lvl_str = original.upgrade_lvl_str;
			clone.god = original.god;
			clone.lvl_str = original.lvl_str;
			clone.hp_str = original.hp_str;
			clone.AttackNum = original.AttackNum;
			clone.StaminaRecoverNum = original.StaminaRecoverNum;
			clone.StaminaMaxHPnum = original.StaminaMaxHPnum;
			clone.using = original.using;
			clone.ManaNum = original.ManaNum;
			clone.MaxStamina = original.MaxStamina;
			clone.StaminaRecover = original.StaminaRecover;
			clone.HPMaxNum = original.HPMaxNum;
			clone.isPunch = original.isPunch;
			if (!event.isWasDeath()) {
			}
		}

		@SubscribeEvent
		public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
			if (!event.getEntity().level().isClientSide()) {
				SavedData mapdata = MapVariables.get(event.getEntity().level());
				SavedData worlddata = WorldVariables.get(event.getEntity().level());
				if (mapdata != null)
					EncorecraftmdMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) event.getEntity()), new SavedDataSyncMessage(0, mapdata));
				if (worlddata != null)
					EncorecraftmdMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) event.getEntity()), new SavedDataSyncMessage(1, worlddata));
			}
		}

		@SubscribeEvent
		public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
			if (!event.getEntity().level().isClientSide()) {
				SavedData worlddata = WorldVariables.get(event.getEntity().level());
				if (worlddata != null)
					EncorecraftmdMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) event.getEntity()), new SavedDataSyncMessage(1, worlddata));
			}
		}
	}

	public static class WorldVariables extends SavedData {
		public static final String DATA_NAME = "encorecraftmd_worldvars";
		public boolean bankomatIsOpen = false;
		public boolean isWither = false;
		public double timerWither = 500.0;

		public static WorldVariables load(CompoundTag tag) {
			WorldVariables data = new WorldVariables();
			data.read(tag);
			return data;
		}

		public void read(CompoundTag nbt) {
			bankomatIsOpen = nbt.getBoolean("bankomatIsOpen");
			isWither = nbt.getBoolean("isWither");
			timerWither = nbt.getDouble("timerWither");
		}

		@Override
		public CompoundTag save(CompoundTag nbt) {
			nbt.putBoolean("bankomatIsOpen", bankomatIsOpen);
			nbt.putBoolean("isWither", isWither);
			nbt.putDouble("timerWither", timerWither);
			return nbt;
		}

		public void syncData(LevelAccessor world) {
			this.setDirty();
			if (world instanceof Level level && !level.isClientSide())
				EncorecraftmdMod.PACKET_HANDLER.send(PacketDistributor.DIMENSION.with(level::dimension), new SavedDataSyncMessage(1, this));
		}

		static WorldVariables clientSide = new WorldVariables();

		public static WorldVariables get(LevelAccessor world) {
			if (world instanceof ServerLevel level) {
				return level.getDataStorage().computeIfAbsent(e -> WorldVariables.load(e), WorldVariables::new, DATA_NAME);
			} else {
				return clientSide;
			}
		}
	}

	public static class MapVariables extends SavedData {
		public static final String DATA_NAME = "encorecraftmd_mapvars";

		public static MapVariables load(CompoundTag tag) {
			MapVariables data = new MapVariables();
			data.read(tag);
			return data;
		}

		public void read(CompoundTag nbt) {
		}

		@Override
		public CompoundTag save(CompoundTag nbt) {
			return nbt;
		}

		public void syncData(LevelAccessor world) {
			this.setDirty();
			if (world instanceof Level && !world.isClientSide())
				EncorecraftmdMod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new SavedDataSyncMessage(0, this));
		}

		static MapVariables clientSide = new MapVariables();

		public static MapVariables get(LevelAccessor world) {
			if (world instanceof ServerLevelAccessor serverLevelAcc) {
				return serverLevelAcc.getLevel().getServer().getLevel(Level.OVERWORLD).getDataStorage().computeIfAbsent(e -> MapVariables.load(e), MapVariables::new, DATA_NAME);
			} else {
				return clientSide;
			}
		}
	}

	public static class SavedDataSyncMessage {
		private final int type;
		private SavedData data;

		public SavedDataSyncMessage(FriendlyByteBuf buffer) {
			this.type = buffer.readInt();
			CompoundTag nbt = buffer.readNbt();
			if (nbt != null) {
				this.data = this.type == 0 ? new MapVariables() : new WorldVariables();
				if (this.data instanceof MapVariables mapVariables)
					mapVariables.read(nbt);
				else if (this.data instanceof WorldVariables worldVariables)
					worldVariables.read(nbt);
			}
		}

		public SavedDataSyncMessage(int type, SavedData data) {
			this.type = type;
			this.data = data;
		}

		public static void buffer(SavedDataSyncMessage message, FriendlyByteBuf buffer) {
			buffer.writeInt(message.type);
			if (message.data != null)
				buffer.writeNbt(message.data.save(new CompoundTag()));
		}

		public static void handler(SavedDataSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				if (!context.getDirection().getReceptionSide().isServer() && message.data != null) {
					if (message.type == 0)
						MapVariables.clientSide = (MapVariables) message.data;
					else
						WorldVariables.clientSide = (WorldVariables) message.data;
				}
			});
			context.setPacketHandled(true);
		}
	}

	public static final Capability<PlayerVariables> PLAYER_VARIABLES_CAPABILITY = CapabilityManager.get(new CapabilityToken<PlayerVariables>() {
	});

	@Mod.EventBusSubscriber
	private static class PlayerVariablesProvider implements ICapabilitySerializable<Tag> {
		@SubscribeEvent
		public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
			if (event.getObject() instanceof Player && !(event.getObject() instanceof FakePlayer))
				event.addCapability(new ResourceLocation("encorecraftmd", "player_variables"), new PlayerVariablesProvider());
		}

		private final PlayerVariables playerVariables = new PlayerVariables();
		private final LazyOptional<PlayerVariables> instance = LazyOptional.of(() -> playerVariables);

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
			return cap == PLAYER_VARIABLES_CAPABILITY ? instance.cast() : LazyOptional.empty();
		}

		@Override
		public Tag serializeNBT() {
			return playerVariables.writeNBT();
		}

		@Override
		public void deserializeNBT(Tag nbt) {
			playerVariables.readNBT(nbt);
		}
	}

	public static class PlayerVariables {
		public double CooperCoin = 0;
		public String CooperCoin_str = "";
		public double death_num = 0.0;
		public String death_num_str = "";
		public String errors = "";
		public double GoldCoin = 0;
		public String GoldCoin_str = "";
		public double IronCoin = 0;
		public String IronCoin_str = "";
		public double LVL = 1.0;
		public String LvLstr = "";
		public double max_hearts = 10.0;
		public String max_hearts_str = "";
		public String name_check_player = "";
		public double NetheriteCoin = 0;
		public String NetheriteCoin_str = "";
		public double Point = 0.0;
		public String Point_str = "";
		public double randomize = 0;
		public double temp_hearts = 0;
		public double upgrade_lvl = 0;
		public double upgrade_lvl_d = 0;
		public String upgrade_lvl_str = "";
		public boolean god = false;
		public String lvl_str = "";
		public String hp_str = "";
		public double AttackNum = 0;
		public double StaminaRecoverNum = 0;
		public double StaminaMaxHPnum = 0;
		public boolean using = true;
		public double ManaNum = 0;
		public double MaxStamina = 300.0;
		public double StaminaRecover = 5.0;
		public double HPMaxNum = 0;
		public boolean isPunch = true;

		public void syncPlayerVariables(Entity entity) {
			if (entity instanceof ServerPlayer serverPlayer)
				EncorecraftmdMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new PlayerVariablesSyncMessage(this));
		}

		public Tag writeNBT() {
			CompoundTag nbt = new CompoundTag();
			nbt.putDouble("CooperCoin", CooperCoin);
			nbt.putString("CooperCoin_str", CooperCoin_str);
			nbt.putDouble("death_num", death_num);
			nbt.putString("death_num_str", death_num_str);
			nbt.putString("errors", errors);
			nbt.putDouble("GoldCoin", GoldCoin);
			nbt.putString("GoldCoin_str", GoldCoin_str);
			nbt.putDouble("IronCoin", IronCoin);
			nbt.putString("IronCoin_str", IronCoin_str);
			nbt.putDouble("LVL", LVL);
			nbt.putString("LvLstr", LvLstr);
			nbt.putDouble("max_hearts", max_hearts);
			nbt.putString("max_hearts_str", max_hearts_str);
			nbt.putString("name_check_player", name_check_player);
			nbt.putDouble("NetheriteCoin", NetheriteCoin);
			nbt.putString("NetheriteCoin_str", NetheriteCoin_str);
			nbt.putDouble("Point", Point);
			nbt.putString("Point_str", Point_str);
			nbt.putDouble("randomize", randomize);
			nbt.putDouble("temp_hearts", temp_hearts);
			nbt.putDouble("upgrade_lvl", upgrade_lvl);
			nbt.putDouble("upgrade_lvl_d", upgrade_lvl_d);
			nbt.putString("upgrade_lvl_str", upgrade_lvl_str);
			nbt.putBoolean("god", god);
			nbt.putString("lvl_str", lvl_str);
			nbt.putString("hp_str", hp_str);
			nbt.putDouble("AttackNum", AttackNum);
			nbt.putDouble("StaminaRecoverNum", StaminaRecoverNum);
			nbt.putDouble("StaminaMaxHPnum", StaminaMaxHPnum);
			nbt.putBoolean("using", using);
			nbt.putDouble("ManaNum", ManaNum);
			nbt.putDouble("MaxStamina", MaxStamina);
			nbt.putDouble("StaminaRecover", StaminaRecover);
			nbt.putDouble("HPMaxNum", HPMaxNum);
			nbt.putBoolean("isPunch", isPunch);
			return nbt;
		}

		public void readNBT(Tag tag) {
			CompoundTag nbt = (CompoundTag) tag;
			CooperCoin = nbt.getDouble("CooperCoin");
			CooperCoin_str = nbt.getString("CooperCoin_str");
			death_num = nbt.getDouble("death_num");
			death_num_str = nbt.getString("death_num_str");
			errors = nbt.getString("errors");
			GoldCoin = nbt.getDouble("GoldCoin");
			GoldCoin_str = nbt.getString("GoldCoin_str");
			IronCoin = nbt.getDouble("IronCoin");
			IronCoin_str = nbt.getString("IronCoin_str");
			LVL = nbt.getDouble("LVL");
			LvLstr = nbt.getString("LvLstr");
			max_hearts = nbt.getDouble("max_hearts");
			max_hearts_str = nbt.getString("max_hearts_str");
			name_check_player = nbt.getString("name_check_player");
			NetheriteCoin = nbt.getDouble("NetheriteCoin");
			NetheriteCoin_str = nbt.getString("NetheriteCoin_str");
			Point = nbt.getDouble("Point");
			Point_str = nbt.getString("Point_str");
			randomize = nbt.getDouble("randomize");
			temp_hearts = nbt.getDouble("temp_hearts");
			upgrade_lvl = nbt.getDouble("upgrade_lvl");
			upgrade_lvl_d = nbt.getDouble("upgrade_lvl_d");
			upgrade_lvl_str = nbt.getString("upgrade_lvl_str");
			god = nbt.getBoolean("god");
			lvl_str = nbt.getString("lvl_str");
			hp_str = nbt.getString("hp_str");
			AttackNum = nbt.getDouble("AttackNum");
			StaminaRecoverNum = nbt.getDouble("StaminaRecoverNum");
			StaminaMaxHPnum = nbt.getDouble("StaminaMaxHPnum");
			using = nbt.getBoolean("using");
			ManaNum = nbt.getDouble("ManaNum");
			MaxStamina = nbt.getDouble("MaxStamina");
			StaminaRecover = nbt.getDouble("StaminaRecover");
			HPMaxNum = nbt.getDouble("HPMaxNum");
			isPunch = nbt.getBoolean("isPunch");
		}
	}

	public static class PlayerVariablesSyncMessage {
		private final PlayerVariables data;

		public PlayerVariablesSyncMessage(FriendlyByteBuf buffer) {
			this.data = new PlayerVariables();
			this.data.readNBT(buffer.readNbt());
		}

		public PlayerVariablesSyncMessage(PlayerVariables data) {
			this.data = data;
		}

		public static void buffer(PlayerVariablesSyncMessage message, FriendlyByteBuf buffer) {
			buffer.writeNbt((CompoundTag) message.data.writeNBT());
		}

		public static void handler(PlayerVariablesSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				if (!context.getDirection().getReceptionSide().isServer()) {
					PlayerVariables variables = ((PlayerVariables) Minecraft.getInstance().player.getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
					variables.CooperCoin = message.data.CooperCoin;
					variables.CooperCoin_str = message.data.CooperCoin_str;
					variables.death_num = message.data.death_num;
					variables.death_num_str = message.data.death_num_str;
					variables.errors = message.data.errors;
					variables.GoldCoin = message.data.GoldCoin;
					variables.GoldCoin_str = message.data.GoldCoin_str;
					variables.IronCoin = message.data.IronCoin;
					variables.IronCoin_str = message.data.IronCoin_str;
					variables.LVL = message.data.LVL;
					variables.LvLstr = message.data.LvLstr;
					variables.max_hearts = message.data.max_hearts;
					variables.max_hearts_str = message.data.max_hearts_str;
					variables.name_check_player = message.data.name_check_player;
					variables.NetheriteCoin = message.data.NetheriteCoin;
					variables.NetheriteCoin_str = message.data.NetheriteCoin_str;
					variables.Point = message.data.Point;
					variables.Point_str = message.data.Point_str;
					variables.randomize = message.data.randomize;
					variables.temp_hearts = message.data.temp_hearts;
					variables.upgrade_lvl = message.data.upgrade_lvl;
					variables.upgrade_lvl_d = message.data.upgrade_lvl_d;
					variables.upgrade_lvl_str = message.data.upgrade_lvl_str;
					variables.god = message.data.god;
					variables.lvl_str = message.data.lvl_str;
					variables.hp_str = message.data.hp_str;
					variables.AttackNum = message.data.AttackNum;
					variables.StaminaRecoverNum = message.data.StaminaRecoverNum;
					variables.StaminaMaxHPnum = message.data.StaminaMaxHPnum;
					variables.using = message.data.using;
					variables.ManaNum = message.data.ManaNum;
					variables.MaxStamina = message.data.MaxStamina;
					variables.StaminaRecover = message.data.StaminaRecover;
					variables.HPMaxNum = message.data.HPMaxNum;
					variables.isPunch = message.data.isPunch;
				}
			});
			context.setPacketHandled(true);
		}
	}
}
