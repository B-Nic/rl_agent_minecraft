package com.ai_player;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.WeatherData;
import net.minecraft.world.level.storage.LevelData;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ai_player.world.TrainingArena;


public class AiPlayer implements ModInitializer {
	public static final String MOD_ID = "ai-player";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(this::prepareDummyWorld);
		LOGGER.info("Hello Fabric world!");
	}

	private void prepareDummyWorld(MinecraftServer server) {
		if (!server.getWorldData().getLevelName().equals("TrainingWorld")) return;

		Holder<WorldClock> overworldClock = server.registryAccess()
        .lookupOrThrow(Registries.WORLD_CLOCK)
        .getOrThrow(WorldClocks.OVERWORLD);
		
		ServerClockManager clock = server.clockManager();
		clock.setTotalTicks(overworldClock, 6000L);
		clock.setPaused(overworldClock, true);
		
		TickRateManager worldTickRate = server.tickRateManager(); 
		worldTickRate.setTickRate(1000);

		WeatherData weather = server.getWeatherData();
		weather.setRaining(false);
		weather.setThundering(false);

		GameRules rules = server.getGameRules();
		rules.set(GameRules.ADVANCE_TIME, false, server);
		rules.set(GameRules.ADVANCE_WEATHER, false, server);
		rules.set(GameRules.PLAYER_MOVEMENT_CHECK, false, server);
		rules.set(GameRules.SPAWN_MOBS, false, server);
		rules.set(GameRules.SPAWN_PHANTOMS, false, server);
		rules.set(GameRules.SPAWN_PATROLS, false, server);
		rules.set(GameRules.SPAWN_WANDERING_TRADERS, false, server);

		BlockPos center = new BlockPos(0, -60, 0);
		ServerLevel overworld = server.overworld();
		overworld.setRespawnData(LevelData.RespawnData.of(overworld.dimension(), center, 0, 0));
		TrainingArena.buildArena(overworld, center, 10);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
