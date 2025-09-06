package org.fleetmanagement.user.service;

import jakarta.persistence.criteria.JoinType;
import org.fleetmanagement.user.domain.*; // for static metamodels
import org.fleetmanagement.user.domain.User;
import org.fleetmanagement.user.repository.UserRepository;
import org.fleetmanagement.user.repository.search.UserSearchRepository;
import org.fleetmanagement.user.service.criteria.UserCriteria;
import org.fleetmanagement.user.service.dto.UserDTO;
import org.fleetmanagement.user.service.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link User} entities in the database.
 * The main input is a {@link UserCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link UserDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class UserQueryService extends QueryService<User> {

    private static final Logger LOG = LoggerFactory.getLogger(UserQueryService.class);

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final UserSearchRepository userSearchRepository;

    public UserQueryService(UserRepository userRepository, UserMapper userMapper, UserSearchRepository userSearchRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.userSearchRepository = userSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link UserDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<UserDTO> findByCriteria(UserCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<User> specification = createSpecification(criteria);
        return userRepository.fetchBagRelationships(userRepository.findAll(specification, page)).map(userMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(UserCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<User> specification = createSpecification(criteria);
        return userRepository.count(specification);
    }

    /**
     * Function to convert {@link UserCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<User> createSpecification(UserCriteria criteria) {
        Specification<User> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), User_.id),
                buildStringSpecification(criteria.getFirstName(), User_.firstName),
                buildStringSpecification(criteria.getLastName(), User_.lastName),
                buildStringSpecification(criteria.getProfileImageUrl(), User_.profileImageUrl),
                buildStringSpecification(criteria.getMail(), User_.mail),
                buildStringSpecification(criteria.getPhoneNumber(), User_.phoneNumber),
                buildStringSpecification(criteria.getPassword(), User_.password),
                buildStringSpecification(criteria.getOldPassword(), User_.oldPassword),
                buildRangeSpecification(criteria.getLastLoginAt(), User_.lastLoginAt),
                buildSpecification(criteria.getIsActive(), User_.isActive),
                buildSpecification(criteria.getIsVerified(), User_.isVerified),
                buildStringSpecification(criteria.getVerificationToken(), User_.verificationToken),
                buildStringSpecification(criteria.getResetToken(), User_.resetToken),
                buildRangeSpecification(criteria.getResetTokenExpiry(), User_.resetTokenExpiry),
                buildStringSpecification(criteria.getTwoFactorCode(), User_.twoFactorCode),
                buildRangeSpecification(criteria.getTwoFactorExpiry(), User_.twoFactorExpiry),
                buildRangeSpecification(criteria.getCreatedAt(), User_.createdAt),
                buildRangeSpecification(criteria.getUpdatedAt(), User_.updatedAt),
                buildRangeSpecification(criteria.getDeletedAt(), User_.deletedAt),
                buildSpecification(criteria.getRolesId(), root -> root.join(User_.roles, JoinType.LEFT).get(Role_.id))
            );
        }
        return specification;
    }
}
