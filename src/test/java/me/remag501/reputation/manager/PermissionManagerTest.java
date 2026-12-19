package me.remag501.reputation.manager;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PermissionManagerTest {

    private ServerMock server;
    private YamlConfiguration config;
    private YamlConfiguration data;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        config = new YamlConfiguration();
        config.set("traders", List.of("amy"));
        config.set("permissions.amy", List.of(Map.of("permission", "trader.buy.sword", "min", 10)));
        data = new YamlConfiguration();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void invalidEntriesAreSkippedInsteadOfFailingTheLoad() {
        config.set("permissions.amy", List.of(
                Map.of("permission", "trader.buy.sword"),              // missing min
                Map.of("permission", "trader.sell.armor", "min", "ten"), // not a number
                Map.of("min", 5),                                        // missing permission
                Map.of("permission", "trader.buy.potion", "min", 5)));
        PermissionManager permissions = new PermissionManager(MockBukkit.createMockPlugin(), config);
        PlayerMock player = server.addPlayer();

        permissions.applyPermissions(player, "amy", 5);

        assertTrue(player.hasPermission("trader.buy.potion"));
        assertFalse(player.hasPermission("trader.sell.armor"));
    }
}
