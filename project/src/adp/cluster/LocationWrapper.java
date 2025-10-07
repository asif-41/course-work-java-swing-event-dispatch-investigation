package adp.cluster;

import java.awt.Point;

import org.apache.commons.math4.legacy.ml.clustering.Clusterable;

public class LocationWrapper implements Clusterable {

  private final double[] point;
  
  public LocationWrapper(Point point) {
    this.point = new double[] { point.x, point.y };
  }
  
  @Override
  public double[] getPoint() {
    return this.point;
  }
  
}