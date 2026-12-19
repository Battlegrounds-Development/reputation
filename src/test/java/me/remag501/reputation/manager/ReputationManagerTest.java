package me.remag501.reputation.manager;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReputationManagerTest {

    private ServerMock server;
    private YamlConfiguration config;
    private YamlConfiguration data;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        config = new YamlConfiguration();
        config.set("traders", List.of("amy", "brick"));
        data = new YamlConfiguration();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private ReputationManager manager() {
        return new ReputationManager(new DealerManager(config),
                new PermissionManager(MockBukkit.createMockPlugin(), config), data, config);
    }

    @Test
    void dataForDealersMissingFromConfigSurvivesAChange() {
        Player player = server.addPlayer();
        String path = "reputation." + player.getUniqueId();
        data.set(path + ".amy", 5);
        data.set(path + ".jake", 40); // jake was removed from traders

        manager().addReputation(player, "amy", 3);

        assertEquals(8, data.getInt(path + ".amy"));
        assertEquals(40, data.getInt(path + ".jake"));
    }

    @Test
    void removedDealerComesBackWithItsReputation() {
        Player player = server.addPlayer();
        data.set("reputation." + player.getUniqueId() + ".jake", 40);
        ReputationManager manager = manager();
        manager.addReputation(player, "amy", 1);

        config.set("traders", List.of("amy", "brick", "jake"));
        DealerManager dealers = new DealerManager(config);
        ReputationManager reloaded = new ReputationManager(dealers,
                new PermissionManager(MockBukkit.createMockPlugin(), config), data, config);

        assertEquals(40, reloaded.getReputation(player, "jake"));
    }

    @Test
    void changesMarkDataDirtyOnce() {
        Player player = server.addPlayer();
        ReputationManager manager = manager();
        assertFalse(manager.consumeDirty());

        manager.setReputation(player, "brick", 2);

        assertTrue(manager.consumeDirty());
        assertFalse(manager.consumeDirty());
    }
}
