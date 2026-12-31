package org.lts.storagefinder;

import java.lang.ref.WeakReference;
import java.util.Objects;

/**
 * Keep permission to read/write a named remote world independent of notification cadence.
 * A transport can outlive a logical world (including proxy respawn/reconfiguration packets).
 * Never infer world identity from the connection, dimension key or the current client level.
 */
final class WorldScopeSession {
    private WeakReference<Object> transport = new WeakReference<>(null);
    private WeakReference<Object> selectedListener = new WeakReference<>(null);
    private String selectedSuffix;
    private boolean automaticNoticeShown;
    private boolean actionNoticeShown;

    private boolean enter(Object currentTransport) {
        if (currentTransport == null) return false;
        if (transport.get() != currentTransport) {
            transport = new WeakReference<>(currentTransport);
            selectedListener.clear();
            selectedSuffix = null;
            automaticNoticeShown = false;
            actionNoticeShown = false;
        }
        return true;
    }

    // Every remote world boundary invalidates selection, including same-socket respawns.
    synchronized void transition(Object currentTransport) {
        enter(currentTransport);
        invalidateSelection();
    }

    // Transient missing levels do not establish a new transport or re-arm chat notices.
    synchronized void suspend() {
        invalidateSelection();
    }

    private void invalidateSelection() {
        if (selectedSuffix != null) {
            selectedSuffix = null;
            selectedListener.clear();
            actionNoticeShown = false;
        }
    }

    synchronized String suffix(Object currentTransport, Object currentListener) {
        if (!enter(currentTransport) || currentListener == null) return null;
        if (selectedSuffix != null && selectedListener.get() != currentListener) {
            invalidateSelection();
        }
        return selectedSuffix;
    }

    synchronized void select(Object currentTransport, Object currentListener, String suffix) {
        if (!enter(currentTransport) || currentListener == null) return;
        selectedListener = new WeakReference<>(currentListener);
        selectedSuffix = Objects.requireNonNull(suffix);
        // A deliberate selection before the first tick is enough; do not later prompt passively.
        automaticNoticeShown = true;
        actionNoticeShown = false;
    }

    synchronized boolean automaticNotice(Object currentTransport, Object currentListener) {
        if (currentTransport == null || currentListener == null
                || suffix(currentTransport, currentListener) != null || automaticNoticeShown) return false;
        automaticNoticeShown = true;
        return true;
    }

    synchronized boolean actionNotice(Object currentTransport, Object currentListener) {
        if (currentTransport == null || currentListener == null
                || suffix(currentTransport, currentListener) != null || actionNoticeShown) return false;
        actionNoticeShown = true;
        return true;
    }
}
