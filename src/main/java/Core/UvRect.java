package Core;

public class UvRect {

    private final float uMin;
    private final float vMin;
    private final float uMax;
    private final float vMax;

    public UvRect(float uMin, float vMin, float uMax, float vMax){
        this.uMin = uMin;
        this.uMax = uMax;
        this.vMin = vMin;
        this.vMax = vMax;
    }

    public float getUMin(){
        return uMin;
    }

    public float getVMin(){
        return vMin;
    }
    
    public float getUMax(){
        return uMax;
    }
    
    public float getVMax(){
        return vMax;
    }
    

    
}
