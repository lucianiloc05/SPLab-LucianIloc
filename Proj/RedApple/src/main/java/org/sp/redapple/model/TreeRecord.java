package org.sp.redapple.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Common base class for all leaf records attached to an {@link AppleTree}.
 */
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public abstract class TreeRecord extends BaseFarmElement {

    @Column(name = "recorded_date", nullable = false)
    private LocalDate recordedDate;

    protected TreeRecord(String name, LocalDate recordedDate) {
        super(name);
        this.recordedDate = (recordedDate != null) ? recordedDate : LocalDate.now();
    }

    @PrePersist
    protected void ensureRecordedDate() {
        if (this.recordedDate == null) {
            this.recordedDate = LocalDate.now();
        }
    }
}
