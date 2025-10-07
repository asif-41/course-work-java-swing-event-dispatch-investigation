package adp.cluster;

import java.util.List;

import org.apache.commons.math4.legacy.ml.clustering.Cluster;

public class ClusterData {
  
  private List<LocationWrapper> inputs;
  private List<Cluster<LocationWrapper>> results;
  
  public synchronized void setInputs(final List<LocationWrapper> inputs) {
    this.inputs = inputs;
  }

  public synchronized void setResults(final List<Cluster<LocationWrapper>> results) {
    this.results = results;
  }

  public synchronized List<LocationWrapper> getInputs() {
    return this.inputs;
  }
  
  public synchronized List<Cluster<LocationWrapper>> getResults() {
    return this.results;
  }
  
  public synchronized int percentageClustered() {
    int count = 0;
    for(Cluster<LocationWrapper> cluster : this.results) {
      count += cluster.getPoints().size();
    }
    return (100 * count) / this.inputs.size();
  }
}
