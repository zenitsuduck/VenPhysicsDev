package com.zenduck.venphysics;

import com.zenduck.venphysics.engine.PhysicsWorld;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PhysicsWorldTest {
    @Test void tickAdvances() { PhysicsWorld world=new PhysicsWorld(4,4,4); world.step(); assertEquals(1,world.tickCount()); }
}
