package adp.cluster;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import org.apache.commons.math4.legacy.ml.clustering.Cluster;
import org.apache.commons.math4.legacy.ml.clustering.DBSCANClusterer;

public class ClustererCompleted extends JFrame implements Runnable {

  private final ImagePanel imagePanel = new ImagePanel();
  private BufferedImage image; 
  private final JLabel infoLabel = new JLabel();

  public ClustererCompleted(final int width, final int height) {
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);    
    this.imagePanel.setImage(this.image);

    final JPanel buttonPanel = new JPanel();
    final JButton startButton = new JButton("Start");
    final JButton stopButton = new JButton("Stop");
    
    buttonPanel.add(startButton);
    buttonPanel.add(stopButton);
    
    final JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.add(this.infoLabel, BorderLayout.NORTH);
    mainPanel.add(this.imagePanel, BorderLayout.CENTER);
    mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    
    add(mainPanel);

    startButton.addActionListener((ev)->start());
    stopButton.addActionListener((ev)->stop());
    
    pack();
    setVisible(true);
  }

  private void start() {
    this.image = new BufferedImage(this.imagePanel.getWidth(), this.imagePanel.getHeight(), BufferedImage.TYPE_INT_RGB);    
    this.imagePanel.setImage(this.image);

    // given
    //run();
    
    // required
    this.cancelled = false;
    new Thread(this).start();
  }
  
  // required
  private volatile boolean cancelled = false;
  
  // required
  private void stop() {
    this.cancelled = true;
  }
  
  private void displayClusters(final ClusterData clusterData, final String infoText) {

    this.infoLabel.setText(infoText);

    final Graphics2D g = (Graphics2D) this.image.getGraphics();
    g.setFont(Font.decode("SANSSERIF-BOLD-24"));
    g.setColor(Color.LIGHT_GRAY);
    g.fillRect(0, 0, this.image.getWidth(), this.image.getHeight());

    g.setColor(Color.WHITE);
    for(final LocationWrapper point : clusterData.getInputs()) {
      paintDot(g, point);      
    }

    final Color[] colors = new Color[clusterData.getResults().size()];
    final float saturation = 1;
    float brightness = 1;
    for (int i = 0; i < colors.length; i++) {
      brightness = ((i % 2) == 0) ? 1.0f : 0.5f;
      final float hue =  i / ((float)colors.length / 2);
      colors[i] = Color.getHSBColor(hue, saturation, brightness);
    }

    int clusteredCount = 0;
    int colorIndex = 0;
    for(final Cluster<LocationWrapper> cluster : clusterData.getResults()) {
      g.setColor(colors[colorIndex]);
      for(final LocationWrapper point : cluster.getPoints()) {
        paintDot(g, point);
        clusteredCount++;
      }
      colorIndex++;
    }

    System.out.println( infoText + " - " + ((100 * clusteredCount) / clusterData.getInputs().size()) + "%");
    
    this.imagePanel.repaint();

  }

  public void paintDot(final Graphics2D g, final LocationWrapper point) {
    final int pointHalfSide = 1;
    final int pointSide = pointHalfSide + pointHalfSide + 1;
    final double[] xy = point.getPoint();
    final int x = (int)xy[0] + (this.image.getWidth() / 2);
    final int y = (int)xy[1] + (this.image.getHeight() / 2);
    g.fillRect(x - pointHalfSide,y - pointHalfSide, pointSide, pointSide);
  }

  @Override
  public void run() {
    final List<LocationWrapper> input = makeInputData(10000, this.image.getWidth(), this.image.getHeight());

    double radius = 1;
    final int minimum = 10;
    
    int coverage = 0;
    do {
      final ClusterData clusterData = doClustering(input, radius, minimum);
      coverage = clusterData.percentageClustered();
      
      final double fRadius = radius;
      final int fCoverage = coverage;

      // given
      //final String info = "Radius " + fRadius + ", Minimum " + minimum + ", Clusters: " + clusterData.getResults().size() + " covering " + fCoverage + "% of points";
      //displayClusters(clusterData, info);
      
      // alternative required (not necessary in this case)
//      try {
//        final String info = "Radius " + fRadius + ", Minimum " + minimum + ", Clusters: " + clusterData.getResults().size() + " covering " + fCoverage + "% of points";
//        SwingUtilities.invokeAndWait(() -> displayClusters(clusterData, info));
//      } catch (InvocationTargetException | InterruptedException e) {
//        e.printStackTrace();
//      }

      // required
      final String info = "Radius " + fRadius + ", Minimum " + minimum + ", Clusters: " + clusterData.getResults().size() + " covering " + fCoverage + "% of points";
      SwingUtilities.invokeLater(() -> displayClusters(clusterData, info));

      
      radius += 1;
    // given
    //} while(coverage < 90);

      // required
    } while(coverage < 90 && !this.cancelled);

  }

  private static ClusterData doClustering(
      final List<LocationWrapper> clusterInput, 
      final double maximumNeighbourHoodRadius, 
      final int minimumPointsInACluster) {

    final DBSCANClusterer<LocationWrapper> clusterer = new DBSCANClusterer<LocationWrapper>(maximumNeighbourHoodRadius, minimumPointsInACluster);
    final List<Cluster<LocationWrapper>> clusterResults = clusterer.cluster(clusterInput);

    final ClusterData data = new ClusterData();
    data.setInputs(clusterInput);
    data.setResults(clusterResults);
    
    return data;
  }

  private static void makeCluster(final int width, final int height, final Set<Point> data, final int pointsInCluster, final int index, final double size) {
    final double x = (Math.random() - 0.5) * (width - (size * 2));
    final double y = (Math.random() - 0.5) * (height - (size * 2));
    System.out.println( pointsInCluster + " points " + size + " from " + x + ", " + y);
    for (int i = 0; i < pointsInCluster; i++) {
      boolean added = false;
      int breakAt = 5;
      do {
        final int xI = (int)(x +((((Math.random() + Math.random() + Math.random()) / 3) * size) - (size/2)));
        final int yI = (int)(y +((((Math.random() + Math.random() + Math.random()) / 3) * size) - (size/2)));
        added = data.add(new Point(xI, yI));
        breakAt--; if (breakAt == 0) { break; }
      } while(!added);
    }
  }

  // defaults used before 10000 points, 500 clusters, side 1000
  private static List<LocationWrapper> makeInputData(final int numberOfPoints, final int width, final int height) {
    
    final Set<Point> dataSet = new HashSet<Point>();
    int index = 0;
    int c = 0;
    while(dataSet.size() < numberOfPoints) {
      final double size = Math.min(width, height) * 0.4 * Math.random();
      final int clusterPoints = 100; //Math.min(100, ((dataSet.size() - index) / 30) + 1);
      makeCluster(width, height, dataSet, clusterPoints, index, size);
      c++;
      index += clusterPoints;
    }
    System.out.println( c + " clusters created");
    final List<LocationWrapper> list = new ArrayList<>(numberOfPoints);
    for(final Point p : dataSet) {
      list.add(new LocationWrapper(p));
    }
    
    return list;
  }

  public static void launch() {
    new ClustererCompleted(1000, 500);
  }

  public static void main(final String[] args) {
    SwingUtilities.invokeLater(()->launch());
  }

}
