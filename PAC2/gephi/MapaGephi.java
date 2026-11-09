// Mapa de l'exercici 1.3 amb els mòduls oficials de Gephi Toolkit 0.10.1.
// Referència API i exemples: https://github.com/gephi/gephi-toolkit-demos
// ForceAtlas2 i SVG són executats per Gephi; Louvain ja ve de NetworkX.
import java.io.File;
import java.awt.Color;
import java.awt.Font;
import java.util.Random;
import java.util.ArrayList;
import java.util.Comparator;
import org.openide.util.Lookup;
import org.gephi.project.api.ProjectController;
import org.gephi.project.api.Workspace;
import org.gephi.graph.api.*;
import org.gephi.io.importer.api.*;
import org.gephi.io.processor.plugin.DefaultProcessor;
import org.gephi.io.exporter.api.ExportController;
import org.gephi.layout.plugin.forceAtlas2.ForceAtlas2;
import org.gephi.preview.api.*;
import org.gephi.preview.types.*;

public class MapaGephi {
    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : ".");
        ProjectController pc = Lookup.getDefault().lookup(ProjectController.class);
        pc.newProject();
        Workspace workspace = pc.getCurrentWorkspace();
        ImportController importer = Lookup.getDefault().lookup(ImportController.class);
        Container container = importer.importFile(new File(dir, "reposts_louvain.gexf"));
        container.getLoader().setEdgeDefault(EdgeDirectionDefault.UNDIRECTED);
        importer.process(container, new DefaultProcessor(), workspace);
        GraphModel model = Lookup.getDefault().lookup(GraphController.class).getGraphModel();
        Graph graph = model.getUndirectedGraph();
        System.out.println("Gephi import: " + graph.getNodeCount() + " nodes; " + graph.getEdgeCount() + " edges");
        ArrayList<Node> nodes = new ArrayList<>();
        for (Node node : graph.getNodes()) nodes.add(node);
        nodes.sort(Comparator.comparing(n -> n.getId().toString()));
        Random random = new Random(42);
        for (Node node : nodes) {
            node.setX((random.nextFloat() - 0.5f) * 2000);
            node.setY((random.nextFloat() - 0.5f) * 2000);
            node.setLabel("");
        }
        Column strengthColumn = null;
        Column handleColumn = null;
        for (Column column : model.getNodeTable()) {
            if (column.getTitle().equals("strength")) strengthColumn = column;
            if (column.getTitle().equals("handle")) handleColumn = column;
        }
        final Column strength = strengthColumn;
        final Column handle = handleColumn;
        nodes.sort(Comparator.<Node>comparingDouble(n -> -((Number)n.getAttribute(strength)).doubleValue())
            .thenComparing(n -> n.getId().toString()));
        for (int i = 0; i < Math.min(20, nodes.size()); i++) {
            Node node = nodes.get(i);
            node.setLabel(node.getAttribute(handle).toString());
        }
        ForceAtlas2 layout = new ForceAtlas2(null);
        layout.setGraphModel(model);
        layout.resetPropertiesValues();
        layout.setThreadsCount(1);
        layout.setScalingRatio(10.0);
        layout.setGravity(1.0);
        layout.setEdgeWeightInfluence(1.0);
        layout.setBarnesHutOptimize(true);
        layout.setBarnesHutTheta(1.2);
        layout.setLinLogMode(false);
        layout.initAlgo();
        for (int i = 0; i < 1800; i++) {
            if (i == 1500) layout.setAdjustSizes(true);
            layout.goAlgo();
            if (i % 300 == 0) System.out.println("ForceAtlas2 iteration " + i);
        }
        layout.endAlgo();
        PreviewModel preview = Lookup.getDefault().lookup(PreviewController.class).getModel();
        preview.getProperties().putValue(PreviewProperty.SHOW_NODE_LABELS, true);
        preview.getProperties().putValue(PreviewProperty.NODE_LABEL_FONT, new Font("SansSerif", Font.PLAIN, 60));
        preview.getProperties().putValue(PreviewProperty.NODE_LABEL_PROPORTIONAL_SIZE, false);
        preview.getProperties().putValue(PreviewProperty.NODE_LABEL_COLOR, new DependantOriginalColor(Color.BLACK));
        preview.getProperties().putValue(PreviewProperty.NODE_LABEL_OUTLINE_SIZE, 2f);
        preview.getProperties().putValue(PreviewProperty.NODE_LABEL_OUTLINE_COLOR, new DependantColor(Color.WHITE));
        preview.getProperties().putValue(PreviewProperty.NODE_BORDER_WIDTH, 0.1f);
        preview.getProperties().putValue(PreviewProperty.EDGE_CURVED, false);
        preview.getProperties().putValue(PreviewProperty.EDGE_COLOR, new EdgeColor(new Color(140, 150, 165)));
        preview.getProperties().putValue(PreviewProperty.EDGE_OPACITY, 18f);
        preview.getProperties().putValue(PreviewProperty.EDGE_THICKNESS, 1.0f);
        preview.getProperties().putValue(PreviewProperty.BACKGROUND_COLOR, Color.WHITE);
        Lookup.getDefault().lookup(PreviewController.class).refreshPreview();
        ExportController exporter = Lookup.getDefault().lookup(ExportController.class);
        exporter.exportFile(new File(dir, "reposts_gephi.svg"));
        exporter.exportFile(new File(dir, "reposts_gephi.gexf"));
        System.out.println("Gephi: SVG i GEXF amb posicions desats.");
        System.exit(0);
    }
}
