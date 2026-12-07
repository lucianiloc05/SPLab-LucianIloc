package org.sp.redapple.service;

import org.sp.redapple.model.AppleFarm;
import org.sp.redapple.model.BaseFarmElement;
import org.sp.redapple.visitor.FarmTreeNode;

import java.util.List;

/**
 * Application service contract for managing RedApple composite tree structures
 * ({@code <add>}, {@code <view>}, and deletion).
 */
public interface FarmService {

    AppleFarm createFarm(AppleFarm farm);

    List<FarmTreeNode> listFarms();

    BaseFarmElement addChild(Long parentId, BaseFarmElement child);

    FarmTreeNode updateElement(Long id, BaseFarmElement updates);

    FarmTreeNode viewElement(Long id);

    BaseFarmElement deleteElement(Long id);
}
