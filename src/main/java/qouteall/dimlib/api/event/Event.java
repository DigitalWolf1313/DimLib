package qouteall.dimlib.api.event;

import net.minecraft.resources.ResourceLocation;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * An event that does not depend on any mod loader.
 * It mirrors the parts of Fabric's event API that DimLib users need.
 */
public final class Event<T> {
    public static final ResourceLocation DEFAULT_PHASE = ResourceLocation.parse("dimlib:default");
    
    private static final class Phase<T> {
        final ResourceLocation id;
        final List<T> listeners = new ArrayList<>();
        final List<Phase<T>> successors = new ArrayList<>();
        
        Phase(ResourceLocation id) {
            this.id = id;
        }
    }
    
    private final Class<? super T> type;
    private final Function<T[], T> invokerFactory;
    private final Object lock = new Object();
    
    // Phases stay in creation order, which decides the order of phases that have no constraint between them.
    private final Map<ResourceLocation, Phase<T>> phases = new LinkedHashMap<>();
    
    private volatile T invoker;
    
    Event(Class<? super T> type, Function<T[], T> invokerFactory) {
        this.type = type;
        this.invokerFactory = invokerFactory;
        this.phases.put(DEFAULT_PHASE, new Phase<>(DEFAULT_PHASE));
        rebuildInvoker();
    }
    
    public T invoker() {
        return invoker;
    }
    
    public void register(T listener) {
        register(DEFAULT_PHASE, listener);
    }
    
    public void register(ResourceLocation phaseId, T listener) {
        Objects.requireNonNull(phaseId, "phaseId");
        Objects.requireNonNull(listener, "listener");
        
        synchronized (lock) {
            getOrCreatePhase(phaseId).listeners.add(listener);
            rebuildInvoker();
        }
    }
    
    /**
     * Makes the listeners of the first phase run before the listeners of the second phase.
     * Throws when the ordering creates a cycle.
     */
    public void addPhaseOrdering(ResourceLocation first, ResourceLocation second) {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
        if (first.equals(second)) {
            throw new IllegalArgumentException("Cannot order a phase before itself: " + first);
        }
        
        synchronized (lock) {
            Phase<T> firstPhase = getOrCreatePhase(first);
            Phase<T> secondPhase = getOrCreatePhase(second);
            if (firstPhase.successors.contains(secondPhase)) {
                return;
            }
            
            firstPhase.successors.add(secondPhase);
            try {
                rebuildInvoker();
            }
            catch (RuntimeException e) {
                firstPhase.successors.remove(secondPhase);
                throw e;
            }
        }
    }
    
    private Phase<T> getOrCreatePhase(ResourceLocation id) {
        return phases.computeIfAbsent(id, Phase::new);
    }
    
    // Sorts the phases topologically with Kahn's algorithm and flattens their listeners.
    private void rebuildInvoker() {
        Map<Phase<T>, Integer> pendingPredecessors = new HashMap<>();
        for (Phase<T> phase : phases.values()) {
            pendingPredecessors.put(phase, 0);
        }
        for (Phase<T> phase : phases.values()) {
            for (Phase<T> successor : phase.successors) {
                pendingPredecessors.merge(successor, 1, Integer::sum);
            }
        }
        
        List<Phase<T>> remaining = new ArrayList<>(phases.values());
        List<T> ordered = new ArrayList<>();
        while (!remaining.isEmpty()) {
            Phase<T> next = null;
            for (Phase<T> candidate : remaining) {
                if (pendingPredecessors.get(candidate) == 0) {
                    next = candidate;
                    break;
                }
            }
            if (next == null) {
                throw new IllegalStateException("Phase ordering has a cycle in event " + type.getName());
            }
            
            remaining.remove(next);
            ordered.addAll(next.listeners);
            for (Phase<T> successor : next.successors) {
                pendingPredecessors.merge(successor, -1, Integer::sum);
            }
        }
        
        invoker = invokerFactory.apply(ordered.toArray(newArray(ordered.size())));
    }
    
    @SuppressWarnings("unchecked")
    private T[] newArray(int length) {
        return (T[]) Array.newInstance(type, length);
    }
}
