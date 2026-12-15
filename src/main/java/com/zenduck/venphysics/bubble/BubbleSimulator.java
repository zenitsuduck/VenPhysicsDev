package com.zenduck.venphysics.bubble;

import com.zenduck.venphysics.fluid.FluidGrid;
import java.util.Iterator;
import java.util.List;

/** First-pass buoyancy model; collision response will be refined during Minecraft integration. */
public final class BubbleSimulator {
    private static final double BUOYANCY = 0.035;
    private static final double DRAG = 0.92;
    private static final double MAX_SPEED = 0.18;

    public void step(List<Bubble> bubbles, FluidGrid fluid) {
        Iterator<Bubble> it=bubbles.iterator();
        while(it.hasNext()) {
            Bubble b=it.next();
            int cx=(int)Math.floor(b.x()), cy=(int)Math.floor(b.y()), cz=(int)Math.floor(b.z());
            if (!fluid.inBounds(cx,cy,cz) || fluid.get(cx,cy,cz)<=0) { b.pop(); it.remove(); continue; }
            double vx=b.vx()*DRAG, vy=Math.min(MAX_SPEED,b.vy()+BUOYANCY), vz=b.vz()*DRAG;
            double nx=b.x()+vx, ny=b.y()+vy, nz=b.z()+vz;
            int tx=(int)Math.floor(nx), ty=(int)Math.floor(ny), tz=(int)Math.floor(nz);
            if (!fluid.inBounds(tx,ty,tz) || fluid.isSolid(tx,ty,tz)) {
                // A blocked upward path currently makes the bubble wait; detailed collisions are later.
                vy=0; ny=b.y();
            } else if (fluid.get(tx,ty,tz)==0) {
                b.pop(); it.remove(); continue;
            }
            b.velocity(vx,vy,vz); b.move(vx,ny-b.y(),vz);
        }
    }
}
