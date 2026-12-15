package com.zenduck.venphysics.fluid;

/** Deterministic conservative cellular-fluid prototype: gravity first, then lateral equalization. */
public final class FluidSimulator {
    private static final int DOWN_RATE = 500;
    private static final int SIDE_RATE = 125;

    public void step(FluidGrid grid) {
        int w=grid.width(), h=grid.height(), d=grid.depth();
        int[][][] delta = new int[w][h][d];
        // Downward transfers are computed from the old state and applied together.
        for (int y=1;y<h;y++) for (int x=0;x<w;x++) for (int z=0;z<d;z++) {
            if (grid.isSolid(x,y,z) || grid.isSolid(x,y-1,z)) continue;
            int source = grid.get(x,y,z), target = grid.get(x,y-1,z);
            int move = Math.min(source, Math.min(DOWN_RATE, FluidGrid.MAX_AMOUNT-target));
            if (move>0) { delta[x][y][z]-=move; delta[x][y-1][z]+=move; }
        }
        apply(grid, delta);
        delta = new int[w][h][d];
        int[][][] outgoing = new int[w][h][d];
        int[][][] incoming = new int[w][h][d];
        // Sideways flow only when a cell has more fluid than its neighbour.
        // Separate budgets prevent multiple neighbours from overfilling/emptying a cell.
        for (int x=0;x<w;x++) for (int y=0;y<h;y++) for (int z=0;z<d;z++) {
            if (grid.isSolid(x,y,z)) continue;
            if (x+1<w) transferSide(grid,delta,outgoing,incoming,x,y,z,x+1,y,z);
            if (z+1<d) transferSide(grid,delta,outgoing,incoming,x,y,z,x,y,z+1);
        }
        apply(grid,delta);
    }

    private void transferSide(FluidGrid g,int[][][] delta,int[][][] outgoing,int[][][] incoming,
                              int ax,int ay,int az,int bx,int by,int bz) {
        if (g.isSolid(bx,by,bz)) return;
        int diff = g.get(ax,ay,az)-g.get(bx,by,bz);
        if (Math.abs(diff)<2) return;
        int sx=ax, sy=ay, sz=az, tx=bx, ty=by, tz=bz;
        if (diff<0) { sx=bx; sy=by; sz=bz; tx=ax; ty=ay; tz=az; }
        int sourceAvailable=g.get(sx,sy,sz)-outgoing[sx][sy][sz];
        int targetSpace=FluidGrid.MAX_AMOUNT-g.get(tx,ty,tz)-incoming[tx][ty][tz];
        int move=Math.min(Math.abs(diff)/2, Math.min(SIDE_RATE, Math.min(sourceAvailable,targetSpace)));
        if (move<=0) return;
        outgoing[sx][sy][sz]+=move;
        incoming[tx][ty][tz]+=move;
        delta[sx][sy][sz]-=move;
        delta[tx][ty][tz]+=move;
    }
    private void apply(FluidGrid g,int[][][] d) {
        for (int x=0;x<g.width();x++) for (int y=0;y<g.height();y++) for (int z=0;z<g.depth();z++) {
            int next=g.get(x,y,z)+d[x][y][z];
            if (next<0 || next>FluidGrid.MAX_AMOUNT) throw new IllegalStateException("Fluid solver violated cell capacity");
            g.set(x,y,z,next);
        }
    }
}
