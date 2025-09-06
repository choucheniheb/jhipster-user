package org.fleetmanagement.user.service.mapper;

import java.util.Set;
import java.util.stream.Collectors;
import org.fleetmanagement.user.domain.Role;
import org.fleetmanagement.user.domain.User;
import org.fleetmanagement.user.service.dto.RoleDTO;
import org.fleetmanagement.user.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link User} and its DTO {@link UserDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserMapper extends EntityMapper<UserDTO, User> {
    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleIdSet")
    UserDTO toDto(User s);

    @Mapping(target = "removeRoles", ignore = true)
    User toEntity(UserDTO userDTO);

    @Named("roleId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    RoleDTO toDtoRoleId(Role role);

    @Named("roleIdSet")
    default Set<RoleDTO> toDtoRoleIdSet(Set<Role> role) {
        return role.stream().map(this::toDtoRoleId).collect(Collectors.toSet());
    }
}
