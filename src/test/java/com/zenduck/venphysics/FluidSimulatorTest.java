package com.zenduck.venphysics;

import com.zenduck.venphysics.fluid.FluidGrid;
import com.zenduck.venphysics.fluid.FluidSimulator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FluidSimulatorTest {
    @Test void downwardFlowConservesVolume() {
        FluidGrid grid=new FluidGrid(3,4,3); grid.set(1,3,1,1000);
        long before=grid.totalAmount(); new FluidSimulator().step(grid);
        assertEquals(before,grid.totalAmount());

        // The fluid may spread sideways during the same tick, so check the
        // whole layer below the source rather than one particular cell.
        long lowerLayerAmount = 0;
        for (int x = 0; x < grid.width(); x++) {
            for (int z = 0; z < grid.depth(); z++) {
                lowerLayerAmount += grid.get(x, 2, z);
            }
        }
        assertEquals(500, lowerLayerAmount,
                "Expected 500 units to move down one layer during this tick");
    }
    @Test void solidCellBlocksFlow() {
        FluidGrid grid=new FluidGrid(1,3,1); grid.setSolid(0,1,0,true); grid.set(0,2,0,700);
        new FluidSimulator().step(grid);
        assertEquals(700,grid.get(0,2,0));
        assertEquals(0,grid.get(0,0,0));
    }
}
