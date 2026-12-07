package org.sp.redapple.service;

import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.visitor.FarmSummary;
import org.sp.redapple.visitor.FarmTreeNode;

import java.util.List;

/**
 * Application service contract for managing RedApple composite hierarchies
 * and executing tree operations ({@code <add>}, {@code <view>}, {@code <summary>}).
 */
public interface FarmService {

    AppleFarm createFarm(AppleFarm farm);

    List<FarmTreeNode> listFarms();

    BaseFarmElement addChild(Long parentId, BaseFarmElement child);

    FarmTreeNode viewElement(Long id);

    FarmSummary summarizeElement(Long id);

    BaseFarmElement deleteElement(Long id);
}
