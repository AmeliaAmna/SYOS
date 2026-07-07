package syos.model;

public class NullItem extends Item {
    
    private static final NullItem INSTANCE = new NullItem();
    
    private NullItem() {
        super("N/A", "Unknown Item", 0.0);
    }
    
    public static NullItem getInstance() {
        return INSTANCE;
    }
    
    public boolean isNull() {
        return true;
    }
}