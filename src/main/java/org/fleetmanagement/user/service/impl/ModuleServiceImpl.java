package org.fleetmanagement.user.service.impl;

import java.util.Optional;
import org.fleetmanagement.user.domain.Module;
import org.fleetmanagement.user.repository.ModuleRepository;
import org.fleetmanagement.user.repository.search.ModuleSearchRepository;
import org.fleetmanagement.user.service.ModuleService;
import org.fleetmanagement.user.service.dto.ModuleDTO;
import org.fleetmanagement.user.service.mapper.ModuleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link org.fleetmanagement.user.domain.Module}.
 */
@Service
@Transactional
public class ModuleServiceImpl implements ModuleService {

    private static final Logger LOG = LoggerFactory.getLogger(ModuleServiceImpl.class);

    private final ModuleRepository moduleRepository;

    private final ModuleMapper moduleMapper;

    private final ModuleSearchRepository moduleSearchRepository;

    public ModuleServiceImpl(ModuleRepository moduleRepository, ModuleMapper moduleMapper, ModuleSearchRepository moduleSearchRepository) {
        this.moduleRepository = moduleRepository;
        this.moduleMapper = moduleMapper;
        this.moduleSearchRepository = moduleSearchRepository;
    }

    @Override
    public ModuleDTO save(ModuleDTO moduleDTO) {
        LOG.debug("Request to save Module : {}", moduleDTO);
        Module module = moduleMapper.toEntity(moduleDTO);
        module = moduleRepository.save(module);
        moduleSearchRepository.index(module);
        return moduleMapper.toDto(module);
    }

    @Override
    public ModuleDTO update(ModuleDTO moduleDTO) {
        LOG.debug("Request to update Module : {}", moduleDTO);
        Module module = moduleMapper.toEntity(moduleDTO);
        module = moduleRepository.save(module);
        moduleSearchRepository.index(module);
        return moduleMapper.toDto(module);
    }

    @Override
    public Optional<ModuleDTO> partialUpdate(ModuleDTO moduleDTO) {
        LOG.debug("Request to partially update Module : {}", moduleDTO);

        return moduleRepository
            .findById(moduleDTO.getId())
            .map(existingModule -> {
                moduleMapper.partialUpdate(existingModule, moduleDTO);

                return existingModule;
            })
            .map(moduleRepository::save)
            .map(savedModule -> {
                moduleSearchRepository.index(savedModule);
                return savedModule;
            })
            .map(moduleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ModuleDTO> findOne(Long id) {
        LOG.debug("Request to get Module : {}", id);
        return moduleRepository.findById(id).map(moduleMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Module : {}", id);
        moduleRepository.deleteById(id);
        moduleSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ModuleDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Modules for query {}", query);
        return moduleSearchRepository.search(query, pageable).map(moduleMapper::toDto);
    }
}
