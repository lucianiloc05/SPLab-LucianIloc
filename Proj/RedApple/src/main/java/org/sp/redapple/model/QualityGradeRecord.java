package org.sp.redapple.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.sp.redapple.visitor.FarmVisitor;

import java.time.LocalDate;
import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class QualityGradeRecord extends TreeRecord {

    private QualityGrade grade;

    private int score;

    public QualityGradeRecord(String name, QualityGrade grade, int score, LocalDate recordedDate) {
        super(name, recordedDate);
        this.grade = Objects.requireNonNull(grade, "Quality grade must not be null.");
        setScore(score);
    }

    public void setScore(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Quality score must be between 0 and 100.");
        }
        this.score = score;
    }

    @Override
    public ElementType getElementType() {
        return ElementType.QUALITY_GRADE;
    }

    @Override
    public void accept(FarmVisitor visitor) {
        visitor.visit(this);
    }
}
