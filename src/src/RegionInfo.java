public class RegionInfo {

    private String regionName;
    private int nx;
    private int ny;

    public RegionInfo(
            String regionName,
            int nx,
            int ny) {
        this.regionName = regionName;
        this.nx = nx;
        this.ny = ny;
    }

    public String getRegionName() {
        return regionName;
    }

    public int getNx() {
        return nx;
    }

    public int getNy() {
        return ny;
    }

    @Override
    public String toString() {
        return regionName;
    }
}