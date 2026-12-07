package org.sp.redapple.visitor;

import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.AppleTree;
import org.sp.redapple.model.FarmContainer;
import org.sp.redapple.model.FarmElement;
import org.sp.redapple.model.HarvestRecord;
import org.sp.redapple.model.MaintenanceRecord;
import org.sp.redapple.model.ObservationNote;
import org.sp.redapple.model.Orchard;
import org.sp.redapple.model.QualityGradeRecord;
import org.sp.redapple.model.Section;
import org.sp.redapple.model.TreatmentRecord;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Concrete Visitor implementing the {@code <view>} operation.
 * Builds a cycle-free {@link FarmTreeNode} hierarchy and can render a readable indented tree.
 */
public class FarmViewVisitor implements FarmVisitor {

    private final Deque<FarmTreeNode> stack = new ArrayDeque<>();
    private FarmTreeNode rootNode;

    public FarmTreeNode getRootNode() {
        return rootNode;
    }

    public String renderIndentedText() {
        if (rootNode == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        appendNode(sb, rootNode, 0);
        return sb.toString();
    }

    private void appendNode(StringBuilder sb, FarmTreeNode node, int depth) {
        sb.append("  ".repeat(depth))
            .append("[")
            .append(node.type())
            .append("] ")
            .append(node.name());
        if (!node.attributes().isEmpty()) {
            sb.append(" ").append(node.attributes());
        }
        sb.append("\n");
        for (FarmTreeNode child : node.children()) {
            appendNode(sb, child, depth + 1);
        }
    }

    private void visitContainer(FarmContainer container, Map<String, Object> attrs) {
        FarmTreeNode node = FarmTreeNode.container(
            container.getId(),
            container.getElementType(),
            container.getName(),
            attrs
        );
        attach(node);
        stack.push(node);
        for (FarmElement child : container.getChildren()) {
            child.accept(this);
        }
        stack.pop();
    }

    private void visitLeaf(FarmElement leaf, Map<String, Object> attrs) {
        FarmTreeNode node = FarmTreeNode.leaf(
            leaf.getId(),
            leaf.getElementType(),
            leaf.getName(),
            attrs
        );
        attach(node);
    }

    private void attach(FarmTreeNode node) {
        if (stack.isEmpty()) {
            rootNode = node;
        } else {
            stack.peek().children().add(node);
        }
    }

    private static void putIfNonNull(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            map.put(key, value);
        }
    }

    @Override
    public void visit(AppleFarm farm) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        putIfNonNull(attrs, "location", farm.getLocation());
        visitContainer(farm, attrs);
    }

    @Override
    public void visit(Orchard orchard) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        attrs.put("areaHectares", orchard.getAreaHectares());
        visitContainer(orchard, attrs);
    }

    @Override
    public void visit(Section section) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        putIfNonNull(attrs, "soilType", section.getSoilType());
        visitContainer(section, attrs);
    }

    @Override
    public void visit(AppleTree tree) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        putIfNonNull(attrs, "variety", tree.getVariety());
        attrs.put("ageYears", tree.getAgeYears());
        visitContainer(tree, attrs);
    }

    @Override
    public void visit(HarvestRecord harvest) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        attrs.put("weightKg", harvest.getWeightKg());
        putIfNonNull(attrs, "recordedDate", harvest.getRecordedDate());
        visitLeaf(harvest, attrs);
    }

    @Override
    public void visit(TreatmentRecord treatment) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        putIfNonNull(attrs, "substance", treatment.getSubstance());
        attrs.put("dosageLiters", treatment.getDosageLiters());
        putIfNonNull(attrs, "recordedDate", treatment.getRecordedDate());
        visitLeaf(treatment, attrs);
    }

    @Override
    public void visit(MaintenanceRecord maintenance) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        putIfNonNull(attrs, "actionType", maintenance.getActionType());
        putIfNonNull(attrs, "performedBy", maintenance.getPerformedBy());
        putIfNonNull(attrs, "recordedDate", maintenance.getRecordedDate());
        visitLeaf(maintenance, attrs);
    }

    @Override
    public void visit(QualityGradeRecord qualityGrade) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        putIfNonNull(attrs, "grade", qualityGrade.getGrade());
        attrs.put("score", qualityGrade.getScore());
        putIfNonNull(attrs, "recordedDate", qualityGrade.getRecordedDate());
        visitLeaf(qualityGrade, attrs);
    }

    @Override
    public void visit(ObservationNote observation) {
        Map<String, Object> attrs = new LinkedHashMap<>();
        putIfNonNull(attrs, "content", observation.getContent());
        putIfNonNull(attrs, "recordedDate", observation.getRecordedDate());
        visitLeaf(observation, attrs);
    }
}
