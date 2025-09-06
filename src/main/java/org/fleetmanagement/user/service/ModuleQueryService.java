package org.fleetmanagement.user.service;

import jakarta.persistence.criteria.JoinType;
import org.fleetmanagement.user.domain.*; // for static metamodels
import org.fleetmanagement.user.domain.Module;
import org.fleetmanagement.user.repository.ModuleRepository;
import org.fleetmanagement.user.repository.search.ModuleSearchRepository;
import org.fleetmanagement.user.service.criteria.ModuleCriteria;
import org.fleetmanagement.user.service.dto.ModuleDTO;
import org.fleetmanagement.user.service.mapper.ModuleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Module} entities in the database.
 * The main input is a {@link ModuleCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ModuleDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ModuleQueryService extends QueryService<Module> {

    private static final Logger LOG = LoggerFactory.getLogger(ModuleQueryService.class);

    private final ModuleRepository moduleRepository;

    private final ModuleMapper moduleMapper;

    private final ModuleSearchRepository moduleSearchRepository;

    public ModuleQueryService(ModuleRepository moduleRepository, ModuleMapper moduleMapper, ModuleSearchRepository moduleSearchRepository) {
        this.moduleRepository = moduleRepository;
        this.moduleMapper = moduleMapper;
        this.moduleSearchRepository = moduleSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link ModuleDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ModuleDTO> findByCriteria(ModuleCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Module> specification = createSpecification(criteria);
        return moduleRepository.findAll(specification, page).map(moduleMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ModuleCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Module> specification = createSpecification(criteria);
        return moduleRepository.count(specification);
    }

    /**
     * Function to convert {@link ModuleCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Module> createSpecification(ModuleCriteria criteria) {
        Specification<Module> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Module_.id),
                buildStringSpecification(criteria.getName(), Module_.name),
                buildStringSpecification(criteria.getDescription(), Module_.description),
                buildRangeSpecification(criteria.getCreatedAt(), Module_.createdAt),
                buildRangeSpecification(criteria.getUpdatedAt(), Module_.updatedAt),
                buildRangeSpecification(criteria.getDeletedAt(), Module_.deletedAt),
                buildSpecification(criteria.getPermissionsId(), root -> root.join(Module_.permissions, JoinType.LEFT).get(Permission_.id))
            );
        }
        return specification;
    }
}
