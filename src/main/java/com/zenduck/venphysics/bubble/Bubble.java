package com.zenduck.venphysics.bubble;

/** A simple spherical bubble. Position and velocity use grid-cell units. */
public final class Bubble {
    private double x,y,z,vx,vy,vz;
    private final double radius;
    private boolean alive = true;
    public Bubble(double x,double y,double z,double radius) {
        if (!(radius>0) || !Double.isFinite(radius)) throw new IllegalArgumentException("Radius must be positive and finite");
        this.x=x; this.y=y; this.z=z; this.radius=radius;
    }
    public double x(){return x;} public double y(){return y;} public double z(){return z;}
    public double vx(){return vx;} public double vy(){return vy;} public double vz(){return vz;}
    public double radius(){return radius;} public boolean alive(){return alive;}
    void move(double dx,double dy,double dz){x+=dx;y+=dy;z+=dz;}
    void velocity(double x,double y,double z){vx=x;vy=y;vz=z;}
    void pop(){alive=false;}
}
