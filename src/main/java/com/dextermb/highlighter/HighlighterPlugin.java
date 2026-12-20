package com.dextermb.highlighter;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.util.GameEventManager;

@Slf4j
@PluginDescriptor(
	name = "Highlighter"
)
public class HighlighterPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private HighlighterConfig config;

	@Inject
	private EventBus eventBus;

	@Inject
	private GameEventManager gameEventManager;

	@Inject
	private GroundItemProbe groundItemProbe;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Highlighter started!");
		eventBus.register(groundItemProbe);
		gameEventManager.simulateGameEvents(groundItemProbe);
	}

	@Override
	protected void shutDown() throws Exception
	{
		eventBus.unregister(groundItemProbe);
		log.debug("Highlighter stopped!");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Highlighter says " + config.greeting(), null);
		}
	}

	@Provides
	HighlighterConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(HighlighterConfig.class);
	}
}
