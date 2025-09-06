package org.fleetmanagement.user.service.mapper;

import java.util.Set;
import java.util.stream.Collectors;
import org.fleetmanagement.user.domain.Module;
import org.fleetmanagement.user.domain.Permission;
import org.fleetmanagement.user.domain.Role;
import org.fleetmanagement.user.service.dto.ModuleDTO;
import org.fleetmanagement.user.service.dto.PermissionDTO;
import org.fleetmanagement.user.service.dto.RoleDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Permission} and its DTO {@link PermissionDTO}.
 */
@Mapper(componentModel = "spring")
public interface PermissionMapper extends EntityMapper<PermissionDTO, Permission> {
    @Mapping(target = "modules", source = "modules", qualifiedByName = "moduleIdSet")
    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleIdSet")
    PermissionDTO toDto(Permission s);

    @Mapping(target = "removeModules", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "removeRoles", ignore = true)
    Permission toEntity(PermissionDTO permissionDTO);

    @Named("moduleId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ModuleDTO toDtoModuleId(Module module);

    @Named("moduleIdSet")
    default Set<ModuleDTO> toDtoModuleIdSet(Set<Module> module) {
        return module.stream().map(this::toDtoModuleId).collect(Collectors.toSet());
    }

    @Named("roleId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    RoleDTO toDtoRoleId(Role role);

    @Named("roleIdSet")
    default Set<RoleDTO> toDtoRoleIdSet(Set<Role> role) {
        return role.stream().map(this::toDtoRoleId).collect(Collectors.toSet());
    }
}
