package me.remag501.reputation.manager;

import org.bukkit.Sound;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SoundConfigTest {

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void constantStyleNamesResolve() {
        assertEquals(Sound.ENTITY_PLAYER_LEVELUP, ReputationManager.findSound("ENTITY_PLAYER_LEVELUP"));
        // note_block contains an underscore, so the old "_" -> "." replacement broke this one
        assertEquals(Sound.BLOCK_NOTE_BLOCK_PLING, ReputationManager.findSound("BLOCK_NOTE_BLOCK_PLING"));
    }

    @Test
    void registryKeysResolve() {
        assertEquals(Sound.ENTITY_VILLAGER_NO, ReputationManager.findSound("entity.villager.no"));
        assertEquals(Sound.BLOCK_NOTE_BLOCK_PLING, ReputationManager.findSound("minecraft:block.note_block.pling"));
    }

    @Test
    void unknownOrMalformedNamesReturnNull() {
        assertNull(ReputationManager.findSound("NOT_A_SOUND"));
        assertNull(ReputationManager.findSound("Bad Name!"));
    }
}
