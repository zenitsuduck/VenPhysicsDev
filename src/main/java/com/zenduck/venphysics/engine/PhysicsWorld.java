package com.zenduck.venphysics.engine;

import com.zenduck.venphysics.bubble.Bubble;
import com.zenduck.venphysics.bubble.BubbleSimulator;
import com.zenduck.venphysics.fluid.FluidGrid;
import com.zenduck.venphysics.fluid.FluidSimulator;

import java.util.ArrayList;
import java.util.List;

/** Minecraft-independent simulation container. Coordinates are grid-cell units. */
public final class PhysicsWorld {
    private final FluidGrid fluids;
    private final List<Bubble> bubbles = new ArrayList<>();
    private final FluidSimulator fluidSimulator = new FluidSimulator();
    private final BubbleSimulator bubbleSimulator = new BubbleSimulator();
    private long tick;

    public PhysicsWorld(int width, int height, int depth) {
        fluids = new FluidGrid(width, height, depth);
    }

    public FluidGrid fluids() { return fluids; }
    public List<Bubble> bubbles() { return List.copyOf(bubbles); }
    public long tickCount() { return tick; }
    public void addBubble(Bubble bubble) { bubbles.add(bubble); }

    public void step() {
        fluidSimulator.step(fluids);
        bubbleSimulator.step(bubbles, fluids);
        tick++;
    }
}
