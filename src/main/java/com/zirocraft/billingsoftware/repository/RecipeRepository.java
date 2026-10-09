
package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ItemEntity;
import com.zirocraft.billingsoftware.entity.RecipeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<RecipeEntity, Long> {

    List<RecipeEntity> findByItem(ItemEntity item);

    List<RecipeEntity> findByStoreIdAndItem(Long storeId, ItemEntity item);

    void deleteByItem(ItemEntity item);
}