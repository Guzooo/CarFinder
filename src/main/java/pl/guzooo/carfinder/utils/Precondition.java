package pl.guzooo.carfinder.utils;

public final class Precondition {

    private Precondition(){

    }

    public static void checkArguments(boolean expected, String msg){
        if(!expected){
            throw new IllegalArgumentException(msg);
        }
    }

    public static void checkState(boolean expected, String msg){
        if(!expected){
            throw new IllegalStateException(msg);
        }
    }
}
