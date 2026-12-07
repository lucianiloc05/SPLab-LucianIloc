package org.sp.redapple.visitor;

import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.AppleTree;
import org.sp.redapple.model.HarvestRecord;
import org.sp.redapple.model.MaintenanceRecord;
import org.sp.redapple.model.ObservationNote;
import org.sp.redapple.model.Orchard;
import org.sp.redapple.model.QualityGradeRecord;
import org.sp.redapple.model.Section;
import org.sp.redapple.model.TreatmentRecord;

/**
 * Visitor contract enabling extensible operations over the RedApple
 * composite tree without modifying the domain model classes.
 */
public interface FarmVisitor {

    void visit(AppleFarm farm);

    void visit(Orchard orchard);

    void visit(Section section);

    void visit(AppleTree tree);

    void visit(HarvestRecord harvest);

    void visit(TreatmentRecord treatment);

    void visit(MaintenanceRecord maintenance);

    void visit(QualityGradeRecord qualityGrade);

    void visit(ObservationNote observation);
}
