package org.azurtian.hms.framework.persistence;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Shared mapper contract that keeps the existing service layer close to its former repository API.
 */
public interface HmsMapper<T extends BaseEntity> extends BaseMapper<T> {
    default List<T> findAll() {
        return selectList(null);
    }

    default Optional<T> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default List<T> findAllById(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return selectBatchIds(ids);
    }

    default long count() {
        Long total = selectCount(null);
        return total == null ? 0L : total;
    }

    default T save(T entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }
}
