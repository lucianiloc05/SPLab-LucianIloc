package org.sp.redapple.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Common base class for all leaf records attached to an {@link AppleTree}.
 */
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public abstract class TreeRecord extends BaseFarmElement {

    private LocalDate recordedDate;

    protected TreeRecord(String name, LocalDate recordedDate) {
        super(name);
        this.recordedDate = (recordedDate != null) ? recordedDate : LocalDate.now();
    }
}
