package com.zenduck.venphysics.fluid;

/** Small dense grid for the first prototype. Amount is measured in units [0..1000]. */
public final class FluidGrid {
    public static final int MAX_AMOUNT = 1000;
    private final int width, height, depth;
    private final int[][][] amount;
    private final boolean[][][] solid;

    public FluidGrid(int width, int height, int depth) {
        if (width < 1 || height < 1 || depth < 1) throw new IllegalArgumentException("Grid dimensions must be positive");
        this.width = width; this.height = height; this.depth = depth;
        amount = new int[width][height][depth];
        solid = new boolean[width][height][depth];
    }
    public int width() { return width; }
    public int height() { return height; }
    public int depth() { return depth; }
    public boolean inBounds(int x, int y, int z) { return x >= 0 && y >= 0 && z >= 0 && x < width && y < height && z < depth; }
    public int get(int x, int y, int z) { return inBounds(x,y,z) ? amount[x][y][z] : 0; }
    public void set(int x, int y, int z, int value) {
        check(x,y,z);
        if (value < 0 || value > MAX_AMOUNT) throw new IllegalArgumentException("Fluid amount outside [0..1000]");
        if (solid[x][y][z] && value != 0) throw new IllegalStateException("Cannot put fluid in a solid cell");
        amount[x][y][z] = value;
    }
    public boolean isSolid(int x, int y, int z) { return !inBounds(x,y,z) || solid[x][y][z]; }
    public void setSolid(int x, int y, int z, boolean value) {
        check(x,y,z); solid[x][y][z] = value; if (value) amount[x][y][z] = 0;
    }
    private void check(int x,int y,int z) { if (!inBounds(x,y,z)) throw new IndexOutOfBoundsException("Cell outside grid"); }
    public long totalAmount() {
        long total = 0;
        for (int x=0;x<width;x++) for (int y=0;y<height;y++) for (int z=0;z<depth;z++) total += amount[x][y][z];
        return total;
    }
}
