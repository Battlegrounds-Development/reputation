package me.remag501.reputation.command;

import me.remag501.reputation.manager.DealerManager;
import me.remag501.reputation.manager.PermissionManager;
import me.remag501.reputation.manager.ReputationManager;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReputationCommandTest {

    private ServerMock server;
    private ReputationManager reputation;
    private ReputationCommand command;
    private PlayerMock target;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        YamlConfiguration config = new YamlConfiguration();
        config.set("traders", List.of("amy"));
        config.set("conversion.buy-rate", 0.5);
        reputation = new ReputationManager(new DealerManager(config),
                new PermissionManager(MockBukkit.createMockPlugin(), config), new YamlConfiguration(), config);
        command = new ReputationCommand(null, reputation);
        target = server.addPlayer("Target");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void run(org.bukkit.command.CommandSender sender, String... args) {
        command.onCommand(sender, null, "reputation", args);
    }

    @Test
    void playersWithoutPermissionCannotChangeReputation() {
        PlayerMock player = server.addPlayer("Cheater");

        run(player, "set", "Target", "amy", "999");

        assertEquals(0, reputation.getReputation(target, "amy"));
    }

    @Test
    void consoleCanSetReputation() {
        run(server.getConsoleSender(), "set", "Target", "amy", "7");

        assertEquals(7, reputation.getReputation(target, "amy"));
    }

    @Test
    void negativeAmountsAreRejected() {
        run(server.getConsoleSender(), "set", "Target", "amy", "5");
        run(server.getConsoleSender(), "add", "Target", "amy", "-3");
        run(server.getConsoleSender(), "set", "Target", "amy", "-1");
        run(server.getConsoleSender(), "tradebuy", "Target", "amy", "-100");

        assertEquals(5, reputation.getReputation(target, "amy"));
    }

    @Test
    void nonFiniteTradeAmountsAreRejected() {
        run(server.getConsoleSender(), "tradebuy", "Target", "amy", "Infinity");
        run(server.getConsoleSender(), "tradebuy", "Target", "amy", "NaN");

        assertEquals(0, reputation.getReputation(target, "amy"));
    }

    @Test
    void tradeConvertsCurrencyAtTheBuyRate() {
        run(server.getConsoleSender(), "tradebuy", "Target", "amy", "9");

        assertEquals(4, reputation.getReputation(target, "amy"));
    }

    @Test
    void addingSaturatesInsteadOfOverflowing() {
        run(server.getConsoleSender(), "set", "Target", "amy", String.valueOf(Integer.MAX_VALUE));
        run(server.getConsoleSender(), "add", "Target", "amy", "10");

        assertEquals(Integer.MAX_VALUE, reputation.getReputation(target, "amy"));
    }
}
