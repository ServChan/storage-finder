package org.lts.storagefinder;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldScopeSessionTest {
    @Test void repeatedRespawnAndSpectatorTransitionsDoNotRepeatAutomaticChat() {
        var scope = new WorldScopeSession();
        Object transport = new Object();
        Object listener = new Object();
        scope.transition(transport);
        assertTrue(scope.automaticNotice(transport, listener));
        for (int i = 0; i < 20; i++) {
            scope.transition(transport);
            assertFalse(scope.automaticNotice(transport, listener));
            assertNull(scope.suffix(transport, listener));
        }
    }

    @Test void selectionIsInvalidatedOnSameTransportButPromptWaitsForDeliberateUse() {
        var scope = new WorldScopeSession();
        Object transport = new Object();
        Object listener = new Object();
        scope.select(transport, listener, "|world:alpha");
        assertEquals("|world:alpha", scope.suffix(transport, listener));
        scope.transition(transport);
        assertNull(scope.suffix(transport, listener));
        assertFalse(scope.automaticNotice(transport, listener));
        assertTrue(scope.actionNotice(transport, listener));
        assertFalse(scope.actionNotice(transport, listener));
        scope.transition(transport);
        assertFalse(scope.actionNotice(transport, listener));
        scope.select(transport, listener, "|world:beta");
        assertEquals("|world:beta", scope.suffix(transport, listener));
        scope.transition(transport);
        assertTrue(scope.actionNotice(transport, listener));
    }

    @Test void aNewConnectionRestoresPromptAndCannotReuseOldSelection() {
        var scope = new WorldScopeSession();
        Object former = new Object();
        Object listener = new Object();
        scope.select(former, listener, "|world:alpha");
        Object replacement = new Object();
        scope.transition(replacement);
        assertNull(scope.suffix(replacement, listener));
        assertTrue(scope.automaticNotice(replacement, listener));
        assertFalse(scope.automaticNotice(replacement, listener));
    }

    @Test void proxyReconfigurationWithNewListenerCannotRetainWorld() {
        var scope = new WorldScopeSession();
        Object transport = new Object();
        Object first = new Object();
        scope.select(transport, first, "|world:alpha");
        Object second = new Object();
        assertNull(scope.suffix(transport, second));
        assertFalse(scope.automaticNotice(transport, second));
        assertTrue(scope.actionNotice(transport, second));
    }

    @Test void transientMissingLevelDoesNotRearmAutomaticOrExistingActionNotice() {
        var scope = new WorldScopeSession();
        Object transport = new Object();
        Object listener = new Object();
        assertTrue(scope.automaticNotice(transport, listener));
        assertTrue(scope.actionNotice(transport, listener));
        scope.suspend();
        assertFalse(scope.automaticNotice(null, null));
        assertFalse(scope.automaticNotice(transport, listener));
        assertFalse(scope.actionNotice(transport, listener));
    }

    @Test void transientMissingLevelInvalidatesSelectedWorldWithoutRearmingChat() {
        var scope = new WorldScopeSession();
        Object transport = new Object();
        Object listener = new Object();
        scope.select(transport, listener, "|world:alpha");
        scope.suspend();
        assertNull(scope.suffix(transport, listener));
        assertFalse(scope.automaticNotice(transport, listener));
        assertTrue(scope.actionNotice(transport, listener));
    }

    @Test void explicitLegacySelectionIsPresentEvenWithEmptySuffix() {
        var scope = new WorldScopeSession();
        Object transport = new Object();
        Object listener = new Object();
        scope.select(transport, listener, "");
        assertEquals("", scope.suffix(transport, listener));
        assertFalse(scope.actionNotice(transport, listener));
        scope.transition(transport);
        assertNull(scope.suffix(transport, listener));
        assertTrue(scope.actionNotice(transport, listener));
    }
}
