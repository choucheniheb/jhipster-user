package org.fleetmanagement.user.service.impl;

import java.util.Optional;
import org.fleetmanagement.user.domain.Permission;
import org.fleetmanagement.user.repository.PermissionRepository;
import org.fleetmanagement.user.repository.search.PermissionSearchRepository;
import org.fleetmanagement.user.service.PermissionService;
import org.fleetmanagement.user.service.dto.PermissionDTO;
import org.fleetmanagement.user.service.mapper.PermissionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link org.fleetmanagement.user.domain.Permission}.
 */
@Service
@Transactional
public class PermissionServiceImpl implements PermissionService {

    private static final Logger LOG = LoggerFactory.getLogger(PermissionServiceImpl.class);

    private final PermissionRepository permissionRepository;

    private final PermissionMapper permissionMapper;

    private final PermissionSearchRepository permissionSearchRepository;

    public PermissionServiceImpl(
        PermissionRepository permissionRepository,
        PermissionMapper permissionMapper,
        PermissionSearchRepository permissionSearchRepository
    ) {
        this.permissionRepository = permissionRepository;
        this.permissionMapper = permissionMapper;
        this.permissionSearchRepository = permissionSearchRepository;
    }

    @Override
    public PermissionDTO save(PermissionDTO permissionDTO) {
        LOG.debug("Request to save Permission : {}", permissionDTO);
        Permission permission = permissionMapper.toEntity(permissionDTO);
        permission = permissionRepository.save(permission);
        permissionSearchRepository.index(permission);
        return permissionMapper.toDto(permission);
    }

    @Override
    public PermissionDTO update(PermissionDTO permissionDTO) {
        LOG.debug("Request to update Permission : {}", permissionDTO);
        Permission permission = permissionMapper.toEntity(permissionDTO);
        permission = permissionRepository.save(permission);
        permissionSearchRepository.index(permission);
        return permissionMapper.toDto(permission);
    }

    @Override
    public Optional<PermissionDTO> partialUpdate(PermissionDTO permissionDTO) {
        LOG.debug("Request to partially update Permission : {}", permissionDTO);

        return permissionRepository
            .findById(permissionDTO.getId())
            .map(existingPermission -> {
                permissionMapper.partialUpdate(existingPermission, permissionDTO);

                return existingPermission;
            })
            .map(permissionRepository::save)
            .map(savedPermission -> {
                permissionSearchRepository.index(savedPermission);
                return savedPermission;
            })
            .map(permissionMapper::toDto);
    }

    public Page<PermissionDTO> findAllWithEagerRelationships(Pageable pageable) {
        return permissionRepository.findAllWithEagerRelationships(pageable).map(permissionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PermissionDTO> findOne(Long id) {
        LOG.debug("Request to get Permission : {}", id);
        return permissionRepository.findOneWithEagerRelationships(id).map(permissionMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Permission : {}", id);
        permissionRepository.deleteById(id);
        permissionSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PermissionDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Permissions for query {}", query);
        return permissionSearchRepository.search(query, pageable).map(permissionMapper::toDto);
    }
}
