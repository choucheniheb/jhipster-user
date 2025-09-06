package org.fleetmanagement.user.service.impl;

import java.util.Optional;
import org.fleetmanagement.user.domain.User;
import org.fleetmanagement.user.repository.UserRepository;
import org.fleetmanagement.user.repository.search.UserSearchRepository;
import org.fleetmanagement.user.service.UserService;
import org.fleetmanagement.user.service.dto.UserDTO;
import org.fleetmanagement.user.service.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link org.fleetmanagement.user.domain.User}.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final UserSearchRepository userSearchRepository;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, UserSearchRepository userSearchRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.userSearchRepository = userSearchRepository;
    }

    @Override
    public UserDTO save(UserDTO userDTO) {
        LOG.debug("Request to save User : {}", userDTO);
        User user = userMapper.toEntity(userDTO);
        user = userRepository.save(user);
        userSearchRepository.index(user);
        return userMapper.toDto(user);
    }

    @Override
    public UserDTO update(UserDTO userDTO) {
        LOG.debug("Request to update User : {}", userDTO);
        User user = userMapper.toEntity(userDTO);
        user = userRepository.save(user);
        userSearchRepository.index(user);
        return userMapper.toDto(user);
    }

    @Override
    public Optional<UserDTO> partialUpdate(UserDTO userDTO) {
        LOG.debug("Request to partially update User : {}", userDTO);

        return userRepository
            .findById(userDTO.getId())
            .map(existingUser -> {
                userMapper.partialUpdate(existingUser, userDTO);

                return existingUser;
            })
            .map(userRepository::save)
            .map(savedUser -> {
                userSearchRepository.index(savedUser);
                return savedUser;
            })
            .map(userMapper::toDto);
    }

    public Page<UserDTO> findAllWithEagerRelationships(Pageable pageable) {
        return userRepository.findAllWithEagerRelationships(pageable).map(userMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDTO> findOne(Long id) {
        LOG.debug("Request to get User : {}", id);
        return userRepository.findOneWithEagerRelationships(id).map(userMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete User : {}", id);
        userRepository.deleteById(id);
        userSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Users for query {}", query);
        return userSearchRepository.search(query, pageable).map(userMapper::toDto);
    }
}
